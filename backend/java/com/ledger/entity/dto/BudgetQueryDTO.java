package com.ledger.entity.dto;

import lombok.Data;

@Data
public class BudgetQueryDTO {
    private String budgetMonth;
    
    private Long categoryId;
}
