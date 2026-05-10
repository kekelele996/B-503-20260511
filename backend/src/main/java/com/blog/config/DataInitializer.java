package com.blog.config;

import com.blog.entity.User;
import com.blog.mapper.UserMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 数据初始化器 - 在应用启动时创建管理员账户和示例文章
 */
@Component
@Order(2) // 在DatabaseInitializer之后执行
public class DataInitializer implements CommandLineRunner {
    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public void run(String... args) throws Exception {
        logger.info("========================================");
        logger.info("开始初始化管理员账户和示例数据...");
        logger.info("========================================");

        // 检查是否已存在admin用户
        User existingAdmin = userMapper.findByUsername("admin");

        if (existingAdmin == null) {
            // 创建管理员账户
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setNickname("博客管理员");
            admin.setEmail("admin@blog.com");
            admin.setAvatar("https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png");
            admin.setRole("ADMIN");
            admin.setStatus(1);

            userMapper.insert(admin);
            logger.info("✅ 管理员账户创建成功");
            logger.info("   用户名: admin");
            logger.info("   密码: admin123");

            // 创建示例文章
            initializeSampleArticles();
        } else {
            logger.info("✅ 管理员账户已存在，跳过创建");
        }

        logger.info("========================================");
        logger.info("🎉 系统初始化完成！");
        logger.info("========================================");
    }

