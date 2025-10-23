package com.web01.utils;

import cn.hutool.crypto.SecureUtil;
import com.alibaba.fastjson.JSON;
import com.aliyun.ice20201109.Client;
import com.aliyun.ice20201109.models.DeleteMediaInfosRequest;
import com.aliyun.ice20201109.models.DeleteMediaInfosResponse;
import com.aliyun.ice20201109.models.GetMediaProducingJobRequest;
import com.aliyun.ice20201109.models.GetMediaProducingJobResponse;
import com.aliyun.teaopenapi.models.Config;
import com.aliyuncs.DefaultAcsClient;
import com.aliyuncs.auth.sts.AssumeRoleResponse;
import com.aliyuncs.exceptions.ClientException;
import com.aliyuncs.profile.DefaultProfile;
import com.aliyuncs.vod.model.v20170321.*;
import com.web01.common.VideoConstants;
import com.web01.exception.AppRunTimeException;
import com.web01.utils.Global;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.codec.binary.Base64;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Author:hzg 2
 * @Date:Created in 10:16 2023/2/6
 * @Description: vod 视频点播 工具
 */
@Log4j2
public class VodUtil {
    //http 回调鉴权 密钥
    private static final String privateKey = "Gemo2023";

    private static final String baseUrl = VideoConstants.BASE_URL;

    //回调url
    private static final String callbackUrl = baseUrl + "/common/iceVideoCallback";
    //回调url
    private static final String callbackUrlIce = baseUrl + "/common/iceVideoCallback";
    // 默认的地区
    private static final String REGION_ID = VideoConstants.REGION_ID;
    // RAM 子账号的 AccessKeyId
    private static final String RAM_ACCESS_KEY_ID = Global.getProperty("aliyun.accessKeyId");
    // RAM 子账号的 AccessKeySecret
    private static final String RAM_ACCESS_KEY_SECRET = Global.getProperty("aliyun.accessKeySecret");

    // static {
    //     log.info("callbackUrl: {}", callbackUrl);
    //     log.info("VodUtil初始化 - REGION_ID: {}", REGION_ID);
    //     log.info("VodUtil初始化 - RAM_ACCESS_KEY_ID: {}", RAM_ACCESS_KEY_ID);
    //     log.info("VodUtil初始化 - RAM_ACCESS_KEY_SECRET: {}", RAM_ACCESS_KEY_SECRET != null ? "***" : "null");
    // }

    // private VodUtil() {

    // }

    private static DefaultAcsClient acsClient = null;

    //智能媒体服务
    private static Client iceClient = null;

    // /**
    //  * 获取ICE回调URL
    //  * @return ICE回调URL
    //  */
    // public static String getCallbackUrlIce() {
    //     return callbackUrlIce;
    // }

    // /**
    //  * 获取VOD回调URL
    //  * @return VOD回调URL
    //  */
    // public static String getCallbackUrl() {
    //     return callbackUrl;
    // }

    /**
     * 将上述三个字段进行拼接，字段中间以竖线（|）分割，后计算MD5值，即：
     * MD5Content = 回调URL|X-VOD-TIMESTAMP|PrivateKey
     * X-VOD-SIGNATURE = md5sum(MD5Content)
     *
     * @param timestamp
     * @return
     */
    public static String sign(String callbackUrl, String timestamp) {
        String s = callbackUrl + "|" + timestamp + "|" + privateKey;
        return SecureUtil.md5(s);
    }

    /**
     * 校验:
     * 自己生成的 sign 与 回调中的sign 相同 则校验通过
     *
     * @param timestamp
     * @param sign
     * @return
     */
    public static Boolean verify(String timestamp, String sign) {
        return sign.equals(sign(callbackUrl, timestamp));
    }

    /**
     * 校验:
     * 自己生成的 sign 与 回调中的sign 相同 则校验通过
     *
     * @param timestamp
     * @param sign
     * @return
     */
    public static Boolean verifyIce(String timestamp, String sign) {
        return sign.equals(sign(callbackUrlIce, timestamp));
    }

    /**
     * RAM 子账号直接创建用于请求的客户端。 该 客户端(DefaultAcsClient) 是可以复用的，高并发的情况下可能出错。
     *
     * @return VOD请求的客户端
     */
    public static DefaultAcsClient defaultAcsClient() {
        if (acsClient == null) {
            DefaultProfile profile = DefaultProfile.getProfile(REGION_ID, RAM_ACCESS_KEY_ID, RAM_ACCESS_KEY_SECRET);
            acsClient = new DefaultAcsClient(profile);
        }
        return acsClient;
    }


