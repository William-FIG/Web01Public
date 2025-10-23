package com.web01.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.web01.param.BatchDeleteParam;
import com.web01.param.CityFootprintParam;
import com.web01.param.MergeVideoFindParam;
import com.web01.param.MergeVideoParam;
import com.web01.vo.AppMergeVideoVo;
import com.web01.vo.CityFootprintResult;
import com.web01.vo.SimpleSights;
import com.web01.entity.MergeVideo;
import com.web01.vo.MergeVideoVo;
import com.web01.task.MergeJob;

import java.util.List;

/**
 * <p>
 * 合成视频 服务类
 * </p>
 *
 * @author hzg
 * @since 2023-02-01
 */

public interface IMergeVideoService extends IService<MergeVideo> {
    IPage selectPageVo(Page<MergeVideo> page, MergeVideoVo mergeVideo);

    IPage selectPageVoApp(Page<MergeVideo> page, MergeVideoFindParam mergeVideo);


    List<SimpleSights> getMergeSights(Long userId);

    MergeVideo selectOne(MergeVideo mergeVideo);

    AppMergeVideoVo selectOneApp(MergeVideo mergeVideo);

    int create(MergeVideo mergeVideo);

    int update(MergeVideo mergeVideo);

    int updateApp(MergeVideo mergeVideo);

    int delete(String id);

    int mergeVideo(MergeVideoParam param) throws Exception;

    /**
     * 小程序合成视频
     *
     * @param param
     * @return
     */
    int mergeVideoApp(MergeVideoParam param);

    

    /**
     * vod 合成
     *
     * @param mergeJob
     * @return
     * @throws Exception
     */
    int handleMergeJob(MergeJob mergeJob) throws Exception;

    /**
     * 智能媒资 合成
     *
     * @param mergeJob
     * @return
     * @throws Exception
     */
    int handleMergeJobIce(MergeJob mergeJob) throws Exception;


    int handleExpireMergeRecord(List<MergeVideo> list);

    /**
     * 删除vod上的视频
     *
     * @param vodIds
     */
    void deleteVodVideo(List<String> vodIds);

    /**
     * 删除ice上的视频
     *
     * @param iceIds
     */
    void deleteIceVideo(List<String> iceIds);

    /**
     * 用户是否可以合成
     *
     * @param userId
     * @return
     */
    boolean canCanMergeVideo(Long userId);

    /***
     * 记录今天的用户合成次数:+1
     * @param userId
     */
    void addMergeVideoCount(Long userId);

    /**
     * 获取城市足迹数据
     *
     * @param param
     * @return
     */
    CityFootprintResult getCityFootprint(CityFootprintParam param);

    /**
     * 批量禁用合成视频
     * @param param
     * @return
     */
    int batchDisableMergeVideo(BatchDeleteParam param);
}
