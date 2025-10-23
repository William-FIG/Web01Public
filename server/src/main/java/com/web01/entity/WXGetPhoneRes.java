package com.web01.entity;

import lombok.Data;

@Data
public class WXGetPhoneRes {

    private  Integer errcode ;

    private  String errmsg ;

    private WXPhoneInfo phone_info;

}
