package com.web01.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.aliyun.ice20201109.models.SubmitMediaProducingJobResponse;
import com.aliyuncs.vod.model.v20170321.ProduceEditingProjectVideoResponse;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.web01.service.ISysConfigService;
import com.web01.entity.User;
import com.web01.param.BatchDeleteParam;
import com.web01.param.CityFootprintParam;
import com.web01.param.MergeVideoFindParam;
import com.web01.param.MergeVideoParam;
import com.web01.vo.*;
import com.web01.entity.*;
import com.web01.vo.MaterialVideoVo;
import com.web01.vo.MergeVideoVo;
import com.web01.entity.VideoEventPublisher;
import com.web01.service.CommonFindService;
import com.web01.service.IMergeVideoService;
import com.web01.service.IStatisticsService;
import com.web01.mapper.*;
import com.web01.utils.MergeVideoUtils;
import com.web01.utils.VodUtil;
import com.web01.common.IceMergeInfo;
import com.web01.task.MergeJob;
import com.web01.security.RedisKey;
import com.web01.common.VideoCallBackEnum;
import com.web01.exception.AppRunTimeException;
import com.web01.utils.RedisUtil;
import com.web01.utils.SnowFlakeUtil;
import com.web01.utils.SimpleIdGenerator;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;


/**
 * <p>
 * 合成视频 服务实现类
 * </p>
 *
 * @author hzg
 * @since 2023-02-01
 */
@Service
@Log4j2
public class MergeVideoServiceImpl extends ServiceImpl<MergeVideoMapper, MergeVideo> implements IMergeVideoService {

    @Autowired
    public ISysConfigService sysConfigService;

    @Autowired
    private MergeVideoMapper mergeVideoMapper;
    @Autowired
    private SourceVideoMapper sourceVideoMapper;
    @Autowired
    private MaterialVideoMapper materialVideoMapper;

    @Autowired
    private MergeVideoInfoMapper mergeVideoInfoMapper;

    @Autowired
    private TagMaterialMapper tagMaterialMapper;


    @Autowired
    private PreviewVideoMapper previewVideoMapper;


    @Autowired
    private VideoTemplateMapper videoTemplateMapper;

    @Autowired
    private SightsMapper sightsMapper;


    @Autowired
    private IStatisticsService statisticsService;

    @Autowired
    private CommonFindService commonFindService;

    @Autowired
    private VideoEventPublisher videoEventPublisher;


    @Override
    public IPage<MergeVideo> selectPageVo(Page<MergeVideo> page, MergeVideoVo mergeVideo) {
        QueryWrapper<MergeVideo> queryWrapper = new QueryWrapper<>(mergeVideo);
        queryWrapper.orderByDesc("create_time");
        queryWrapper.lambda()
                .like(StrUtil.isNotEmpty(mergeVideo.getPlatformOpenid()), MergeVideo::getPlatformOpenid, mergeVideo.getPlatformOpenid())
                .select(MergeVideo.class, info -> !info.getColumn().equals("merge_data"));

        mergeVideo.setPlatformOpenid(null);
        boolean needFindUser = false;
        String findUserSql = "select distinct id from user where 1=1";
        if (mergeVideo.getUserId() != null) {
            findUserSql += " and id=" + mergeVideo.getUserId();
            needFindUser = true;
        }
        if (StrUtil.isNotEmpty(mergeVideo.getUserNo())) {
            findUserSql += " and user_no like '%" + mergeVideo.getUserNo() + "%'";
            needFindUser = true;
        }
        if (StrUtil.isNotEmpty(mergeVideo.getUserPhone())) {
            findUserSql += " and phone like '%" + mergeVideo.getUserPhone() + "%'";
            needFindUser = true;
        }
        if (StrUtil.isNotEmpty(mergeVideo.getUserName())) {
            findUserSql += " and user_name like '%" + mergeVideo.getUserName() + "%'";
            needFindUser = true;
        }
        if (needFindUser) {
            queryWrapper.inSql("user_id", findUserSql);
        }
        IPage pageResult = mergeVideoMapper.selectPage(page, queryWrapper);

        List<MergeVideo> list = pageResult.getRecords();
        if (!list.isEmpty()) {
            List<MergeVideoVo> voList = covertVoList(list);
            pageResult.setRecords(voList);
        }

        return pageResult;
    }

    @Override
    public IPage selectPageVoApp(Page<MergeVideo> page, MergeVideoFindParam mergeVideo) {
        QueryWrapper<MergeVideo> queryWrapper = new QueryWrapper<>();
        if ("asc".equals(mergeVideo.getTimeOrder())) {
            queryWrapper.orderByAsc("create_time");
        } else {
            queryWrapper.orderByDesc("create_time");
        }
        queryWrapper.lambda().select(MergeVideo.class, info -> !info.getColumn().equals("merge_data"));
        //查找合成成功的记录
        queryWrapper.lambda()
                .eq(MergeVideo::getEnableFlag, 1)
                .eq(MergeVideo::getDelFlag, 0)
                .eq(MergeVideo::getUserId, mergeVideo.getUserId())
                .eq(mergeVideo.getVideoTemplateId() != null, MergeVideo::getVideoTemplateId, mergeVideo.getVideoTemplateId())
                .eq(mergeVideo.getSightsId() != null, MergeVideo::getSightsId, mergeVideo.getSightsId())
                .eq(mergeVideo.getBrandId() != null, MergeVideo::getBrandId, mergeVideo.getBrandId())
                .eq(mergeVideo.getMergeStatus() != null, MergeVideo::getMergeStatus, mergeVideo.getMergeStatus())
                .eq(StrUtil.isNotEmpty(mergeVideo.getPlatformOpenid()), MergeVideo::getPlatformOpenid, mergeVideo.getPlatformOpenid())
        ;

        //描点
        if (mergeVideo.getAnchorId() != null) {
            queryWrapper.lambda()
                    .gt(MergeVideo::getId, mergeVideo.getAnchorId());
        }

        IPage pageResult = mergeVideoMapper.selectPage(page, queryWrapper);

        List<MergeVideo> list = pageResult.getRecords();
        if (!list.isEmpty()) {
            List<AppMergeVideoVo> voList = covertAppVoList(list);
            pageResult.setRecords(voList);
        }
        return pageResult;
    }

