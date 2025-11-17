package com.kingdee.custom.task.dto;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.List;


@Data
@ApiModel(value = "pipeline回调接口对象")
public class DevopsCallbackDTO {

    @ApiModelProperty(value = "流水线执行id")
    private String runId;

    @ApiModelProperty(value = "任务id")
    private String taskId;

    @ApiModelProperty(value = "流水线id")
    private String pid;

    @ApiModelProperty(value = "状态")
    private Integer state;

    @Field("detailList")
    @ApiModelProperty(value = "detailList")
    private List<DetailListDTO> detailList;

    @Field("resultUrl")
    @ApiModelProperty(value = "resultUrl")
    String resultUrl;

    @Field("reason")
    @ApiModelProperty(value = "reason")
    String reason;

    @Field("logUrl")
    @ApiModelProperty(value = "logUrl")
    String logUrl;

}
