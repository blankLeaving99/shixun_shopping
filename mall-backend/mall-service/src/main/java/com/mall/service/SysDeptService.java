package com.mall.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mall.model.entity.SysDept;

public interface SysDeptService extends IService<SysDept> {

    void createDept(SysDept dept);

    void updateDept(SysDept dept);

    void deleteDept(Long id);
}
