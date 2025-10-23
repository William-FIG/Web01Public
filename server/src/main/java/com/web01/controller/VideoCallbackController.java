package com.web01.controller;

import com.web01.utils.VodUtil;
import com.web01.ignoreauth.*;
import com.web01.security.RedisKey;
import com.web01.utils.RedisUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * @Author: hzg
 * @Date: 2023/2/6 4:25 下午
 */
@Log4j2
@Api(tags = "视频回调")
@RestController("VideoCallbackController")
@RequestMapping("/common")

public class VideoCallbackController {


    /**
     * 视频回调
     */
    @IgnoreAuth
    @ApiOperation("vod回调通知")
    @RequestMapping(value = "/videoCallback", method = RequestMethod.POST)
    public ResponseEntity videoUploadCallback(HttpServletRequest request, @RequestBody Map<String, Object> callbackMap) {
        log.info("开始视频回调通知：" + callbackMap);
        if (ObjectUtils.isEmpty(callbackMap)) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        String timestamp = request.getHeader("X-VOD-TIMESTAMP");
        String sign = request.getHeader("X-VOD-SIGNATURE");
        if (timestamp == null || sign == null) {
            log.info("header没有timestamp,sign");
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        //校验
        if (!VodUtil.verify(timestamp + "", sign)) {
            log.info("校验失败");
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        RedisUtil.leftPushObject(RedisKey.VOD_CALLBACK, callbackMap);


        log.info("完成视频回调通知");
        return new ResponseEntity<>(HttpStatus.OK);
    }

    /**
     * 视频回调
     */
    @IgnoreAuth
    @ApiOperation("智能媒体ice回调通知")
    @RequestMapping(value = "/iceVideoCallback", method = RequestMethod.POST)
    public ResponseEntity iceVideoCallback(HttpServletRequest request, @RequestBody Map<String, Object> callbackMap) {
        log.info("开始视频回调通知：" + callbackMap);
        if (ObjectUtils.isEmpty(callbackMap)) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        String timestamp = request.getHeader("X-ICE-TIMESTAMP");
        String sign = request.getHeader("X-ICE-SIGNATURE");
        if (timestamp == null || sign == null) {
            log.info("header没有timestamp,sign");
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        //校验
        if (!VodUtil.verifyIce(timestamp + "", sign)) {
            log.info("校验失败");
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        RedisUtil.leftPushObject(RedisKey.VOD_CALLBACK, callbackMap);


        log.info("完成视频回调通知");
        return new ResponseEntity<>(HttpStatus.OK);
    }

}
