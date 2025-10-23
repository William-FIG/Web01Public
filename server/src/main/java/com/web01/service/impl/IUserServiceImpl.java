package com.web01.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.web01.entity.User;
import com.web01.entity.DownUser;
import com.web01.entity.SimpleUser;
import com.web01.mapper.UserMapper;
import com.web01.service.IUserService;
import com.web01.param.BindPhoneParam;
import com.web01.param.DownUserParam;
import com.web01.param.UpdateUserParam;
import com.web01.vo.AppUserVo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * IUserService实现类
 */
@Service
public class IUserServiceImpl extends ServiceImpl<UserMapper, User> implements IUserService {

    @Override
    public IPage selectPageVo(Page<User> page, User user) {
        // 实现分页查询逻辑
        return page(page, new QueryWrapper<User>());
    }

    @Override
    public User selectOne(User user) {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        if (user.getId() != null) {
            queryWrapper.eq("id", user.getId());
        }
        if (user.getUsername() != null) {
            queryWrapper.eq("username", user.getUsername());
        }
        return getOne(queryWrapper);
    }

    @Override
    public User selectById(String id) {
        return getById(id);
    }

    @Override
    public User selectByOpenId(String openId) {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("open_id", openId);
        return getOne(queryWrapper);
    }

    @Override
    public IPage<DownUser> findDownUserPage(Page<User> page, DownUserParam param) {
        // 实现下级用户分页查询逻辑
        // 这里需要根据实际业务逻辑实现
        return null;
    }

    @Override
    public AppUserVo getInfoByApp(Long userId) {
        User user = getById(userId);
        if (user == null) {
            return null;
        }
        
        AppUserVo appUserVo = new AppUserVo();
        appUserVo.setId(user.getId());
        appUserVo.setUsername(user.getUsername());
        appUserVo.setRole(user.getRole());
        appUserVo.setEmail(user.getEmail());
        appUserVo.setCreateTime(user.getCreateTime());
        
        return appUserVo;
    }

    @Override
    public void resetAllQr() {
        // 实现重置所有二维码的逻辑
    }

    @Override
    public int updateInfoByApp(UpdateUserParam param) {
        User user = getById(param.getUserId());
        if (user == null) {
            return 0;
        }
        
        // 更新用户信息
        if (param.getUserName() != null) {
            user.setUsername(param.getUserName());
        }
//        if (param.getEmail() != null) {
//            user.setEmail(param.getEmail());
//        }
//
        return updateById(user) ? 1 : 0;
    }

    @Override
    public int bindPhone(BindPhoneParam param) {
        // 实现绑定手机号的逻辑
        return 1;
    }

    @Override
    public int setUpUser(Long userId, Long upUserId) {
        // 实现设置上级用户的逻辑
        return 1;
    }

    @Override
    public int create(User user) {
        return save(user) ? 1 : 0;
    }

    @Override
    public int update(User user) {
        return updateById(user) ? 1 : 0;
    }

    @Override
    public int delete(String id) {
        return removeById(id) ? 1 : 0;
    }

    @Override
    @Transactional
    public int forceDel(String id) {
        return removeById(id) ? 1 : 0;
    }
} 