    /**
     * RAM 子账号直接创建用于请求的客户端。 该 客户端(DefaultAcsClient) 是可以复用的，高并发的情况下可能出错。
     *
     * @return VOD请求的客户端
     */
    public static Client defaultIceClient() throws Exception {
        if (iceClient == null) {
            Config config = new Config();
            config.accessKeyId = RAM_ACCESS_KEY_ID;
            config.accessKeySecret = RAM_ACCESS_KEY_SECRET;
            config.endpoint = "ice." + REGION_ID + ".aliyuncs.com";
            config.regionId = REGION_ID;
            iceClient = new Client(config);
        }
        return iceClient;
    }

    /**
     * 通过 STS 创建客户端，此时的请求需要加上从 STS 获得的 SecurityToken
     *
     * @param assumeRoleResponse STS
     * @return VOD请求的客户端
     */
    public static DefaultAcsClient defaultAcsClient(AssumeRoleResponse assumeRoleResponse) {
        DefaultProfile profile = DefaultProfile.getProfile(REGION_ID,
                assumeRoleResponse.getCredentials().getAccessKeyId(),
                assumeRoleResponse.getCredentials().getAccessKeySecret());
        return new DefaultAcsClient(profile);
    }

    /**
     * 对 Base64 的数据进行解密。
     *
     * @param s 加密后的字符串
     * @return 解密后的字符串
     * @throws
     * @throws Exception
     */
    public static String decodeBase64(String s) throws Exception {
        String result = "";
        if (s != null) {
            Base64 decoder = new Base64();
            byte[] b = decoder.decode(s);
            result = new String(b, "utf-8");
        }
        return result;
    }

    /**
     * 对字符串 Base64 的方式加密，用于传递数据到前台
     *
     * @param s 即将加密的字符串
     * @return 加密后的字符串
     */
    public static String encodeBase64(String s) {
        String result = "";
        if (s != null) {
            Base64 encoder = new Base64();
            result = encoder.encodeAsString(s.getBytes());
        }
        return result;
    }


    /**
     * 获取 视频 信息，目前用来获取其封面
     * 单用户QPS限制为100次/秒。
     *
     * @param videoId 视频在云点播的ID
     * @return 视频信息
     * @throws Exception
     */
    public static GetVideoInfoResponse getVideoInfo(String videoId) throws Exception {
        GetVideoInfoRequest request = new GetVideoInfoRequest();
        request.setVideoId(videoId);
        return defaultAcsClient().getAcsResponse(request);
    }

    /**
     * 根据 视频 信息，目前只用来获取视频的路径(fileUrl)与持续时间(duration)
     * 单用户QPS限制为100次/秒。
     *
     * @param videoId 视频ID
     * @return 视频信息
     * @throws Exception
     */
    public static GetMezzanineInfoResponse getMezzanineInfo(String videoId) throws Exception {
        GetMezzanineInfoRequest request = new GetMezzanineInfoRequest();
        request.setVideoId(videoId);
        request.setAdditionType("video");
        return defaultAcsClient().getAcsResponse(request);
    }

    /**
     * 获取 图片 信息
     *
     * @param imageId 图片在云点播的ID
     * @return 图片信息
     * @throws Exception
     */
    public static GetImageInfoResponse getImageinfo(String imageId) throws Exception {
        GetImageInfoRequest request = new GetImageInfoRequest();
        request.setImageId(imageId);
        return defaultAcsClient().getAcsResponse(request);
    }

    // /**
    //  * 获取视频播放地址
    //  *
    //  * @param videoId 视频在云点播的ID
    //  * @return
    //  * @throws Exception
    //  */
    // public static GetPlayInfoResponse getPlayInfo(String videoId) throws Exception {
    //     GetPlayInfoRequest request = new GetPlayInfoRequest();
    //     request.setVideoId(videoId);
    //     return defaultAcsClient().getAcsResponse(request);
    // }


