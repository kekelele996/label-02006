package com.ledger.service;

import com.ledger.entity.dto.AdminLoginDTO;
import com.ledger.entity.dto.WxLoginDTO;
import com.ledger.entity.vo.LoginVO;
import com.ledger.entity.vo.UserVO;

public interface AuthService {
    LoginVO wxLogin(WxLoginDTO dto);
    LoginVO adminLogin(AdminLoginDTO dto);
    UserVO getUserInfo(Long userId);
}
