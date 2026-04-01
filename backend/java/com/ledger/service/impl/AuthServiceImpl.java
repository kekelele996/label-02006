package com.ledger.service.impl;

import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ledger.common.exception.BusinessException;
import com.ledger.common.utils.JwtUtils;
import com.ledger.entity.dto.AdminLoginDTO;
import com.ledger.entity.dto.WxLoginDTO;
import com.ledger.entity.po.User;
import com.ledger.entity.vo.LoginVO;
import com.ledger.entity.vo.UserVO;
import com.ledger.mapper.UserMapper;
import com.ledger.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;
    private final JwtUtils jwtUtils;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Value("${wechat.appid}")
    private String appid;

    @Value("${wechat.secret}")
    private String secret;

    @Override
    public LoginVO wxLogin(WxLoginDTO dto) {
        log.info("微信登录请求: code={}", dto.getCode());
        
        String openid = getOpenid(dto.getCode());
        log.info("获取到openid: {}", openid);
        
        User user = userMapper.selectOne(
            new LambdaQueryWrapper<User>().eq(User::getOpenid, openid)
        );
        log.info("查询用户结果: {}", user != null ? "已存在" : "不存在");

        if (user == null) {
            user = new User();
            user.setOpenid(openid);
            user.setNickname(dto.getNickname() != null ? dto.getNickname() : "微信用户");
            user.setAvatarUrl(dto.getAvatarUrl());
            user.setRole(0);
            userMapper.insert(user);
            log.info("新用户注册成功: id={}, openid={}", user.getId(), openid);
        }

        String token = jwtUtils.generateToken(user.getId(), user.getRole());
        log.info("生成token成功, userId={}", user.getId());
        
        LoginVO vo = new LoginVO();
        vo.setToken(token);
        vo.setUserInfo(toUserVO(user));
        return vo;
    }

    @Override
    public LoginVO adminLogin(AdminLoginDTO dto) {
        User user = userMapper.selectOne(
            new LambdaQueryWrapper<User>()
                .eq(User::getUsername, dto.getUsername())
                .eq(User::getRole, 1)
        );

        if (user == null) {
            throw new BusinessException("用户名或密码错误");
        }

        // 使用 BCrypt 校验密码
        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }

        String token = jwtUtils.generateToken(user.getId(), user.getRole());
        
        LoginVO vo = new LoginVO();
        vo.setToken(token);
        vo.setUserInfo(toUserVO(user));
        return vo;
    }

    @Override
    public UserVO getUserInfo(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        return toUserVO(user);
    }

    private String getOpenid(String code) {
        // 开发模式：当appid为占位符时，使用code作为模拟openid
        if ("your-appid".equals(appid) || appid == null || appid.isEmpty()) {
            log.info("开发模式: 使用模拟openid, code={}", code);
            // 使用code的hash作为稳定的模拟openid
            return "dev_openid_" + Math.abs(code.hashCode());
        }
        
        String url = String.format(
            "https://api.weixin.qq.com/sns/jscode2session?appid=%s&secret=%s&js_code=%s&grant_type=authorization_code",
            appid, secret, code
        );
        
        try {
            String result = HttpUtil.get(url);
            log.info("微信登录响应: {}", result);
            JSONObject json = JSONUtil.parseObj(result);
            
            if (json.containsKey("errcode") && json.getInt("errcode") != 0) {
                log.error("微信登录失败: {}", result);
                throw new BusinessException("微信登录失败");
            }
            
            return json.getStr("openid");
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("调用微信接口失败", e);
            throw new BusinessException("微信登录失败");
        }
    }

    private UserVO toUserVO(User user) {
        UserVO vo = new UserVO();
        BeanUtils.copyProperties(user, vo);
        return vo;
    }
}
