package com.web01.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author DeityHzl
 * @create 2022-11-11
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class WeChatRequestVo implements Serializable {
    @ApiModelProperty(value = "商户号")
    private String partnerId;
    @ApiModelProperty(value = "预支付交易会话ID")
    private String prepayId;
    @ApiModelProperty(value = "随机字符串")
    private String noncestr;
    @ApiModelProperty(value = "时间戳")
    private String timestamp;
    @ApiModelProperty(value = "签名")
    private String paySign;

    private  String signType ;
}
