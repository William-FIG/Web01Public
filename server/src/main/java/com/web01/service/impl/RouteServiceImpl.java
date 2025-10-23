package com.web01.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.web01.entity.Route;
import com.web01.mapper.RouteMapper;
import com.web01.service.RouteService;
import org.springframework.stereotype.Service;

@Service
public class RouteServiceImpl extends ServiceImpl<RouteMapper, Route> implements RouteService {
} 