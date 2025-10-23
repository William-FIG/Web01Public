package com.web01.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.web01.param.RecommendTemplateListParam;
import com.web01.param.TemplateDetailParam;
import com.web01.param.TemplateListParam;
import com.web01.vo.*;
import com.web01.entity.*;
import com.web01.param.SearchNamesParam;
import com.web01.param.TemplateFindParam;
import com.web01.service.IMergeVideoService;
import com.web01.service.IVideoTemplateService;
import com.web01.mapper.*;
import com.web01.utils.DistanceUtil;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;


/**
 * <p>
 * 视频模版 服务实现类
 * </p>
 *
 * @author hzg
 * @since 2023-02-01
 */
@Service
public class VideoTemplateServiceImpl extends ServiceImpl<VideoTemplateMapper, VideoTemplate> implements IVideoTemplateService {

    @Autowired
    private VideoTemplateMapper videoTemplateMapper;

    @Autowired
    private PreviewVideoMapper previewVideoMapper;

    @Autowired
    private BrandMapper brandMapper;

    @Autowired
    private SightsMapper sightsMapper;

    @Autowired
    private MergeVideoMapper mergeVideoMapper;
    @Autowired
    private MergeVideoInfoMapper mergeVideoInfoMapper;
    @Autowired
    private IMergeVideoService mergeVideoService;

    @Override
    public IPage<VideoTemplate> selectPageVo(Page<VideoTemplate> page, TemplateFindParam videoTemplate) {
        QueryWrapper<VideoTemplate> queryWrapper = new QueryWrapper<>(videoTemplate);

        //排序规则
        if (videoTemplate.getSortType() == TemplateFindParam.ORDER_BY_SORT_ASC) {
            queryWrapper.orderByAsc("sort_index");
            queryWrapper.orderByDesc("id");
        } else {
            queryWrapper.orderByDesc("create_time");
            queryWrapper.orderByDesc("id");
        }

        String sql = "";
        if (StrUtil.isNotEmpty(videoTemplate.getCity()) && StrUtil.isNotEmpty(videoTemplate.getProvince())) {
            sql = "select id from sights where city = '#1' and province = '#2' "
                    .replace("#1", videoTemplate.getCity())
                    .replace("#2", videoTemplate.getProvince())
            ;
        } else if (StrUtil.isNotEmpty(videoTemplate.getCity())) {
            sql = "select id from sights where city = '#1' "
                    .replace("#1", videoTemplate.getCity())

            ;
        } else if (StrUtil.isNotEmpty(videoTemplate.getProvince())) {
            sql = "select id from sights where province = '#2' "
                    .replace("#2", videoTemplate.getProvince())
            ;
        }

        queryWrapper.lambda()
                .like(StrUtil.isNotEmpty(videoTemplate.getTemplateName()), VideoTemplate::getTemplateName, videoTemplate.getTemplateName())
                //有城市
                .inSql(StrUtil.isNotEmpty(sql), VideoTemplate::getSightsId, sql)
        ;

        videoTemplate.setTemplateName(null);

        IPage pageResult = videoTemplateMapper.selectPage(page, queryWrapper);
        List<VideoTemplate> list = pageResult.getRecords();
        if (!list.isEmpty()) {
            Set<Long> ids = list.stream().map(p -> p.getId()).collect(Collectors.toSet());

            QueryWrapper<PreviewVideo> videoQueryWrapper = new QueryWrapper<>();
            videoQueryWrapper.lambda().in(PreviewVideo::getVideoTemplateId, ids)
                    .eq(PreviewVideo::getEnableFlag, 1);

            List<PreviewVideo> previewVideoList = previewVideoMapper.selectList(videoQueryWrapper);

            List<VideoTemplateAdminVo> voList = list.stream().map(p -> {
                VideoTemplateAdminVo vo = BeanUtil.copyProperties(p, VideoTemplateAdminVo.class);
                vo.setPreviewVideoList(previewVideoList.stream().filter(k -> k.getVideoTemplateId().equals(vo.getId())).collect(Collectors.toList()));
                return vo;
            }).collect(Collectors.toList());
            pageResult.setRecords(voList);

        }
        return pageResult;
    }

