package com.web01.exception;

import com.web01.response.ResponseCode;
import lombok.Data;

/**
 * @Author:hzg
 * @Date:Created in 9:34 2022/4/15
 * @Description: 业务逻辑 异常
 */
@Data
public class AppRunTimeException extends RuntimeException {
    private Integer code;
    private String msg;

    public AppRunTimeException(Integer code, String msg) {
        super(msg);
        this.code = code;
        this.msg = msg;
    }

    public AppRunTimeException(String msg) {
        super(msg);
        this.code = ResponseCode.FAIL.getCode();
        this.msg = msg;
    }

    public AppRunTimeException(ResponseCode responseCode) {
        super(responseCode.getMsg());
        this.code = responseCode.getCode();
        this.msg = responseCode.getMsg();
    }
}