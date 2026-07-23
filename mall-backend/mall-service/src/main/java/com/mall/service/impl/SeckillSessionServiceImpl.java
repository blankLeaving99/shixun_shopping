package com.mall.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mall.dao.mapper.SeckillSessionMapper;
import com.mall.model.entity.SeckillSession;
import com.mall.service.SeckillSessionService;
import org.springframework.stereotype.Service;

@Service
public class SeckillSessionServiceImpl extends ServiceImpl<SeckillSessionMapper, SeckillSession> implements SeckillSessionService {
}
