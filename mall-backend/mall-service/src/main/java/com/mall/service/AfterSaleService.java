package com.mall.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mall.model.dto.AfterSaleApplyDTO;
import com.mall.model.entity.AfterSale;

import java.util.List;

public interface AfterSaleService extends IService<AfterSale> {

    void applyAfterSale(Long userId, AfterSaleApplyDTO dto);

    List<AfterSale> getUserAfterSaleList(Long userId);

    AfterSale getAfterSaleDetail(Long userId, Long id);

    void cancelAfterSale(Long userId, Long id);

    void shipAfterSale(Long userId, Long id, String trackingCompany, String trackingNo);

    // Admin
    List<AfterSale> getAfterSalePage(Integer status, int page, int pageSize);

    void auditAfterSale(Long id, boolean approved, String remark);

    void confirmReceive(Long id, String remark);

    void processRefund(Long id, String remark);
}
