package com.ledger.controller;

import com.ledger.common.annotation.Log;
import com.ledger.common.result.Result;
import com.ledger.entity.dto.CategoryDTO;
import com.ledger.entity.vo.CategoryVO;
import com.ledger.service.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/category")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @Log(module = "分类", action = "新增")
    @PostMapping
    public Result<Void> add(@Valid @RequestBody CategoryDTO dto) {
        categoryService.add(dto);
        return Result.success();
    }

    @Log(module = "分类", action = "更新")
    @PutMapping
    public Result<Void> update(@Valid @RequestBody CategoryDTO dto) {
        categoryService.update(dto);
        return Result.success();
    }

    @Log(module = "分类", action = "删除")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        categoryService.delete(id);
        return Result.success();
    }

    @GetMapping("/list")
    public Result<List<CategoryVO>> list(@RequestParam(required = false) Integer type) {
        return Result.success(categoryService.list(type));
    }
}
