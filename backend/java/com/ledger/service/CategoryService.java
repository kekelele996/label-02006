package com.ledger.service;

import com.ledger.entity.dto.CategoryDTO;
import com.ledger.entity.vo.CategoryVO;

import java.util.List;

public interface CategoryService {
    void add(CategoryDTO dto);
    void update(CategoryDTO dto);
    void delete(Long id);
    List<CategoryVO> list(Integer type);
}
