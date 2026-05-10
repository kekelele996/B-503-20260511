package com.blog.mapper;

import com.blog.entity.Article;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface ArticleMapper {
    List<Article> findAll(@Param("offset") Integer offset, @Param("pageSize") Integer pageSize,
                         @Param("categoryId") Long categoryId, @Param("tagId") Long tagId, @Param("keyword") String keyword);
    Long countAll(@Param("categoryId") Long categoryId, @Param("tagId") Long tagId, @Param("keyword") String keyword);
    List<Article> findAllForAdmin(@Param("offset") Integer offset, @Param("pageSize") Integer pageSize);
    Long countAllForAdmin();
    Article findById(@Param("id") Long id);
    int insert(Article article);
    int update(Article article);
    int deleteById(@Param("id") Long id);
    int incrementViewCount(@Param("id") Long id);
    int incrementLikeCount(@Param("id") Long id);
}
