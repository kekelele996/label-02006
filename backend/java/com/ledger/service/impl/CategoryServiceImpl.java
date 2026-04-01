package com.ledger.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ledger.common.exception.BusinessException;
import com.ledger.common.utils.UserContext;
import com.ledger.entity.dto.CategoryDTO;
import com.ledger.entity.po.Category;
import com.ledger.entity.vo.CategoryVO;
import com.ledger.mapper.CategoryMapper;
import com.ledger.service.CategoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryMapper categoryMapper;

    @Override
    public void add(CategoryDTO dto) {
        Category category = new Category();
        BeanUtils.copyProperties(dto, category);
        category.setUserId(UserContext.getUserId());
        category.setIsDefault(0);
        if (category.getIcon() == null) {
            category.setIcon("icon-default");
        }
        if (category.getSortOrder() == null) {
            category.setSortOrder(0);
        }
        categoryMapper.insert(category);
        log.info("新增分类: userId={}, name={}", UserContext.getUserId(), dto.getName());
    }

    @Override
    public void update(CategoryDTO dto) {
        Category category = categoryMapper.selectById(dto.getId());
        if (category == null) {
            throw new BusinessException("分类不存在");
        }
        if (category.getIsDefault() == 1) {
            throw new BusinessException("系统默认分类不可修改");
        }
        if (!category.getUserId().equals(UserContext.getUserId())) {
            throw new BusinessException("无权操作");
        }
        BeanUtils.copyProperties(dto, category);
        categoryMapper.updateById(category);
        log.info("更新分类: id={}", dto.getId());
    }

    @Override
    public void delete(Long id) {
        Category category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException("分类不存在");
        }
        if (category.getIsDefault() == 1) {
            throw new BusinessException("系统默认分类不可删除");
        }
        if (!category.getUserId().equals(UserContext.getUserId())) {
            throw new BusinessException("无权操作");
        }
        categoryMapper.deleteById(id);
        log.info("删除分类: id={}", id);
    }

    @Override
    public List<CategoryVO> list(Integer type) {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<Category>()
            .and(w -> w.isNull(Category::getUserId)
                .or()
                .eq(Category::getUserId, UserContext.getUserId()))
            .eq(type != null, Category::getType, type)
            .orderByAsc(Category::getSortOrder)
            .orderByAsc(Category::getId);

        return categoryMapper.selectList(wrapper).stream()
            .map(this::toCategoryVO)
            .collect(Collectors.toList());
    }

    private CategoryVO toCategoryVO(Category category) {
        CategoryVO vo = new CategoryVO();
        BeanUtils.copyProperties(category, vo);
        return vo;
    }
}
