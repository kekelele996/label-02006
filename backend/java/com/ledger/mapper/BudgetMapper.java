package com.ledger.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ledger.entity.po.Budget;
import com.ledger.entity.vo.BudgetHistoryVO;
import com.ledger.entity.vo.BudgetVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface BudgetMapper extends BaseMapper<Budget> {
    
    List<BudgetVO> selectBudgetList(@Param("userId") Long userId,
                                     @Param("year") Integer year,
                                     @Param("month") Integer month);
    
    List<BudgetHistoryVO> selectBudgetHistory(@Param("userId") Long userId);
}
