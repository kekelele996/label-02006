package com.ledger.entity.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class BillVO {
    private Long id;
    private Long categoryId;
    private String categoryName;
    private String categoryIcon;
    private Integer type;
    private BigDecimal amount;
    private String remark;
    private LocalDate billDate;
}
