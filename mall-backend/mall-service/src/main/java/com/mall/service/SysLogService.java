package com.mall.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.model.entity.SysOperationLog;
import com.mall.dao.mapper.SysOperationLogMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SysLogService {

    private final SysOperationLogMapper sysOperationLogMapper;

    public Page<SysOperationLog> getPage(Integer page, Integer pageSize, String username, String module) {
        Page<SysOperationLog> pageParam = new Page<>(page, pageSize);
        LambdaQueryWrapper<SysOperationLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(username != null && !username.isEmpty(), SysOperationLog::getUsername, username)
                .like(module != null && !module.isEmpty(), SysOperationLog::getModule, module)
                .orderByDesc(SysOperationLog::getCreateTime);
        return sysOperationLogMapper.selectPage(pageParam, wrapper);
    }
}
