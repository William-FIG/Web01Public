package  com.web01.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableField;
import java.io.Serializable;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
* <p>
* 素材-景区关联
* </p>
*
* @author hzg
* @since 2023-08-17
*/
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("sights_material")
@ApiModel(value="SightsMaterial对象", description="素材-景区关联")
public class SightsMaterial implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    @ApiModelProperty(value = "景区id")
    @TableField("sights_id")
    private Long sightsId;

    @ApiModelProperty(value = "素材id")
    @TableField("material_id")
    private Long materialId;


}
