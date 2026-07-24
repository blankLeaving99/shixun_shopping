package com.mall.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mall.model.dto.LoginDTO;
import com.mall.model.dto.RegisterDTO;
import com.mall.model.dto.UserInfoUpdateDTO;
import com.mall.model.entity.User;
import com.mall.model.vo.LoginVO;

public interface UserService extends IService<User> {

    LoginVO login(LoginDTO dto);

    void register(RegisterDTO dto);

    LoginVO refreshToken(String refreshToken);

    void logout(Long userId);

    User getUserById(Long id);

    void updateUserInfo(Long userId, UserInfoUpdateDTO dto);

    void updatePassword(Long userId, String oldPassword, String newPassword);
}
