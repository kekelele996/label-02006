package com.ledger.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ledger.common.exception.BusinessException;
import com.ledger.common.utils.UserContext;
import com.ledger.entity.dto.BudgetDTO;
import com.ledger.entity.dto.BudgetQueryDTO;
import com.ledger.entity.po.Budget;
import com.ledger.entity.po.Category;
import com.ledger.entity.vo.BudgetStatisticsVO;
import com.ledger.entity.vo.BudgetVO;
import com.ledger.mapper.BillMapper;
import com.ledger.mapper.BudgetMapper;
import com.ledger.mapper.CategoryMapper;
import com.ledger.service.BudgetService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class BudgetServiceImpl implements BudgetService {

    private final BudgetMapper budgetMapper;
    private final BillMapper billMapper;
    private final CategoryMapper categoryMapper;

    @Override
    public void add(BudgetDTO dto) {
        LambdaQueryWrapper<Budget> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Budget::getUserId, UserContext.getUserId())
               .eq(Budget::getBudgetMonth, dto.getBudgetMonth())
               .eq(Budget::getCategoryId, dto.getCategoryId());
        if (budgetMapper.selectCount(wrapper) > 0) {
            throw new BusinessException("该月份该分类预算已存在");
        }

        Budget budget = new Budget();
        BeanUtils.copyProperties(dto, budget);
        budget.setUserId(UserContext.getUserId());
        budgetMapper.insert(budget);
        log.info("新增预算: userId={}, month={}, amount={}", 
            UserContext.getUserId(), dto.getBudgetMonth(), dto.getAmount());
    }

    @Override
    public void update(BudgetDTO dto) {
        Budget budget = budgetMapper.selectById(dto.getId());
        if (budget == null || !budget.getUserId().equals(UserContext.getUserId())) {
            throw new BusinessException("预算不存在");
        }

        BeanUtils.copyProperties(dto, budget);
        budgetMapper.updateById(budget);
        log.info("更新预算: id={}", dto.getId());
    }

    @Override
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
            query.getBudgetMonth()
        );
    }

    @Override
    public BudgetStatisticsVO getStatistics(String budgetMonth) {
        List<BudgetVO> budgets = budgetMapper.selectBudgetList(UserContext.getUserId(), budgetMonth);
        
        LocalDate startDate = LocalDate.parse(budgetMonth + "-01");
        LocalDate endDate = startDate.plusMonths(1).minusDays(1);
        
        BigDecimal totalExpense = billMapper.sumAmount(UserContext.getUserId(), 0, startDate, endDate);
        if (totalExpense == null) {
            totalExpense = BigDecimal.ZERO;
        }

        BudgetVO totalBudget = budgets.stream()
            .filter(b -> b.getCategoryId() == null)
            .findFirst()
            .orElse(null);

        BudgetStatisticsVO result = new BudgetStatisticsVO();
        result.setBudgetMonth(budgetMonth);
        
        if (totalBudget != null) {
            result.setTotalBudget(totalBudget.getAmount());
            result.setRemainingBudget(totalBudget.getAmount().subtract(totalExpense));
            result.setUsageRate(totalBudget.getAmount().compareTo(BigDecimal.ZERO) > 0 
                ? totalExpense.multiply(new BigDecimal("100")).divide(totalBudget.getAmount(), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO);
            result.setWarningLevel(calculateWarningLevel(result.getUsageRate()));
        } else {
            result.setTotalBudget(BigDecimal.ZERO);
            result.setRemainingBudget(BigDecimal.ZERO);
            result.setUsageRate(BigDecimal.ZERO);
            result.setWarningLevel("NONE");
        }
        result.setTotalExpense(totalExpense);

        List<BudgetVO> categoryBudgets = budgets.stream()
            .filter(b -> b.getCategoryId() != null)
            .collect(Collectors.toList());

        result.setCategoryBudgets(categoryBudgets.stream().map(budget -> {
            BudgetStatisticsVO.CategoryBudgetVO categoryVO = new BudgetStatisticsVO.CategoryBudgetVO();
            categoryVO.setCategoryId(budget.getCategoryId());
            categoryVO.setCategoryName(budget.getCategoryName());
            categoryVO.setCategoryIcon(budget.getCategoryIcon());
            categoryVO.setBudgetAmount(budget.getAmount());

            BigDecimal categoryExpense = billMapper.sumAmountByCategory(
                UserContext.getUserId(), 
                0, 
                budget.getCategoryId(),
                startDate, 
                endDate
            );
            if (categoryExpense == null) {
                categoryExpense = BigDecimal.ZERO;
            }

            categoryVO.setExpenseAmount(categoryExpense);
            categoryVO.setRemainingAmount(budget.getAmount().subtract(categoryExpense));
            categoryVO.setUsageRate(budget.getAmount().compareTo(BigDecimal.ZERO) > 0
                ? categoryExpense.multiply(new BigDecimal("100")).divide(budget.getAmount(), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO);
            categoryVO.setWarningLevel(calculateWarningLevel(categoryVO.getUsageRate()));

            return categoryVO;
        }).collect(Collectors.toList()));

        return result;
    }

    @Override
    public List<String> getMonthList() {
        return budgetMapper.selectBudgetMonthList(UserContext.getUserId())
            .stream()
            .sorted(Comparator.reverseOrder())
            .collect(Collectors.toList());
    }

    private String calculateWarningLevel(BigDecimal usageRate) {
        if (usageRate.compareTo(new BigDecimal("100")) >= 0) {
            return "OVER";
        } else if (usageRate.compareTo(new BigDecimal("80")) >= 0) {
            return "WARNING";
        } else {
            return "NORMAL";
        }
    }
}
