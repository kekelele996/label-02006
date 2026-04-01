package com.ledger.service;

import com.ledger.entity.dto.BudgetDTO;
import com.ledger.entity.dto.BudgetQueryDTO;
import com.ledger.entity.vo.BudgetStatisticsVO;
import com.ledger.entity.vo.BudgetVO;

import java.util.List;

public interface BudgetService {
    void add(BudgetDTO dto);
    void update(BudgetDTO dto);
    void delete(Long id);
    List<BudgetVO> list(BudgetQueryDTO query);
    BudgetStatisticsVO getStatistics(String budgetMonth);
    List<String> getMonthList();
}
