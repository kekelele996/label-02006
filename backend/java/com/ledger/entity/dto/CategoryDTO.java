package com.ledger.entity.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class CategoryDTO {
    private Long id;
    
    @NotBlank(message = "分类名称不能为空")
    @Size(max = 32, message = "分类名称不能超过32个字符")
    private String name;
    
    private String icon;
    
    @NotNull(message = "类型不能为空")
    @Min(value = 0, message = "类型值无效")
    @Max(value = 1, message = "类型值无效")
    private Integer type;
    
    private Integer sortOrder;
}