    /**
     * 数据组装
     *
     * @param list
     * @return
     */
    private List<MergeVideoVo> covertVoList(List<MergeVideo> list) {
        if (list.isEmpty()) {
            return Collections.emptyList();
        }
        Set<Long> videoTemplateIds = list.stream().map(p -> p.getVideoTemplateId()).collect(Collectors.toSet());
        List<VideoTemplate> videoTemplateList = commonFindService.findVideoTemplateListSingle(videoTemplateIds);

        Set<Long> sightsIds = list.stream().filter(p -> p.getSightsId() != null).map(p -> p.getSightsId()).collect(Collectors.toSet());
        Set<Long> brandIds = list.stream().filter(p -> p.getBrandId() != null).map(p -> p.getBrandId()).collect(Collectors.toSet());

        List<Sights> sightsList = commonFindService.findSightsListSingle(sightsIds);
        List<Brand> brandList = commonFindService.findBrandListSingle(brandIds);

        Set<Long> userIds = list.stream().map(p -> p.getUserId()).collect(Collectors.toSet());
        List<User> userList = commonFindService.findUserListSingle(userIds);

        List<Long> mergeIds = list.stream().map(p -> p.getId()).collect(Collectors.toList());

        QueryWrapper<MergeVideoInfo> mergeVideoInfoQueryWrapper = new QueryWrapper<>();
        mergeVideoInfoQueryWrapper.lambda().in(MergeVideoInfo::getMergeVideoId, mergeIds);
        List<MergeVideoInfo> videoInfoList = mergeVideoInfoMapper.selectList(mergeVideoInfoQueryWrapper);

        List<MergeVideoVo> voList = list.stream().map(p -> {
            MergeVideoVo vo = BeanUtil.copyProperties(p, MergeVideoVo.class);
            VideoTemplate videoTemplate = videoTemplateList.stream().filter(v -> v.getId().equals(p.getVideoTemplateId())).findFirst().orElse(null);
            if (videoTemplate != null) {
                vo.setTemplateName(videoTemplate.getTemplateName());
                vo.setTemplateType(videoTemplate.getTemplateType());
            }
            Sights sights = sightsList.stream().filter(v -> v.getId().equals(p.getSightsId())).findFirst().orElse(null);

            if (sights != null) {
                vo.setSightsName(sights.getSightsName());
            }


            Brand brand = brandList.stream().filter(v -> v.getId().equals(p.getBrandId())).findFirst().orElse(null);

            if (brand != null) {
                vo.setBrandName(brand.getBrandName());
            }


            User user = userList.stream().filter(v -> v.getId().equals(p.getUserId())).findFirst().orElse(null);


            if (user != null) {
                vo.setUserNo(String.valueOf(user.getId()));
                vo.setUserPhone(user.getEmail());
                vo.setUserNickName(user.getUsername());
            }

            List<MergeVideoInfo> videoInfos = videoInfoList.stream().filter(v -> v.getMergeVideoId().equals(p.getId())).sorted(Comparator.comparing(MergeVideoInfo::getType)).collect(Collectors.toList());
            vo.setMergeVideoInfoList(videoInfos);

            return vo;
        }).collect(Collectors.toList());

        return voList;
    }

    /**
     * 数据组装
     *
     * @param list
     * @return
     */
    private List<AppMergeVideoVo> covertAppVoList(List<MergeVideo> list) {
        if (list.isEmpty()) {
            return Collections.emptyList();
        }
        Set<Long> videoTemplateIds = list.stream().map(p -> p.getVideoTemplateId()).collect(Collectors.toSet());
        List<VideoTemplate> videoTemplateList = commonFindService.findVideoTemplateList(videoTemplateIds);


        Set<Long> sightsIds = list.stream().filter(p -> p.getSightsId() != null).map(p -> p.getSightsId()).collect(Collectors.toSet());
        Set<Long> brandIds = list.stream().filter(p -> p.getBrandId() != null).map(p -> p.getBrandId()).collect(Collectors.toSet());

        List<Sights> sightsList = commonFindService.findSightsListSingle(sightsIds);
        List<Brand> brandList = commonFindService.findBrandListSingle(brandIds);

//        Set<Long> subjectIds = list.stream().map(p -> p.getSightsId()).collect(Collectors.toSet());
//        List<Subject> subjectList = commonFindService.findSubjectListSingle(subjectIds);

        List<Long> mergeIds = list.stream().map(p -> p.getId()).collect(Collectors.toList());

        QueryWrapper<MergeVideoInfo> mergeVideoInfoQueryWrapper = new QueryWrapper<>();
        mergeVideoInfoQueryWrapper.lambda()
                .in(MergeVideoInfo::getMergeVideoId, mergeIds)
                .orderByDesc(MergeVideoInfo::getUpdateTime); // 按更新时间倒序，确保获取最新数据
        List<MergeVideoInfo> videoInfoList = mergeVideoInfoMapper.selectList(mergeVideoInfoQueryWrapper);

//        QueryWrapper<VideoOrder> orderQueryWrapper = new QueryWrapper<>();
//        orderQueryWrapper.lambda()
//                .in(VideoOrder::getMergeVideoId, mergeIds)
//                .eq(VideoOrder::getStatus, 1)
//        ;
//        List<VideoOrder> videoOrderList = videoOrderMapper.selectList(orderQueryWrapper);
//        Map<Long, VideoOrder> videoOrderMap = videoOrderList.stream().collect(Collectors.toMap(VideoOrder::getMergeVideoId, p -> p));

        //查找 预览视频  的数据
        Map<Long, String> previewVideoNameMap = Collections.emptyMap();
        List<Long> previewIds = list.stream().filter(p -> p.getPreviewVideoId() != null).map(p -> p.getPreviewVideoId()).distinct().collect(Collectors.toList());
        if (!previewIds.isEmpty()) {
            QueryWrapper<PreviewVideo> previewVideoQueryWrapper = new QueryWrapper<>();
            previewVideoQueryWrapper.lambda()
                    .select(PreviewVideo::getId, PreviewVideo::getPreviewName)
                    .in(PreviewVideo::getId, previewIds);

            List<PreviewVideo> previewVideoList = previewVideoMapper.selectList(previewVideoQueryWrapper);
            previewVideoNameMap = previewVideoList.stream().collect(Collectors.toMap(PreviewVideo::getId, p -> p.getPreviewName()));
        }


        Map<Long, String> finalPreviewVideoNameMap = previewVideoNameMap;


        //合成视频保存时间
        int saveDays = sysConfigService.getVideoSaveDays();

        List<AppMergeVideoVo> voList = list.stream().map(p -> {
            AppMergeVideoVo vo = BeanUtil.copyProperties(p, AppMergeVideoVo.class);
            VideoTemplate videoTemplate = videoTemplateList.stream().filter(v -> v.getId().equals(p.getVideoTemplateId())).findFirst().orElse(null);
//            vo.setVideoTemplate(videoTemplate);

            if (videoTemplate != null) {
                vo.setTemplateName(videoTemplate.getTemplateName());
                vo.setTemplateType(videoTemplate.getTemplateType());

                VideoTemplateAppVo templateAppVo = BeanUtil.copyProperties(videoTemplate, VideoTemplateAppVo.class);
                List<TimeLineData> timelineList = JSON.parseArray(videoTemplate.getTimeLine(), TimeLineData.class);
                List<TimeLineData> userVideoList = timelineList.stream().filter(k -> k.getVideoType() == 1).collect(Collectors.toList());
                templateAppVo.setUserTimeLines(userVideoList);

                vo.setVideoTemplate(templateAppVo);
            }
            Sights sights = sightsList.stream().filter(v -> v.getId().equals(p.getSightsId())).findFirst().orElse(null);
            if (sights != null) {
                vo.setSightsName(sights.getSightsName());
            }

            Brand brand = brandList.stream().filter(v -> v.getId().equals(p.getBrandId())).findFirst().orElse(null);
            if (brand != null) {
                vo.setBrandName(brand.getBrandName());
            }


            List<MergeVideoInfo> videoInfos = videoInfoList.stream().filter(v -> v.getMergeVideoId().equals(p.getId())).sorted(Comparator.comparing(MergeVideoInfo::getType)).collect(Collectors.toList());
            
            // 添加调试日志
            if (!videoInfos.isEmpty()) {
                log.info("合成视频ID: {}, 找到 {} 个视频信息", p.getId(), videoInfos.size());
                for (MergeVideoInfo info : videoInfos) {
                    log.info("视频信息 - ID: {}, Type: {}, IceMediaId: {}, VideoUrl: {}, MergeStatus: {}, UpdateTime: {}", 
                        info.getId(), info.getType(), info.getIceMediaId(), info.getVideoUrl(), 
                        info.getMergeStatus(), info.getUpdateTime());
                }
            } else {
                log.warn("合成视频ID: {}, 未找到视频信息", p.getId());
            }
            
            vo.setMergeVideoInfoList(videoInfos);

            //预览视频名称
            vo.setPreviewName(finalPreviewVideoNameMap.get(vo.getPreviewVideoId()));

            //设置过期时间
            vo.setExpireTime(LocalDateTimeUtil.beginOfDay(vo.getCreateTime().plusDays(saveDays)));

            return vo;
        }).collect(Collectors.toList());

        return voList;
    }


