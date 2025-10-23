package com.web01.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.web01.config.SysConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;

import java.math.BigDecimal;

/**
 * <p>
 * 系统配置信息表 服务类
 * </p>
 *
 * @author hzg
 * @since 2022-04-15
 */

public interface ISysConfigService extends IService<SysConfig> {
    IPage selectPageVo(Page<SysConfig> page, SysConfig sysConfig);

    SysConfig selectOne(SysConfig sysConfig);

    /**
     * 获取用户最大的合成次数
     *
     * @return
     */
    int getUserMaxMergeCount();


    /**
     * 查询 订单积分返利比例
     *
     * @return
     */
    BigDecimal getIntegralRebate();


    /**
     * 获取 合成视频 保存天数
     *
     * @return
     */
    int getVideoSaveDays();

    /**
     * 获取用户上传视频 的保存天数
     * @return
     */
    int getUserVideoSaveDays();

    String getLiteEnvVersion();


    int updateValue(String key, String value);

    int create(SysConfig sysConfig);

    int update(SysConfig sysConfig);

    int delete(String id);
}
