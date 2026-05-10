package com.blog.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import java.util.List;

@Data
public class ArticleRequest {
    private Long id;
    
    @NotBlank(message = "标题不能为空")
    private String title;
    
    private String summary;
    
    @NotBlank(message = "内容不能为空")
    private String content;
    
    private String coverImage;
    private Long categoryId;
    private List<Long> tagIds;
    private Integer isTop;
    private Integer isPublished;
}