    /**
     * 获取 可显示的合成记录 包含的所有景点
     *
     * @param userId
     */
//    @Cacheable(cacheNames = "mergeVideo", key = "':mergeSights-'+#userId", unless = "#result==null or #result.size()==0")
    @Override
    public List<SimpleSights> getMergeSights(Long userId) {
        QueryWrapper<MergeVideo> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .select(MergeVideo::getSightsId)
                .eq(MergeVideo::getDelFlag, 0)
                .eq(MergeVideo::getEnableFlag, 1)
                .eq(MergeVideo::getUserId, userId)
                .eq(MergeVideo::getMergeStatus, 1)
                .isNotNull(MergeVideo::getSightsId)
                .groupBy(MergeVideo::getSightsId)
        ;
        List<MergeVideo> list = mergeVideoMapper.selectList(queryWrapper);
        Set<Long> sightsIds = list.stream().filter(p -> p.getSightsId() != null).map(p -> p.getSightsId()).collect(Collectors.toSet());

        return commonFindService.getSimleSightsList(sightsIds);

    }

    @Override
    public MergeVideo selectOne(MergeVideo mergeVideo) {
        QueryWrapper<MergeVideo> queryWrapper = new QueryWrapper<>(mergeVideo);
        return mergeVideoMapper.selectOne(queryWrapper);
    }

    @Override
    public AppMergeVideoVo selectOneApp(MergeVideo mergeVideo) {
        QueryWrapper<MergeVideo> queryWrapper = new QueryWrapper<>(mergeVideo);
        queryWrapper.lambda()
                .select(MergeVideo.class, info -> !info.getColumn().equals("merge_data"))
                .orderByDesc(MergeVideo::getUpdateTime); // 按更新时间倒序，确保获取最新数据
        MergeVideo find = mergeVideoMapper.selectOne(queryWrapper);
        if (find == null) {
            return null;
        }
        AppMergeVideoVo vo = covertAppVoList(Arrays.asList(find)).get(0);
        return vo;
    }

    @Override
    public int create(MergeVideo mergeVideo) {
        return mergeVideoMapper.insert(mergeVideo);
    }

    @Override
    public int update(MergeVideo mergeVideo) {
        return mergeVideoMapper.updateById(mergeVideo);
    }

    @Override
    public int updateApp(MergeVideo mergeVideo) {
        QueryWrapper<MergeVideo> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(MergeVideo::getId, mergeVideo.getId())
                .eq(MergeVideo::getUserId, mergeVideo.getUserId());

        int count = Integer.parseInt(String.valueOf(mergeVideoMapper.selectCount(queryWrapper)));
        if (count == 0) {
            throw new AppRunTimeException("找不到数据");
        }
        return mergeVideoMapper.updateById(mergeVideo);
    }

    @Override
    public int delete(String id) {
        return mergeVideoMapper.deleteById(id);
    }


    @Override
    @Transactional
    public int mergeVideo(MergeVideoParam param) throws Exception {
        VideoTemplate videoTemplate = videoTemplateMapper.selectById(param.getVideoTemplateId());

        QueryWrapper<SourceVideo> sourceVideoQueryWrapper = new QueryWrapper<>();
        sourceVideoQueryWrapper.lambda().in(SourceVideo::getVideoId, param.getUserVideoIdList());
        List<SourceVideo> sourceVideoList = sourceVideoMapper.selectList(sourceVideoQueryWrapper);

        if (sourceVideoList.size() != videoTemplate.getUserVideoCount()) {
            throw new AppRunTimeException("用户视频数量与模版不匹配!");
        }

        PreviewVideo previewVideo = null;
        if (param.getPreviewVideoId() != null) {
            previewVideo = previewVideoMapper.selectById(param.getPreviewVideoId());
            if (previewVideo == null) {
                throw new AppRunTimeException("找不到预览视频!");
            }
        }
        //按照传参的顺序排序
        List<SourceVideo> videoList = new ArrayList<>(sourceVideoList.size());
        for (String vodId : param.getUserVideoIdList()) {
            videoList.add(sourceVideoList.stream().filter(p -> p.getVideoId().equals(vodId)).findFirst().get());
        }
        //用户镜头音量设置
        if (param.getUserVideoVolumeList() != null) {
            for (int i = 0; i < param.getUserVideoVolumeList().size(); i++) {
                videoList.get(i).setVolume(param.getUserVideoVolumeList().get(i));
            }
        }

        String mergeNo = IdUtil.getSnowflake().nextIdStr();
        this.handleMergeVideoPreData(videoTemplate, videoList, previewVideo, param, mergeNo);

        return 1;
    }


    /**
     * 生成预合成参数,并保存到redis队列
     *
     * @param videoTemplate
     * @param sourceVideoList
     * @param previewVideo    同款模版
     * @param param
     * @param mergeNo         合成编号
     */
    private void handleMergeVideoPreData(VideoTemplate videoTemplate, List<SourceVideo> sourceVideoList, PreviewVideo previewVideo, MergeVideoParam param, String mergeNo) {
        this.handleMergeVideoPreData(videoTemplate, sourceVideoList, previewVideo, param, mergeNo, Collections.EMPTY_SET);
    }

