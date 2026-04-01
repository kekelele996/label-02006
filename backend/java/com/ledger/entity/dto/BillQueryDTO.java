package com.ledger.entity.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class BillQueryDTO {
    private Integer pageNum = 1;
    private Integer pageSize = 20;
    private Integer type;
    private Long categoryId;
    private LocalDate startDate;
    private LocalDate endDate;
}
