package com.mall.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mall.model.entity.GroupBuy;
import com.mall.model.entity.GroupOrder;

import java.util.List;

public interface GroupBuyService extends IService<GroupBuy> {

    /** 参团：生成 GroupOrder 并返回拼团号（团长创建新团） */
    GroupOrder joinGroup(Long userId, Long groupBuyId, Long orderId);

    /** 成员加入已有团 */
    GroupOrder joinExistingGroup(Long userId, Long groupBuyId, Long orderId, String groupNo);

    /** 检查是否已开团 */
    boolean hasOpenGroup(Long userId, Long groupBuyId);

    /** 获取可用团购列表 */
    List<GroupBuy> getActiveGroupBuys();

    /** 获取团购详情（含进度） */
    GroupBuy getGroupBuyDetail(Long groupBuyId);

    /** 获取指定团购下的成团列表 */
    List<GroupOrder> getGroupOrders(String groupNo);

    /** 成团检查：当团人数达标时更新状态 */
    void checkAndCompleteGroup(String groupNo);

    /** 定时任务：处理过期未成团订单退款 */
    void handleExpiredGroups();

    /** 定时任务：处理24小时未成团的订单 */
    void handleUncompleted24hGroups();
}
