package com.web01.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.web01.param.*;
import com.web01.vo.AppMergeVideoVo;
import com.web01.vo.CityFootprintResult;
import com.web01.vo.SimpleSights;
import com.web01.entity.MergeVideo;
import com.web01.service.IMergeVideoService;
import com.web01.ignoreauth.IgnoreAuth;
import com.web01.exception.AppRunTimeException;
import com.web01.response.ResponseBuild;
import com.web01.response.ResponseCode;
import com.web01.utils.SecurityUtils;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.HashMap;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.web01.entity.MergeVideoInfo;
import com.web01.mapper.MergeVideoInfoMapper;
import com.web01.mapper.MergeVideoMapper;



/**
 * <p>
 * 用户上传的视频 内部接口
 * </p>
 *
 * @author hzg
 * @since 2023-02-01
 */
@Api(tags = "视频合成")
@RestController
@RequestMapping("/api/app/merge-video")
public class AppMergeVideoController {

    @Autowired
    public IMergeVideoService mergeVideoService;


    @ApiOperation(value = "发起合成视频", notes = "参数:<br>"
            + "mergeMode:(必填)合成模式: 0; 单条视频模式  1精选模式 2推荐模式  3 新模式(2024-08-27-改)  默认是0<br>"
            + "videoTemplateId:(必填)视频模版id<br>"
            + "userVideoIdList:(必填) 选择的用户视频的 videoId 列表<br>"
            + "userVideoVolumeList:(选填) 用户上传的视频的音量 0: 静音 1:原声 ;顺序和userVideoIdList要对应<br>"
            + "previewVideoId:(选填) 预览视频id;合成同款时使用 ; mergeMode=0时选填;mergeMode=1时,必填;<br>"
            + "<b>注意:</b>该接口只是提交合成参数,参数校验通过后就返回结果了,真正的调用合成是通过定时任务触发.<br>"
            +"新模式(2024-08-27-改):<br>"
            +"1、每个模版都合成2个视频<br>"
            + "  - 第一条视频：该模版同款：使用预览视频素材。<br>" +
            "  -第二条视频：该模版的系统镜头素材随机，使用和预览视频不同的音乐。<br>"
    )
    @PostMapping("mergeVideo")
    public ResponseBuild<Integer> mergeVideo(@RequestBody MergeVideoParam param) throws Exception {
        Long userId = SecurityUtils.getLoginAppUser().getId();
        param.setUserId(userId);
        boolean canMerge = mergeVideoService.canCanMergeVideo(userId);
        if (!canMerge) {
            throw new AppRunTimeException("超过每天最大合成次数!");
        }
        int i = mergeVideoService.mergeVideoApp(param);
        mergeVideoService.addMergeVideoCount(userId);

        return ResponseBuild.success(i);
    }

    @ApiOperation(value = "获取合成视频列表", notes = "参数:<br>"
            + "timeOrder:时间排序asc 升序 desc 倒序,默认是desc<br>"
            + "anchorId:描点:合成视频id,如果有该参数,则查找该id之后的数据(不包括该id)<br>"
            + "videoTemplateId:视频模版id<br>"
            + "mergeStatus(必填):合成状态<br>"
            + "sightsId:景点id<br>"
            + "brandId:品牌id<br>"
    )
    @PostMapping("list/{page}/{pageSize}")
    public ResponseBuild<IPage<AppMergeVideoVo>> list(@PathVariable("page") int page, @PathVariable("pageSize") int pageSize, @RequestBody MergeVideoFindParam param) {
        Long userId = SecurityUtils.getLoginAppUser().getId();

        Page pageInfo = new Page<>();
        pageInfo.setCurrent(page);
        pageInfo.setSize(pageSize);
        param.setUserId(userId);
        IPage result = mergeVideoService.selectPageVoApp(pageInfo, param);
        return ResponseBuild.success(result);
    }

