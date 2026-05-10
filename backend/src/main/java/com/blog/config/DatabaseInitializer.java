package com.blog.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;

/**
 * 数据库初始化器 - 在应用启动时检查并初始化数据库表和数据
 * 通过Java代码执行SQL,确保UTF-8编码正确
 */
@Component
@Order(1) // 优先执行,在DataInitializer之前
public class DatabaseInitializer implements CommandLineRunner {
    private static final Logger logger = LoggerFactory.getLogger(DatabaseInitializer.class);
    
    @Autowired
    private DataSource dataSource;
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    @Override
    public void run(String... args) throws Exception {
        logger.info("========================================");
        logger.info("开始检查数据库初始化状态...");
        logger.info("========================================");
        
        try (Connection conn = dataSource.getConnection()) {
            // 设置连接字符集
            jdbcTemplate.execute("SET NAMES utf8mb4");
            
            DatabaseMetaData metaData = conn.getMetaData();
            
            // 检查user表是否存在
            if (!tableExists(metaData, "user")) {
                logger.info("❌ 数据库表不存在,开始初始化数据库...");
                initializeTables();
                initializeData();
                logger.info("========================================");
                logger.info("✅ 数据库初始化完成!");
                logger.info("========================================");
            } else {
                logger.info("✅ 数据库表已存在,跳过初始化");
                logger.info("========================================");
            }
        } catch (Exception e) {
            logger.error("❌ 数据库初始化失败", e);
            throw e;
        }
    }
    
    /**
     * 检查表是否存在
     */
    private boolean tableExists(DatabaseMetaData metaData, String tableName) throws Exception {
        try (ResultSet rs = metaData.getTables(null, null, tableName, new String[]{"TABLE"})) {
            return rs.next();
        }
    }
    
