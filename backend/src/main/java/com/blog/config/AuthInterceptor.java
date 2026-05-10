package com.blog.config;

import com.blog.dto.Result;
import com.blog.entity.User;
import com.blog.service.UserService;
import com.blog.util.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@Component
public class AuthInterceptor implements HandlerInterceptor {
    private static final Logger logger = LoggerFactory.getLogger(AuthInterceptor.class);

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserService userService;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        if ("GET".equalsIgnoreCase(request.getMethod())) {
            String adminParam = request.getParameter("admin");
            if (!"true".equalsIgnoreCase(adminParam)) {
                return true;
            }
        }

        String requestURI = request.getRequestURI();
        if (requestURI.matches("/api/articles/\\d+/like")) {
            return true;
        }

        String authorization = request.getHeader("Authorization");
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            writeError(response, 401, "未登录或token缺失");
            return false;
        }

        String token = authorization.substring(7);
        try {
            if (jwtUtil.isTokenExpired(token)) {
                writeError(response, 401, "登录已过期，请重新登录");
                return false;
            }

            Long userId = jwtUtil.getUserIdFromToken(token);
            User user = userService.findById(userId);
            if (user == null) {
                writeError(response, 401, "用户不存在");
                return false;
            }

            if (user.getStatus() != null && user.getStatus() == 0) {
                writeError(response, 403, "账号已被禁用");
                return false;
            }

            if (!"admin".equalsIgnoreCase(user.getRole())) {
                writeError(response, 403, "权限不足，需要管理员权限");
                return false;
            }

            request.setAttribute("currentUser", user);
            request.setAttribute("currentUserId", userId);
            return true;
        } catch (Exception e) {
            logger.warn("Token验证失败: {}", e.getMessage());
            writeError(response, 401, "token无效，请重新登录");
            return false;
        }
    }

    private void writeError(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        Result<Void> result = Result.error(status, message);
        response.getWriter().write(objectMapper.writeValueAsString(result));
    }
}
