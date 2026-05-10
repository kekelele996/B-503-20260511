package com.blog.service;

import com.blog.dto.ArticleRequest;
import com.blog.dto.PageResult;
import com.blog.entity.Article;
import com.blog.entity.Tag;
import com.blog.mapper.ArticleMapper;
import com.blog.mapper.ArticleTagMapper;
import com.blog.mapper.TagMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ArticleService {
    private static final Logger logger = LoggerFactory.getLogger(ArticleService.class);
    
    @Autowired
    private ArticleMapper articleMapper;
    
    @Autowired
    private ArticleTagMapper articleTagMapper;
    
    @Autowired
    private TagMapper tagMapper;
    
    public PageResult<Article> getArticleList(Integer pageNum, Integer pageSize, Long categoryId, Long tagId, String keyword) {
        logger.info("查询文章列表: pageNum={}, pageSize={}, categoryId={}, tagId={}, keyword={}", 
                    pageNum, pageSize, categoryId, tagId, keyword);
        
        int offset = (pageNum - 1) * pageSize;
        List<Article> articles = articleMapper.findAll(offset, pageSize, categoryId, tagId, keyword);
        
        // 为每篇文章加载标签
        for (Article article : articles) {
            List<Tag> tags = tagMapper.findByArticleId(article.getId());
            article.setTags(tags);
        }
        
        Long total = articleMapper.countAll(categoryId, tagId, keyword);
        return new PageResult<>(total, pageNum, pageSize, articles);
    }
    
    public PageResult<Article> getArticleListForAdmin(Integer pageNum, Integer pageSize) {
        logger.info("查询管理员文章列表: pageNum={}, pageSize={}", pageNum, pageSize);
        
        int offset = (pageNum - 1) * pageSize;
        List<Article> articles = articleMapper.findAllForAdmin(offset, pageSize);
        
        // 为每篇文章加载标签
        for (Article article : articles) {
            List<Tag> tags = tagMapper.findByArticleId(article.getId());
            article.setTags(tags);
        }
        
        Long total = articleMapper.countAllForAdmin();
        return new PageResult<>(total, pageNum, pageSize, articles);
    }
    
    public Article getArticleById(Long id) {
        logger.info("查询文章详情: id={}", id);
        Article article = articleMapper.findById(id);
        if (article != null) {
            // 增加浏览量
            articleMapper.incrementViewCount(id);
            // 加载标签
            List<Tag> tags = tagMapper.findByArticleId(id);
            article.setTags(tags);
        }
        return article;
    }
    
    @Transactional
    public Article createArticle(ArticleRequest request, Long authorId) {
        logger.info("创建文章: title={}, authorId={}", request.getTitle(), authorId);
        
        Article article = new Article();
        article.setTitle(request.getTitle());
        article.setSummary(request.getSummary());
        article.setContent(request.getContent());
        article.setCoverImage(request.getCoverImage());
        article.setCategoryId(request.getCategoryId());
        article.setAuthorId(authorId);
        article.setIsTop(request.getIsTop() != null ? request.getIsTop() : 0);
        article.setIsPublished(request.getIsPublished() != null ? request.getIsPublished() : 1);
        article.setPublishTime(LocalDateTime.now());
        
        articleMapper.insert(article);
        
        // 关联标签
        if (request.getTagIds() != null && !request.getTagIds().isEmpty()) {
            for (Long tagId : request.getTagIds()) {
                articleTagMapper.insert(article.getId(), tagId);
            }
        }
        
        return article;
    }
    
    @Transactional
    public Article updateArticle(ArticleRequest request) {
        logger.info("更新文章: id={}", request.getId());
        
        Article article = new Article();
        article.setId(request.getId());
        article.setTitle(request.getTitle());
        article.setSummary(request.getSummary());
        article.setContent(request.getContent());
        article.setCoverImage(request.getCoverImage());
        article.setCategoryId(request.getCategoryId());
        article.setIsTop(request.getIsTop());
        article.setIsPublished(request.getIsPublished());
        
        articleMapper.update(article);
        
        // 更新标签关联
        if (request.getTagIds() != null) {
            articleTagMapper.deleteByArticleId(request.getId());
            for (Long tagId : request.getTagIds()) {
                articleTagMapper.insert(request.getId(), tagId);
            }
        }
        
        return articleMapper.findById(request.getId());
    }
    
    @Transactional
    public void deleteArticle(Long id) {
        logger.info("删除文章: id={}", id);
        articleTagMapper.deleteByArticleId(id);
        articleMapper.deleteById(id);
    }
    
    public void likeArticle(Long id) {
        logger.info("点赞文章: id={}", id);
        articleMapper.incrementLikeCount(id);
    }
}
