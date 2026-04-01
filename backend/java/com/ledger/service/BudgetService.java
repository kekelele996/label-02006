package com.ledger.service;

import com.ledger.entity.dto.BudgetDTO;
import com.ledger.entity.vo.BudgetOverviewVO;
import com.ledger.entity.vo.BudgetVO;

import java.util.List;

public interface BudgetService {
    
    void add(BudgetDTO dto);
    
    void update(BudgetDTO dto);
    
    void delete(Long id);
    
    BudgetOverviewVO getOverview(Integer year, Integer month);
    
    List<BudgetVO> getHistory();
}
