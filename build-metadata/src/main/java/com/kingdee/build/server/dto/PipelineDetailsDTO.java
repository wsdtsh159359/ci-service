package com.kingdee.build.server.dto;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@ApiModel(value = "Devops Pipeline查询构建详情DTO")
public class PipelineDetailsDTO {

    @ApiModelProperty(value = "“业务状态”, //状态说明：0：未运行 ；1:准备运行 ；2:运行中；3:运行成功；4:运行失败；5:取消运行")
    private Integer result;

    @ApiModelProperty(value = "运行ID")
    private String runId;

    @ApiModelProperty(value = "任务id")
    private String taskId;

    @ApiModelProperty(value = "日志URL")
    private String logUrl;

    @ApiModelProperty(value = "返回公共参数")
    private CommonParams commonParams;

}
