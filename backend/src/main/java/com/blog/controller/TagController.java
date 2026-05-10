package com.blog.controller;

import com.blog.dto.Result;
import com.blog.entity.Tag;
import com.blog.service.TagService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/tags")
public class TagController {
    private static final Logger logger = LoggerFactory.getLogger(TagController.class);
    
    @Autowired
    private TagService tagService;
    
    @GetMapping
    public Result<List<Tag>> getAllTags() {
        List<Tag> tags = tagService.findAll();
        return Result.success(tags);
    }
    
    @GetMapping("/{id}")
    public Result<Tag> getTagById(@PathVariable Long id) {
        Tag tag = tagService.findById(id);
        if (tag == null) {
            return Result.error("标签不存在");
        }
        return Result.success(tag);
    }
    
    @PostMapping
    public Result<Tag> createTag(
            @Valid @RequestBody Tag tag,
            @RequestHeader("Authorization") String authorization) {
        try {
            Tag created = tagService.create(tag);
            return Result.success(created);
        } catch (Exception e) {
            logger.error("创建标签失败", e);
            return Result.error("创建标签失败: " + e.getMessage());
        }
    }
    
    @PutMapping("/{id}")
    public Result<Tag> updateTag(
            @PathVariable Long id,
            @Valid @RequestBody Tag tag,
            @RequestHeader("Authorization") String authorization) {
        try {
            tag.setId(id);
            Tag updated = tagService.update(tag);
            return Result.success(updated);
        } catch (Exception e) {
            logger.error("更新标签失败", e);
            return Result.error("更新标签失败: " + e.getMessage());
        }
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> deleteTag(
            @PathVariable Long id,
            @RequestHeader("Authorization") String authorization) {
        try {
            tagService.delete(id);
            return Result.success();
        } catch (Exception e) {
            logger.error("删除标签失败", e);
            return Result.error("删除标签失败: " + e.getMessage());
        }
    }
}
