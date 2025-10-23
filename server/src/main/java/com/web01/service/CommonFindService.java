package com.web01.service;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.web01.entity.User;
import com.web01.vo.SimpleSights;
import com.web01.entity.Brand;
import com.web01.entity.Sights;
import com.web01.entity.VideoTemplate;
import com.web01.mapper.UserMapper;
import com.web01.mapper.BrandMapper;
import com.web01.mapper.MergeVideoMapper;
import com.web01.mapper.SightsMapper;
import com.web01.mapper.VideoTemplateMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Author:hzg 2
 * @Date:Created in 17:48 2023/2/9
 * @Description:
 */
@Service
public class CommonFindService {
    @Autowired
    private MergeVideoMapper mergeVideoMapper;
    @Autowired
    private VideoTemplateMapper videoTemplateMapper;


    @Autowired
    private SightsMapper sightsMapper;

    @Autowired
    private BrandMapper brandMapper;

    @Autowired
    private UserMapper userMapper;

    public List<SimpleSights> getSimleSightsList(Collection<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyList();
        }
        QueryWrapper<Sights> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .select(Sights::getId, Sights::getSightsName, Sights::getCity, Sights::getLatitude, Sights::getLongitude, Sights::getAddress, Sights::getEnableFlag)
                .in(Sights::getId, ids);
        List<Sights> list = sightsMapper.selectList(queryWrapper);
        List<SimpleSights> voList = list.stream().map(p -> {
            SimpleSights vo = BeanUtil.copyProperties(p, SimpleSights.class);
            return vo;
        }).collect(Collectors.toList());
        return voList;
    }

    public List<Sights> findSightsListSingle(Collection<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyList();
        }
        QueryWrapper<Sights> sQueryWrapper = new QueryWrapper<>();
        sQueryWrapper.lambda().select(Sights::getSightsName, Sights::getId)
                .in(Sights::getId, ids);
        List<Sights> subjectList = sightsMapper.selectList(sQueryWrapper);
        return subjectList;
    }

    public List<Brand> findBrandListSingle(Collection<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyList();
        }
        QueryWrapper<Brand> sQueryWrapper = new QueryWrapper<>();
        sQueryWrapper.lambda().select(Brand::getBrandName, Brand::getId)
                .in(Brand::getId, ids);
        List<Brand> subjectList = brandMapper.selectList(sQueryWrapper);
        return subjectList;
    }


    public List<VideoTemplate> findVideoTemplateListSingle(Collection<Long> ids) {
        QueryWrapper<VideoTemplate> tQueryWrapper = new QueryWrapper<>();
        tQueryWrapper.lambda().select(VideoTemplate::getTemplateName, VideoTemplate::getSightsId, VideoTemplate::getBrandId, VideoTemplate::getTemplateType, VideoTemplate::getId
        ,VideoTemplate::getUserVideoCount,VideoTemplate::getSysVideoCount,VideoTemplate::getTimeLineMs,VideoTemplate::getUseCount
        )
                .in(VideoTemplate::getId, ids);
        List<VideoTemplate> list = videoTemplateMapper.selectList(tQueryWrapper);
        return list;
    }
    public List<VideoTemplate> findVideoTemplateList(Collection<Long> ids) {
        QueryWrapper<VideoTemplate> tQueryWrapper = new QueryWrapper<>();
        tQueryWrapper.lambda()
                //排除time_line ,video_params字段
                .select(VideoTemplate.class, info -> !info.getColumn().equals("video_params"))
                .in(VideoTemplate::getId, ids);
        List<VideoTemplate> list = videoTemplateMapper.selectList(tQueryWrapper);
        return list;
    }

    public List<User> findUserListSingle(Collection<Long> ids) {
        QueryWrapper<User> tQueryWrapper = new QueryWrapper<>();
        tQueryWrapper.lambda().select(User::getId, User::getUsername, User::getRole, User::getEmail, User::getCreateTime)
                .in(User::getId, ids);
        List<User> list = userMapper.selectList(tQueryWrapper);
        return list;
    }
}
