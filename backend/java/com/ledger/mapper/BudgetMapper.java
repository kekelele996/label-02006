package com.ledger.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ledger.entity.po.Budget;
import com.ledger.entity.vo.BudgetVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

@Mapper
public interface BudgetMapper extends BaseMapper<Budget> {
    
    List<BudgetVO> selectBudgetList(@Param("userId") Long userId,
                                     @Param("year") Integer year,
                                     @Param("month") Integer month);
    
    BigDecimal sumSpentByCategory(@Param("userId") Long userId,
                                   @Param("categoryId") Long categoryId,
                                   @Param("year") Integer year,
                                   @Param("month") Integer month);
    
    List<BudgetVO> selectBudgetHistory(@Param("userId") Long userId);
}
