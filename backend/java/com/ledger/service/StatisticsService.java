package com.ledger.service;

import com.ledger.entity.vo.CategoryStatVO;
import com.ledger.entity.vo.StatisticsOverviewVO;
import com.ledger.entity.vo.TrendVO;

import java.time.LocalDate;
import java.util.List;

public interface StatisticsService {
    StatisticsOverviewVO getOverview();
    TrendVO getTrend(String period, LocalDate startDate, LocalDate endDate);
    List<CategoryStatVO> getCategoryStat(Integer type, LocalDate startDate, LocalDate endDate);
}