    @Override
    public IPage selectPageVoApp(Page<VideoTemplate> page, TemplateListParam param) {


        //模版类型
        List<Integer> types = Collections.emptyList();
        if (StrUtil.isNotEmpty(param.getBrandId())) {
            //有品牌id时, 品牌视频排在前面, 景点视频排在后面
            types = Arrays.asList(VideoTemplate.TYPE_BRAND, VideoTemplate.TYPE_SIGHTS);
        } else if (StrUtil.isNotEmpty(param.getSightsId()) || StrUtil.isNotEmpty(param.getCity())) {
            //有城市参数city,返回该城市的景区模版
            //只有景区id ,只返回景区模版
            types = Arrays.asList(VideoTemplate.TYPE_SIGHTS);
        } else {
            //没有景区id ,返回所有类型的模版（包括景点、品牌、广告）
            types = Arrays.asList(VideoTemplate.TYPE_SIGHTS, VideoTemplate.TYPE_BRAND, VideoTemplate.TYPE_AD);
        }

        String sql = "";
        if (StrUtil.isNotEmpty(param.getCity())) {
            sql = "select id from sights where city = '#1'".replace("#1", param.getCity());
        }
        QueryWrapper<VideoTemplate> queryWrapper = new QueryWrapper<>();
        List<Integer> finalTypes1 = types;
        String finalSql1 = sql;
        
        // 简化查询条件，只保留基本筛选
        queryWrapper.lambda()
                //排除time_line ,video_params字段
                .select(VideoTemplate.class, info -> !info.getColumn().equals("time_line") && !info.getColumn().equals("video_params"))
                .eq(VideoTemplate::getEnableFlag, 1)  //已启用
                .eq(VideoTemplate::getDelFlag, 0)     //未删除
                //暂时注释掉所有复杂筛选，只查询所有启用的模板
                //.and(wrapper -> {
                //    //返回公共模版
                //    if (param.getNeedPublic()){
                //        wrapper.eq(VideoTemplate::getPublicFlag, 1);
                //    }
                //
                //    //或者返回符合筛选条件的模版
                //    wrapper.or(wrap2 -> {
                //        //有品牌id
                //        wrap2.and(StrUtil.isNotEmpty(param.getBrandId()), wrap -> {
                //            //满足品牌id  或 景区id
                //            wrap.eq(VideoTemplate::getBrandId, param.getBrandId())
                //                    .or().eq(StrUtil.isNotEmpty(param.getSightsId()), VideoTemplate::getSightsId, param.getSightsId());
                //        })
                //                // 只有景区id
                //                .eq(StrUtil.isEmpty(param.getBrandId()) && StrUtil.isNotEmpty(param.getSightsId()), VideoTemplate::getSightsId, param.getSightsId())
                //                //有城市
                //                .inSql(StrUtil.isNotEmpty(param.getCity()), VideoTemplate::getSightsId, finalSql1)
                //                .in(VideoTemplate::getTemplateType, finalTypes1);
                //    });
                //})
                //筛选 有预览视频的模版（暂时注释掉，让没有预览视频的模板也能显示）
                //.inSql(VideoTemplate::getId, "select distinct video_template_id from preview_video where enable_flag =1")
                //暂时注释掉推荐筛选，看看是否是这个问题
                //.eq(param.getNeedRecommend(), VideoTemplate::getRecommendFlag, true) //筛选推荐数据

        ;

        queryWrapper.orderByAsc("(public_flag = 1)"); //公共模版排在最后
        queryWrapper.orderByDesc("brand_id");
        queryWrapper.orderByAsc("sort_index");
        queryWrapper.orderByDesc("id");

        System.out.println("查询参数 - needRecommend: " + param.getNeedRecommend() + ", needPublic: " + param.getNeedPublic());
        System.out.println("查询条件SQL: " + queryWrapper.getSqlSegment());
        System.out.println("查询参数: " + queryWrapper.getParamNameValuePairs());

        IPage pageResult = videoTemplateMapper.selectPage(page, queryWrapper);
        List<VideoTemplate> list = pageResult.getRecords();
        System.out.println("查询到的模板数量: " + list.size());
        System.out.println("分页信息 - 总数: " + pageResult.getTotal() + ", 当前页: " + pageResult.getCurrent() + ", 页大小: " + pageResult.getSize());
        System.out.println("模板ID列表: " + list.stream().map(p -> p.getId()).collect(Collectors.toList()));
        
        if (!list.isEmpty()) {
            List<Long> ids = list.stream().map(p -> p.getId()).collect(Collectors.toList());
            
            // 测试查询
            List<Long> testResult = videoTemplateMapper.testQuery();
            System.out.println("测试查询结果: " + testResult);
            
            // 1个模板随机取1个视频
            List<Long> previewIds = videoTemplateMapper.getPreviewListFormTemplate(ids);
            System.out.println("查询到的预览视频ID数量: " + previewIds.size());
            System.out.println("预览视频ID列表: " + previewIds);
            
            //预览视频
            List<PreviewVideo> previewVideoList = Collections.emptyList();
            if (!previewIds.isEmpty()) {
                previewVideoList = previewVideoMapper.selectBatchIds(previewIds);
                System.out.println("查询到的预览视频数量: " + previewVideoList.size());
            }
            List<VideoTemplateAppVo> voList = this.commonCovertVo(list, previewVideoList, param.getCoordinate());
            System.out.println("转换后的VO数量: " + voList.size());

            pageResult.setRecords(voList);
        }
        return pageResult;
    }

