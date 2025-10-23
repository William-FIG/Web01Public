package  com.web01.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.TableField;
import java.io.Serializable;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
* <p>
* 用户的游客
* </p>
*
* @author hzg
* @since 2023-08-24
*/
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("visitor")
@ApiModel(value="Visitor对象", description="用户的游客")
public class Visitor implements Serializable {

    private static final long serialVersionUID = 1L;

    public  static  final  int TYPE_ID=0;
    public  static  final  int TYPE_PASSPORT=1;
    public  static  final  int TYPE_HOME_RETURN=2;
    public  static  final  int TYPE_MTP=3;

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    @ApiModelProperty(value = "关联的用户id")
    @TableField("user_id")
    private Long userId;

    @ApiModelProperty(value = "证件类型: 0身份证 1护照 2回乡证 3台胞证")
    @TableField("card_type")
    private Integer cardType;

    @ApiModelProperty(value = "姓名类型:  0 中文  1 英文")
    @TableField("name_type")
    private Integer nameType;

    @ApiModelProperty(value = "证件号")
    @TableField("card_no")
    private String cardNo;

    @ApiModelProperty(value = "姓名")
    @TableField("visitor_name")
    private String visitorName;

    @ApiModelProperty(value = "是否启用 1:是 0:否")
    @TableField("enable_flag")
    private Boolean enableFlag;

    @ApiModelProperty(value = "是否删除 1:是 0:否")
    @TableField("del_flag")
    private Boolean delFlag;

    @ApiModelProperty(value = "创建时间")
    @TableField("create_time")
    private LocalDateTime createTime;

    @ApiModelProperty(value = "修改时间")
    @TableField("update_time")
    private LocalDateTime updateTime;


}
