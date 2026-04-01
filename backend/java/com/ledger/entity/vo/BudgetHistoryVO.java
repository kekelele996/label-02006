package com.ledger.entity.vo;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class BudgetHistoryVO {
    private Integer year;
    private Integer month;
    private BigDecimal totalBudget;
    private BigDecimal totalExpense;
    private BigDecimal usageRate;
}
