package com.web01.utils;


import cn.hutool.core.util.ObjectUtil;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

@Slf4j
public class OkHttpUtils {

    private static OkHttpClient client = new OkHttpClient().newBuilder()
            .callTimeout(10, TimeUnit.SECONDS)
            .connectTimeout(10,TimeUnit.SECONDS)
            .readTimeout(10,TimeUnit.SECONDS)
            .build();


    public static String get(String url){
        Response execute = null;
        Request request = new Request.Builder()
                .method("GET",null)
                .url(url)
                .build();
        try {
            execute = client.newCall(request).execute();
            if (ObjectUtil.isNotNull(execute) && execute.isSuccessful()){
                return execute.body().string();
            }
        } catch (IOException e) {
            log.error("http get request error--{}",e);
        }
        return null;
    }

    public static byte[] getBytes(String url){
        Response execute = null;
        Request request = new Request.Builder()
                .method("GET",null)
                .url(url)
                .build();
        try {
            execute = client.newCall(request).execute();
            if (ObjectUtil.isNotNull(execute) && execute.isSuccessful()){
                return execute.body().bytes();
            }
        } catch (IOException e) {
            log.error("http get request error--{}",e);
        }
        return null;
    }


    public static String post(String url,String body){
        Response execute = null;
        Request request = new Request.Builder()
                .method("POST", RequestBody.create(body, MediaType.get("application/json")))
                .url(url)
                .build();
        try {
            execute = client.newCall(request).execute();
            if (ObjectUtil.isNotNull(execute) && execute.isSuccessful()){
                return execute.body().string();
            }
        } catch (IOException e) {
            log.error("http post request error--{}",e);
        }
        return null;
    }

}