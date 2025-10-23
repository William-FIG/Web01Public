package com.web01.controller;

import com.alibaba.fastjson.JSON;
import com.aliyuncs.auth.sts.AssumeRoleResponse;
import com.aliyuncs.exceptions.ClientException;
import com.aliyuncs.vod.model.v20170321.RefreshUploadVideoResponse;
import com.web01.service.StsService;
import com.web01.param.OssSignatureParam;
import com.web01.param.RefreshUploadAuthParam;
import com.web01.param.VideoUploadAuthParam;
import com.web01.service.IMergeVideoService;
import com.web01.service.VodAuthService;
import com.web01.model.UploadAuthData;
import com.web01.exception.AppRunTimeException;
import com.web01.utils.AliOSSUtils;
import com.web01.vo.OssSignatureVo;
import com.web01.response.ResponseBuild;
//import com.web01.utils.WXUtils;
import com.web01.utils.SecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.util.Base64Utils;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.TimeUnit;

/**
 * @Author: hzg
 * @Date: 2021/6/29 4:25 下午
 */
@Log4j2
@Api(tags = "通用")
@RestController("app_CommonController")
@RequestMapping("/api/app/common")
public class CommonController {


    @Autowired
    private StsService stsService;
    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private VodAuthService vodAuthService;

    @Autowired
    public IMergeVideoService mergeVideoService;

    private static String key = "oss_sts_token";
    private static String video_auth_key = "video_sts_token";

//    @Autowired
//    private WXUtils wxUtils;


    /**
     * oss sts授权
     *
     * @return
     */
    @ApiOperation(value = "获取Oss Token", notes = "用于上传图片;<br>返回结果是经过Base64编码的json<br>")
    @RequestMapping(value = {"ossToken"}, method = RequestMethod.POST)
    public ResponseBuild<String> getStsAuth() {
        String result = redisTemplate.opsForValue().get(key);
        if (StringUtils.isEmpty(result)) {
            AssumeRoleResponse assumeRoleResponse = stsService.getStsTokenByPolicy(5);
            String authJson = JSON.toJSONString(assumeRoleResponse.getCredentials());
            result = Base64Utils.encodeToString(authJson.getBytes());
            redisTemplate.opsForValue().set(key, result, 3000, TimeUnit.SECONDS);
        }
        return ResponseBuild.success(result);
    }

    @ApiOperation(value = "测试STS Token", notes = "用于测试STS Token是否能正常获取")
    @RequestMapping(value = {"/test-sts"}, method = RequestMethod.GET)
    public ResponseBuild<String> testSts() {
        try {
            AssumeRoleResponse assumeRoleResponse = stsService.getStsTokenByPolicy(2);
            if (assumeRoleResponse != null) {
                return ResponseBuild.success("STS Token获取成功");
            } else {
                return ResponseBuild.error("STS Token获取失败");
            }
        } catch (Exception e) {
            log.error("测试STS Token失败", e);
            return ResponseBuild.error("测试STS Token失败: " + e.getMessage());
        }
    }

    @ApiOperation(value = "测试接口", notes = "用于测试JWT过滤器是否正常工作")
    @RequestMapping(value = {"/test"}, method = RequestMethod.GET)
    public ResponseBuild<String> test() {
        try {
            Long userId = SecurityUtils.getLoginAppUser().getId();
            return ResponseBuild.success("测试成功，用户ID: " + userId);
        } catch (Exception e) {
            log.error("测试接口失败", e);
            return ResponseBuild.error("测试失败: " + e.getMessage());
        }
    }

    @ApiOperation(value = "获取视频上传凭证", notes = "用于用户上传视频;<br>"
            + "fileType(必填):文件类型: 0:视频 1:图片<br>"
            + "因为文件的标题,文件名都由服务端生成,所以就不需要提供fileName,title参数<br>"

            + "<b>注意:</b><br>"
            + "如果是阿里云的sdk上传视频后,得到了object:\"sv/31324e64-1865836b55a/31324e64-1865836b55a.mp4\", 假设域名是`https://ycvod.cdxuexiao.cn`," +
            "需要手动拼接为`https://ycvod.cdxuexiao.cn/sv/31324e64-1865836b55a/31324e64-1865836b55a.mp4`,然后调用创建上传用户视频接口<br>"
    )
    @RequestMapping(value = {"/video/createUploadAuth"}, method = RequestMethod.POST)
    public ResponseBuild<UploadAuthData> createUploadAuth(@Validated @RequestBody VideoUploadAuthParam param) throws ClientException {
        System.out.println("=== CommonController.createUploadAuth() 被调用 ===");
        log.info("开始调用获取视频凭证传入的参数： " + JSON.toJSONString(param));
        
        try {
            System.out.println("开始获取用户ID...");
            Long userId = SecurityUtils.getLoginAppUser().getId();
            log.info("获取到用户ID: {}", userId);
            param.setUserId(userId);
            
            System.out.println("设置uploadType: " + param.getUploadType());
            
            // 允许传入不同的uploadType，不再强制设置为"0"
            // param.setUploadType("0");
            
            // 检查合成次数限制（仅对用户视频上传）
            if ("0".equals(param.getUploadType())) {
                System.out.println("检查合成次数限制...");
                boolean canMerge = mergeVideoService.canCanMergeVideo(userId);
                if (!canMerge) {
                    System.err.println("超过每天最大合成次数!禁止上传文件");
                    throw new AppRunTimeException("超过每天最大合成次数!禁止上传文件");
                }
                System.out.println("合成次数检查通过");
            }

            System.out.println("准备调用vodAuthService.createUploadAuth()...");
            UploadAuthData result = vodAuthService.createUploadAuth(param);
            System.out.println("vodAuthService.createUploadAuth() 调用成功");
            log.info("成功获取上传凭证: {}", JSON.toJSONString(result));
            return ResponseBuild.success(result);
            
        } catch (Exception e) {
            System.err.println("=== CommonController.createUploadAuth() 发生异常 ===");
            System.err.println("异常类型: " + e.getClass().getName());
            System.err.println("异常信息: " + e.getMessage());
            log.error("获取视频上传凭证失败", e);
            throw new AppRunTimeException("获取视频上传凭证失败: " + e.getMessage());
        }
    }

    @ApiOperation(value = "刷新视频上传凭证", notes = "上传视频超时后,刷新视频上传凭证;<br>目前只有上传视频时需要使用,上传图片失败请重新获取上传凭证;")
    @RequestMapping(value = {"/video/refreshUploadAuth"}, method = RequestMethod.POST)
    public ResponseBuild<RefreshUploadVideoResponse> refreshUploadAuth(@Validated @RequestBody RefreshUploadAuthParam param) throws ClientException {
        return ResponseBuild.success(vodAuthService.refreshUploadAuth(param));
    }


    /**
     * 获取Oss上传签名
     *
     * @return
     */
    @ApiOperation(value = "获取Oss上传签名", notes = "用于微信小程序上传图片;")
    @RequestMapping(value = {"getOssSignature"}, method = RequestMethod.POST)
    public ResponseBuild<OssSignatureVo> getOssSignature(@Validated @RequestBody OssSignatureParam param) {

        return ResponseBuild.success(AliOSSUtils.getSignature(param.getKey()));
    }

}
