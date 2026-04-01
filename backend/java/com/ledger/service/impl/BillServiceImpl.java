package com.ledger.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ledger.common.exception.BusinessException;
import com.ledger.common.result.PageResult;
import com.ledger.common.utils.UserContext;
import com.ledger.entity.dto.BillDTO;
import com.ledger.entity.dto.BillQueryDTO;
import com.ledger.entity.po.Bill;
import com.ledger.entity.po.Category;
import com.ledger.entity.vo.BillVO;
import com.ledger.mapper.BillMapper;
import com.ledger.mapper.CategoryMapper;
import com.ledger.service.BillService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class BillServiceImpl implements BillService {

    private final BillMapper billMapper;
    private final CategoryMapper categoryMapper;

    @Override
    public void add(BillDTO dto) {
        // 校验分类归属
        validateCategoryOwnership(dto.getCategoryId());
        
        Bill bill = new Bill();
        BeanUtils.copyProperties(dto, bill);
        bill.setUserId(UserContext.getUserId());
        billMapper.insert(bill);
        log.info("新增账单: userId={}, amount={}, type={}", 
            UserContext.getUserId(), dto.getAmount(), dto.getType());
    }

    @Override
    public void update(BillDTO dto) {
        Bill bill = billMapper.selectById(dto.getId());
        if (bill == null || !bill.getUserId().equals(UserContext.getUserId())) {
            throw new BusinessException("账单不存在");
        }
        
        // 校验分类归属
        validateCategoryOwnership(dto.getCategoryId());
        
        BeanUtils.copyProperties(dto, bill);
        billMapper.updateById(bill);
        log.info("更新账单: id={}", dto.getId());
    }

    @Override
    public void delete(Long id) {
        Bill bill = billMapper.selectById(id);
        if (bill == null || !bill.getUserId().equals(UserContext.getUserId())) {
            throw new BusinessException("账单不存在");
        }
        billMapper.deleteById(id);
        log.info("删除账单: id={}", id);
    }

    @Override
    public PageResult<BillVO> page(BillQueryDTO query) {
        Page<BillVO> page = new Page<>(query.getPageNum(), query.getPageSize());
        
        // 使用真正的分页查询（包含联表查询）
        Page<BillVO> result = billMapper.selectBillPage(
            page,
            UserContext.getUserId(),
            query.getType(),
            query.getCategoryId(),
            query.getStartDate(),
            query.getEndDate()
        );

        return PageResult.of(result.getTotal(), result.getRecords());
    }

    @Override
    public Map<String, List<BillVO>> listByDate(LocalDate startDate, LocalDate endDate) {
        List<BillVO> bills = billMapper.selectBillList(
            UserContext.getUserId(), null, null, startDate, endDate
        );

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        return bills.stream()
            .collect(Collectors.groupingBy(
                b -> b.getBillDate().format(formatter),
                LinkedHashMap::new,
                Collectors.toList()
            ));
    }
    
    /**
     * 校验分类归属：分类必须是系统默认分类或当前用户创建的分类
     */
    private void validateCategoryOwnership(Long categoryId) {
        Category category = categoryMapper.selectOne(
            new LambdaQueryWrapper<Category>()
                .eq(Category::getId, categoryId)
                .and(wrapper -> wrapper
                    .isNull(Category::getUserId)  // 系统默认分类
                    .or()
                    .eq(Category::getUserId, UserContext.getUserId())  // 用户自己的分类
                )
        );
        
        if (category == null) {
            throw new BusinessException("分类不存在或无权使用");
        }
    }
}
