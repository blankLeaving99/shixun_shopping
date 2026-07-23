package com.mall.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mall.dao.mapper.OrderOperationMapper;
import com.mall.model.entity.OrderOperation;
import com.mall.service.OrderOperationService;
import org.springframework.stereotype.Service;

@Service
public class OrderOperationServiceImpl extends ServiceImpl<OrderOperationMapper, OrderOperation> implements OrderOperationService {
}
