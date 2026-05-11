package com.blog.interceptor;

import com.blog.entity.User;
import com.blog.service.UserService;
import com.blog.util.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Component
public class AuthInterceptor implements HandlerInterceptor {
    private static final Logger logger = LoggerFactory.getLogger(AuthInterceptor.class);

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserService userService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String method = request.getMethod();
        String uri = request.getRequestURI();

        if ("OPTIONS".equals(method)) {
            return true;
        }

        if (isPublicPath(method, uri, request)) {
            return true;
        }

        String authorization = request.getHeader("Authorization");
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            logger.warn("未提供有效的Authorization头");
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"message\":\"未登录，请先登录\"}");
            return false;
        }

        String token = authorization.replace("Bearer ", "");
        try {
            if (jwtUtil.isTokenExpired(token)) {
                logger.warn("Token已过期");
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":401,\"message\":\"登录已过期，请重新登录\"}");
                return false;
            }

            Long userId = jwtUtil.getUserIdFromToken(token);
            User user = userService.findById(userId);
            if (user == null) {
                logger.warn("用户不存在，userId: {}", userId);
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":401,\"message\":\"用户不存在\"}");
                return false;
            }

            if (user.getStatus() == null || user.getStatus() != 1) {
                logger.warn("用户已被禁用，userId: {}", userId);
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":403,\"message\":\"账号已被禁用\"}");
                return false;
            }

            if (!"ADMIN".equals(user.getRole())) {
                logger.warn("用户无管理员权限，userId: {}, role: {}", userId, user.getRole());
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":403,\"message\":\"无权限执行此操作\"}");
                return false;
            }

            request.setAttribute("currentUser", user);
            return true;
        } catch (Exception e) {
            logger.error("Token验证失败", e);
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"message\":\"无效的登录凭证\"}");
            return false;
        }
    }

    private boolean isPublicPath(String method, String uri, HttpServletRequest request) {
        if ("GET".equals(method)) {
            if (uri.matches("^/api/articles$")) {
                String adminParam = request.getParameter("admin");
                return !"true".equals(adminParam);
            }
            if (uri.matches("^/api/articles/\\d+$")) {
                return true;
            }
            if (uri.matches("^/api/categories$") || uri.matches("^/api/categories/\\d+$")) {
                return true;
            }
            if (uri.matches("^/api/tags$") || uri.matches("^/api/tags/\\d+$")) {
                return true;
            }
        }
        if ("POST".equals(method) && uri.matches("^/api/articles/\\d+/like$")) {
            return true;
        }
        return false;
    }
}