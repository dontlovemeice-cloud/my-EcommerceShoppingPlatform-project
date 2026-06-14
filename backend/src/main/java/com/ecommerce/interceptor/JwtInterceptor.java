package com.ecommerce.interceptor;

import com.ecommerce.common.JwtConstants;
import com.ecommerce.common.RedisConstants;
import com.ecommerce.common.Result;
import com.ecommerce.common.ResultCode;
import com.ecommerce.utils.JwtUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtInterceptor implements HandlerInterceptor {

    private final JwtUtils jwtUtils;
    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String token = extractToken(request);
        if (!StringUtils.hasText(token)) {
            writeUnauthorized(response, ResultCode.UNAUTHORIZED.getMsg());
            return false;
        }

        String blacklistKey = RedisConstants.BLACKLIST_PREFIX + token;
        if (Boolean.TRUE.equals(redisTemplate.hasKey(blacklistKey))) {
            writeUnauthorized(response, "Token已失效");
            return false;
        }

        try {
            if (jwtUtils.isTokenExpired(token)) {
                writeUnauthorized(response, ResultCode.UNAUTHORIZED.getMsg());
                return false;
            }

            Long userId = jwtUtils.getUserId(token);
            String username = jwtUtils.getUsername(token);

            String tokenKey = RedisConstants.TOKEN_PREFIX + userId;
            Object storedToken = redisTemplate.opsForValue().get(tokenKey);
            if (storedToken == null || !token.equals(storedToken.toString())) {
                writeUnauthorized(response, ResultCode.UNAUTHORIZED.getMsg());
                return false;
            }

            request.setAttribute(JwtConstants.USER_ID_KEY, userId);
            request.setAttribute(JwtConstants.USERNAME_KEY, username);

            String params = request.getParameterMap().entrySet().stream()
                    .map(e -> e.getKey() + "=" + String.join(",", e.getValue()))
                    .collect(Collectors.joining("&"));
            log.info("[Request] userId={}, username={}, method={}, url={}, params={}",
                    userId, username, request.getMethod(), request.getRequestURI(), params);

            return true;
        } catch (Exception e) {
            log.warn("JWT解析失败: {}", e.getMessage());
            writeUnauthorized(response, ResultCode.UNAUTHORIZED.getMsg());
            return false;
        }
    }

    private String extractToken(HttpServletRequest request) {
        String header = request.getHeader(JwtConstants.TOKEN_HEADER);
        if (StringUtils.hasText(header) && header.startsWith(JwtConstants.TOKEN_PREFIX)) {
            return header.substring(JwtConstants.TOKEN_PREFIX.length());
        }
        return null;
    }

    private void writeUnauthorized(HttpServletResponse response, String msg) throws Exception {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        Result<Void> result = Result.fail(ResultCode.UNAUTHORIZED.getCode(), msg);
        response.getWriter().write(objectMapper.writeValueAsString(result));
    }
}