    @Override
    public SuperSpeedResultVo getSuperSpeedResult(TemplateListParam param) {
        Page<VideoTemplate> page = new Page<>();
        page.setSize(1000);
        page.setCurrent(1);
        IPage pageResult = this.selectPageVoApp(page, param);

        List<VideoTemplateAppVo> list = pageResult.getRecords();
        List<VideoTemplateAppVo> landscapeList = list.stream().filter(p -> p.getVerticalType() == 0).collect(Collectors.toList());
        List<VideoTemplateAppVo> portraitList = list.stream().filter(p -> p.getVerticalType() == 1).collect(Collectors.toList());
        SuperSpeedResultVo resultVo = new SuperSpeedResultVo();
        resultVo.setLandscapeList(landscapeList);
        resultVo.setPortraitList(portraitList);
        return resultVo;

    }

    @Override
    public List<VideoTemplateAppVo> getTemplateListByRecommend(RecommendTemplateListParam param) {
        Page<VideoTemplate> page = new Page<>();
        page.setSize(1000);
        page.setCurrent(1);

        TemplateListParam tempParam = BeanUtil.copyProperties(param, TemplateListParam.class);
        //推荐视频由后台进行设置推荐，如该城市没有设置推荐就使用该城市的所有视频进行随机。
        //筛选推荐的数据
        tempParam.setNeedRecommend(true);
        tempParam.setNeedPublic(false);
        IPage pageResult = this.selectPageVoApp(page, tempParam);
        List<VideoTemplateAppVo> list = pageResult.getRecords();

        if (list.isEmpty()) {
            //如该城市没有设置推荐就使用该城市的所有视频进行随机。
            TemplateListParam temp2Param = BeanUtil.copyProperties(param, TemplateListParam.class);
            temp2Param.setSightsId(null);
            temp2Param.setNeedRecommend(false);
            temp2Param.setNeedPublic(false);
            pageResult = this.selectPageVoApp(page, temp2Param);
            list = pageResult.getRecords();
        }


        //随机排序
        Collections.shuffle(list);

        return list;
    }

