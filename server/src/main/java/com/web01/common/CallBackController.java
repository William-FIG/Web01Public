package com.web01.common;

import lombok.extern.log4j.Log4j2;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 回调控制器
 * 用于处理各种回调请求
 */
@Log4j2
@RequestMapping("callback")
@RestController
public class CallBackController {

    /**
     * 通用回调处理
     * 可以根据需要添加其他回调方法
     */
    public String handleCallback() {
        log.info("收到回调请求");
        return "success";
    }
}
