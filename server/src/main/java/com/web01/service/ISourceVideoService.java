package com.web01.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.web01.entity.SourceVideo;
import com.web01.vo.SourceVideoVo;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
* <p>
* 用户上传的视频 服务类
* </p>
*
* @author hzg
* @since 2023-02-01
*/

public interface ISourceVideoService extends IService<SourceVideo> {
    IPage selectPageVoAdmin(Page<SourceVideo> page, SourceVideoVo sourceVideo);


    IPage selectPageVo(Page<SourceVideo> page, SourceVideo sourceVideo);

    SourceVideo selectOne(SourceVideo sourceVideo);

    Long create(SourceVideo sourceVideo);

    String createList(List<SourceVideo> list);

    int update(SourceVideo sourceVideo);

    int delete(String id);

    int delete(SourceVideo sourceVideo);


    int handleDeleteExpireVideo(List<SourceVideo> list);
}
