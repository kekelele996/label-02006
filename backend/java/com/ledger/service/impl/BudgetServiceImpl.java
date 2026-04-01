package com.ledger.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ledger.common.exception.BusinessException;
import com.ledger.common.utils.UserContext;
import com.ledger.entity.dto.BudgetDTO;
import com.ledger.entity.dto.BudgetQueryDTO;
import com.ledger.entity.po.Bill;
import com.ledger.entity.po.Budget;
import com.ledger.entity.po.Category;
import com.ledger.entity.vo.BudgetHistoryVO;
import com.ledger.entity.vo.BudgetStatVO;
import com.ledger.entity.vo.BudgetVO;
import com.ledger.mapper.BillMapper;
import com.ledger.mapper.BudgetMapper;
import com.ledger.mapper.CategoryMapper;
import com.ledger.service.BudgetService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class BudgetServiceImpl implements BudgetService {

    private final BudgetMapper budgetMapper;
    private final BillMapper billMapper;
    private final CategoryMapper categoryMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(BudgetDTO dto) {
        Long userId = UserContext.getUserId();
        
        if (dto.getCategoryId() != null) {
            Category category = categoryMapper.selectOne(
                new LambdaQueryWrapper<Category>()
                    .eq(Category::getId, dto.getCategoryId())
                    .and(wrapper -> wrapper
                        .isNull(Category::getUserId)
                        .or()
                        .eq(Category::getUserId, userId)
                    )
            );
            if (category == null) {
                throw new BusinessException("分类不存在或无权使用");
            }
        }

        Budget existing = budgetMapper.selectOne(
            new LambdaQueryWrapper<Budget>()
                .eq(Budget::getUserId, userId)
                .eq(Budget::getYear, dto.getYear())
                .eq(Budget::getMonth, dto.getMonth())
                .eq(Budget::getCategoryId, dto.getCategoryId())
        );

        if (dto.getId() != null) {
            Budget budget = budgetMapper.selectById(dto.getId());
            if (budget == null || !budget.getUserId().equals(userId)) {
                throw new BusinessException("预算不存在");
            }
            BeanUtils.copyProperties(dto, budget);
            budgetMapper.updateById(budget);
            log.info("更新预算: id={}", dto.getId());
        } else if (existing != null) {
            existing.setAmount(dto.getAmount());
            budgetMapper.updateById(existing);
            log.info("更新预算: id={}", existing.getId());
        } else {
            Budget budget = new Budget();
            BeanUtils.copyProperties(dto, budget);
            budget.setUserId(userId);
            budgetMapper.insert(budget);
            log.info("新增预算: userId={}, year={}, month={}", userId, dto.getYear(), dto.getMonth());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Budget budget = budgetMapper.selectById(id);
        if (budget == null || !budget.getUserId().equals(UserContext.getUserId())) {
            throw new BusinessException("预算不存在");
        }
        budgetMapper.deleteById(id);
        log.info("删除预算: id={}", id);
    }

    @Override
    public List<BudgetVO> list(BudgetQueryDTO query) {
        return budgetMapper.selectBudgetList(
            UserContext.getUserId(),
            query.getYear(),
            query.getMonth()
        );
    }

    @Override
    public BudgetStatVO getStatistics(Integer year, Integer month) {
        Long userId = UserContext.getUserId();
        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();

        List<BudgetVO> budgets = budgetMapper.selectBudgetList(userId, year, month);
        BudgetVO totalBudget = budgets.stream()
            .filter(b -> b.getCategoryId() == null)
            .findFirst()
            .orElse(null);
        List<BudgetVO> categoryBudgets = budgets.stream()
            .filter(b -> b.getCategoryId() != null)
            .toList();

        BigDecimal totalExpense = billMapper.sumAmount(userId, 0, startDate, endDate);
        if (totalExpense == null) {
            totalExpense = BigDecimal.ZERO;
        }

        BudgetStatVO stat = new BudgetStatVO();
        stat.setYear(year);
        stat.setMonth(month);
        stat.setTotalBudget(totalBudget != null ? totalBudget.getAmount() : BigDecimal.ZERO);
        stat.setTotalExpense(totalExpense);
        stat.setRemainingBudget(stat.getTotalBudget().subtract(totalExpense));
        
        if (stat.getTotalBudget().compareTo(BigDecimal.ZERO) > 0) {
            stat.setUsageRate(totalExpense.divide(stat.getTotalBudget(), 4, RoundingMode.HALF_UP).multiply(new BigDecimal("100")));
        } else {
            stat.setUsageRate(BigDecimal.ZERO);
        }
        
        stat.setWarningLevel(calculateWarningLevel(stat.getUsageRate()));

        List<BudgetStatVO.CategoryBudgetStatVO> categoryStats = new ArrayList<>();
        List<Category> expenseCategories = categoryMapper.selectList(
            new LambdaQueryWrapper<Category>()
                .eq(Category::getType, 0)
                .and(wrapper -> wrapper
                    .isNull(Category::getUserId)
                    .or()
                    .eq(Category::getUserId, userId)
                )
                .orderByAsc(Category::getSortOrder)
        );

        Map<Long, BigDecimal> categoryExpenseMap = new HashMap<>();
        List<BudgetStatVO.CategoryBudgetStatVO> categoryStatList = billMapper.selectCategoryStat(userId, 0, startDate, endDate)
            .stream()
            .map(cs -> {
                categoryExpenseMap.put(cs.getCategoryId(), cs.getAmount());
                return cs;
            })
            .toList();

        for (Category category : expenseCategories) {
            BudgetVO categoryBudget = categoryBudgets.stream()
                .filter(b -> b.getCategoryId().equals(category.getId()))
                .findFirst()
                .orElse(null);
            
            BigDecimal expense = categoryExpenseMap.getOrDefault(category.getId(), BigDecimal.ZERO);
            BigDecimal budget = categoryBudget != null ? categoryBudget.getAmount() : BigDecimal.ZERO;
            BigDecimal remaining = budget.subtract(expense);
            BigDecimal usageRate = budget.compareTo(BigDecimal.ZERO) > 0 
                ? expense.divide(budget, 4, RoundingMode.HALF_UP).multiply(new BigDecimal("100")) 
                : BigDecimal.ZERO;

            BudgetStatVO.CategoryBudgetStatVO categoryStat = new BudgetStatVO.CategoryBudgetStatVO();
            categoryStat.setCategoryId(category.getId());
            categoryStat.setCategoryName(category.getName());
            categoryStat.setCategoryIcon(category.getIcon());
            categoryStat.setBudget(budget);
            categoryStat.setExpense(expense);
            categoryStat.setRemaining(remaining);
            categoryStat.setUsageRate(usageRate);
            categoryStat.setWarningLevel(calculateWarningLevel(usageRate));
            categoryStats.add(categoryStat);
        }
        
        stat.setCategoryBudgets(categoryStats);

        return stat;
    }

    @Override
    public List<BudgetHistoryVO> getHistory() {
        Long userId = UserContext.getUserId();
        List<BudgetHistoryVO> history = budgetMapper.selectBudgetHistory(userId);
        
        for (BudgetHistoryVO item : history) {
            YearMonth yearMonth = YearMonth.of(item.getYear(), item.getMonth());
            LocalDate startDate = yearMonth.atDay(1);
            LocalDate endDate = yearMonth.atEndOfMonth();
            
            BigDecimal totalExpense = billMapper.sumAmount(userId, 0, startDate, endDate);
            if (totalExpense == null) {
                totalExpense = BigDecimal.ZERO;
            }
            
            item.setTotalExpense(totalExpense);
            
            if (item.getTotalBudget().compareTo(BigDecimal.ZERO) > 0) {
                item.setUsageRate(totalExpense.divide(item.getTotalBudget(), 4, RoundingMode.HALF_UP).multiply(new BigDecimal("100")));
            } else {
                item.setUsageRate(BigDecimal.ZERO);
            }
        }
        
        return history;
    }

    private Integer calculateWarningLevel(BigDecimal usageRate) {
        if (usageRate.compareTo(new BigDecimal("100")) >= 0) {
            return 3;
        } else if (usageRate.compareTo(new BigDecimal("90")) >= 0) {
            return 2;
        } else if (usageRate.compareTo(new BigDecimal("70")) >= 0) {
            return 1;
        }
        return 0;
    }
}
