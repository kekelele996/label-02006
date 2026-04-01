package com.ledger.entity.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class BudgetStatisticsVO {
    private String budgetMonth;
    private BigDecimal totalBudget;
    private BigDecimal totalExpense;
    private BigDecimal remainingBudget;
    private BigDecimal usageRate;
    private String warningLevel;
    private List<CategoryBudgetVO> categoryBudgets;
}

@Data
class CategoryBudgetVO {
    private Long categoryId;
    private String categoryName;
    private String categoryIcon;
    private BigDecimal budgetAmount;
    private BigDecimal expenseAmount;
    private BigDecimal remainingAmount;
    private BigDecimal usageRate;
    private String warningLevel;
}
