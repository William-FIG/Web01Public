package com.web01.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.web01.entity.Tag;
import com.web01.entity.TemplateType;
import com.web01.entity.TemplateTypeTag;
import com.web01.param.TemplateTypeTagsParam;
import com.web01.vo.TemplateTypeVo;
import com.web01.service.ITemplateTypeService;
import com.web01.mapper.TagMapper;
import com.web01.mapper.TemplateTypeMapper;
import com.web01.mapper.TemplateTypeTagMapper;
import com.web01.utils.SnowFlakeUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;


/**
 * <p>
 * 模版类型 服务实现类
 * </p>
 *
 * @author hzg
 * @since 2023-02-24
 */
@Service
public class TemplateTypeServiceImpl extends ServiceImpl<TemplateTypeMapper, TemplateType> implements ITemplateTypeService {

    @Autowired
    private TemplateTypeMapper templateTypeMapper;

    @Autowired
    private TemplateTypeTagMapper templateTypeTagMapper;

    @Autowired
    private TagMapper tagMapper;

    @Override
    public IPage<TemplateType> selectPageVo(Page<TemplateType> page, TemplateTypeVo templateType) {
        QueryWrapper<TemplateType> queryWrapper = new QueryWrapper<>(templateType);
        queryWrapper.orderByAsc("type");
        queryWrapper.orderByDesc("create_time");
        queryWrapper.lambda().like(StrUtil.isNotEmpty(templateType.getName()), TemplateType::getName, templateType.getName());
        templateType.setName(null);
        IPage result = templateTypeMapper.selectPage(page, queryWrapper);

        if (!result.getRecords().isEmpty()) {
            List<TemplateType> list = result.getRecords();
            result.setRecords(this.covertVoList(list));
        }
        return result;
    }

    private List<TemplateTypeVo> covertVoList(List<TemplateType> list) {
        if (list.isEmpty()) {
            return Collections.emptyList();
        }
        Set<Long> ids = list.stream().map(p -> p.getId()).collect(Collectors.toSet());

        QueryWrapper<TemplateTypeTag> templateTypeTagQueryWrapper = new QueryWrapper<>();
        templateTypeTagQueryWrapper.lambda().in(TemplateTypeTag::getTemplateTypeId, ids);
        List<TemplateTypeTag> templateTypeTagList = templateTypeTagMapper.selectList(templateTypeTagQueryWrapper);

        Map<Long, List<Long>> map = templateTypeTagList.stream().collect(Collectors.groupingBy(TemplateTypeTag::getTemplateTypeId, Collectors.mapping(TemplateTypeTag::getTagId, Collectors.toList())));
        Set<Long> tagIds = templateTypeTagList.stream().map(p -> p.getTagId()).collect(Collectors.toSet());

        List<Tag> tagList = Collections.emptyList();
        if (!tagIds.isEmpty()) {
            tagList = tagMapper.selectBatchIds(tagIds);

        }
        List<Tag> finalTagList = tagList;
        List<TemplateTypeVo> voList = list.stream().map(p -> {
            TemplateTypeVo temp = BeanUtil.copyProperties(p, TemplateTypeVo.class);

            List<Tag> tags = finalTagList.stream().filter(k -> map.getOrDefault(p.getId(), Collections.emptyList()).contains(k.getId())).collect(Collectors.toList());
            temp.setTagList(tags);
            return temp;
        }).collect(Collectors.toList());

        return voList;
    }

    @Override
    public TemplateTypeVo selectOne(TemplateTypeVo templateType) {
        QueryWrapper<TemplateType> queryWrapper = new QueryWrapper<>(templateType);
        TemplateType find = templateTypeMapper.selectOne(queryWrapper);
        if (find != null) {
            TemplateTypeVo vo = this.covertVoList(Arrays.asList(find)).get(0);
            return vo;
        }
        return null;
    }

    @Override
    @Transactional
    public int create(TemplateTypeVo templateType) {
        templateType.setId(SnowFlakeUtil.getInstance().nextId());
        int i = templateTypeMapper.insert(templateType);
        if (StrUtil.isNotEmpty(templateType.getTagIds())) {
            List<TemplateTypeTag> templateTypeTagList = Arrays.stream(templateType.getTagIds().split(",")).map(p -> {
                TemplateTypeTag temp = new TemplateTypeTag();
                temp.setId(SnowFlakeUtil.getInstance().nextId());
                temp.setTagId(Long.valueOf(p));
                temp.setTemplateTypeId(templateType.getId());
                return temp;
            }).collect(Collectors.toList());
            if (!templateTypeTagList.isEmpty()) {
                templateTypeTagMapper.insertOrUpdateList(templateTypeTagList);
            }
        }

        return i;
    }

    @Override
    @Transactional
    public int update(TemplateTypeVo templateType) {
        int i = templateTypeMapper.updateById(templateType);

        //没有修改标签关联,直接返回
        if (templateType.getTagIds() == null) {
            return i;
        }
        //先删除所有的标签关联
        QueryWrapper<TemplateTypeTag> deleteQuery = new QueryWrapper<>();
        deleteQuery.lambda().eq(TemplateTypeTag::getTemplateTypeId, templateType.getId());
        templateTypeTagMapper.delete(deleteQuery);

        //再新建关联
        if (StrUtil.isNotEmpty(templateType.getTagIds())) {
            List<TemplateTypeTag> templateTypeTagList = Arrays.stream(templateType.getTagIds().split(",")).map(p -> {
                TemplateTypeTag temp = new TemplateTypeTag();
                temp.setId(SnowFlakeUtil.getInstance().nextId());
                temp.setTagId(Long.valueOf(p));
                temp.setTemplateTypeId(templateType.getId());
                return temp;
            }).collect(Collectors.toList());
            if (!templateTypeTagList.isEmpty()) {
                templateTypeTagMapper.insertOrUpdateList(templateTypeTagList);
            }
        }

        return i;
    }

    @Override
    @Transactional
    public int delete(String id) {
        //先删除所有的标签关联
        QueryWrapper<TemplateTypeTag> deleteQuery = new QueryWrapper<>();
        deleteQuery.lambda().eq(TemplateTypeTag::getTemplateTypeId, id);
        templateTypeTagMapper.delete(deleteQuery);

        //再删除自身
        int i = templateTypeMapper.deleteById(id);
        return i;
    }

    /**
     * 为模版类型设置可用标签
     *
     * @param param
     * @return
     */
    @Override
    @Transactional
    public int setTags(TemplateTypeTagsParam param) {
        List<TemplateTypeTag> list = param.getTagsIds().stream().map(p -> {
            TemplateTypeTag temp = new TemplateTypeTag();
            temp.setId(SnowFlakeUtil.getInstance().nextId());
            temp.setTagId(p);
            temp.setTemplateTypeId(param.getTemplateTypeId());
            return temp;
        }).collect(Collectors.toList());
        if (!list.isEmpty()) {
            return templateTypeTagMapper.insertOrUpdateList(list);
        }
        return 0;
    }

    /**
     * 模版类型删除可用标签
     *
     * @param param
     * @return
     */
    @Override
    @Transactional
    public int removeTags(TemplateTypeTagsParam param) {
        QueryWrapper<TemplateTypeTag> deleteQuery = new QueryWrapper<>();
        deleteQuery.lambda()
                .eq(TemplateTypeTag::getTemplateTypeId, param.getTemplateTypeId())
                .in(TemplateTypeTag::getTagId, param.getTagsIds())
        ;
        return templateTypeTagMapper.delete(deleteQuery);


    }
}
