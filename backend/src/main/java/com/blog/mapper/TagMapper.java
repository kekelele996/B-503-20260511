package com.blog.mapper;

import com.blog.entity.Tag;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface TagMapper {
    List<Tag> findAll();
    Tag findById(Long id);
    List<Tag> findByArticleId(@Param("articleId") Long articleId);
    int insert(Tag tag);
    int update(Tag tag);
    int deleteById(Long id);
}
