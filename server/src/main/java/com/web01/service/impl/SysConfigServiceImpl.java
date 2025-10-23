package com.web01.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.web01.config.SysConfig;
import com.web01.service.ISysConfigService;
import com.web01.mapper.SysConfigMapper;
import com.web01.common.SysConfigConstants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;


/**
 * <p>
 * 系统配置信息表 服务实现类
 * </p>
 *
 * @author hzg
 * @since 2022-04-15
 */
@Service
public class SysConfigServiceImpl extends ServiceImpl<SysConfigMapper, SysConfig> implements ISysConfigService {

    @Autowired
    private SysConfigMapper sysConfigMapper;

    @Override
    public IPage<SysConfig> selectPageVo(Page<SysConfig> page, SysConfig sysConfig) {
        QueryWrapper<SysConfig> queryWrapper = new QueryWrapper<>(sysConfig);
        queryWrapper.orderByDesc("create_time");
        return sysConfigMapper.selectPage(page, queryWrapper);
    }


    @Override
    public SysConfig selectOne(SysConfig sysConfig) {
        QueryWrapper<SysConfig> queryWrapper = new QueryWrapper<>(sysConfig);
        return sysConfigMapper.selectOne(queryWrapper);
    }

    @Override
    @Cacheable(cacheNames = "sysConfig", key = "':maxMergeCount'")
    public int getUserMaxMergeCount() {
        int maxCount = 1000; // 增加到1000次
        QueryWrapper<SysConfig> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(SysConfig::getParamKey, SysConfigConstants.USER_MERGE_MAX_COUNT);
        SysConfig find = sysConfigMapper.selectOne(queryWrapper);
        if (find != null) {
            if (StrUtil.isNotEmpty(find.getParamValue())) {
                maxCount = Integer.valueOf(find.getParamValue());
            }
        }
        return maxCount;
    }


    @Override
    @Cacheable(cacheNames = "sysConfig", key = "':integralRebate'")
    public BigDecimal getIntegralRebate() {
        //默认是0.1  10%
        BigDecimal rebate = new BigDecimal("0.1");
        QueryWrapper<SysConfig> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(SysConfig::getParamKey, SysConfigConstants.ORDER_INTEGRAL_REBATE);
        SysConfig find = sysConfigMapper.selectOne(queryWrapper);
        if (find != null) {
            if (StrUtil.isNotEmpty(find.getParamValue())) {
                rebate = new BigDecimal(find.getParamValue()).divide(BigDecimal.valueOf(100));
            }
        }
        return rebate;
    }

    @Override
    @Cacheable(cacheNames = "sysConfig", key = "':videoSaveDays'")
    public int getVideoSaveDays() {
        int days = 30;
        QueryWrapper<SysConfig> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(SysConfig::getParamKey, SysConfigConstants.MERGE_VIDEO_SAVE_DAYS);
        SysConfig find = sysConfigMapper.selectOne(queryWrapper);
        if (find != null) {
            if (StrUtil.isNotEmpty(find.getParamValue())) {
                days = Integer.valueOf(find.getParamValue());
            }
        }
        return days;
    }

    @Override
    @Cacheable(cacheNames = "sysConfig", key = "':userVideoSaveDays'")
    public int getUserVideoSaveDays() {
        int days = 7;
        QueryWrapper<SysConfig> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(SysConfig::getParamKey, SysConfigConstants.USER_VIDEO_SAVE_DAYS);
        SysConfig find = sysConfigMapper.selectOne(queryWrapper);
        if (find != null) {
            if (StrUtil.isNotEmpty(find.getParamValue())) {
                days = Integer.valueOf(find.getParamValue());
            }
        }
        return days;
    }



    @Override
    public String getLiteEnvVersion() {
        String version = "release";
        QueryWrapper<SysConfig> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(SysConfig::getParamKey, SysConfigConstants.LITE_ENV_VERSION);
        SysConfig find = sysConfigMapper.selectOne(queryWrapper);
        if (find != null) {
            if (StrUtil.isNotEmpty(find.getParamValue())) {
                version = find.getParamValue();
            }
        }
        return version;
    }

    @CacheEvict(cacheNames = "sysConfig", allEntries = true)
    @Override
    public int updateValue(String key, String value) {
        QueryWrapper<SysConfig> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(SysConfig::getParamKey, key);
        SysConfig find = sysConfigMapper.selectOne(queryWrapper);
        int i = 0;
        if (find != null) {
            SysConfig update = new SysConfig();
            update.setId(find.getId());
            update.setParamValue(value);
            i = sysConfigMapper.updateById(update);
        } else {
            SysConfig add = new SysConfig();
            add.setParamKey(key);
            add.setParamValue(value);
            i = sysConfigMapper.insert(add);
        }
        return i;
    }

    @Override
    @CacheEvict(cacheNames = "sysConfig", allEntries = true)
    public int create(SysConfig sysConfig) {
        return sysConfigMapper.insert(sysConfig);
    }

    @Override
    @CacheEvict(cacheNames = "sysConfig", allEntries = true)
    public int update(SysConfig sysConfig) {
        return sysConfigMapper.updateById(sysConfig);
    }

    @Override
    @CacheEvict(cacheNames = "sysConfig", allEntries = true)
    public int delete(String id) {
        return sysConfigMapper.deleteById(id);
    }
}