    /**
     * 根据视频 ID 删除云点播平台上的视频
     *
     * @param videoIds 视频ID 集合 最多20个
     * @return
     * @throws Exception
     */
    public static DeleteVideoResponse deleteVideo(Collection<String> videoIds) throws Exception {
        if (videoIds.isEmpty() || videoIds.size() > 20) {
            throw new AppRunTimeException("超出长度限制!");
        }
        DeleteVideoRequest request = new DeleteVideoRequest();
        String s = videoIds.stream().collect(Collectors.joining(","));
        log.info("删除vod视频ids:" + s);
        request.setVideoIds(s);
        DeleteVideoResponse response = defaultAcsClient().getAcsResponse(request);

        log.info("删除视频结果:" + JSON.toJSONString(response));
        return response;
    }

    /**
     * 根据 ID vod的图片
     *
     * @param videoIds ID 集合
     * @return
     * @throws Exception
     */
    public static DeleteImageResponse deleteImage(Collection<String> videoIds) throws Exception {
        if (videoIds.isEmpty()) {
            throw new AppRunTimeException("超出长度限制!");
        }
        DeleteImageRequest request = new DeleteImageRequest();
        String s = videoIds.stream().collect(Collectors.joining(","));
        log.info("删除vod图片ids:" + s);
        request.setDeleteImageType("ImageId");
        request.setImageIds(s);
        DeleteImageResponse response = defaultAcsClient().getAcsResponse(request);

        log.info("删除vod图片结果:" + JSON.toJSONString(response));
        return response;
    }


    /**
     * ICE 智能媒体服务
     * 根据视频 ID 删除云点播平台上的视频
     *
     * @param mediaIds 视频ID 集合 最多20个
     * @return
     * @throws Exception
     */
    public static DeleteMediaInfosResponse deleteIceVideo(Collection<String> mediaIds) throws Exception {

        DeleteMediaInfosRequest request = new DeleteMediaInfosRequest();
        String s = mediaIds.stream().collect(Collectors.joining(","));
        log.info("删除ice媒资ids:" + s);
        request.setMediaIds(s);
        DeleteMediaInfosResponse response = defaultIceClient().deleteMediaInfos(request);

        log.info("删除ice媒资结果:" + JSON.toJSONString(response));
        return response;
    }


    /**
     * 搜索媒资
     *
     * @param cateId    分类id
     * @param startTime 开始时间  例如 2021-07-15 08:00:00
     * @param endTime   结束时间   例如 2021-07-16 08:00:00
     * @param  searchType video（默认值）：视频。     * audio：音频。 image：图片。attached：辅助媒资。
     * @return
     * @throws ClientException
     */
    public static List<SearchMediaResponse.Media> searchMedia(Long cateId, String startTime, String endTime,String searchType) throws ClientException {
        SearchMediaRequest request = new SearchMediaRequest();
        request.setFields("Title,Status");
//        CateId = #1 and
        String match = "CateId = #1 and  CreationTime in ('#2','#3') ";
        String matchT = match.replace("#1", cateId + "")
                .replace("#2", startTime)
                .replace("#3", endTime);
        request.setMatch(matchT);

//
        // request.setMatch("Status in ('Normal','Checking') and CreationTime = ('2018-07-01T08:00:00Z','2018-08-01T08:00:00Z')");

        request.setPageNo(1);
        request.setPageSize(100);
        request.setSearchType(searchType);
        request.setSortBy("CreationTime:Desc");

        List<SearchMediaResponse.Media> allList = new ArrayList<>();
        int pageNo = 1;
        boolean finish = false;
        while (!finish) {
            System.out.println("第" + pageNo + "次获取数据");
            SearchMediaResponse response = defaultAcsClient().getAcsResponse(request);

            if (response.getMediaList() != null && response.getMediaList().size() > 0) {
                allList.addAll(response.getMediaList());
                System.out.print("Total = " + response.getTotal() + "\n");
                System.out.print("nowSize = " + allList.size() + "\n");
                System.out.print("ScrollToken = " + response.getScrollToken() + "\n");
                if (response.getTotal() > allList.size()) {
                    pageNo++;
                    request.setPageNo(pageNo);
                    request.setScrollToken(response.getScrollToken());
                } else {
                    finish = true;
                }

            } else {
                finish = true;
            }
        }
        return allList;

    }


