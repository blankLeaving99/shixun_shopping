package com.mall.model.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 登录响应VO
 */
@Data
public class LoginVO implements Serializable {

    private String accessToken;
    private String refreshToken;
    private Long expiresIn;
    private Long userId;
    private String nickname;
    private String avatar;
    private Boolean forceChangePassword;
}
