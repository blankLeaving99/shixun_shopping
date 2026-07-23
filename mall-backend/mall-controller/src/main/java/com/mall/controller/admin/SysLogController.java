package com.mall.controller.admin;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.common.result.PageResult;
import com.mall.common.result.Result;
import com.mall.model.entity.OrderOperation;
import com.mall.service.OrderOperationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "操作日志")
@RestController
@RequestMapping("/api/admin/sys/log")
@RequiredArgsConstructor
public class SysLogController {

    private final OrderOperationService orderOperationService;

    @Operation(summary = "分页查询操作日志")
    @GetMapping("/page")
    public Result<PageResult<OrderOperation>> page(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String operator,
            @RequestParam(required = false) String orderNo) {
        Page<OrderOperation> pageParam = new Page<>(page, pageSize);
        var wrapper = new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<OrderOperation>();
        wrapper.like(operator != null && !operator.isEmpty(), OrderOperation::getOperator, operator)
                .like(orderNo != null && !orderNo.isEmpty(), OrderOperation::getOrderNo, orderNo)
                .orderByDesc(OrderOperation::getCreateTime);
        Page<OrderOperation> result = orderOperationService.page(pageParam, wrapper);
        return Result.success(PageResult.of(result.getRecords(), result.getTotal(), page, pageSize));
    }
}
