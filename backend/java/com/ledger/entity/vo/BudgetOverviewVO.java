package com.ledger.entity.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class BudgetOverviewVO {
    private Long totalBudgetId;
    private BigDecimal totalBudget;
    private BigDecimal totalSpent;
    private BigDecimal totalRemaining;
    private BigDecimal overallUsageRate;
    private Integer overallWarnStatus;
    private List<BudgetVO> categoryBudgets;

    public Long getTotalBudgetId() { return totalBudgetId; }
    public void setTotalBudgetId(Long totalBudgetId) { this.totalBudgetId = totalBudgetId; }
    public BigDecimal getTotalBudget() { return totalBudget; }
    public void setTotalBudget(BigDecimal totalBudget) { this.totalBudget = totalBudget; }
    public BigDecimal getTotalSpent() { return totalSpent; }
    public void setTotalSpent(BigDecimal totalSpent) { this.totalSpent = totalSpent; }
    public BigDecimal getTotalRemaining() { return totalRemaining; }
    public void setTotalRemaining(BigDecimal totalRemaining) { this.totalRemaining = totalRemaining; }
    public BigDecimal getOverallUsageRate() { return overallUsageRate; }
    public void setOverallUsageRate(BigDecimal overallUsageRate) { this.overallUsageRate = overallUsageRate; }
    public Integer getOverallWarnStatus() { return overallWarnStatus; }
    public void setOverallWarnStatus(Integer overallWarnStatus) { this.overallWarnStatus = overallWarnStatus; }
    public List<BudgetVO> getCategoryBudgets() { return categoryBudgets; }
    public void setCategoryBudgets(List<BudgetVO> categoryBudgets) { this.categoryBudgets = categoryBudgets; }
}
