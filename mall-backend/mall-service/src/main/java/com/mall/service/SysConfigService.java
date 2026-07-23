package com.mall.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mall.model.entity.SysConfig;

public interface SysConfigService extends IService<SysConfig> {

    String getConfigValue(String key);

    void setConfigValue(String key, String value);
}