    /**
     * 生成预合成参数,并保存到redis队列
     *
     * @param videoTemplate
     * @param sourceVideoList
     * @param previewVideo       同款模版
     * @param param
     * @param mergeNo            合成编号
     * @param excludeMaterialIds 排除的系统素材id
     */
    private void handleMergeVideoPreData(VideoTemplate videoTemplate, List<SourceVideo> sourceVideoList, PreviewVideo previewVideo, MergeVideoParam param, String mergeNo, Set<Long> excludeMaterialIds) {
        log.info("合成模版:" + videoTemplate.getTemplateName() + ":" + videoTemplate.getPrice());

        String timelineJson = this.handleMergeTimeLine(videoTemplate, sourceVideoList, previewVideo, excludeMaterialIds);

        MergeVideo mergeVideo = new MergeVideo();
        mergeVideo.setId(SnowFlakeUtil.getInstance().nextId());
        mergeVideo.setVideoTemplateId(videoTemplate.getId());
        mergeVideo.setSightsId(videoTemplate.getSightsId());
        mergeVideo.setBrandId(videoTemplate.getBrandId());


        mergeVideo.setUserId(param.getUserId());
        mergeVideo.setMergeData(timelineJson);
        mergeVideo.setVerticalType(videoTemplate.getVerticalType());
        mergeVideo.setMergeMode(param.getMergeMode());
        mergeVideo.setMergeNo(mergeNo);
        mergeVideo.setFormType(StrUtil.isEmpty(param.getPlatformOpenid()) ? 1 : 2);
        mergeVideo.setPlatformOpenid(param.getPlatformOpenid());

        //有预览视频,使用预览视频名称; 否则使用模版名称
        if (previewVideo != null) {
            mergeVideo.setPreviewVideoId(previewVideo.getId());
            mergeVideo.setMergeName(previewVideo.getPreviewName());
        } else {
            mergeVideo.setMergeName(videoTemplate.getTemplateName());
        }

        Map<String, Object> extendMap = new HashMap<>();
        extendMap.put(VideoCallBackEnum.VIDEO_UPLOAD_TYPE.getMessage(),
                VideoCallBackEnum.MERGE_VIDEO.getMessage());
        extendMap.put(VideoCallBackEnum.USER_ID.getMessage(),
                param.getUserId());
        extendMap.put(VideoCallBackEnum.MERGE_VIDEO_ID.getMessage(),
                SimpleIdGenerator.nextId());
        extendMap.put(VideoCallBackEnum.MERGE_VIDEO_INFO_TYPE.getMessage(),
                0);

        //添加到合成队列中
        MergeJob mergeJob = new MergeJob();
        mergeJob.setUserId(param.getUserId());
        mergeJob.setTimelineJson(timelineJson);
        mergeJob.setExtendMap(extendMap);
        mergeJob.setMergeVideo(mergeVideo);

        RedisUtil.leftPushObject(RedisKey.VOD_MERGE_JOB, mergeJob);
        log.info(mergeVideo);
    }

