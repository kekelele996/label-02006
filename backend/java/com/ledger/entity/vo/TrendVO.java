package com.ledger.entity.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class TrendVO {
    private List<String> dates;
    private List<BigDecimal> incomes;
    private List<BigDecimal> expenses;
}
