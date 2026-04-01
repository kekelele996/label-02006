package com.ledger.controller;

import com.ledger.common.result.Result;
import com.ledger.entity.vo.CategoryStatVO;
import com.ledger.entity.vo.StatisticsOverviewVO;
import com.ledger.entity.vo.TrendVO;
import com.ledger.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/statistics")
@RequiredArgsConstructor
public class StatisticsController {

    private final StatisticsService statisticsService;

    @GetMapping("/overview")
    public Result<StatisticsOverviewVO> getOverview() {
        return Result.success(statisticsService.getOverview());
    }

    @GetMapping("/trend")
    public Result<TrendVO> getTrend(
            @RequestParam(defaultValue = "day") String period,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        return Result.success(statisticsService.getTrend(period, startDate, endDate));
    }

    @GetMapping("/category")
    public Result<List<CategoryStatVO>> getCategoryStat(
            @RequestParam Integer type,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        return Result.success(statisticsService.getCategoryStat(type, startDate, endDate));
    }
}