    /**
     * 组装
     *
     * @param list
     * @param previewVideoList
     * @param coordinate       用户定位的经纬度
     * @return
     */
    private List<VideoTemplateAppVo> commonCovertVo(List<VideoTemplate> list, List<PreviewVideo> previewVideoList, String coordinate) {
        Set<Long> sightsIds = list.stream().filter(p -> p.getSightsId() != null).map(p -> p.getSightsId()).collect(Collectors.toSet());
        List<Sights> sightsList = Collections.emptyList();
        if (!sightsIds.isEmpty()) {
            QueryWrapper<Sights> sightsQueryWrapper = new QueryWrapper<>();
            sightsQueryWrapper.lambda().select(Sights::getId, Sights::getSightsName, Sights::getCity, Sights::getAddress, Sights::getLatitude, Sights::getLongitude)
                    .in(Sights::getId, sightsIds);
            sightsList = sightsMapper.selectList(sightsQueryWrapper);
        }

        List<Brand> brandList = Collections.emptyList();
        Set<Long> brandIds = list.stream().filter(p -> p.getBrandId() != null).map(p -> p.getBrandId()).collect(Collectors.toSet());
        if (!brandIds.isEmpty()) {
            QueryWrapper<Brand> brandQueryWrapper = new QueryWrapper<>();
            brandQueryWrapper.lambda().select(Brand::getId, Brand::getBrandName)
                    .in(Brand::getId, brandIds);
            brandList = brandMapper.selectList(brandQueryWrapper);
        }

        //是否需要计算距离
        boolean needDistance = false;
        //用户纬度
        String lat = "";
        //用户经度
        String lon = "";
        if (StrUtil.isNotEmpty(coordinate)) {
            String[] arr = coordinate.split(",");
            if (arr.length == 2) {
                lat = arr[0];
                lon = arr[1];
                needDistance = true;
            }

        }
        String finalLat = lat;
        String finalLon = lon;
        boolean finalNeedDistance = needDistance;

        //组装
        List<Brand> finalBrandList = brandList;
        List<Sights> finalSightsList = sightsList;
        List<PreviewVideo> finalPreviewVideoList = previewVideoList;

        List<VideoTemplateAppVo> voList = list.stream().map(p -> {
            VideoTemplateAppVo vo = BeanUtil.copyProperties(p, VideoTemplateAppVo.class);

            PreviewVideo previewVideo = finalPreviewVideoList.stream().filter(k -> k.getVideoTemplateId().equals(vo.getId())).findFirst().orElse(null);
            Brand brand = finalBrandList.stream().filter(k -> k.getId().equals(vo.getBrandId())).findFirst().orElse(null);
            Sights sights = finalSightsList.stream().filter(k -> k.getId().equals(vo.getSightsId())).findFirst().orElse(null);
            if (previewVideo != null) {
                vo.setPreviewName(previewVideo.getPreviewName());
                vo.setPreviewVideoId(previewVideo.getId());
                vo.setPreviewVideoUrl(previewVideo.getVideoUrl());
                vo.setPreviewVideoCover(previewVideo.getVideoCover());
                vo.setViewCount(previewVideo.getViewCount());
            }

            if (brand != null) {
                vo.setBrandName(brand.getBrandName());
            }

            if (sights != null) {
                vo.setSightsName(sights.getSightsName());
                vo.setCity(sights.getCity());
                vo.setSightsAddress(sights.getAddress());
                vo.setSightsLatitude(sights.getLatitude());
                vo.setSightsLongitude(sights.getLongitude());

                //计算距离
                if (finalNeedDistance) {
                    vo.setDistance(DistanceUtil.getDistanceMeter(finalLon, finalLat, vo.getSightsLongitude(), vo.getSightsLatitude()));
                }

            }

            return vo;
        }).collect(Collectors.toList());

        return voList;
    }

    @Override
    public VideoTemplateAppVo getDetailApp(TemplateDetailParam param) {
        QueryWrapper<VideoTemplate> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                //排除time_line ,video_params字段
                .select(VideoTemplate.class, info -> !info.getColumn().equals("video_params"))
                .eq(VideoTemplate::getId, param.getId());
        VideoTemplate template = videoTemplateMapper.selectOne(queryWrapper);


        PreviewVideo previewVideo = previewVideoMapper.selectById(param.getPreviewVideoId());
        if (template != null && previewVideo != null) {
            List<VideoTemplateAppVo> voList = this.commonCovertVo(Collections.singletonList(template), Collections.singletonList(previewVideo), param.getCoordinate());
            VideoTemplateAppVo vo = voList.get(0);
            List<TimeLineData> timelineList = JSON.parseArray(template.getTimeLine(), TimeLineData.class);
            List<TimeLineData> userVideoList = timelineList.stream().filter(p -> p.getVideoType() == 1).collect(Collectors.toList());
            vo.setUserTimeLines(userVideoList);
            return vo;
        } else {
            return null;
        }
    }

