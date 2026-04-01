package com.ledger.service;

import com.ledger.entity.dto.BudgetDTO;
import com.ledger.entity.dto.BudgetQueryDTO;
import com.ledger.entity.vo.BudgetHistoryVO;
import com.ledger.entity.vo.BudgetStatVO;
import com.ledger.entity.vo.BudgetVO;

import java.util.List;

public interface BudgetService {
    void save(BudgetDTO dto);
    void delete(Long id);
    List<BudgetVO> list(BudgetQueryDTO query);
    BudgetStatVO getStatistics(Integer year, Integer month);
    List<BudgetHistoryVO> getHistory();
}
