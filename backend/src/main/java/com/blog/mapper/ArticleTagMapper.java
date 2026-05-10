package com.blog.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ArticleTagMapper {
    int insert(@Param("articleId") Long articleId, @Param("tagId") Long tagId);
    int deleteByArticleId(@Param("articleId") Long articleId);
}
