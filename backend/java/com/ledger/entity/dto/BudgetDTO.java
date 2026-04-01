package com.ledger.entity.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class BudgetDTO {
    private Long id;
    
    private Long categoryId;
    
    @NotNull(message = "预算年份不能为空")
    @Min(value = 2020, message = "年份无效")
    @Max(value = 2100, message = "年份无效")
    private Integer budgetYear;
    
    @NotNull(message = "预算月份不能为空")
    @Min(value = 1, message = "月份必须在1-12之间")
    @Max(value = 12, message = "月份必须在1-12之间")
    private Integer budgetMonth;
    
    @NotNull(message = "预算金额不能为空")
    @DecimalMin(value = "0.01", message = "预算金额必须大于0")
    private BigDecimal amount;
    
    @Min(value = 1, message = "预警阈值必须在1-100之间")
    @Max(value = 100, message = "预警阈值必须在1-100之间")
    private Integer warnThreshold = 80;
}
