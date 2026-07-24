package com.mall.controller.portal;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mall.common.result.Result;
import com.mall.model.entity.Agreement;
import com.mall.service.AgreementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "前台配置接口")
@RestController
@RequestMapping("/api/portal/config")
@RequiredArgsConstructor
public class PortalConfigController {

    private final AgreementService agreementService;

    @Operation(summary = "获取协议内容")
    @GetMapping("/agreement")
    public Result<Agreement> getAgreement(@RequestParam(required = false) Integer type) {
        if (type == null) {
            type = 1;
        }
        Agreement agreement = agreementService.getOne(new LambdaQueryWrapper<Agreement>()
                .eq(Agreement::getType, type)
                .eq(Agreement::getStatus, 1)
                .orderByDesc(Agreement::getCreateTime)
                .last("LIMIT 1"));
        return Result.success(agreement);
    }
}
