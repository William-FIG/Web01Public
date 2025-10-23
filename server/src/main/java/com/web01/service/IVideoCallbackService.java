package com.web01.service;

import java.util.Map;

/**
 * @author freshbin
 * @date 2018-10-25 14:02:19
 */
public interface IVideoCallbackService {
    /**
     * 视频上传成功回调
     *
     * @param callbackMap 回调参数
     * @throws 异常
     */
    void FileUploadCompleteCallback(Map<String, Object> callbackMap) throws Exception;

    /**
     * 视频合成完成回调
     *
     * @param callbackMap 回调参数
     * @throws 异常
     */
    void ProduceMediaCompleteCallback(Map<String, Object> callbackMap) throws Exception;


    /**
     * 智能媒体0视频合成完成回调
     *
     * @param callbackMap 回调参数
     * @throws 异常
     */
    void IceProduceMediaCompleteCallback(Map<String, Object> callbackMap) throws Exception;

    /**
     * 视频截图完成回调
     * 在这里更新视频合成、用户视频上传、素材上传等视频的信息
     * 后续可以在自定义参数中判断是哪种类别
     * 然后根据videoId去更新相应的表信息
     * 而不需要重新根据videoId查一次各个表，判断是哪种类别
     *
     * @param callbackMap 回调参数
     * @throws 异常
     */
    void SnapshotCompleteCallback(Map<String, Object> callbackMap) throws Exception;

    /**
     * 转码完成后的回调
     *
     * @param callbackMap 回调参数
     * @throws Exception 异常
     */
    void StreamTranscodeCompleteCallback(Map<String, Object> callbackMap) throws Exception;

    /**
     * 图片上传完成后的回调
     *
     * @param callbackMap 回调参数
     * @throws Exception 异常
     */
    void ImageUploadCompleteCallback(Map<String, Object> callbackMap) throws Exception;


}
