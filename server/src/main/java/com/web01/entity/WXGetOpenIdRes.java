package com.web01.entity;

import lombok.Data;

@Data
public class WXGetOpenIdRes {

    private  String openid ;

    private  String session_key ;

    private  String unionid ;

    private  Integer errcode ;

    private  String errmsg ;

    private  String rid;
}
