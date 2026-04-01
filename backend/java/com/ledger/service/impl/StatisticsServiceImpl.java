package com.ledger.service.impl;

import com.ledger.common.utils.UserContext;
import com.ledger.entity.vo.CategoryStatVO;
import com.ledger.entity.vo.StatisticsOverviewVO;
import com.ledger.entity.vo.TrendVO;
import com.ledger.mapper.BillMapper;
import com.ledger.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StatisticsServiceImpl implements StatisticsService {

    private final BillMapper billMapper;

    @Override
    public StatisticsOverviewVO getOverview() {
        Long userId = UserContext.getUserId();
        LocalDate today = LocalDate.now();
        LocalDate monthStart = today.with(TemporalAdjusters.firstDayOfMonth());
        LocalDate yearStart = today.with(TemporalAdjusters.firstDayOfYear());

        StatisticsOverviewVO vo = new StatisticsOverviewVO();
        
        // 今日
        vo.setTodayIncome(billMapper.sumAmount(userId, 1, today, today));
        vo.setTodayExpense(billMapper.sumAmount(userId, 0, today, today));
        
        // 本月
        vo.setMonthIncome(billMapper.sumAmount(userId, 1, monthStart, today));
        vo.setMonthExpense(billMapper.sumAmount(userId, 0, monthStart, today));
        
        // 本年
        vo.setYearIncome(billMapper.sumAmount(userId, 1, yearStart, today));
        vo.setYearExpense(billMapper.sumAmount(userId, 0, yearStart, today));

        return vo;
    }

    @Override
    public TrendVO getTrend(String period, LocalDate startDate, LocalDate endDate) {
        Long userId = UserContext.getUserId();
        TrendVO vo = new TrendVO();
        
        List<String> dates = new ArrayList<>();
        List<BigDecimal> incomes = new ArrayList<>();
        List<BigDecimal> expenses = new ArrayList<>();

        DateTimeFormatter formatter = "month".equals(period) 
            ? DateTimeFormatter.ofPattern("yyyy-MM") 
            : DateTimeFormatter.ofPattern("MM-dd");

        LocalDate current = startDate;
        while (!current.isAfter(endDate)) {
            LocalDate periodStart;
            LocalDate periodEnd;
            
            if ("month".equals(period)) {
                periodStart = current.with(TemporalAdjusters.firstDayOfMonth());
                periodEnd = current.with(TemporalAdjusters.lastDayOfMonth());
                dates.add(current.format(formatter));
                current = current.plusMonths(1);
            } else {
                periodStart = current;
                periodEnd = current;
                dates.add(current.format(formatter));
                current = current.plusDays(1);
            }

            incomes.add(billMapper.sumAmount(userId, 1, periodStart, periodEnd));
            expenses.add(billMapper.sumAmount(userId, 0, periodStart, periodEnd));
        }

        vo.setDates(dates);
        vo.setIncomes(incomes);
        vo.setExpenses(expenses);
        return vo;
    }

    @Override
    public List<CategoryStatVO> getCategoryStat(Integer type, LocalDate startDate, LocalDate endDate) {
        Long userId = UserContext.getUserId();
        List<CategoryStatVO> stats = billMapper.selectCategoryStat(userId, type, startDate, endDate);
        
        BigDecimal total = stats.stream()
            .map(CategoryStatVO::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (total.compareTo(BigDecimal.ZERO) > 0) {
            for (CategoryStatVO stat : stats) {
                BigDecimal percentage = stat.getAmount()
                    .multiply(new BigDecimal("100"))
                    .divide(total, 2, RoundingMode.HALF_UP);
                stat.setPercentage(percentage);
            }
        }

        return stats;
    }
}
