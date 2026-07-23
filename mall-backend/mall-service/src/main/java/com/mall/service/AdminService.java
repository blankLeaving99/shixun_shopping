package com.mall.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mall.model.dto.LoginDTO;
import com.mall.model.entity.SysAdmin;
import com.mall.model.vo.LoginVO;

public interface AdminService extends IService<SysAdmin> {

    LoginVO login(LoginDTO dto);
}
