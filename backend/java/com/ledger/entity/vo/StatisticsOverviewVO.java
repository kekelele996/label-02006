package com.ledger.entity.vo;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class StatisticsOverviewVO {
    private BigDecimal todayIncome;
    private BigDecimal todayExpense;
    private BigDecimal monthIncome;
    private BigDecimal monthExpense;
    private BigDecimal yearIncome;
    private BigDecimal yearExpense;
}
