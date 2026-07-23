package com.mall.model.dto;

import lombok.Data;

import java.time.LocalDate;

/**
 * 用户信息修改DTO
 */
@Data
public class UserInfoUpdateDTO {

    private String nickname;

    private String avatar;

    private Integer gender;

    private LocalDate birthday;

    private String email;
}