    @ApiOperation(value = "检查是否可以合成视频", notes = "用户每天限制了最大合成视频次数,请在上传文件前调用该接口判断一下是否可以合成,如果不能合成就不要上传文件了.<br>"
            + "返回结果是boolean, true 表示可以合成,false表示不可以合成"
    )
    @PostMapping("checkCanMergeVideo")
    public ResponseBuild<Boolean> checkCanMergeVideo() {
        Long userId = SecurityUtils.getLoginAppUser().getId();
        boolean canMerge = mergeVideoService.canCanMergeVideo(userId);
        return ResponseBuild.success(canMerge);
    }

    @ApiOperation(value = "获取合成视频信息", notes = "参数:<br>"
            + "id:(必填)合成视频Id<br>"
    )
    @PostMapping("getMergeVideo")
    @IgnoreAuth
    public ResponseBuild<AppMergeVideoVo> findById(@RequestBody MergeVideo param) {
//        Long userId = SecurityUtils.getLoginAppUser().getId();
//        param.setUserId(userId);
        if (param.getId() == null) {
            throw new AppRunTimeException("id不能为空!");
        }

        return ResponseBuild.success(mergeVideoService.selectOneApp(param));
    }


    @ApiOperation(value = "禁用合成视频", notes = "只需要传参id")
    @PostMapping("disableMergeVideo")
    public ResponseBuild disableMergeVideo(@RequestBody MergeVideo param) {
        if (StringUtils.isEmpty(param.getId())) {
            return ResponseBuild.res(ResponseCode.PARAMS_NOT_EXIST);
        }
        Long userId = SecurityUtils.getLoginAppUser().getId();

        MergeVideo one = new MergeVideo();
        one.setId(param.getId());
        one.setUserId(userId);
        one.setEnableFlag(false);
        return ResponseBuild.success(mergeVideoService.update(one));
    }


    @ApiOperation(value = "批量禁用合成视频", notes = "")
    @PostMapping("batchDisableMergeVideo")
    public ResponseBuild batchDisableMergeVideo(@Validated @RequestBody BatchDeleteParam param) {

        Long userId = SecurityUtils.getLoginAppUser().getId();
        param.setUserId(userId);

        return ResponseBuild.success(mergeVideoService.batchDisableMergeVideo(param));
    }


    @ApiOperation(value = "修改合成视频名称", notes = "只需要传参id")
    @PostMapping("updateMergeVideo")
    public ResponseBuild updateMergeVideo(@Validated @RequestBody MergeVideoUpdateParam param) {

        Long userId = SecurityUtils.getLoginAppUser().getId();


        MergeVideo findParam = new MergeVideo();
        findParam.setId(param.getId());
        MergeVideo old = mergeVideoService.selectOne(findParam);
        if (old != null && !userId.equals(old.getUserId())) {
            throw new AppRunTimeException("只能修改自己的数据");
        }

        MergeVideo one = new MergeVideo();
        one.setId(param.getId());
        one.setMergeName(param.getMergeName());

        return ResponseBuild.success(mergeVideoService.update(one));
    }


    @ApiOperation(value = "获取合成记录包含的所有景点", notes = "不需要传参;传{}即可;"
            + "<br>目前只会返回状态是成功且未被禁用和未过期的合成记录 包含的景点"
    )
    @PostMapping("getMergeSightsList")
    public ResponseBuild<List<SimpleSights>> getMergeSightsList() {
        Long userId = SecurityUtils.getLoginAppUser().getId();
        return ResponseBuild.success(mergeVideoService.getMergeSights(userId));
    }

    @ApiOperation(value = "获取城市足迹", notes = "返回用户合成记录中当前城市的所有景点的次数统计: <br>" +
            "1. 不统计没有mergeNo的数据(actu1.5需求之前的数据)<br>"
            + "2. 精选模式和推荐模式会一次合成两条视频, 这两条视频的mergeNo相同,统计时,只统计第一条(id值小)<br>"
    )
    @ApiOperationSupport(order = 10)
    @PostMapping("getCityFootprint")
    public ResponseBuild<CityFootprintResult> getCityFootprint(@Validated @RequestBody CityFootprintParam param) {
        Long userId = SecurityUtils.getLoginAppUser().getId();
        param.setUserId(userId);
        return ResponseBuild.success(mergeVideoService.getCityFootprint(param));
    }

}
