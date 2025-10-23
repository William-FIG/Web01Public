package com.web01.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.web01.entity.ThirdPlatform;
import com.baomidou.mybatisplus.extension.service.IService;
import com.web01.vo.ThirdUserVo;

/**
* <p>
* 第三方平台 服务类
* </p>
*
* @author hzg
* @since 2024-04-22
*/

public interface IThirdPlatformService extends IService<ThirdPlatform> {
    IPage selectPageVo(Page<ThirdPlatform> page,ThirdPlatform thirdPlatform);

    ThirdPlatform selectOne(ThirdPlatform thirdPlatform);

    int create(ThirdPlatform thirdPlatform);

    int update(ThirdPlatform thirdPlatform);

    int delete(String id);

    ThirdUserVo getInfoByUserId(Long userId);
}
