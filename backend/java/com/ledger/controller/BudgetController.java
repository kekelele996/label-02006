package com.ledger.controller;

import com.ledger.common.annotation.Log;
import com.ledger.common.result.Result;
import com.ledger.entity.dto.BudgetDTO;
import com.ledger.entity.dto.BudgetQueryDTO;
import com.ledger.entity.vo.BudgetStatisticsVO;
import com.ledger.entity.vo.BudgetVO;
import com.ledger.service.BudgetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/budget")
@RequiredArgsConstructor
public class BudgetController {

    private final BudgetService budgetService;

    @Log(module = "预算", action = "新增")
    @PostMapping
    public Result<Void> add(@Valid @RequestBody BudgetDTO dto) {
        budgetService.add(dto);
        return Result.success();
    }

    @Log(module = "预算", action = "更新")
    @PutMapping
    public Result<Void> update(@Valid @RequestBody BudgetDTO dto) {
        budgetService.update(dto);
        return Result.success();
    }

    @Log(module = "预算", action = "删除")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        budgetService.delete(id);
        return Result.success();
    }

    @GetMapping("/list")
    public Result<List<BudgetVO>> list(BudgetQueryDTO query) {
        return Result.success(budgetService.list(query));
    }

    @GetMapping("/statistics")
    public Result<BudgetStatisticsVO> getStatistics(@RequestParam String budgetMonth) {
        return Result.success(budgetService.getStatistics(budgetMonth));
    }

    @GetMapping("/month-list")
    public Result<List<String>> getMonthList() {
        return Result.success(budgetService.getMonthList());
    }
}