    @Override
    public VideoTemplate selectOne(VideoTemplate videoTemplate) {
        QueryWrapper<VideoTemplate> queryWrapper = new QueryWrapper<>(videoTemplate);
        return videoTemplateMapper.selectOne(queryWrapper);
    }

    @Override
    public int create(VideoTemplate videoTemplate) {
        // 如果没有提供time_line数据，设置默认的时间线数据
        if (StrUtil.isEmpty(videoTemplate.getTimeLine())) {
            List<TimeLineData> defaultTimeLine = new ArrayList<>();
            
            // 添加一个默认的镜头数据
            TimeLineData timeLineData = new TimeLineData();
            timeLineData.setIndex(0);
            timeLineData.setTimeLength(5.0f); // 5秒
            timeLineData.setVolume(1.0f); // 100%音量
            timeLineData.setVideoType(0); // 素材视频
            timeLineData.setMaterialType(""); // 不设置标签过滤，使用所有可用素材
            timeLineData.setTips("");
            
            defaultTimeLine.add(timeLineData);
            
            // 转换为JSON字符串
            String timeLineJson = JSON.toJSONString(defaultTimeLine);
            videoTemplate.setTimeLine(timeLineJson);
        }
        
        // 验证和修复video_params中的AdaptMode值
        if (StrUtil.isNotEmpty(videoTemplate.getVideoParams())) {
            try {
                VideoParamsData videoParamsData = JSON.parseObject(videoTemplate.getVideoParams(), VideoParamsData.class);
                if (videoParamsData != null && videoParamsData.getAdaptMode() != null) {
                    String adaptMode = videoParamsData.getAdaptMode();
                    if (!adaptMode.equals("Contain") && !adaptMode.equals("Cover") && !adaptMode.equals("Fill")) {
                        log.warn("检测到无效的AdaptMode值: {}, 自动修正为Contain");
                        videoParamsData.setAdaptMode("Contain");
                        videoTemplate.setVideoParams(JSON.toJSONString(videoParamsData));
                    }
                }
            } catch (Exception e) {
                log.error("解析video_params失败，使用默认值", e);
                VideoParamsData defaultParams = new VideoParamsData();
                videoTemplate.setVideoParams(JSON.toJSONString(defaultParams));
            }
        }
        
        // 设置默认值
        if (videoTemplate.getTimeLineMs() == null) {
            videoTemplate.setTimeLineMs(0);
        }
        if (videoTemplate.getUserVideoCount() == null) {
            videoTemplate.setUserVideoCount(1);
        }
        if (videoTemplate.getSysVideoCount() == null) {
            videoTemplate.setSysVideoCount(0);
        }
        if (videoTemplate.getSortIndex() == null) {
            videoTemplate.setSortIndex(0);
        }
        if (videoTemplate.getAdvancedType() == null) {
            videoTemplate.setAdvancedType(1);
        }
        if (videoTemplate.getRecommendFlag() == null) {
            videoTemplate.setRecommendFlag(true);
        }
        if (videoTemplate.getPublicFlag() == null) {
            videoTemplate.setPublicFlag(true);
        }
        if (videoTemplate.getEnableFlag() == null) {
            videoTemplate.setEnableFlag(true);
        }
        if (videoTemplate.getMovieEffectFlag() == null) {
            videoTemplate.setMovieEffectFlag(false);
        }
        
        return videoTemplateMapper.insert(videoTemplate);
    }

    @Override
    public int update(VideoTemplate videoTemplate) {
        // 验证和修复video_params中的AdaptMode值
        if (StrUtil.isNotEmpty(videoTemplate.getVideoParams())) {
            try {
                VideoParamsData videoParamsData = JSON.parseObject(videoTemplate.getVideoParams(), VideoParamsData.class);
                if (videoParamsData != null && videoParamsData.getAdaptMode() != null) {
                    String adaptMode = videoParamsData.getAdaptMode();
                    if (!adaptMode.equals("Contain") && !adaptMode.equals("Cover") && !adaptMode.equals("Fill")) {
                        log.warn("检测到无效的AdaptMode值: {}, 自动修正为Contain");
                        videoParamsData.setAdaptMode("Contain");
                        videoTemplate.setVideoParams(JSON.toJSONString(videoParamsData));
                    }
                }
            } catch (Exception e) {
                log.error("解析video_params失败，使用默认值", e);
                VideoParamsData defaultParams = new VideoParamsData();
                videoTemplate.setVideoParams(JSON.toJSONString(defaultParams));
            }
        }
        return videoTemplateMapper.updateById(videoTemplate);
    }