    /**
     * 处理得到合成视频的timeline 数据
     *
     * @param videoTemplate
     * @param sourceVideoList
     * @param excludeMaterialIds 需要排除的素材id
     * @return
     */
    private String handleMergeTimeLine(VideoTemplate videoTemplate, List<SourceVideo> sourceVideoList, PreviewVideo previewVideo, Set<Long> excludeMaterialIds) {
        //视频方向: 0横屏,1 竖屏
        int verticalType = videoTemplate.getVerticalType();

        List<TimeLineData> timeLineDataList = JSON.parseArray(videoTemplate.getTimeLine(), TimeLineData.class);


        //合成同款  ,使用预览视频中的合成数据 设定的素材
        if (previewVideo != null) {
            PreviewVideoMergeData previewVideoMergeData = JSON.parseObject(previewVideo.getMergeData(), PreviewVideoMergeData.class);

            //素材
            List<MaterialVideo> useMaterialList = new ArrayList<>();
            Set<String> materialIds = previewVideoMergeData.getVideoLine().stream().filter(p -> p.getVideoType() == 0).map(p -> p.getSelectVideoId()).collect(Collectors.toSet());
            List<MaterialVideo> materialVideoList = materialVideoMapper.selectBatchIds(materialIds);
            for (PreviewVideoMergeData.VideoItem videoItem : previewVideoMergeData.getVideoLine()) {
                if (videoItem.getVideoType() == 0) {
                    MaterialVideo find = materialVideoList.stream().filter(p -> p.getId().equals(Long.parseLong(videoItem.getSelectVideoId()))).findFirst().orElse(null);
                    if (find == null) {
                        throw new AppRunTimeException("找不到同款的素材视频!");
                    }
                    useMaterialList.add(find);
                }

            }

            //音频
            MaterialVideo audio = materialVideoMapper.selectById(previewVideoMergeData.getSelectAudioId());
            if (audio == null) {
                throw new AppRunTimeException("找不到同款的音频!");
            }

            String timelineJson = MergeVideoUtils.getTimelineJson(sourceVideoList, useMaterialList, audio, videoTemplate, verticalType);

            return timelineJson;
        }

        //合成随机

        Set<Long> tagIds = new HashSet<>();
        timeLineDataList.stream().filter(p -> p.getVideoType() == 0).forEach(p -> {
            if (StrUtil.isNotEmpty(p.getMaterialType())) {
                Arrays.stream(p.getMaterialType().split(","))
                    .filter(StrUtil::isNotEmpty)
                    .forEach(id -> {
                        tagIds.add(Long.valueOf(id));
                    });
            }
        });


        Long subjectId = videoTemplate.getSightsId();
        Long brandId = videoTemplate.getBrandId();

        //视频素材
        MaterialVideoVo findVideoParam = new MaterialVideoVo();
        findVideoParam.setMaterialType(0);
        // 简化视频素材查询，不进行标签、景点、品牌过滤

        List<MaterialVideoVo> materialVideoList = materialVideoMapper.findMatchList(findVideoParam);

        materialVideoList.forEach(p -> {
            p.setTagIdList(Arrays.stream(p.getTagIds().split(","))
                    .filter(StrUtil::isNotEmpty)
                    .map(Long::valueOf)
                    .collect(Collectors.toList()));
            if (StrUtil.isNotEmpty(p.getSightsIds())) {
                p.setSightsIdList(Arrays.stream(p.getSightsIds().split(","))
                        .filter(StrUtil::isNotEmpty)
                        .map(Long::valueOf)
                        .collect(Collectors.toList()));
            } else {
                p.setSightsIdList(Collections.emptyList());
            }

            if (StrUtil.isNotEmpty(p.getBrandIds())) {
                p.setBrandIdList(Arrays.stream(p.getBrandIds().split(","))
                        .filter(StrUtil::isNotEmpty)
                        .map(Long::valueOf)
                        .collect(Collectors.toList()));
            } else {
                p.setBrandIdList(Collections.emptyList());
            }

        });

        if (materialVideoList.size() < 1) {
            throw new AppRunTimeException("没有素材视频!");
        }

        List<MaterialVideo> useMaterialList = new ArrayList<>();
        //已使用的素材id
        Set<Long> usedMaterialIds = new HashSet<>();
        log.info("预先排除的素材id:" + excludeMaterialIds);


        timeLineDataList.stream().filter(p -> p.getVideoType() == 0).forEach(p -> {
            List<Long> tagidList = Arrays.stream(p.getMaterialType().split(","))
                    .filter(StrUtil::isNotEmpty)
                    .map(Long::valueOf)
                    .collect(Collectors.toList());
            log.info("镜头:" + p.getIndex());

            //符合素材 - 由于数据库没有标签关联，暂时使用所有素材
            Set<Long> idsAll = materialVideoList.stream().map(v -> v.getId()).collect(Collectors.toSet());

            //符合素材-排除已选
            Set<Long> ids = idsAll.stream().filter(v -> !usedMaterialIds.contains(v)).collect(Collectors.toSet());

            //素材数量不足,默认用符合素材的第一个
            MaterialVideo find = materialVideoList.get(0);
            int timeLength = (int) (p.getTimeLength() * 1000);
            if (ids.isEmpty()) {
                //从全部素材中获取
                find = this.matchMaterial(materialVideoList, timeLength);

            } else {
                List<MaterialVideoVo> list = materialVideoList.stream().filter(v -> ids.contains(v.getId()))
                        .collect(Collectors.toList());
                log.info("符合的素材:" + list.stream().map(k -> k.getMaterialName()).collect(Collectors.joining(",")));
                log.info("额外过滤素材:" + list.stream().filter(k -> excludeMaterialIds.contains(k.getId())).map(k -> k.getMaterialName()).collect(Collectors.joining(",")));

                //过滤列表
                List<MaterialVideoVo> tempList = list.stream().filter(k -> !excludeMaterialIds.contains(k.getId())).collect(Collectors.toList());

                //从符合素材中 获取
                if (tempList.isEmpty()) {
                    find = this.matchMaterial(list, timeLength);
                } else {
                    find = this.matchMaterial(tempList, timeLength);
                }


                //找不到,就从全部素材中获取
                if (find == null) {
                    find = this.matchMaterial(materialVideoList, timeLength);
                }

            }
            log.info("选择的视频素材:" + find.getMaterialName());
            useMaterialList.add(find);
            usedMaterialIds.add(find.getId());
        });


        //音频素材
        String musicTagId = videoTemplate.getMusicTagId();
        List<MaterialVideoVo> materialAudioList = Collections.emptyList();
        // 简化音频素材查询，只根据material_type=1查询，不进行标签过滤
        MaterialVideoVo findAudioParam = new MaterialVideoVo();
        findAudioParam.setMaterialType(1);
        materialAudioList = materialVideoMapper.findMatchList(findAudioParam);

        if (materialAudioList.isEmpty()) {
            throw new AppRunTimeException("没有音频素材!");
        }
        log.info("符合的音频素材:" + materialAudioList.stream().map(k -> k.getMaterialName()).collect(Collectors.joining(",")));
        log.info("额外过滤素材:" + materialAudioList.stream().filter(k -> excludeMaterialIds.contains(k.getId())).map(k -> k.getMaterialName()).collect(Collectors.joining(",")));

        MaterialVideoVo selectAudio;
        if (materialAudioList.size() > 1) {
            //过滤列表
            List<MaterialVideoVo> tempList = materialAudioList.stream().filter(p -> !excludeMaterialIds.contains(p.getId())).collect(Collectors.toList());

            if (tempList.isEmpty()) {
                //从原列表 多个随机选择一个
                int rand = RandomUtil.randomInt(0, materialAudioList.size());
                selectAudio = materialAudioList.get(rand);
            } else {
                //从过滤列表 多个随机选择一个
                int rand = RandomUtil.randomInt(0, tempList.size());
                selectAudio = tempList.get(rand);
            }

        } else {
            selectAudio = materialAudioList.get(0);
        }
        log.info("选中的音频素材:" + selectAudio.getMaterialName());
        String timelineJson = MergeVideoUtils.getTimelineJson(sourceVideoList, useMaterialList, selectAudio, videoTemplate, verticalType);

        return timelineJson;

    }


    /**
     * 小程序合成视频规则:
     * - 合成随机: 模版的素材镜头 从设定的素材集合 随机使用 一个素材
     * - 合成同款: 根据预览视频的合成数据: 每个素材镜头 使用的素材是固定的
     * <p>
     * <p>
     * 提交一次,合成1个有水印的视频
     *
     * @param param
     * @return
     */
    @Override
    @Transactional
    public int mergeVideoApp(MergeVideoParam param) {

        VideoTemplate videoTemplate = videoTemplateMapper.selectById(param.getVideoTemplateId());
        QueryWrapper<SourceVideo> sourceVideoQueryWrapper = new QueryWrapper<>();
        sourceVideoQueryWrapper.lambda().in(SourceVideo::getVideoId, param.getUserVideoIdList());
        List<SourceVideo> sourceVideoList = sourceVideoMapper.selectList(sourceVideoQueryWrapper);

        int count = param.getUserVideoIdList().size();
        int realCount = (int) param.getUserVideoIdList().stream().distinct().count();

        if (count != videoTemplate.getUserVideoCount()) {
            throw new AppRunTimeException("用户视频数量与模版不匹配!");
        }
        if (sourceVideoList.size() != realCount) {
            throw new AppRunTimeException("用户视频异常!");
        }

        PreviewVideo previewVideo = null;
        if (param.getPreviewVideoId() != null) {
            previewVideo = previewVideoMapper.selectById(param.getPreviewVideoId());
            if (previewVideo == null) {
                throw new AppRunTimeException("找不到预览视频!");
            }
        }
        //按照传参的顺序排序
        List<SourceVideo> videoList = new ArrayList<>(sourceVideoList.size());
        for (String vodId : param.getUserVideoIdList()) {
            videoList.add(sourceVideoList.stream().filter(p -> p.getVideoId().equals(vodId)).findFirst().get());
        }
        //用户镜头音量设置
        if (param.getUserVideoVolumeList() != null) {
            for (int i = 0; i < param.getUserVideoVolumeList().size(); i++) {
                if (StrUtil.isEmpty(param.getUserVideoVolumeList().get(i))) {
                    videoList.get(i).setVolume("0");
                } else {
                    videoList.get(i).setVolume(param.getUserVideoVolumeList().get(i));
                }

            }
        }

        //查找需要合成的模版
        //目前只需要合成1条水印视频
        List<VideoTemplate> videoTemplateList = Collections.singletonList(videoTemplate);
//        List<VideoTemplate> videoTemplateList = this.findPriceTemplateListSubject(videoTemplate);

        if (param.getMergeMode() == MergeVideoParam.MERGE_MODE_SINGLE) {
            //单个视频合成
            this.mergeVideoBySingleMode(videoTemplate, videoList, previewVideo, param);
        } else if (param.getMergeMode() == MergeVideoParam.MERGE_MODE_SELECTION) {

            //精选模式视频合成
            this.mergeVideoBySelectionMode(videoTemplate, videoList, previewVideo, param);
        } else if (param.getMergeMode() == MergeVideoParam.MERGE_MODE_SUPER_SPEED) {
            //推荐模式视频合成
            this.mergeVideoByRecommendMode(videoTemplate, videoList, param);
        } else if (param.getMergeMode() == MergeVideoParam.MERGE_MODE_20240827) {
            //20240827-改 (2024-1115) 合成逻辑
            this.mergeVideoByMode20240827(videoTemplate, videoList, previewVideo, param);
        }


        return 1;
    }

