package com.blog.controller;

import com.blog.dto.Result;
import com.blog.entity.Category;
import com.blog.service.CategoryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {
    private static final Logger logger = LoggerFactory.getLogger(CategoryController.class);
    
    @Autowired
    private CategoryService categoryService;
    
    @GetMapping
    public Result<List<Category>> getAllCategories() {
        List<Category> categories = categoryService.findAll();
        return Result.success(categories);
    }
    
    @GetMapping("/{id}")
    public Result<Category> getCategoryById(@PathVariable Long id) {
        Category category = categoryService.findById(id);
        if (category == null) {
            return Result.error("分类不存在");
        }
        return Result.success(category);
    }
    
    @PostMapping
    public Result<Category> createCategory(
            @Valid @RequestBody Category category,
            @RequestHeader("Authorization") String authorization) {
        try {
            Category created = categoryService.create(category);
            return Result.success(created);
        } catch (Exception e) {
            logger.error("创建分类失败", e);
            return Result.error("创建分类失败: " + e.getMessage());
        }
    }
    
    @PutMapping("/{id}")
    public Result<Category> updateCategory(
            @PathVariable Long id,
            @Valid @RequestBody Category category,
            @RequestHeader("Authorization") String authorization) {
        try {
            category.setId(id);
            Category updated = categoryService.update(category);
            return Result.success(updated);
        } catch (Exception e) {
            logger.error("更新分类失败", e);
            return Result.error("更新分类失败: " + e.getMessage());
        }
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> deleteCategory(
            @PathVariable Long id,
            @RequestHeader("Authorization") String authorization) {
        try {
            categoryService.delete(id);
            return Result.success();
        } catch (Exception e) {
            logger.error("删除分类失败", e);
            return Result.error("删除分类失败: " + e.getMessage());
        }
    }
}
