package com.forum.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Data
public class CreatePostRequest {

    @NotBlank(message = "标题不能为空")
    @Size(max = 100, message = "标题不能超过100字")
    private String title;

    @NotBlank(message = "内容不能为空")
    @Size(max = 10000, message = "内容不能超过10000字")
    private String content;

    private String summary;

    @Size(max = 20, message = "分类不能超过20字")
    private String category;

    @Size(max = 500, message = "标签不能超过500字")
    private String tags;

    private String coverImage;
}