    /**
     * 初始化数据库表结构
     */
    private void initializeTables() {
        logger.info("📋 开始创建数据库表...");
        
        // 1. 用户表
        jdbcTemplate.execute(
            "CREATE TABLE `user` (" +
            "  `id` BIGINT AUTO_INCREMENT PRIMARY KEY," +
            "  `username` VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名'," +
            "  `password` VARCHAR(255) NOT NULL COMMENT '密码（加密）'," +
            "  `nickname` VARCHAR(100) COMMENT '昵称'," +
            "  `email` VARCHAR(100) COMMENT '邮箱'," +
            "  `avatar` VARCHAR(500) COMMENT '头像URL'," +
            "  `role` VARCHAR(20) DEFAULT 'USER' COMMENT '角色：ADMIN/USER'," +
            "  `status` TINYINT DEFAULT 1 COMMENT '状态：1启用 0禁用'," +
            "  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'," +
            "  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'," +
            "  INDEX idx_username (`username`)," +
            "  INDEX idx_email (`email`)" +
            ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表'"
        );
        logger.info("  ✓ 用户表创建成功");
        
        // 2. 分类表
        jdbcTemplate.execute(
            "CREATE TABLE `category` (" +
            "  `id` BIGINT AUTO_INCREMENT PRIMARY KEY," +
            "  `name` VARCHAR(50) NOT NULL UNIQUE COMMENT '分类名称'," +
            "  `description` VARCHAR(200) COMMENT '分类描述'," +
            "  `sort_order` INT DEFAULT 0 COMMENT '排序'," +
            "  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'," +
            "  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'" +
            ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='分类表'"
        );
        logger.info("  ✓ 分类表创建成功");
        
        // 3. 标签表
        jdbcTemplate.execute(
            "CREATE TABLE `tag` (" +
            "  `id` BIGINT AUTO_INCREMENT PRIMARY KEY," +
            "  `name` VARCHAR(50) NOT NULL UNIQUE COMMENT '标签名称'," +
            "  `color` VARCHAR(20) DEFAULT '#409EFF' COMMENT '标签颜色'," +
            "  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'," +
            "  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'" +
            ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='标签表'"
        );
        logger.info("  ✓ 标签表创建成功");
        
        // 4. 文章表
        jdbcTemplate.execute(
            "CREATE TABLE `article` (" +
            "  `id` BIGINT AUTO_INCREMENT PRIMARY KEY," +
            "  `title` VARCHAR(200) NOT NULL COMMENT '文章标题'," +
            "  `summary` VARCHAR(500) COMMENT '文章摘要'," +
            "  `content` LONGTEXT COMMENT '文章内容（Markdown）'," +
            "  `cover_image` VARCHAR(500) COMMENT '封面图片'," +
            "  `category_id` BIGINT COMMENT '分类ID'," +
            "  `author_id` BIGINT NOT NULL COMMENT '作者ID'," +
            "  `view_count` INT DEFAULT 0 COMMENT '浏览量'," +
            "  `like_count` INT DEFAULT 0 COMMENT '点赞数'," +
            "  `comment_count` INT DEFAULT 0 COMMENT '评论数'," +
            "  `is_top` TINYINT DEFAULT 0 COMMENT '是否置顶'," +
            "  `is_published` TINYINT DEFAULT 1 COMMENT '是否发布'," +
            "  `publish_time` DATETIME COMMENT '发布时间'," +
            "  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'," +
            "  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'," +
            "  FOREIGN KEY (`category_id`) REFERENCES `category`(`id`) ON DELETE SET NULL," +
            "  FOREIGN KEY (`author_id`) REFERENCES `user`(`id`) ON DELETE CASCADE," +
            "  INDEX idx_category (`category_id`)," +
            "  INDEX idx_author (`author_id`)," +
            "  INDEX idx_publish_time (`publish_time`)" +
            ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文章表'"
        );
        logger.info("  ✓ 文章表创建成功");
        
        // 5. 文章标签关联表
        jdbcTemplate.execute(
            "CREATE TABLE `article_tag` (" +
            "  `id` BIGINT AUTO_INCREMENT PRIMARY KEY," +
            "  `article_id` BIGINT NOT NULL COMMENT '文章ID'," +
            "  `tag_id` BIGINT NOT NULL COMMENT '标签ID'," +
            "  FOREIGN KEY (`article_id`) REFERENCES `article`(`id`) ON DELETE CASCADE," +
            "  FOREIGN KEY (`tag_id`) REFERENCES `tag`(`id`) ON DELETE CASCADE," +
            "  UNIQUE KEY uk_article_tag (`article_id`, `tag_id`)" +
            ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文章标签关联表'"
        );
        logger.info("  ✓ 文章标签关联表创建成功");
        
        logger.info("📋 数据库表创建完成!");
    }
    
    /**
     * 初始化基础数据
     */
    private void initializeData() {
        logger.info("📝 开始初始化基础数据...");
        
        // 1. 插入分类
        jdbcTemplate.update(
            "INSERT INTO `category` (`name`, `description`, `sort_order`) VALUES " +
            "('技术分享', '分享技术文章和编程经验', 1)," +
            "('生活随笔', '记录生活点滴和感悟', 2)," +
            "('学习笔记', '学习过程中的笔记整理', 3)," +
            "('项目实战', '实际项目开发经验', 4)"
        );
        logger.info("  ✓ 分类数据初始化完成 (4条)");
        
        // 2. 插入标签
        jdbcTemplate.update(
            "INSERT INTO `tag` (`name`, `color`) VALUES " +
            "('Java', '#E57373')," +
            "('Spring Boot', '#81C784')," +
            "('Vue.js', '#4FC08D')," +
            "('MySQL', '#00758F')," +
            "('Docker', '#2496ED')," +
            "('前端', '#FF6B6B')," +
            "('后端', '#4ECDC4')," +
            "('全栈', '#FFD93D')"
        );
        logger.info("  ✓ 标签数据初始化完成 (8条)");
        
        logger.info("📝 基础数据初始化完成!");
        logger.info("ℹ️  管理员账户和示例文章将在用户初始化器中创建");
    }
}
