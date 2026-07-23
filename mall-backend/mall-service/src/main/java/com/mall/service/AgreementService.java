package com.mall.service;
import com.baomidou.mybatisplus.extension.service.IService;
import com.mall.model.entity.Agreement;
public interface AgreementService extends IService<Agreement> {
    Agreement getAgreement(Integer type);
}
