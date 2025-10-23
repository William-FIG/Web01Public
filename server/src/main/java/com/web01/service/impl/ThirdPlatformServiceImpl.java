package com.web01.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.web01.entity.ThirdPlatform;
import com.web01.entity.User;
import com.web01.mapper.ThirdPlatformMapper;
import com.web01.mapper.UserMapper;
import com.web01.service.IThirdPlatformService;
import com.web01.vo.ThirdUserVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 第三方平台服务实现类
 */
@Service
public class ThirdPlatformServiceImpl extends ServiceImpl<ThirdPlatformMapper, ThirdPlatform> implements IThirdPlatformService {

    @Autowired
    private UserMapper userMapper;

    @Override
    public IPage selectPageVo(Page<ThirdPlatform> page, ThirdPlatform thirdPlatform) {
        QueryWrapper<ThirdPlatform> queryWrapper = new QueryWrapper<>();
        if (thirdPlatform != null) {
            if (thirdPlatform.getPlatformName() != null) {
                queryWrapper.like("platform_name", thirdPlatform.getPlatformName());
            }
            if (thirdPlatform.getUserId() != null) {
                queryWrapper.eq("user_id", thirdPlatform.getUserId());
            }
            if (thirdPlatform.getEnableFlag() != null) {
                queryWrapper.eq("enable_flag", thirdPlatform.getEnableFlag());
            }
        }
        queryWrapper.eq("del_flag", false);
        queryWrapper.orderByDesc("create_time");
        
        return page(page, queryWrapper);
    }

    @Override
    public ThirdPlatform selectOne(ThirdPlatform thirdPlatform) {
        QueryWrapper<ThirdPlatform> queryWrapper = new QueryWrapper<>();
        if (thirdPlatform.getId() != null) {
            queryWrapper.eq("id", thirdPlatform.getId());
        }
        if (thirdPlatform.getUserId() != null) {
            queryWrapper.eq("user_id", thirdPlatform.getUserId());
        }
        if (thirdPlatform.getPlatformName() != null) {
            queryWrapper.eq("platform_name", thirdPlatform.getPlatformName());
        }
        queryWrapper.eq("del_flag", false);
        
        return getOne(queryWrapper);
    }

    @Override
    public int create(ThirdPlatform thirdPlatform) {
        thirdPlatform.setCreateTime(LocalDateTime.now());
        thirdPlatform.setUpdateTime(LocalDateTime.now());
        thirdPlatform.setDelFlag(false);
        if (thirdPlatform.getEnableFlag() == null) {
            thirdPlatform.setEnableFlag(true);
        }
        
        return save(thirdPlatform) ? 1 : 0;
    }

    @Override
    public int update(ThirdPlatform thirdPlatform) {
        thirdPlatform.setUpdateTime(LocalDateTime.now());
        return updateById(thirdPlatform) ? 1 : 0;
    }

    @Override
    public int delete(String id) {
        ThirdPlatform thirdPlatform = getById(id);
        if (thirdPlatform != null) {
            thirdPlatform.setDelFlag(true);
            thirdPlatform.setUpdateTime(LocalDateTime.now());
            return updateById(thirdPlatform) ? 1 : 0;
        }
        return 0;
    }

    @Override
    public ThirdUserVo getInfoByUserId(Long userId) {
        // 获取用户信息
        User user = userMapper.selectById(userId);
        if (user == null) {
            return null;
        }
        
        // 获取用户的第三方平台信息
        QueryWrapper<ThirdPlatform> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        queryWrapper.eq("del_flag", false);
        ThirdPlatform thirdPlatform = getOne(queryWrapper);
        
        // 构建返回对象
        ThirdUserVo thirdUserVo = new ThirdUserVo();
        thirdUserVo.setId(user.getId());
        thirdUserVo.setUsername(user.getUsername());
        thirdUserVo.setRole(user.getRole());
        thirdUserVo.setEmail(user.getEmail());
        thirdUserVo.setCreateTime(user.getCreateTime());
        
        if (thirdPlatform != null) {
            thirdUserVo.setPlatformName(thirdPlatform.getPlatformName());
            thirdUserVo.setEnableFlag(thirdPlatform.getEnableFlag());
        }
        
        return thirdUserVo;
    }
} 