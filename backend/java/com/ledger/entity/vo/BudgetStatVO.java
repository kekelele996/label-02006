package com.ledger.entity.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class BudgetStatVO {
    private Integer year;
    private Integer month;
    private BigDecimal totalBudget;
    private BigDecimal totalExpense;
    private BigDecimal remainingBudget;
    private BigDecimal usageRate;
    private Integer warningLevel;
    private List<CategoryBudgetStatVO> categoryBudgets;
    
    @Data
    public static class CategoryBudgetStatVO {
        private Long categoryId;
        private String categoryName;
        private String categoryIcon;
        private BigDecimal budget;
        private BigDecimal expense;
        private BigDecimal remaining;
        private BigDecimal usageRate;
        private Integer warningLevel;
    }
}
