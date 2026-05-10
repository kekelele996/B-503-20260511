package com.blog.interceptor;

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
import java.io.PrintWriter;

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
        if ("OPTIONS".equals(request.getMethod())) {
            return true;
        }
        
        String method = request.getMethod();
        String uri = request.getRequestURI();
        
        if (uri.endsWith("/like")) {
            return true;
        }
        
        if ("GET".equals(method)) {
            String adminParam = request.getParameter("admin");
            if (!"true".equals(adminParam)) {
                return true;
            }
        }
        
        String authorization = request.getHeader("Authorization");
        
        if (authorization == null || authorization.isEmpty()) {
            sendErrorResponse(response, 401, "未提供认证令牌");
            return false;
        }
        
        if (!authorization.startsWith("Bearer ")) {
            sendErrorResponse(response, 401, "认证令牌格式错误");
            return false;
        }
        
        String token = authorization.substring(7);
        
        try {
            if (jwtUtil.isTokenExpired(token)) {
                sendErrorResponse(response, 401, "认证令牌已过期");
                return false;
            }
            
            Long userId = jwtUtil.getUserIdFromToken(token);
            if (userId == null) {
                sendErrorResponse(response, 401, "认证令牌无效");
                return false;
            }
            
            User user = userService.findById(userId);
            if (user == null) {
                sendErrorResponse(response, 401, "用户不存在");
                return false;
            }
            
            if (user.getStatus() == null || user.getStatus() != 1) {
                sendErrorResponse(response, 403, "用户已被禁用");
                return false;
            }
            
            if (!"ADMIN".equals(user.getRole())) {
                sendErrorResponse(response, 403, "权限不足，需要管理员权限");
                return false;
            }
            
            request.setAttribute("userId", userId);
            request.setAttribute("user", user);
            
            return true;
        } catch (Exception e) {
            logger.error("Token验证失败", e);
            sendErrorResponse(response, 401, "认证令牌无效");
            return false;
        }
    }
    
    private void sendErrorResponse(HttpServletResponse response, int code, String message) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.setStatus(HttpServletResponse.SC_OK);
        
        PrintWriter writer = response.getWriter();
        writer.write(objectMapper.writeValueAsString(Result.error(code, message)));
        writer.flush();
    }
}