    /**
     * 单个视频模式:合成视频
     * - 第一条视频：模版（根据有没有预览视频 判断是同款  还是替换素材）
     */
    private void mergeVideoBySingleMode(VideoTemplate videoTemplate, List<SourceVideo> videoList, PreviewVideo previewVideo, MergeVideoParam param) {


        //合成编号
        String mergeNo = IdUtil.getSnowflake().nextIdStr();

        //第一条视频
        this.handleMergeVideoPreData(videoTemplate, videoList, previewVideo, param, mergeNo);


    }

    /**
     * 精选模式合成视频
     * - 第一条视频：同款（替换素材也不变）
     * - 第二条视频：同一个模板+替换素材
     */
    private void mergeVideoBySelectionMode(VideoTemplate videoTemplate, List<SourceVideo> videoList, PreviewVideo previewVideo, MergeVideoParam param) {
        if (previewVideo == null) {
            throw new AppRunTimeException("缺少预览视频参数!");
        }

        //预览视频用到的素材
        PreviewVideoMergeData previewVideoMergeData = JSON.parseObject(previewVideo.getMergeData(), PreviewVideoMergeData.class);
        Set<Long> materialIds = previewVideoMergeData.getVideoLine().stream().filter(p -> p.getVideoType() == 0).map(p -> Long.valueOf(p.getSelectVideoId())).collect(Collectors.toSet());
        materialIds.add(Long.valueOf(previewVideoMergeData.getSelectAudioId()));

        //合成编号
        String mergeNo = IdUtil.getSnowflake().nextIdStr();

        //第一条视频：同款（替换素材也不变）
        this.handleMergeVideoPreData(videoTemplate, videoList, previewVideo, param, mergeNo);
        //第二条视频：同一个模板+替换素材    排除预览视频选择的素材
        this.handleMergeVideoPreData(videoTemplate, videoList, null, param, mergeNo, materialIds);

    }

    /**
     * 推荐模式：合成视频
     * - 第一条视频：预览视频的模板+替换素材
     * - 第二条视频：除了预览视频模板外的其他模板+替换素材
     */
    private void mergeVideoByRecommendMode(VideoTemplate videoTemplate, List<SourceVideo> videoList, MergeVideoParam param) {
        //合成编号
        String mergeNo = IdUtil.getSnowflake().nextIdStr();


        //根据预览模版 查找同景点/品牌 的其它模版(相同方向,相同用户镜头数量)
        QueryWrapper<VideoTemplate> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(VideoTemplate::getTemplateType, videoTemplate.getTemplateType())
                .eq(VideoTemplate::getVerticalType, videoTemplate.getVerticalType())
                .eq(videoTemplate.getBrandId() != null, VideoTemplate::getBrandId, videoTemplate.getBrandId())
                .eq(videoTemplate.getSightsId() != null, VideoTemplate::getSightsId, videoTemplate.getSightsId())
                .eq(VideoTemplate::getUserVideoCount, videoTemplate.getUserVideoCount())
                .ne(VideoTemplate::getId, videoTemplate.getId())
                .eq(VideoTemplate::getEnableFlag, 1)
                .last(" ORDER BY RAND() limit 1")
        ;

        List<VideoTemplate> findList = videoTemplateMapper.selectList(queryWrapper);

        //如果找不到,则全局查找(相同方向,相同用户镜头数量)
        if (findList.isEmpty()) {
            queryWrapper.clear();
            queryWrapper.lambda()
                    .eq(VideoTemplate::getVerticalType, videoTemplate.getVerticalType())
                    .eq(VideoTemplate::getUserVideoCount, videoTemplate.getUserVideoCount())
                    .ne(VideoTemplate::getId, videoTemplate.getId())
                    .eq(VideoTemplate::getEnableFlag, 1)
                    .last(" ORDER BY RAND() limit 1")
            ;

            findList = videoTemplateMapper.selectList(queryWrapper);
        }


        //第一条视频：预览视频的模板+替换素材
        this.handleMergeVideoPreData(videoTemplate, videoList, null, param, mergeNo);

        // 第二条视频：除了预览视频模板外的其他模板+替换素材
        //如果有其它模版
        if (!findList.isEmpty()) {
            this.handleMergeVideoPreData(findList.get(0), videoList, null, param, mergeNo);
        }
    }


    /**
     * 20240827合成视频  改 (2024-1115)
     * 1、合成2个视频
     * 第一条视频：该模版同款：使用预览视频素材。
     * 第二条视频：该模版素材随机，使用和预览视频不同的音乐。

     */
    private void mergeVideoByMode20240827(VideoTemplate videoTemplate, List<SourceVideo> videoList, PreviewVideo previewVideo, MergeVideoParam param) {

        if (previewVideo == null) {
            throw new AppRunTimeException("缺少预览视频参数!");
        }
        log.info("20240827-改合成视频流程:videoTemplate={},previewVideo={},param={}", videoTemplate.getId(), previewVideo.getId(), param);

        //是否需要第二条视频
//        boolean needSecond = videoTemplate.getUserVideoCount() > 1;
        boolean needSecond = true;

        //预览视频用到的素材
        PreviewVideoMergeData previewVideoMergeData = JSON.parseObject(previewVideo.getMergeData(), PreviewVideoMergeData.class);
        Set<Long> materialIds = previewVideoMergeData.getVideoLine().stream().filter(p -> p.getVideoType() == 0).map(p -> Long.valueOf(p.getSelectVideoId())).collect(Collectors.toSet());
        materialIds.add(Long.valueOf(previewVideoMergeData.getSelectAudioId()));

        //合成编号
        String mergeNo = IdUtil.getSnowflake().nextIdStr();

        //第一条视频：同款（替换素材也不变）
        this.handleMergeVideoPreData(videoTemplate, videoList, previewVideo, param, mergeNo);

        if (needSecond) {
            //第二条视频：同一个模板+替换素材    排除预览视频选择的素材
            this.handleMergeVideoPreData(videoTemplate, videoList, null, param, mergeNo, materialIds);
        }


    }


