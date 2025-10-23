package com.web01.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.web01.entity.User;
import com.web01.param.BindPhoneParam;
import com.web01.param.DownUserParam;
import com.web01.param.UpdateUserParam;
import com.web01.vo.AppUserVo;
import com.web01.entity.DownUser;
import com.web01.entity.SimpleUser;
import org.springframework.transaction.annotation.Transactional;

/**
 * <p>
 * 用户 服务类
 * </p>
 *
 * @author hzg
 * @since 2023-02-01
 */

public interface IUserService extends IService<User> {
    IPage selectPageVo(Page<User> page, User user);

    User selectOne(User user);

    User selectById(String id);

    User selectByOpenId(String openId);

    /**
     * 查找下级用户列表
     * @param page
     * @param param
     * @return
     */
    IPage<DownUser> findDownUserPage(Page<User> page, DownUserParam param);

    AppUserVo getInfoByApp(Long userId);

    void resetAllQr();

    int updateInfoByApp(UpdateUserParam param);

    int bindPhone(BindPhoneParam param);

    int setUpUser(Long userId, Long upUserId);

    int create(User user);

    int update(User user);

    int delete(String id);

    @Transactional
    int forceDel(String id);
}
