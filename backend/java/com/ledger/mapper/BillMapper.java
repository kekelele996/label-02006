package com.ledger.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ledger.entity.po.Bill;
import com.ledger.entity.vo.BillVO;
import com.ledger.entity.vo.CategoryStatVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Mapper
public interface BillMapper extends BaseMapper<Bill> {
    
    /**
     * 分页查询账单列表（带分类信息）
     */
    Page<BillVO> selectBillPage(Page<BillVO> page,
                                 @Param("userId") Long userId,
                                 @Param("type") Integer type,
                                 @Param("categoryId") Long categoryId,
                                 @Param("startDate") LocalDate startDate,
                                 @Param("endDate") LocalDate endDate);
    
    /**
     * 查询账单列表（不分页，用于按日期分组）
     */
    List<BillVO> selectBillList(@Param("userId") Long userId,
                                 @Param("type") Integer type,
                                 @Param("categoryId") Long categoryId,
                                 @Param("startDate") LocalDate startDate,
                                 @Param("endDate") LocalDate endDate);

    BigDecimal sumAmount(@Param("userId") Long userId,
                         @Param("type") Integer type,
                         @Param("startDate") LocalDate startDate,
                         @Param("endDate") LocalDate endDate);

    BigDecimal sumAmountByCategory(@Param("userId") Long userId,
                                   @Param("type") Integer type,
                                   @Param("categoryId") Long categoryId,
                                   @Param("startDate") LocalDate startDate,
                                   @Param("endDate") LocalDate endDate);

    List<CategoryStatVO> selectCategoryStat(@Param("userId") Long userId,
                                             @Param("type") Integer type,
                                             @Param("startDate") LocalDate startDate,
                                             @Param("endDate") LocalDate endDate);
}