    /**
     * vod服务 视频合成
     *
     * @param mergeJob
     * @return
     * @throws Exception
     * @Deprecated 现在使用ICE智能媒体服务进行视频合成, 不再使用vod的视频合成
     */
    @Override
    @Transactional
    @Deprecated
    public int handleMergeJob(MergeJob mergeJob) throws Exception {
        MergeVideo mergeVideo = mergeJob.getMergeVideo();
        String timelineJson = mergeJob.getTimelineJson();
        Map<String, Object> extendMap = mergeJob.getExtendMap();

        ProduceEditingProjectVideoResponse response = MergeVideoUtils.mergeVideo(timelineJson, mergeJob.getUserId() + "_合成视频_" + DateUtil.now(), extendMap);

        int i = mergeVideoMapper.insert(mergeVideo);
        String videoId = response.getMediaId();


        MergeVideoInfo mergeVideoInfo = new MergeVideoInfo();
        mergeVideoInfo.setMediaId(response.getMediaId());
        mergeVideoInfo.setMergeVideoId(mergeVideo.getId());
        mergeVideoInfo.setType(0);

        //创建有水印视频信息 (水印的视频 是通过转码获取,封面,和videoId是一样的)
        MergeVideoInfo mergeVideoInfo2 = new MergeVideoInfo();
        mergeVideoInfo2.setMediaId(response.getMediaId());
        mergeVideoInfo2.setMergeVideoId(mergeVideo.getId());
        mergeVideoInfo2.setType(1);


        //创建视频信息
        mergeVideoInfoMapper.insert(mergeVideoInfo);
        mergeVideoInfoMapper.insert(mergeVideoInfo2);

        return i;
    }

    /**
     * ICE智能媒体服务 视频合成
     *
     * @param mergeJob
     * @return
     * @throws Exception
     */
    @Override
    @Transactional
//    @CacheEvict(cacheNames = "mergeVideo", key = "':mergeSights-'+#mergeJob.userId") //清除用户合成分组景点缓存
    public int handleMergeJobIce(MergeJob mergeJob) throws Exception {
        log.info("合成视频参数:" + JSON.toJSONString(mergeJob));
        MergeVideo mergeVideo = mergeJob.getMergeVideo();
//        mergeVideo.setId(SnowFlakeUtil.getInstance().nextId());
        String timelineJson = mergeJob.getTimelineJson();
        Map<String, Object> extendMap = mergeJob.getExtendMap();


        //视频方向: 0横屏,1 竖屏
        int verticalType = mergeVideo.getVerticalType();
        SubmitMediaProducingJobResponse response = MergeVideoUtils.mergeVideoIce(timelineJson, mergeJob.getUserId() + "_合成视频_" + DateUtil.now(), extendMap, verticalType);

        int i = mergeVideoMapper.insert(mergeVideo);

        String videoId = response.getBody().getJobId();
//        MergeVideoInfo mergeVideoInfo = new MergeVideoInfo();
//        mergeVideoInfo.setIceMediaId(videoId);
//        mergeVideoInfo.setMergeVideoId(mergeVideo.getId());
//        mergeVideoInfo.setType(0);

        //创建有水印视频信息  ,目前只合成1条有水印的视频
        MergeVideoInfo mergeVideoInfo2 = new MergeVideoInfo();
        mergeVideoInfo2.setIceMediaId(videoId);
        mergeVideoInfo2.setMergeVideoId(mergeVideo.getId());
        mergeVideoInfo2.setType(1);


        //创建视频信息
//        mergeVideoInfoMapper.insert(mergeVideoInfo);
        mergeVideoInfoMapper.insert(mergeVideoInfo2);

        //保存一些对应关系 到redis
        IceMergeInfo iceMergeInfo = new IceMergeInfo();
        iceMergeInfo.setUserId(mergeVideo.getUserId());
        iceMergeInfo.setMergeVideoId(mergeVideo.getId());
        iceMergeInfo.setIceVideoId(videoId);
        RedisUtil.setObject(RedisKey.ICE_MERGE_INFO + videoId, iceMergeInfo, RedisUtil.TIME_DAYS_S);


        //更新模版的使用量
        videoEventPublisher.publishAddTemplateUseCountEvent(mergeVideo.getVideoTemplateId());
        // statisticsService.addVideoTemplateUseCount(mergeVideo.getVideoTemplateId(), 1);

        return i;
    }


    /**
     * 处理 过期的合成记录
     *
     * @param list
     * @return
     */
    @Override
    @Transactional
    public int handleExpireMergeRecord(List<MergeVideo> list) {
        Set<Long> ids = list.stream().map(p -> p.getId()).collect(Collectors.toSet());


        QueryWrapper<MergeVideoInfo> videoInfoQueryWrapper = new QueryWrapper<>();
        videoInfoQueryWrapper.lambda()
                .select(MergeVideoInfo::getMergeVideoId, MergeVideoInfo::getId, MergeVideoInfo::getMediaId, MergeVideoInfo::getIceMediaId)
                .in(MergeVideoInfo::getMergeVideoId, ids);
        List<MergeVideoInfo> videoInfoList = mergeVideoInfoMapper.selectList(videoInfoQueryWrapper);
        Set<Long> videoInfoIds = videoInfoList.stream().map(p -> p.getId()).collect(Collectors.toSet());
        List<String> vodIds = videoInfoList.stream().filter(p -> p.getMediaId() != null).map(p -> p.getMediaId()).distinct().collect(Collectors.toList());
        List<String> iceIds = videoInfoList.stream().filter(p -> p.getIceMediaId() != null).map(p -> p.getIceMediaId()).distinct().collect(Collectors.toList());

        //更新合成记录 : 删除标记设置1
        UpdateWrapper<MergeVideo> mergeVideoUpdateWrapper = new UpdateWrapper<>();
        mergeVideoUpdateWrapper.lambda()
                .in(MergeVideo::getId, ids)
                .set(MergeVideo::getDelFlag, 1);
        int result = mergeVideoMapper.update(null, mergeVideoUpdateWrapper);

        //更新视频信息 : 删除标记设置1
        if (!videoInfoIds.isEmpty()) {
            UpdateWrapper<MergeVideoInfo> videoInfoUpdateWrapper = new UpdateWrapper<>();
            videoInfoUpdateWrapper.lambda()
                    .in(MergeVideoInfo::getId, videoInfoIds)
                    .set(MergeVideoInfo::getDelFlag, 1);
            mergeVideoInfoMapper.update(null, videoInfoUpdateWrapper);
        }

        //删除vod视频
        this.deleteVodVideo(vodIds);

        //删除ice视频 调用接口每次最多只能删除20个
        this.deleteIceVideo(iceIds);

        return result;

    }

    @Override
    public void deleteVodVideo(List<String> vodIds) {
        if (!vodIds.isEmpty()) {
            // vod 删除视频 每次只能删除20个视频
            int step = 20;
            int k = vodIds.size() / step;
            int total = vodIds.size();
            for (int i = 0; i <= k; i++) {
                int start = i * step;
                int end = start + step;
                if (end > total) {
                    end = total;
                }

                List<String> tempList = vodIds.subList(start, end);
                if (!tempList.isEmpty()) {
                    try {
                        VodUtil.deleteVideo(tempList);
                    } catch (Exception e) {
                        log.error("vod删除视频出错", e);
                    }
                }

            }
        }
    }

