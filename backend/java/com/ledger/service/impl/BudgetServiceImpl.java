package com.ledger.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ledger.common.exception.BusinessException;
import com.ledger.common.utils.UserContext;
import com.ledger.entity.dto.BudgetDTO;
import com.ledger.entity.po.Budget;
import com.ledger.entity.po.Category;
import com.ledger.entity.vo.BudgetOverviewVO;
import com.ledger.entity.vo.BudgetVO;
import com.ledger.mapper.BudgetMapper;
import com.ledger.mapper.CategoryMapper;
import com.ledger.service.BudgetService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class BudgetServiceImpl implements BudgetService {

    private final BudgetMapper budgetMapper;
    private final CategoryMapper categoryMapper;

    @Override
    public void add(BudgetDTO dto) {
        validateCategoryOwnership(dto.getCategoryId());
        
        Budget budget = new Budget();
        BeanUtils.copyProperties(dto, budget);
        budget.setUserId(UserContext.getUserId());
        budgetMapper.insert(budget);
        log.info("新增预算: userId={}, amount={}", UserContext.getUserId(), dto.getAmount());
    }

    @Override
    public void update(BudgetDTO dto) {
        Budget budget = budgetMapper.selectById(dto.getId());
        if (budget == null || !budget.getUserId().equals(UserContext.getUserId())) {
            throw new BusinessException("预算不存在");
        }
        
        validateCategoryOwnership(dto.getCategoryId());
        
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
    public BudgetOverviewVO getOverview(Integer year, Integer month) {
        List<BudgetVO> budgets = budgetMapper.selectBudgetList(
            UserContext.getUserId(), year, month
        );
        
        for (BudgetVO budget : budgets) {
            BigDecimal spent = budgetMapper.sumSpentByCategory(
                UserContext.getUserId(),
                budget.getCategoryId(),
                budget.getBudgetYear(),
                budget.getBudgetMonth()
            );
            budget.setSpentAmount(spent);
            budget.setRemainingAmount(budget.getAmount().subtract(spent));
            
            if (budget.getAmount().compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal usageRate = spent.multiply(new BigDecimal("100"))
                    .divide(budget.getAmount(), 2, RoundingMode.HALF_UP);
                budget.setUsageRate(usageRate);
                
                int warnStatus = 0;
                if (usageRate.compareTo(new BigDecimal("100")) >= 0) {
                    warnStatus = 2;
                } else if (usageRate.compareTo(new BigDecimal(budget.getWarnThreshold())) >= 0) {
                    warnStatus = 1;
                }
                budget.setWarnStatus(warnStatus);
            } else {
                budget.setUsageRate(BigDecimal.ZERO);
                budget.setWarnStatus(0);
            }
        }
        
        BudgetOverviewVO overview = new BudgetOverviewVO();
        BudgetVO totalBudget = budgets.stream()
            .filter(b -> b.getCategoryId() == null)
            .findFirst()
            .orElse(null);
            
        if (totalBudget != null) {
            overview.setTotalBudgetId(totalBudget.getId());
            overview.setTotalBudget(totalBudget.getAmount());
            overview.setTotalSpent(totalBudget.getSpentAmount());
            overview.setTotalRemaining(totalBudget.getRemainingAmount());
            overview.setOverallUsageRate(totalBudget.getUsageRate());
            overview.setOverallWarnStatus(totalBudget.getWarnStatus());
        } else {
            BigDecimal totalSpent = budgetMapper.sumSpentByCategory(
                UserContext.getUserId(), null, year, month
            );
            overview.setTotalSpent(totalSpent);
            overview.setTotalBudget(BigDecimal.ZERO);
            overview.setTotalRemaining(BigDecimal.ZERO);
            overview.setOverallUsageRate(BigDecimal.ZERO);
            overview.setOverallWarnStatus(0);
        }
        
        List<BudgetVO> categoryBudgets = budgets.stream()
            .filter(b -> b.getCategoryId() != null)
            .toList();
        overview.setCategoryBudgets(categoryBudgets);
        
        return overview;
    }

    @Override
    public List<BudgetVO> getHistory() {
        List<BudgetVO> history = budgetMapper.selectBudgetHistory(UserContext.getUserId());
        
        for (BudgetVO item : history) {
            BigDecimal spent = budgetMapper.sumSpentByCategory(
                UserContext.getUserId(),
                null,
                item.getBudgetYear(),
                item.getBudgetMonth()
            );
            item.setSpentAmount(spent);
            if (item.getAmount().compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal usageRate = spent.multiply(new BigDecimal("100"))
                    .divide(item.getAmount(), 2, RoundingMode.HALF_UP);
                item.setUsageRate(usageRate);
            } else {
                item.setUsageRate(BigDecimal.ZERO);
            }
        }
        
        return history;
    }
    
    private void validateCategoryOwnership(Long categoryId) {
        if (categoryId == null) {
            return;
        }
        
        Category category = categoryMapper.selectOne(
            new LambdaQueryWrapper<Category>()
                .eq(Category::getId, categoryId)
                .and(wrapper -> wrapper
                    .isNull(Category::getUserId)
                    .or()
                    .eq(Category::getUserId, UserContext.getUserId())
                )
        );
        
        if (category == null) {
            throw new BusinessException("分类不存在或无权使用");
        }
    }
}
