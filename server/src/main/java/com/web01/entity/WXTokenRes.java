package com.web01.entity;

import lombok.Data;

@Data
public class WXTokenRes {
    private  String access_token ;
    //7200s
    private  Integer expires_in ;

    private  Integer errcode ;

    private  String errmsg ;

}
