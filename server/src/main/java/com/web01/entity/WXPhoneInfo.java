package com.web01.entity;

import lombok.Data;

@Data
public class WXPhoneInfo {
    //+86
    private  String  phoneNumber;
    // no +86
    private  String  purePhoneNumber;
    private  String  countryCode;
    private  Object watermark;

}
