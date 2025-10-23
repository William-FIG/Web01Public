package com.web01.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.web01.entity.Activity;
import com.web01.mapper.ActivityMapper;
import com.web01.service.ActivityService;
import org.springframework.stereotype.Service;

@Service
public class ActivityServiceImpl extends ServiceImpl<ActivityMapper, Activity> implements ActivityService {
}
