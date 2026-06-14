package com.ecommerce.service.impl;

import com.ecommerce.common.RedisConstants;
import com.ecommerce.common.ResultCode;
import com.ecommerce.dto.LoginDTO;
import com.ecommerce.dto.RegisterDTO;
import com.ecommerce.entity.User;
import com.ecommerce.exception.BusinessException;
import com.ecommerce.mapper.UserMapper;
import com.ecommerce.service.AuthService;
import com.ecommerce.utils.JwtUtils;
import com.ecommerce.utils.PasswordUtils;
import com.ecommerce.vo.LoginVO;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;
    private final JwtUtils jwtUtils;
    private final PasswordUtils passwordUtils;
    private final RedisTemplate<String, Object> redisTemplate;

    @Override
    public LoginVO login(LoginDTO dto) {
        User user = userMapper.selectByUsername(dto.getUsername());
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        if (!passwordUtils.matches(dto.getPassword(), user.getPassword())) {
            throw new BusinessException(ResultCode.PASSWORD_ERROR);
        }

        String token = jwtUtils.generateToken(user.getId(), user.getUsername());
        String tokenKey = RedisConstants.TOKEN_PREFIX + user.getId();
        redisTemplate.opsForValue().set(tokenKey, token, jwtUtils.getExpirationMillis(), TimeUnit.MILLISECONDS);

        LoginVO vo = new LoginVO();
        vo.setToken(token);
        vo.setUserId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(StringUtils.hasText(user.getNickname()) ? user.getNickname() : user.getUsername());
        return vo;
    }

    @Override
    public void register(RegisterDTO dto) {
        User existing = userMapper.selectByUsername(dto.getUsername());
        if (existing != null) {
            throw new BusinessException(ResultCode.USER_EXISTS);
        }

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordUtils.encode(dto.getPassword()));
        user.setNickname(StringUtils.hasText(dto.getNickname()) ? dto.getNickname() : dto.getUsername());
        userMapper.insert(user);
    }

    @Override
    public void logout(Long userId, String token) {
        String tokenKey = RedisConstants.TOKEN_PREFIX + userId;
        redisTemplate.delete(tokenKey);

        String blacklistKey = RedisConstants.BLACKLIST_PREFIX + token;
        redisTemplate.opsForValue().set(blacklistKey, "1", jwtUtils.getExpirationMillis(), TimeUnit.MILLISECONDS);
    }
}
