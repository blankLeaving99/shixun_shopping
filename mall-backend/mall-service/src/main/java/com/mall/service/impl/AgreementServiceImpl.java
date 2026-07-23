package com.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mall.dao.mapper.AgreementMapper;
import com.mall.model.entity.Agreement;
import com.mall.service.AgreementService;
import org.springframework.stereotype.Service;

@Service
public class AgreementServiceImpl extends ServiceImpl<AgreementMapper, Agreement> implements AgreementService {
    @Override
    public Agreement getAgreement(Integer type) {
        return this.getOne(new LambdaQueryWrapper<Agreement>().eq(Agreement::getType, type).eq(Agreement::getStatus, 1));
    }
}
