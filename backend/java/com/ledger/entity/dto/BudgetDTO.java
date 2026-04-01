package com.ledger.entity.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class BudgetDTO {
    private Long id;
    
    private Long categoryId;
    
    @NotBlank(message = "预算月份不能为空")
    @Pattern(regexp = "^\\d{4}-\\d{2}$", message = "预算月份格式必须为yyyy-MM")
    private String budgetMonth;
    
    @NotNull(message = "预算金额不能为空")
    @DecimalMin(value = "0.01", message = "预算金额必须大于0")
    private BigDecimal amount;
}
