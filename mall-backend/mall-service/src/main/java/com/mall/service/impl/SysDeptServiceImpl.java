package com.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mall.common.exception.BusinessException;
import com.mall.dao.mapper.SysDeptMapper;
import com.mall.model.entity.SysDept;
import com.mall.service.SysDeptService;
import org.springframework.stereotype.Service;

@Service
public class SysDeptServiceImpl extends ServiceImpl<SysDeptMapper, SysDept> implements SysDeptService {

    @Override
    public void createDept(SysDept dept) {
        if (dept.getParentId() != null && dept.getParentId() != 0) {
            SysDept parent = this.getById(dept.getParentId());
            if (parent == null) {
                throw new BusinessException("上级部门不存在");
            }
        } else {
            dept.setParentId(0L);
        }
        this.save(dept);
    }

    @Override
    public void updateDept(SysDept dept) {
        if (dept.getId() != null && dept.getParentId() != null && dept.getId().equals(dept.getParentId())) {
            throw new BusinessException("上级部门不能是自己");
        }
        if (dept.getParentId() != null && dept.getParentId() != 0) {
            SysDept parent = this.getById(dept.getParentId());
            if (parent == null) {
                throw new BusinessException("上级部门不存在");
            }
        }
        long childCount = this.count(new LambdaQueryWrapper<SysDept>()
                .eq(SysDept::getParentId, dept.getId()));
        if (childCount > 0 && dept.getParentId() != null && dept.getParentId() != 0) {
            throw new BusinessException("该部门下有子部门，不能修改上级部门");
        }
        this.updateById(dept);
    }

    @Override
    public void deleteDept(Long id) {
        long childCount = this.count(new LambdaQueryWrapper<SysDept>()
                .eq(SysDept::getParentId, id));
        if (childCount > 0) {
            throw new BusinessException("该部门下有子部门，不能删除");
        }
        this.removeById(id);
    }
}
