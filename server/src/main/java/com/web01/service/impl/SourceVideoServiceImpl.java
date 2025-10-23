package com.web01.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.web01.entity.SourceVideo;
import com.web01.mapper.SourceVideoMapper;
import com.web01.service.ISourceVideoService;
import com.web01.vo.SourceVideoVo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户上传的视频服务实现类
 */
@Service
public class SourceVideoServiceImpl extends ServiceImpl<SourceVideoMapper, SourceVideo> implements ISourceVideoService {

    @Override
    public IPage selectPageVoAdmin(Page<SourceVideo> page, SourceVideoVo sourceVideo) {
        QueryWrapper<SourceVideo> queryWrapper = new QueryWrapper<>();
        if (sourceVideo != null) {
            if (sourceVideo.getUserId() != null) {
                queryWrapper.eq("user_id", sourceVideo.getUserId());
            }
            if (sourceVideo.getVideoId() != null) {
                queryWrapper.like("video_id", sourceVideo.getVideoId());
            }
            if (sourceVideo.getFileType() != null) {
                queryWrapper.eq("file_type", sourceVideo.getFileType());
            }
            if (sourceVideo.getVerticalType() != null) {
                queryWrapper.eq("vertical_type", sourceVideo.getVerticalType());
            }
        }
        queryWrapper.eq("del_flag", false);
        queryWrapper.orderByDesc("create_time");
        
        return page(page, queryWrapper);
    }

    @Override
    public IPage selectPageVo(Page<SourceVideo> page, SourceVideo sourceVideo) {
        QueryWrapper<SourceVideo> queryWrapper = new QueryWrapper<>();
        if (sourceVideo != null) {
            if (sourceVideo.getUserId() != null) {
                queryWrapper.eq("user_id", sourceVideo.getUserId());
            }
            if (sourceVideo.getVideoId() != null) {
                queryWrapper.like("video_id", sourceVideo.getVideoId());
            }
            if (sourceVideo.getFileType() != null) {
                queryWrapper.eq("file_type", sourceVideo.getFileType());
            }
            if (sourceVideo.getVerticalType() != null) {
                queryWrapper.eq("vertical_type", sourceVideo.getVerticalType());
            }
        }
        queryWrapper.eq("del_flag", false);
        queryWrapper.eq("enable_flag", true);
        queryWrapper.orderByDesc("create_time");
        
        return page(page, queryWrapper);
    }

    @Override
    public SourceVideo selectOne(SourceVideo sourceVideo) {
        QueryWrapper<SourceVideo> queryWrapper = new QueryWrapper<>();
        if (sourceVideo.getId() != null) {
            queryWrapper.eq("id", sourceVideo.getId());
        }
        if (sourceVideo.getVideoId() != null) {
            queryWrapper.eq("video_id", sourceVideo.getVideoId());
        }
        if (sourceVideo.getUserId() != null) {
            queryWrapper.eq("user_id", sourceVideo.getUserId());
        }
        queryWrapper.eq("del_flag", false);
        
        return getOne(queryWrapper);
    }

    @Override
    public Long create(SourceVideo sourceVideo) {
        sourceVideo.setCreateTime(LocalDateTime.now());
        sourceVideo.setUpdateTime(LocalDateTime.now());
        sourceVideo.setDelFlag(false);
        if (sourceVideo.getEnableFlag() == null) {
            sourceVideo.setEnableFlag(true);
        }
        
        if (save(sourceVideo)) {
            return sourceVideo.getId();
        }
        return null;
    }

    @Override
    public String createList(List<SourceVideo> list) {
        if (list == null || list.isEmpty()) {
            return "列表为空";
        }
        
        for (SourceVideo sourceVideo : list) {
            sourceVideo.setCreateTime(LocalDateTime.now());
            sourceVideo.setUpdateTime(LocalDateTime.now());
            sourceVideo.setDelFlag(false);
            if (sourceVideo.getEnableFlag() == null) {
                sourceVideo.setEnableFlag(true);
            }
        }
        
        if (saveBatch(list)) {
            return "批量创建成功";
        }
        return "批量创建失败";
    }

    @Override
    public int update(SourceVideo sourceVideo) {
        sourceVideo.setUpdateTime(LocalDateTime.now());
        return updateById(sourceVideo) ? 1 : 0;
    }

    @Override
    public int delete(String id) {
        SourceVideo sourceVideo = getById(id);
        if (sourceVideo != null) {
            sourceVideo.setDelFlag(true);
            sourceVideo.setUpdateTime(LocalDateTime.now());
            return updateById(sourceVideo) ? 1 : 0;
        }
        return 0;
    }

    @Override
    public int delete(SourceVideo sourceVideo) {
        if (sourceVideo.getId() != null) {
            return delete(sourceVideo.getId().toString());
        }
        return 0;
    }

    @Override
    @Transactional
    public int handleDeleteExpireVideo(List<SourceVideo> list) {
        if (list == null || list.isEmpty()) {
            return 0;
        }
        
        int count = 0;
        for (SourceVideo sourceVideo : list) {
            if (delete(sourceVideo.getId().toString()) > 0) {
                count++;
            }
        }
        
        return count;
    }
} 