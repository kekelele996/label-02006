package com.ledger.controller;

import com.ledger.common.annotation.Log;
import com.ledger.common.result.Result;
import com.ledger.entity.dto.BudgetDTO;
import com.ledger.entity.dto.BudgetQueryDTO;
import com.ledger.entity.vo.BudgetHistoryVO;
import com.ledger.entity.vo.BudgetStatVO;
import com.ledger.entity.vo.BudgetVO;
import com.ledger.service.BudgetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/budget")
@RequiredArgsConstructor
public class BudgetController {

    private final BudgetService budgetService;

    @Log(module = "预算", action = "保存")
    @PostMapping
    public Result<Void> save(@Valid @RequestBody BudgetDTO dto) {
        budgetService.save(dto);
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
    public Result<BudgetStatVO> getStatistics(
            @RequestParam Integer year,
            @RequestParam Integer month) {
        return Result.success(budgetService.getStatistics(year, month));
    }

    @GetMapping("/history")
    public Result<List<BudgetHistoryVO>> getHistory() {
        return Result.success(budgetService.getHistory());
    }
}
