package com.forum.dto;

import lombok.Data;

import javax.validation.constraints.Email;
import javax.validation.constraints.Size;

@Data
public class UpdateProfileRequest {

    @Size(min = 1, max = 50, message = "昵称长度需在 1-50 之间")
    private String nickname;

    @Email(message = "邮箱格式不正确")
    private String email;

    @Size(max = 255, message = "头像 URL 过长")
    private String avatar;

    @Size(max = 500, message = "个人简介不超过 500 字")
    private String bio;
}
