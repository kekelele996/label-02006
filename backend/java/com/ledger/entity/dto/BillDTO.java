package com.ledger.entity.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class BillDTO {
    private Long id;
    
    @NotNull(message = "分类不能为空")
    private Long categoryId;
    
    @NotNull(message = "类型不能为空")
    @Min(value = 0, message = "类型值无效")
    @Max(value = 1, message = "类型值无效")
    private Integer type;
    
    @NotNull(message = "金额不能为空")
    @DecimalMin(value = "0.01", message = "金额必须大于0")
    private BigDecimal amount;
    
    private String remark;
    
    @NotNull(message = "日期不能为空")
    private LocalDate billDate;
}
