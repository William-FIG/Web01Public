package com.web01.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.web01.param.TemplateTypeTagsParam;
import com.web01.vo.TemplateTypeVo;
import com.web01.service.ITemplateTypeService;
import com.web01.response.ResponseBuild;
import com.web01.response.ResponseCode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;


/**
 * <p>
 * 模版类型 内部接口
 * </p>
 *
 * @author hzg
 * @since 2023-02-24
 */
@RestController
@RequestMapping("/api/admin/template-type")
public class TemplateTypeController {

    @Autowired
    public ITemplateTypeService templateTypeService;

    @PostMapping("list/{page}/{pageSize}")
    public ResponseBuild list(@PathVariable("page") int page, @PathVariable("pageSize") int pageSize, @RequestBody TemplateTypeVo templateType) {
        Page pageInfo = new Page<>();
        pageInfo.setCurrent(page);
        pageInfo.setSize(pageSize);
        IPage result = templateTypeService.selectPageVo(pageInfo, templateType);
        return ResponseBuild.success(result);
    }

    @PostMapping("queryOne")
    public ResponseBuild queryOne(@RequestBody TemplateTypeVo templateType) {
        return ResponseBuild.success(templateTypeService.selectOne(templateType));
    }


    @PostMapping("delete/{id}")
    public ResponseBuild delete(@PathVariable("id") String id) {
        return ResponseBuild.success(templateTypeService.delete(id));
    }

    @PostMapping("update")
    public ResponseBuild update(@RequestBody TemplateTypeVo templateType) {
        if (StringUtils.isEmpty(templateType.getId())) {
            return ResponseBuild.res(ResponseCode.PARAMS_NOT_EXIST);
        }
        return ResponseBuild.success(templateTypeService.update(templateType));
    }

    @PostMapping("create")
    public ResponseBuild create(@RequestBody TemplateTypeVo templateType) {
        return ResponseBuild.success(templateTypeService.create(templateType));
    }

    @PostMapping("setTags")
    public ResponseBuild setTags(@RequestBody TemplateTypeTagsParam param) {
        return ResponseBuild.success(templateTypeService.setTags(param));
    }

    @PostMapping("removeTags")
    public ResponseBuild removeTags(@RequestBody TemplateTypeTagsParam param) {
        return ResponseBuild.success(templateTypeService.removeTags(param));
    }


}
