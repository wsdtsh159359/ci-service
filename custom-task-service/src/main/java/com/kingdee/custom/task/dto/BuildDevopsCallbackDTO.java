package com.kingdee.custom.task.dto;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.List;


@Data
@ApiModel(value = "pipeline回调接口对象")
public class BuildDevopsCallbackDTO  {

    @ApiModelProperty(value = "流水线执行id")
    private String runId;

    @ApiModelProperty(value = "任务id")
    private String taskId;

    @ApiModelProperty(value = "流水线id")
    private String pid;

    @ApiModelProperty(value = "状态")
    private Integer state;

    @Field("commonParams")
    @ApiModelProperty(value = "公共参数")
    private CommonParams commonParams;

}
