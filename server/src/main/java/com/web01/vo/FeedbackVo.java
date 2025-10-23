package com.web01.vo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.web01.entity.Feedback;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
* <p>
* 用户反馈
* </p>
*
* @author hzg
* @since 2023-02-01
*/
@Data

public class FeedbackVo  extends Feedback implements Serializable {

    private static final long serialVersionUID = 1L;


    @ApiModelProperty(value = "昵称")
    private String  nickName;
    @ApiModelProperty(value = "手机号")
    private String  phone;

}
