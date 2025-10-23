package com.web01.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.web01.entity.User;
import com.web01.entity.Brand;
import com.web01.entity.SimpleUser;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


@ApiModel("app用户信息Vo")
@Data
public class AppUserVo extends User {

    @ApiModelProperty(value = "关联的品牌信息")
    private Brand brand;

    @ApiModelProperty(value = "关联的上级用户信息")
    private SimpleUser upUser;


    @ApiModelProperty(value = "密码")
    @JsonIgnore
    private String password;
    @ApiModelProperty(value = "用户名称")
//    @JsonIgnore
    private String userName;

}
