package com.ecommerce.controller;

import com.ecommerce.common.JwtConstants;
import jakarta.servlet.http.HttpServletRequest;

public abstract class BaseController {

    protected Long getCurrentUserId(HttpServletRequest request) {
        return (Long) request.getAttribute(JwtConstants.USER_ID_KEY);
    }

    protected String getCurrentUsername(HttpServletRequest request) {
        return (String) request.getAttribute(JwtConstants.USERNAME_KEY);
    }

    protected String extractToken(HttpServletRequest request) {
        String header = request.getHeader(JwtConstants.TOKEN_HEADER);
        if (header != null && header.startsWith(JwtConstants.TOKEN_PREFIX)) {
            return header.substring(JwtConstants.TOKEN_PREFIX.length());
        }
        return null;
    }
}
