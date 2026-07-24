package com.mall.controller.portal;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mall.common.result.Result;
import com.mall.model.entity.UserCancel;
import com.mall.model.entity.UserRealname;
import com.mall.service.UserCancelService;
import com.mall.service.UserRealnameService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "用户账户接口")
@RestController
@RequestMapping("/api/portal/account")
@RequiredArgsConstructor
public class AccountController {

    private final UserRealnameService realnameService;
    private final UserCancelService cancelService;

    @Operation(summary = "提交实名认证")
    @PostMapping("/realname/apply")
    public Result<Void> applyRealname(Authentication auth, @RequestBody Map<String, String> params) {
        Long userId = (Long) auth.getPrincipal();
        String realName = params.get("realName");
        String idCard = params.get("idCard");
        if (realName == null || realName.isEmpty() || idCard == null || idCard.isEmpty()) {
            return Result.error(400, "姓名和身份证号不能为空");
        }
        realnameService.applyRealname(userId, realName, idCard);
        return Result.success();
    }

    @Operation(summary = "查询实名认证状态")
    @GetMapping("/realname/info")
    public Result<UserRealname> realnameInfo(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        UserRealname realname = realnameService.getOne(
            new LambdaQueryWrapper<UserRealname>()
                .eq(UserRealname::getUserId, userId));
        return Result.success(realname);
    }

    @Operation(summary = "申请注销账号")
    @PostMapping("/cancel/apply")
    public Result<Void> applyCancel(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        cancelService.applyCancel(userId);
        return Result.success();
    }

    @Operation(summary = "取消注销申请")
    @PostMapping("/cancel/revoke")
    public Result<Void> revokeCancel(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        cancelService.cancelApply(userId);
        return Result.success();
    }

    @Operation(summary = "查询注销申请状态")
    @GetMapping("/cancel/info")
    public Result<UserCancel> cancelInfo(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        UserCancel cancel = cancelService.getOne(
            new LambdaQueryWrapper<UserCancel>()
                .eq(UserCancel::getUserId, userId)
                .eq(UserCancel::getStatus, 0));
        return Result.success(cancel);
    }
}
