package com.ledger.service;

import com.ledger.common.result.PageResult;
import com.ledger.entity.dto.BillDTO;
import com.ledger.entity.dto.BillQueryDTO;
import com.ledger.entity.vo.BillVO;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface BillService {
    void add(BillDTO dto);
    void update(BillDTO dto);
    void delete(Long id);
    PageResult<BillVO> page(BillQueryDTO query);
    Map<String, List<BillVO>> listByDate(LocalDate startDate, LocalDate endDate);
}
