package com.kingdee.build.server.dto;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

/**
 * @author 高伟
 * @data 2022/4/25 15:50
 * @description
 **/
@Data
@ApiModel(value = "pipeline回调接口对象")
@Document("devops_callback_record")
public class DevopsCallbackDTO {

    @ApiModelProperty(value = "流水线执行id")
    @Field("runId")
    private String runId;

    @Field("taskId")
    @ApiModelProperty(value = "任务id")
    private String taskId;

    @Field("pid")
    @ApiModelProperty(value = "流水线id")
    private String pid;

    @Field("commonParams")
    @ApiModelProperty(value = "公共参数")
    private CommonParams commonParams;

    @Field("state")
    @ApiModelProperty(value = "状态")
    private String state;
}
