package com.web01.controller;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson.JSON;
import com.aliyuncs.exceptions.ClientException;
import com.aliyuncs.vod.model.v20170321.RefreshUploadVideoResponse;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.web01.param.*;
import com.web01.vo.AppMergeVideoVo;
import com.web01.entity.MergeVideo;
import com.web01.entity.SourceVideo;
import com.web01.param.ThirdLoginParam;
import com.web01.vo.ThirdLoginResult;
import com.web01.vo.ThirdUserVo;
import com.web01.service.IUserService;
import com.web01.service.IMergeVideoService;
import com.web01.service.ISourceVideoService;
import com.web01.service.IThirdPlatformService;
import com.web01.service.VodAuthService;
import com.web01.model.UploadAuthData;
import com.web01.ignoreauth.IgnoreAuth;
import com.web01.exception.AppRunTimeException;
import com.web01.entity.LoginUser;
import com.web01.response.ResponseBuild;
import com.web01.response.ResponseCode;
import com.web01.entity.LoginAppUser;
import com.web01.service.TokenService;
import com.web01.common.AppThirdToken;
import com.web01.utils.SecurityUtils;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import com.github.xiaoymin.knife4j.annotations.ApiSort;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@Log4j2
@ApiSort(value = 1)
@Api(tags = "第三方平台相关")
@RequestMapping("/api/third")
@RestController("thirdThirdPlatformController")
public class ThirdPlatformController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private TokenService tokenService;


    @Autowired
    private IUserService userService;

    @Autowired
    private IThirdPlatformService thirdPlatformService;

    @Autowired
    public ISourceVideoService sourceVideoService;

    @Autowired
    public IMergeVideoService mergeVideoService;

    @Autowired
    private VodAuthService vodAuthService;

    @ApiOperationSupport(order = 1)
    @ApiOperation(value = "登录", notes = "")
    @PostMapping(value = "login")
    @IgnoreAuth
    public ResponseBuild<ThirdLoginResult> login(@Validated @RequestBody ThirdLoginParam param) {


        Authentication authentication = null;
        try {
            // WXProvider -> authenticate
            authentication = authenticationManager.authenticate(new AppThirdToken(param.getName(), param.getPassword()));
        } catch (Exception e) {
            e.printStackTrace();
            if (e instanceof BadCredentialsException) {
                throw new AppRunTimeException(ResponseCode.LOGIN_FAIL);
            } else {
                throw new AppRunTimeException(e.getMessage());
            }
        }
        LoginAppUser loginUser = (LoginAppUser) authentication.getPrincipal();
        String token = tokenService.createToken(loginUser);

        ThirdLoginResult result = new ThirdLoginResult();
        result.setToken(token);

        return ResponseBuild.success(result);

    }

    @ApiOperation("获取用户信息")
    @ApiOperationSupport(order = 2)
    @PostMapping(value = "getUserInfo")
    public ResponseBuild<ThirdUserVo> getInfo() {
        Long userId = SecurityUtils.getUserId();
        ThirdUserVo result = thirdPlatformService.getInfoByUserId(userId);

        //结果是null,token有问题,清除token
        if (result == null) {
            LoginAppUser loginAppUser = SecurityUtils.getLoginAppUser();
            tokenService.delLoginUser(loginAppUser.getToken(), LoginUser.USER_TYPE_THIRD);
            SecurityContextHolder.clearContext();

            return ResponseBuild.res(ResponseCode.TOKEN_FAIL);
        }
        return ResponseBuild.success(result);
    }


    @ApiOperation("退出登录")
    @PostMapping(value = "logout")
    @ApiOperationSupport(order = 3)
    public ResponseBuild logout() {
        LoginAppUser loginAppUser = SecurityUtils.getLoginAppUser();
        tokenService.delLoginUser(loginAppUser.getToken(), LoginUser.USER_TYPE_THIRD);
        SecurityContextHolder.clearContext();
        return ResponseBuild.success();
    }


    @ApiOperationSupport(order = 4)
    @ApiOperation(value = "获取视频上传凭证", notes = "用于用户上传视频;<br>"
            + "fileType(必填):文件类型: 0:视频 1:图片<br>"
            + "因为文件的标题,文件名都由服务端生成,所以就不需要提供fileName,title参数<br>"

            + "<b>注意:</b><br>"
            + "如果是阿里云的sdk上传视频后,得到了object:\"sv/31324e64-1865836b55a/31324e64-1865836b55a.mp4\", 假设域名是`https://vod.llx1888.com/`," +
            "需要手动拼接为`https://vod.llx1888.com/sv/31324e64-1865836b55a/31324e64-1865836b55a.mp4`,然后调用创建上传用户视频接口<br>"
    )
    @RequestMapping(value = {"/video/createUploadAuth"}, method = RequestMethod.POST)
    public ResponseBuild<UploadAuthData> createUploadAuth(@Validated @RequestBody VideoUploadAuthParam param) throws ClientException {
        log.info("开始调用获取视频凭证传入的参数： " + JSON.toJSONString(param));
        Long userId = SecurityUtils.getLoginAppUser().getId();
        param.setUserId(userId);
        //限制为 0:上传用户视频
        param.setUploadType("0");
//        boolean canMerge = mergeVideoService.canCanMergeVideo(userId);
//        if (!canMerge) {
//            throw new AppRunTimeException("超过每天最大合成次数!禁止上传文件");
//        }
        return ResponseBuild.success(vodAuthService.createUploadAuth(param));
    }

    @ApiOperationSupport(order = 5)
    @ApiOperation(value = "刷新视频上传凭证", notes = "上传视频超时后,刷新视频上传凭证;<br>目前只有上传视频时需要使用,上传图片失败请重新获取上传凭证;")
    @RequestMapping(value = {"/video/refreshUploadAuth"}, method = RequestMethod.POST)
    public ResponseBuild<RefreshUploadVideoResponse> refreshUploadAuth(@Validated @RequestBody RefreshUploadAuthParam param) throws ClientException {
        return ResponseBuild.success(vodAuthService.refreshUploadAuth(param));
    }

    @ApiOperationSupport(order = 6)
    @ApiOperation(value = "创建用户视频-批量", notes = "参数:<br>"
            + "platformOpenid:(必填)其它平台的用户openid<br>"
            + "videoList列表中的数据:<br>"
            + "     videoId:(必填)视频id<br>"
            + "     videoUrl:(必填)视频地址<br>"
            + "     fileType:(必填)0 视频 1图片<br>"
            + "     durationMs:(必填) 视频时长(ms),如果是图片,可以填0<br>"
            + "     videoName:(选填) 视频名称(在素材库的名称,不填默认使用vod的id)<br>"
            + "具体请看参数说明<br>"

            + "<b>返回结果是多个用户视频id,英文逗号分隔</b><br>"
            + "<b>调用该接口会自动把素材添加到用户的素材库</b><br>"
    )
    @PostMapping("/video/createUserVideoList")
    public ResponseBuild<String> createList(@Validated @RequestBody VideoListParam param) {
        Long userId = SecurityUtils.getUserId();
        List<SourceVideo> list = new ArrayList<>();

        for (VideoParam videoParam : param.getVideoList()) {
            videoParam.setUserId(userId);
            SourceVideo sourceVideo = BeanUtil.copyProperties(videoParam, SourceVideo.class);
            sourceVideo.setFormType(SourceVideo.FROM_TYPE_PLATFORM);
            sourceVideo.setPlatformOpenid(param.getPlatformOpenid());
            list.add(sourceVideo);
        }

        return ResponseBuild.success(sourceVideoService.createList(list));
    }

    @ApiOperationSupport(order = 7)
    @ApiOperation(value = "发起合成视频", notes = "参数:<br>"
            + "mergeMode:(必填)合成模式: 0; 单条视频模式   默认是0<br>"
            + "platformOpenid:(必填)其它平台的用户openid<br>"
            + "videoTemplateId:(必填)视频模版id<br>"
            + "userVideoIdList:(必填) 选择的用户视频的 videoId 列表<br>"
            + "userVideoVolumeList:(选填) 用户上传的视频的音量 0: 静音 1:原声 ;顺序和userVideoIdList要对应<br>"
            + "previewVideoId:(选填) 预览视频id;合成同款时使用 ; mergeMode=0时选填;mergeMode=1时,必填;<br>"
            + "<b>注意:</b>该接口只是提交合成参数,参数校验通过后就返回结果了,真正的调用合成是通过定时任务触发.<br>"
    )
    @PostMapping("/video/mergeVideo")
    public ResponseBuild<Integer> mergeVideo(@RequestBody MergeVideoParam param) throws Exception {
        Long userId = SecurityUtils.getLoginAppUser().getId();
        param.setUserId(userId);

        int i = Math.toIntExact(mergeVideoService.mergeVideoApp(param));
        mergeVideoService.addMergeVideoCount(userId);

        return ResponseBuild.success(i);
    }

    @ApiOperationSupport(order = 8)
    @ApiOperation(value = "获取合成视频列表", notes = "参数:<br>"
            + "mergeStatus(必填):合成状态<br>"
            + "platformOpenid(必填):其它平台的用户openid<br>"
            + "timeOrder:时间排序asc 升序 desc 倒序,默认是desc<br>"
            + "anchorId:描点:合成视频id,如果有该参数,则查找该id之后的数据(不包括该id)<br>"
            + "videoTemplateId:视频模版id<br>"
            + "sightsId:景点id<br>"
            + "brandId:品牌id<br>"
    )
    @PostMapping("/video/mergeVideoList/{page}/{pageSize}")
    public ResponseBuild<IPage<AppMergeVideoVo>> mergeVideoList(@PathVariable("page") int page, @PathVariable("pageSize") int pageSize, @RequestBody MergeVideoFindParam param) {
        Long userId = SecurityUtils.getLoginAppUser().getId();

        Page pageInfo = new Page<>();
        pageInfo.setCurrent(page);
        pageInfo.setSize(pageSize);
        param.setUserId(userId);
        IPage result = mergeVideoService.selectPageVoApp(pageInfo, param);
        return ResponseBuild.success(result);
    }


    @ApiOperationSupport(order = 9)
    @ApiOperation(value = "获取合成视频信息", notes = "参数:<br>"
            + "id:(必填)合成视频Id<br>"
    )
    @PostMapping("/video/getMergeVideo")
    @IgnoreAuth
    public ResponseBuild<AppMergeVideoVo> getMergeVideo(@RequestBody MergeVideo param) {
        if (param.getId() == null) {
            throw new AppRunTimeException("id不能为空!");
        }

        return ResponseBuild.success(mergeVideoService.selectOneApp(param));
    }


}