    /**
     * 初始化示例文章
     */
    private void initializeSampleArticles() {
        try {
            // 检查是否已有文章
            Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM article", Integer.class);
            if (count != null && count > 0) {
                logger.info("✅ 示例文章已存在，跳过创建");
                return;
            }

            logger.info("📝 开始创建示例文章...");

            // 文章1: Spring Boot + Vue 3 博客系统开发实战
            jdbcTemplate.update(
                "INSERT INTO article (title, summary, content, cover_image, category_id, author_id, view_count, like_count, is_top, is_published, publish_time) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW())",
                "Spring Boot + Vue 3 博客系统开发实战",
                "从零开始搭建一个现代化的博客系统，使用Spring Boot作为后端，Vue 3 + Element Plus作为前端",
                "# Spring Boot + Vue 3 博客系统开发实战\n\n## 项目简介\n\n本文将带你从零开始搭建一个现代化的博客系统。\n\n## 技术栈\n\n### 后端\n- Spring Boot 2.7+\n- MyBatis\n- MySQL 8.0\n\n### 前端\n- Vue 3\n- Element Plus\n- Axios\n\n## 核心功能\n\n1. 用户认证与授权\n2. 文章的增删改查\n3. 分类和标签管理\n4. 评论系统\n5. 文章点赞功能\n\n## 开发步骤\n\n### 1. 项目初始化\n\n首先创建Spring Boot项目...\n\n### 2. 数据库设计\n\n设计用户表、文章表、分类表等...\n\n### 3. 后端接口开发\n\n实现RESTful API...\n\n### 4. 前端页面开发\n\n使用Vue 3 + Element Plus开发界面...\n\n## 总结\n\n通过本项目，你可以学习到前后端分离开发的完整流程。",
                "https://images.unsplash.com/photo-1498050108023-c5249f4df085?w=800",
                4, 1, 156, 23, 1, 1
            );

            // 文章2: Docker 容器化部署指南
            jdbcTemplate.update(
                "INSERT INTO article (title, summary, content, cover_image, category_id, author_id, view_count, like_count, is_top, is_published, publish_time) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW())",
                "Docker 容器化部署指南",
                "详细介绍如何使用Docker和Docker Compose进行应用的容器化部署",
                "# Docker 容器化部署指南\n\n## 什么是Docker？\n\nDocker是一个开源的容器化平台...\n\n## 核心概念\n\n- **镜像（Image）**: 只读模板\n- **容器（Container）**: 镜像的运行实例\n- **仓库（Repository）**: 存储镜像\n\n## Docker Compose\n\nDocker Compose是用于定义和运行多容器应用的工具。\n\n```yaml\nversion: '3.8'\nservices:\n  web:\n    image: nginx\n    ports:\n      - \"80:80\"\n```\n\n## 最佳实践\n\n1. 使用多阶段构建\n2. 精简镜像大小\n3. 合理使用缓存\n\n## 总结\n\nDocker让部署变得简单可靠。",
                "https://images.unsplash.com/photo-1605745341112-85968b19335b?w=800",
                1, 1, 89, 15, 0, 1
            );

            // 文章3: Vue 3 Composition API 实践经验
            jdbcTemplate.update(
                "INSERT INTO article (title, summary, content, cover_image, category_id, author_id, view_count, like_count, is_top, is_published, publish_time) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW())",
                "Vue 3 Composition API 实践经验",
                "分享Vue 3 Composition API的使用心得和最佳实践",
                "# Vue 3 Composition API 实践经验\n\n## 为什么使用Composition API？\n\nVue 3引入的Composition API提供了更灵活的代码组织方式。\n\n## 基本用法\n\n```javascript\nimport { ref, computed, onMounted } from 'vue'\n\nexport default {\n  setup() {\n    const count = ref(0)\n    const doubleCount = computed(() => count.value * 2)\n    \n    onMounted(() => {\n      console.log('mounted')\n    })\n    \n    return { count, doubleCount }\n  }\n}\n```\n\n## 组合式函数\n\n通过组合式函数可以更好地复用逻辑...\n\n## 与Options API对比\n\n- 更好的类型推导\n- 更灵活的代码组织\n- 更好的逻辑复用\n\n## 总结\n\nComposition API是Vue 3的核心特性之一。",
                "https://images.unsplash.com/photo-1633356122544-f134324a6cee?w=800",
                1, 1, 134, 28, 0, 1
            );

            // 文章4: MyBatis Plus 快速开发实践
            jdbcTemplate.update(
                "INSERT INTO article (title, summary, content, cover_image, category_id, author_id, view_count, like_count, is_top, is_published, publish_time) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW())",
                "MyBatis Plus 快速开发实践",
                "使用MyBatis Plus加速Spring Boot项目开发",
                "# MyBatis Plus 快速开发实践\n\n## MyBatis Plus简介\n\nMyBatis Plus是MyBatis的增强工具，在MyBatis的基础上只做增强不做改变。\n\n## 核心特性\n\n1. **通用CRUD**: 内置通用Mapper和Service\n2. **条件构造器**: 强大的条件构造器\n3. **代码生成器**: 快速生成代码\n4. **分页插件**: 简单易用的分页功能\n\n## 快速开始\n\n```java\n@TableName(\"user\")\npublic class User {\n    @TableId(type = IdType.AUTO)\n    private Long id;\n    private String name;\n}\n\npublic interface UserMapper extends BaseMapper<User> {\n}\n```\n\n## 条件构造器示例\n\n```java\nQueryWrapper<User> wrapper = new QueryWrapper<>();\nwrapper.like(\"name\", \"张\")\n       .ge(\"age\", 18);\n```\n\n## 总结\n\nMyBatis Plus大大提升了开发效率。",
                "https://images.unsplash.com/photo-1516116216624-53e697fedbea?w=800",
                1, 1, 67, 12, 0, 1
            );

            logger.info("  ✓ 示例文章创建成功 (5篇)");

            // 插入文章标签关联
            jdbcTemplate.update(
                "INSERT INTO article_tag (article_id, tag_id) VALUES " +
                "(1, 2), (1, 3), (1, 8)," +  // 文章1: Spring Boot, Vue.js, 全栈
                "(2, 5), (2, 7)," +             // 文章2: Docker, 后端
                "(3, 3), (3, 6)," +             // 文章3: Vue.js, 前端
                "(4, 1), (4, 2), (4, 7)"    // 文章4: Java, Spring Boot, 后端
            );

            logger.info("  ✓ 文章标签关联创建成功");

        } catch (Exception e) {
            logger.error("❌ 示例文章创建失败", e);
        }
    }
}
