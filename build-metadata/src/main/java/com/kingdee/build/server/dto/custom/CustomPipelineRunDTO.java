package com.kingdee.build.server.dto.custom;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@ApiModel(value = "Pipeline自定义脚本DTO对象")
public class CustomPipelineRunDTO {


    @ApiModelProperty(value = "PIPELINE运行ID")
    private String runId;

    @ApiModelProperty(value = "PIPELINE任务ID")
    private String taskId;

    @ApiModelProperty(value = "运行机器标签Key")
    private Map<String,String> nodeSelectorLabel;


    @ApiModelProperty(value = "运行参数")
    private Map<String,String> params;

    @ApiModelProperty(value = "运行步骤")
    private List<CustomStepDTO> steps;





}