    @Override
    public void deleteIceVideo(List<String> iceIds) {
        //调用接口每次最多只能删除20个
        if (!iceIds.isEmpty()) {
            List<String> targetList = iceIds;
            int step = 20;
            int k = targetList.size() / step;
            int total = targetList.size();
            for (int i = 0; i <= k; i++) {
                int start = i * step;
                int end = start + step;
                if (end > total) {
                    end = total;
                }
                List<String> tempList = targetList.subList(start, end);
                if (!tempList.isEmpty()) {
                    try {
                        VodUtil.deleteIceVideo(tempList);
                    } catch (Exception e) {
                        log.error("ice删除视频出错", e);
                    }
                }
            }
        }
    }


    private MaterialVideo matchMaterial(List<MaterialVideoVo> list, int timeLength) {
        if (list.isEmpty()) {
            return null;
        }
//        //查找与镜头相同长度的素材
//        MaterialVideo find = list.stream().filter(p -> p.getDurationMs() == timeLength).findFirst().orElse(null);
//        if (find != null) {
//            return find;
//        }
//
//        //查找与镜头误差不超过0.1s的素材
//        int allowDiff1 = 100;
//        List<MaterialVideoVo> filterList = list.stream().filter(p -> {
//            int diff = p.getDurationMs() - timeLength;
//            return diff > 0 && diff <= allowDiff1;
//        }).collect(Collectors.toList());
//        if (!filterList.isEmpty()) {
//            if (filterList.size() > 1) {
//                //多个随机选择一个
//                int rand = RandomUtil.randomInt(0, filterList.size() );
//                find = filterList.get(rand);
//                return find;
//            } else {
//                return filterList.get(0);
//            }
//
//        }
//
//
//        //查找与镜头误差不超过0.5s的素材
//        int allowDiff = 500;
//        filterList = list.stream().filter(p -> {
//            int diff = p.getDurationMs() - timeLength;
//            return diff > 0 && diff <= allowDiff;
//        }).collect(Collectors.toList());
//        if (!filterList.isEmpty()) {
//            if (filterList.size() > 1) {
//                //多个随机选择一个
//                int rand = RandomUtil.randomInt(0, filterList.size() );
//                find = filterList.get(rand);
//                return find;
//            } else {
//                return filterList.get(0);
//            }
//
//        }
//
//
//        //如果前面步骤没有找到素材,返回比它长的素材
//        if (filterList.isEmpty()) {
//            filterList = list.stream().filter(p -> p.getDurationMs() >= timeLength).collect(Collectors.toList());
//        }
//        //如果前面步骤没有找到素材,返回比它短 1秒内 的素材
//        if (filterList.isEmpty()) {
//            filterList = list.stream().filter(p -> Math.abs(p.getDurationMs() - timeLength) <= 1000).collect(Collectors.toList());
//        }
//        //如果前面步骤没有找到素材,返回所有 素材
//        if (filterList.isEmpty()) {
//            filterList = list;
//        }

        //上面的规则容易导致重复,直接随机返回,避免重复
        List<MaterialVideoVo> filterList = list;
        MaterialVideo find = null;
        if (filterList.size() > 1) {
            //多个随机选择一个
            int rand = RandomUtil.randomInt(0, filterList.size());
            find = filterList.get(rand);
            return find;
        } else {
            return filterList.get(0);
        }

    }


    @Override
    public boolean canCanMergeVideo(Long userId) {
        int maxCount = sysConfigService.getUserMaxMergeCount();
        Integer useCount = RedisUtil.getObject(RedisKey.USER_MERGE_COUNT + userId, Integer.class);
        if (useCount == null) {
            useCount = 0;
        }
        if (maxCount <= useCount) {
            return false;
        }

        return true;
    }

    @Override
    public void addMergeVideoCount(Long userId) {
        String key = RedisKey.USER_MERGE_COUNT + userId;
//        Integer useCount = RedisUtil.getObject(RedisKey.USER_MERGE_COUNT + userId, Integer.class);

//        if (useCount == null) {
//            useCount = 0;
//        }else {
//            RedisUtil.incr(key,1);
//        }
//        useCount = useCount + 1;
        log.info("增加1:" + key);
        //增加1,当天过期
        RedisUtil.incr(key, 1, getRemainSecondsOneDay());

//        //当天过期
//        RedisUtil.expire(key, getRemainSecondsOneDay());
//        RedisUtil.setObject(key, useCount, getRemainSecondsOneDay());
    }

    @Override
    public CityFootprintResult getCityFootprint(CityFootprintParam param) {
        QueryWrapper<Sights> sightsQueryWrapper = new QueryWrapper<>();
        sightsQueryWrapper.lambda()
                .select(Sights::getId, Sights::getSightsName, Sights::getCity, Sights::getAddress, Sights::getLatitude, Sights::getLongitude)
                .eq(Sights::getCity, param.getCity());
        List<Sights> sightsList = sightsMapper.selectList(sightsQueryWrapper);
        CityFootprintResult result = new CityFootprintResult();
        result.setCity(param.getCity());
        if (sightsList.isEmpty()) {
            return result;
        }

        List<Long> sightsIds = sightsList.stream().map(p -> p.getId()).collect(Collectors.toList());
        Map<Long, Integer> countMap = mergeVideoMapper.getUserCityFootprint(param.getUserId(), sightsIds).stream().collect(Collectors.toMap(CityFootprintItem::getId, CityFootprintItem::getMergeCount));

        List<CityFootprintItem> list =
                sightsList.stream().map(item -> {
                    CityFootprintItem vo = BeanUtil.copyProperties(item, CityFootprintItem.class);
                    int count = countMap.getOrDefault(vo.getId(), 0);
                    vo.setMergeCount(count);
                    return vo;
                }).collect(Collectors.toList());

        result.setSightsList(list);

        return result;
    }

    @Override
    public int batchDisableMergeVideo(BatchDeleteParam param) {
        if (param.getIdList().isEmpty()) {
            return 0;
        }
        UpdateWrapper<MergeVideo> updateWrapper = new UpdateWrapper<>();
        updateWrapper.lambda()
                .eq(MergeVideo::getUserId, param.getUserId())
                .in(MergeVideo::getId, param.getIdList())
                .set(MergeVideo::getEnableFlag, false)
        ;

        return mergeVideoMapper.update(null, updateWrapper);
    }

    private long getRemainSecondsOneDay() {
        LocalDateTime midnight = LocalDateTime.now().plusDays(1).withHour(0).withMinute(0).withSecond(0).withNano(0);
        long seconds = ChronoUnit.SECONDS.between(LocalDateTime.now(), midnight);
        return seconds;
    }

}
