package com.mall.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mall.common.result.Result;
import com.mall.model.entity.SysDept;
import com.mall.service.SysDeptService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "系统部门")
@RestController
@RequestMapping("/api/admin/sys/dept")
@RequiredArgsConstructor
public class SysDeptController {

    private final SysDeptService sysDeptService;

    @Operation(summary = "获取部门列表")
    @GetMapping("/list")
    public Result<List<SysDept>> list() {
        List<SysDept> list = sysDeptService.list(new LambdaQueryWrapper<SysDept>()
                .orderByAsc(SysDept::getSort));
        return Result.success(list);
    }
}
