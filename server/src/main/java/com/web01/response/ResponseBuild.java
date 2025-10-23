package com.web01.response;

import java.io.Serializable;

/**
 * @Author: 杨雄杰
 * @Date: 2020/10/28 2:17 下午
 */
public class ResponseBuild<T> implements Serializable {
    public Integer code;
    public T data;
    public String msg;

    public ResponseBuild(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public ResponseBuild(int code, String msg, T data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    public ResponseBuild(ResponseCode res, T data) {
        this.code = Integer.valueOf(res.getCode());
        this.msg = res.getMsg();
        this.data = data;
    }

    public boolean isSuccess() {
        return this.code == Integer.valueOf(ResponseCode.SUCCESS.getCode());
    }

    public static <T> ResponseBuild<T> success() {
        return ResponseBuild.res(ResponseCode.SUCCESS);
    }

    public static <T> ResponseBuild<T> success(T data) {
        return new ResponseBuild<T>(ResponseCode.SUCCESS, data);
    }

    public static <T> ResponseBuild<T> error() {
        return ResponseBuild.res(ResponseCode.FAIL);
    }

    public static <T> ResponseBuild<T> error(T data) {
        return new ResponseBuild<T>(ResponseCode.FAIL, data);
    }

    public static <T> ResponseBuild<T> error(String msg) {
        return new ResponseBuild<T>(Integer.valueOf(ResponseCode.FAIL.getCode()), msg);
    }

    public static <T> ResponseBuild<T> res(int code, String msg) {
        return new ResponseBuild<T>(code, msg);
    }

    public static <T> ResponseBuild<T> error(int code, String msg) {
        return new ResponseBuild<T>(code, msg);
    }


    public static <T> ResponseBuild<T> res(ResponseCode res) {
        return new ResponseBuild<T>(Integer.valueOf(res.getCode()), res.getMsg());
    }

    public static ResponseBuild error(int code, String msg, Object data) {
        return new ResponseBuild(code, msg, data);
    }
}
