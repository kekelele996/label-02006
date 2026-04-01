package com.ledger.entity.vo;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class BudgetVO {
    private Long id;
    private Integer year;
    private Integer month;
    private Long categoryId;
    private String categoryName;
    private String categoryIcon;
    private BigDecimal amount;
}
