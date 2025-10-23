package com.web01.vo;


import com.web01.vo.WeChatRequestVo;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


@Data
public class OrderPayVo {

    @ApiModelProperty(value = "是否支付成功")
    private Boolean isPaySucceed;

    @ApiModelProperty(value = "微信支付参数")
    private WeChatRequestVo wechatParam;


}