    /**
     * 搜索媒资
     * @param videoIdList  VideoId列表
     * @return
     * @throws ClientException
     */
    public static List<SearchMediaResponse.Media> searchMediaByVideoIds(List<String> videoIdList) throws ClientException {
        SearchMediaRequest request = new SearchMediaRequest();
        request.setFields("Title,Status,Size,Duration,VideoId,StorageLocation");
//        CateId = #1 and
        String match = "VideoId in (#1) ";
        String matchT = match.replace("#1",videoIdList.stream().collect(Collectors.joining("','","'","'")));
        request.setMatch(matchT);

//
        // request.setMatch("Status in ('Normal','Checking') and CreationTime = ('2018-07-01T08:00:00Z','2018-08-01T08:00:00Z')");

        request.setPageNo(1);
        request.setPageSize(100);
//        request.setSearchType(searchType);
        request.setSortBy("CreationTime:Desc");

        List<SearchMediaResponse.Media> allList = new ArrayList<>();
        int pageNo = 1;
        boolean finish = false;
        while (!finish) {
            System.out.println("第" + pageNo + "次获取数据");
            SearchMediaResponse response = defaultAcsClient().getAcsResponse(request);

            if (response.getMediaList() != null && response.getMediaList().size() > 0) {
                allList.addAll(response.getMediaList());
                System.out.print("Total = " + response.getTotal() + "\n");
                System.out.print("nowSize = " + allList.size() + "\n");
                System.out.print("ScrollToken = " + response.getScrollToken() + "\n");
                if (response.getTotal() > allList.size()) {
                    pageNo++;
                    request.setPageNo(pageNo);
                    request.setScrollToken(response.getScrollToken());
                } else {
                    finish = true;
                }

            } else {
                finish = true;
            }
        }
        return allList;

    }

    /**
     * 获取ICE合成视频的URL
     * @param jobId ICE合成任务的JobId
     * @return 包含MediaURL的响应对象
     * @throws Exception
     */
    public static GetMediaProducingJobResponse getIceVideoUrl(String jobId) throws Exception {
        log.info("开始获取ICE合成视频URL，jobId: {}", jobId);
        
        GetMediaProducingJobRequest request = new GetMediaProducingJobRequest();
        request.setJobId(jobId);
        
        try {
            GetMediaProducingJobResponse response = defaultIceClient().getMediaProducingJob(request);
            // 检查响应体是否存在
            if (response.getBody() != null) {
                log.info("获取ICE合成视频URL成功，status: {}, jobId: {}, MediaId: {}, MediaURL: {}", response.getBody().getMediaProducingJob().getStatus(), jobId, response.getBody().getMediaProducingJob().getMediaId(), response.getBody().getMediaProducingJob().getMediaURL());
                log.info("message: {}", response.getBody().getMediaProducingJob().getMessage());
                log.info("code: {}", response.getBody().getMediaProducingJob().getCode());
            } else {
                log.warn("ICE响应体为空，jobId: {}", jobId);
            }
            return response;
        } catch (Exception e) {
            // 检查是否是404错误（任务不存在）
            if (e.getMessage() != null && e.getMessage().contains("404")) {
                log.warn("ICE任务不存在或已过期，jobId: {}, 错误: {}", jobId, e.getMessage());
                // 对于404错误，不抛出异常，而是返回null，让调用方处理
                return null;
            } else {
                log.error("获取ICE合成视频URL失败，jobId: {}, 错误: {}", jobId, e.getMessage());
                throw e;
            }
        }
    }

     /**
     * 诊断ICE服务配置
     * 检查AccessKey、地区、存储位置等配置是否正确
     */
    public static void diagnoseIceConfig() {
        log.info("=== ICE服务配置诊断 ===");
        log.info("地区配置: {}", REGION_ID);
        log.info("AccessKeyId: {}", RAM_ACCESS_KEY_ID);
        log.info("AccessKeySecret: {}", RAM_ACCESS_KEY_SECRET != null ? "已配置" : "未配置");
        log.info("存储位置: {}", VideoConstants.STORAGE_LOCATION);
        log.info("转码模板ID: {}", VideoConstants.WATERMARK_TRANSCODE_TEMPLATE_ID);
        log.info("默认宽度: {}", VideoConstants.DEFAULT_WIDTH);
        log.info("默认高度: {}", VideoConstants.DEFAULT_HEIGHT);
        log.info("回调URL: {}", callbackUrlIce);
        
        // 测试ICE客户端连接
        try {
            Client client = defaultIceClient();
            log.info("ICE客户端创建成功");
        } catch (Exception e) {
            log.error("ICE客户端创建失败: {}", e.getMessage());
        }
        
        log.info("=== 诊断完成 ===");
    }

}
