package com.blog.service;

import com.blog.entity.User;
import com.blog.mapper.UserMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private static final Logger logger = LoggerFactory.getLogger(UserService.class);
    
    @Autowired
    private UserMapper userMapper;
    
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    
    public User login(String username, String password) {
        logger.info("用户登录: {}", username);
        User user = userMapper.findByUsername(username);
        if (user == null) {
            logger.warn("用户不存在: {}", username);
            return null;
        }
        
        // 验证密码
        if (passwordEncoder.matches(password, user.getPassword())) {
            logger.info("用户登录成功: {}", username);
            // 清除密码字段，不返回给前端
            user.setPassword(null);
            return user;
        }
        
        logger.warn("密码错误: {}", username);
        return null;
    }
    
    public User findById(Long id) {
        return userMapper.findById(id);
    }
    
    public User findByUsername(String username) {
        return userMapper.findByUsername(username);
    }
}
