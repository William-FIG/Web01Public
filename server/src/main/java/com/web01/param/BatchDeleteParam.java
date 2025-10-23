package com.web01.param;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.util.List;


@ApiModel("批量删除参数")
@Data
public class BatchDeleteParam {

    @NotEmpty(message = "不能为空")
    @ApiModelProperty(value = "id列表")
    private List<Long> idList;

    @ApiModelProperty(value = "用户id", hidden = true)
    @JsonIgnore
    private Long userId;
}
