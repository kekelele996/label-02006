package com.ledger.controller;

import com.ledger.common.annotation.Log;
import com.ledger.common.result.Result;
import com.ledger.common.utils.UserContext;
import com.ledger.entity.dto.AdminLoginDTO;
import com.ledger.entity.dto.WxLoginDTO;
import com.ledger.entity.vo.LoginVO;
import com.ledger.entity.vo.UserVO;
import com.ledger.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/wx-login")
    public Result<LoginVO> wxLogin(@Valid @RequestBody WxLoginDTO dto) {
        return Result.success(authService.wxLogin(dto));
    }

    @PostMapping("/admin-login")
    public Result<LoginVO> adminLogin(@Valid @RequestBody AdminLoginDTO dto) {
        return Result.success(authService.adminLogin(dto));
    }

    @GetMapping("/user-info")
    public Result<UserVO> getUserInfo() {
        return Result.success(authService.getUserInfo(UserContext.getUserId()));
    }
}