    @Override
    @Transactional
    public int delete(String id) {
        return videoTemplateMapper.deleteById(id);
    }

    @Override
    @Transactional
    public int forceDelete(String id) {

        //删除模版相关的合成视频
        //查找相关的合成视频,合成视频信息
        QueryWrapper<MergeVideo> mergeVideoQueryWrapper = new QueryWrapper<>();
        mergeVideoQueryWrapper.lambda()
                .select(MergeVideo::getId, MergeVideo::getCreateTime)
                .eq(MergeVideo::getDelFlag, 0)
                .eq(MergeVideo::getVideoTemplateId, id)
                .orderByDesc(MergeVideo::getCreateTime);
        List<MergeVideo> mergeVideoList = mergeVideoService.list(mergeVideoQueryWrapper);
        //让未过期的记录 过期 并删除vod的文件
        if (CollectionUtil.isNotEmpty(mergeVideoList)) {
            mergeVideoService.handleExpireMergeRecord(mergeVideoList);
        }

        //删除合成视频信息, 合成视频记录
        QueryWrapper<MergeVideo> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(MergeVideo::getVideoTemplateId, id)
                .select(MergeVideo::getId, MergeVideo::getUserId, MergeVideo::getVideoTemplateId);
        List<Long> mergeVideoIds = mergeVideoMapper.selectList(queryWrapper).stream().map(p -> p.getId()).collect(Collectors.toList());
        if (!mergeVideoIds.isEmpty()) {
            UpdateWrapper<MergeVideoInfo> videoInfoUpdateWrapper = new UpdateWrapper<>();
            videoInfoUpdateWrapper.lambda().in(MergeVideoInfo::getMergeVideoId, mergeVideoIds);
            mergeVideoInfoMapper.delete(videoInfoUpdateWrapper);
            mergeVideoMapper.deleteBatchIds(mergeVideoIds);
        }


        //删除预览视频
        QueryWrapper<PreviewVideo> previewVideoQueryWrapper = new QueryWrapper<>();
        previewVideoQueryWrapper.lambda().eq(PreviewVideo::getVideoTemplateId, id);
        List<PreviewVideo> previewVideoList = previewVideoMapper.selectList(previewVideoQueryWrapper);
        if (!previewVideoList.isEmpty()) {
            List<String> vodIds = previewVideoList.stream().map(p -> p.getVideoId()).collect(Collectors.toList());
            List<Long> ids = previewVideoList.stream().map(p -> p.getId()).collect(Collectors.toList());
            //删除预览视频
            previewVideoMapper.deleteBatchIds(ids);

            //删除vod上视频
            mergeVideoService.deleteVodVideo(vodIds);
        }

        //最后删除模版
        int i = videoTemplateMapper.deleteById(id);

        return i;

    }

    @Override
    public List<Long> getPreviewListFormTemplate(List<Long> templateIds) {
        return videoTemplateMapper.getPreviewListFormTemplate(templateIds);
    }

    @Override
    public String searchNames(SearchNamesParam param) {

        if (StrUtil.isEmpty(param.getSearchNames())) {
            return "";
        }
        QueryWrapper<VideoTemplate> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .select(VideoTemplate::getTemplateName)
                .in(VideoTemplate::getTemplateName, param.getSearchNames().split(","));

        List<VideoTemplate> list = videoTemplateMapper.selectList(queryWrapper);

        return list.stream().map(p -> p.getTemplateName()).collect(Collectors.joining(","));

    }

    @Override
    @Transactional
    public int batchCreate(List<VideoTemplate> list) {
        //模版的导入数量不会很大,直接使用默认的saveBatch
        boolean ok = this.saveBatch(list);
        return ok ? 1 : 0;
    }

}
