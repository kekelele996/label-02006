package com.ledger.entity.vo;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class BudgetVO {
    private Long id;
    private Long categoryId;
    private String categoryName;
    private String categoryIcon;
    private String budgetMonth;
    private BigDecimal amount;
}
