package com.ledger.entity.vo;

import lombok.Data;

@Data
public class UserVO {
    private Long id;
    private String nickname;
    private String avatarUrl;
    private String phone;
    private Integer role;
}
