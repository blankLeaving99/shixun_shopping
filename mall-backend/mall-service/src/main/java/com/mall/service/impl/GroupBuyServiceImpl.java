package com.mall.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mall.dao.mapper.GroupBuyMapper;
import com.mall.model.entity.GroupBuy;
import com.mall.service.GroupBuyService;
import org.springframework.stereotype.Service;

@Service
public class GroupBuyServiceImpl extends ServiceImpl<GroupBuyMapper, GroupBuy> implements GroupBuyService {
}
