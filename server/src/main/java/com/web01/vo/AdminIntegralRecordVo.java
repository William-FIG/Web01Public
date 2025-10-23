package com.web01.vo;

import com.web01.entity.IntegralRecord;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * <p>
 * 用户积分记录
 * </p>
 *
 * @author hzg
 * @since 2023-08-24
 */
@ApiModel("")
@Data
public class AdminIntegralRecordVo extends IntegralRecord implements Serializable {

    private static final long serialVersionUID = 1L;


    @ApiModelProperty(value = "关联的订单号")
    private String orderNo;

    @ApiModelProperty(value = "关联的订单 所属用户的信息")
    private UserInfo orderUser;

    @ApiModelProperty(value = "积分记录 所属用户的信息")
    private UserInfo userInfo;

    @Data
    public static class UserInfo {
        @ApiModelProperty(value = "用户id")
        private Long id;

        @ApiModelProperty(value = "用户ID,编号")
        private String userNo;

        @ApiModelProperty(value = "手机号")
        private String phone;

        @ApiModelProperty(value = "昵称,默认使用微信昵称")
        private String nickName;

        @ApiModelProperty(value = "头像,默认使用微信头像")
        private String avatarUrl;

        @ApiModelProperty(value = "用户类型: 0:个人用户 1:品牌用户")
        private Integer userType;
    }
}
