package com.web01.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.web01.entity.VideoTemplate;
import com.web01.param.SearchNamesParam;
import com.web01.param.TemplateFindParam;
import com.web01.service.IVideoTemplateService;
import com.web01.response.ResponseBuild;
import com.web01.response.ResponseCode;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;


/**
 * <p>
 * 视频模版 内部接口
 * </p>
 *
 * @author hzg
 * @since 2023-02-01
 */
@RestController
@RequestMapping("/api/admin/video-template")
public class VideoTemplateController {

    @Autowired
    public IVideoTemplateService videoTemplateService;

    @PostMapping("list/{page}/{pageSize}")
    public ResponseBuild list(@PathVariable("page") int page, @PathVariable("pageSize") int pageSize, @RequestBody TemplateFindParam videoTemplate) {
        Page pageInfo = new Page<>();
        pageInfo.setCurrent(page);
        pageInfo.setSize(pageSize);
        IPage result = videoTemplateService.selectPageVo(pageInfo, videoTemplate);
        return ResponseBuild.success(result);
    }

    @PostMapping("queryOne")
    public ResponseBuild queryOne(@RequestBody VideoTemplate videoTemplate) {
        return ResponseBuild.success(videoTemplateService.selectOne(videoTemplate));
    }


    @PostMapping("delete/{id}")
    public ResponseBuild delete(@PathVariable("id") String id) {
        return ResponseBuild.success(videoTemplateService.delete(id));
    }

    @PostMapping("forceDelete/{id}")
    public ResponseBuild forceDelete(@PathVariable("id") String id) {
        return ResponseBuild.success(videoTemplateService.forceDelete(id));
    }


    @PostMapping("update")
    public ResponseBuild update(@RequestBody VideoTemplate videoTemplate) {
        if (StringUtils.isEmpty(videoTemplate.getId())) {
            return ResponseBuild.res(ResponseCode.PARAMS_NOT_EXIST);
        }
        return ResponseBuild.success(videoTemplateService.update(videoTemplate));
    }

    @PostMapping("create")
    public ResponseBuild create(@RequestBody VideoTemplate videoTemplate) {
        return ResponseBuild.success(videoTemplateService.create(videoTemplate));
    }

    @ApiOperation(value = "查找模版名称是否重复,返回重复的名称", notes = "传参:<br>"
            + "searchNames:素材名称,多个用英文逗号分隔<br>"
    )
    @PostMapping("searchNames")
    public ResponseBuild searchNames(@RequestBody SearchNamesParam param) {
        return ResponseBuild.success(videoTemplateService.searchNames(param));
    }

    @ApiOperation("批量创建")
    @PostMapping("batchCreate")
    public ResponseBuild batchCreate(@RequestBody List<VideoTemplate> list) {
        return ResponseBuild.success(videoTemplateService.batchCreate(list));
    }

}
