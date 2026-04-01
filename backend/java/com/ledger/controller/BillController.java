package com.ledger.controller;

import com.ledger.common.annotation.Log;
import com.ledger.common.result.PageResult;
import com.ledger.common.result.Result;
import com.ledger.entity.dto.BillDTO;
import com.ledger.entity.dto.BillQueryDTO;
import com.ledger.entity.vo.BillVO;
import com.ledger.service.BillService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bill")
@RequiredArgsConstructor
public class BillController {

    private final BillService billService;

    @Log(module = "账单", action = "新增")
    @PostMapping
    public Result<Void> add(@Valid @RequestBody BillDTO dto) {
        billService.add(dto);
        return Result.success();
    }

    @Log(module = "账单", action = "更新")
    @PutMapping
    public Result<Void> update(@Valid @RequestBody BillDTO dto) {
        billService.update(dto);
        return Result.success();
    }

    @Log(module = "账单", action = "删除")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        billService.delete(id);
        return Result.success();
    }

    @GetMapping("/page")
    public Result<PageResult<BillVO>> page(BillQueryDTO query) {
        return Result.success(billService.page(query));
    }

    @GetMapping("/list-by-date")
    public Result<Map<String, List<BillVO>>> listByDate(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        return Result.success(billService.listByDate(startDate, endDate));
    }
}
