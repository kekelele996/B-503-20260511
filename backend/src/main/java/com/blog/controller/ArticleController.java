package com.blog.controller;

import com.blog.dto.ArticleRequest;
import com.blog.dto.PageResult;
import com.blog.dto.Result;
import com.blog.entity.Article;
import com.blog.service.ArticleService;
import com.blog.util.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/articles")
public class ArticleController {
    private static final Logger logger = LoggerFactory.getLogger(ArticleController.class);
    
    @Autowired
    private ArticleService articleService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @GetMapping
    public Result<PageResult<Article>> getArticleList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long tagId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false, defaultValue = "false") Boolean admin) {
        
        PageResult<Article> result;
        if (admin) {
            result = articleService.getArticleListForAdmin(pageNum, pageSize);
        } else {
            result = articleService.getArticleList(pageNum, pageSize, categoryId, tagId, keyword);
        }
        return Result.success(result);
    }
    
    @GetMapping("/{id}")
    public Result<Article> getArticleById(@PathVariable Long id) {
        Article article = articleService.getArticleById(id);
        if (article == null) {
            return Result.error("文章不存在");
        }
        return Result.success(article);
    }
    
    @PostMapping
    public Result<Article> createArticle(
            @Valid @RequestBody ArticleRequest request,
            @RequestHeader("Authorization") String authorization) {
        try {
            String token = authorization.replace("Bearer ", "");
            Long userId = jwtUtil.getUserIdFromToken(token);
            Article article = articleService.createArticle(request, userId);
            return Result.success(article);
        } catch (Exception e) {
            logger.error("创建文章失败", e);
            return Result.error("创建文章失败: " + e.getMessage());
        }
    }
    
    @PutMapping("/{id}")
    public Result<Article> updateArticle(
            @PathVariable Long id,
            @Valid @RequestBody ArticleRequest request,
            @RequestHeader("Authorization") String authorization) {
        try {
            request.setId(id);
            Article article = articleService.updateArticle(request);
            return Result.success(article);
        } catch (Exception e) {
            logger.error("更新文章失败", e);
            return Result.error("更新文章失败: " + e.getMessage());
        }
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> deleteArticle(
            @PathVariable Long id,
            @RequestHeader("Authorization") String authorization) {
        try {
            articleService.deleteArticle(id);
            return Result.success();
        } catch (Exception e) {
            logger.error("删除文章失败", e);
            return Result.error("删除文章失败: " + e.getMessage());
        }
    }
    
    @PostMapping("/{id}/like")
    public Result<Void> likeArticle(@PathVariable Long id) {
        articleService.likeArticle(id);
        return Result.success();
    }
}
