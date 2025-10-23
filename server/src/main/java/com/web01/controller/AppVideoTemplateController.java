package com.web01.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.web01.param.RecommendTemplateListParam;
import com.web01.param.TemplateDetailParam;
import com.web01.param.TemplateListParam;
import com.web01.service.IVideoTemplateService;
import com.web01.response.ResponseBuild;
import com.web01.vo.SuperSpeedResultVo;
import com.web01.vo.VideoTemplateAppVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * APP端视频模板控制器
 * </p>
 *
 * @author hzg
 * @since 2023-02-01
 */
@RestController
@RequestMapping("/api/app/video-template")
@Api(tags = "APP端视频模板接口")
public class AppVideoTemplateController {

    @Autowired
    private IVideoTemplateService videoTemplateService;

    @ApiOperation(value = "获取模板列表", notes = "传参:<br>"
            + "page:页码<br>"
            + "pageSize:每页数量<br>"
            + "templateType:模板类型 0:景点 1:品牌 2:广告<br>"
            + "brandId:品牌ID<br>"
            + "sightsId:景点ID<br>"
            + "city:城市<br>"
            + "province:省份<br>"
            + "needRecommend:是否需要推荐 1:是 0:否<br>"
            + "coordinate:坐标 格式:经度,纬度<br>"
    )
    @PostMapping("list/{page}/{pageSize}")
    public ResponseBuild list(@PathVariable("page") int page, 
                            @PathVariable("pageSize") int pageSize, 
                            @RequestBody TemplateListParam param) {
        Page pageInfo = new Page<>();
        pageInfo.setCurrent(page);
        pageInfo.setSize(pageSize);
        IPage<VideoTemplateAppVo> result = videoTemplateService.selectPageVoApp(pageInfo, param);
        return ResponseBuild.success(result);
    }

    @ApiOperation(value = "获取模板详情", notes = "传参:<br>"
            + "id:模板ID<br>"
            + "coordinate:坐标 格式:经度,纬度<br>"
    )
    @PostMapping("detail")
    public ResponseBuild getDetail(@RequestBody TemplateDetailParam param) {
        VideoTemplateAppVo result = videoTemplateService.getDetailApp(param);
        return ResponseBuild.success(result);
    }

    @ApiOperation(value = "获取推荐模板列表", notes = "传参:<br>"
            + "templateType:模板类型 0:景点 1:品牌 2:广告<br>"
            + "brandId:品牌ID<br>"
            + "sightsId:景点ID<br>"
            + "city:城市<br>"
            + "province:省份<br>"
            + "coordinate:坐标 格式:经度,纬度<br>"
    )
    @PostMapping("recommend")
    public ResponseBuild getRecommendList(@RequestBody RecommendTemplateListParam param) {
        List<VideoTemplateAppVo> result = videoTemplateService.getTemplateListByRecommend(param);
        return ResponseBuild.success(result);
    }

    @ApiOperation(value = "获取极速模式结果", notes = "传参:<br>"
            + "templateType:模板类型 0:景点 1:品牌 2:广告<br>"
            + "brandId:品牌ID<br>"
            + "sightsId:景点ID<br>"
            + "city:城市<br>"
            + "province:省份<br>"
            + "coordinate:坐标 格式:经度,纬度<br>"
    )
    @PostMapping("super-speed")
    public ResponseBuild getSuperSpeedResult(@RequestBody TemplateListParam param) {
        SuperSpeedResultVo result = videoTemplateService.getSuperSpeedResult(param);
        return ResponseBuild.success(result);
    }
}