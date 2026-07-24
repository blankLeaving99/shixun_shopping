package com.mall.controller.portal;

import com.mall.common.result.Result;
import com.mall.model.entity.GroupBuy;
import com.mall.model.entity.GroupOrder;
import com.mall.service.GroupBuyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "团购接口")
@RestController
@RequestMapping("/api/portal/group-buy")
@RequiredArgsConstructor
public class GroupBuyController {

    private final GroupBuyService groupBuyService;

    @Operation(summary = "获取团购活动列表")
    @GetMapping("/list")
    public Result<List<GroupBuy>> list() {
        return Result.success(groupBuyService.getActiveGroupBuys());
    }

    @Operation(summary = "获取团购详情")
    @GetMapping("/{id}")
    public Result<GroupBuy> detail(@PathVariable Long id) {
        return Result.success(groupBuyService.getGroupBuyDetail(id));
    }

    @Operation(summary = "获取团购中的参团列表")
    @GetMapping("/{groupNo}/members")
    public Result<List<GroupOrder>> members(@PathVariable String groupNo) {
        return Result.success(groupBuyService.getGroupOrders(groupNo));
    }

    @Operation(summary = "查看是否已开团")
    @GetMapping("/{groupBuyId}/my-group")
    public Result<Boolean> myGroup(Authentication auth, @PathVariable Long groupBuyId) {
        Long userId = (Long) auth.getPrincipal();
        return Result.success(groupBuyService.hasOpenGroup(userId, groupBuyId));
    }

    @Operation(summary = "参与拼团(开团)")
    @PostMapping("/{id}/join")
    public Result<com.mall.model.entity.GroupOrder> joinGroup(Authentication auth,
                                                              @PathVariable Long id,
                                                              @RequestParam Long orderId) {
        Long userId = (Long) auth.getPrincipal();
        return Result.success(groupBuyService.joinGroup(userId, id, orderId));
    }

    @Operation(summary = "加入已有拼团")
    @PostMapping("/{id}/join-existing")
    public Result<com.mall.model.entity.GroupOrder> joinExistingGroup(Authentication auth,
                                                                      @PathVariable Long id,
                                                                      @RequestParam Long orderId,
                                                                      @RequestParam String groupNo) {
        Long userId = (Long) auth.getPrincipal();
        return Result.success(groupBuyService.joinExistingGroup(userId, id, orderId, groupNo));
    }
}
