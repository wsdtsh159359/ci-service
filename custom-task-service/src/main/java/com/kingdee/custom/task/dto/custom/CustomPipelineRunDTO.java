package com.kingdee.custom.task.dto.custom;

import com.kingdee.custom.task.dto.DepositoryInfos;
import com.kingdee.custom.task.dto.PipelineInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.List;
import java.util.Map;

@Data
@ApiModel(value = "Pipeline自定义脚本DTO对象")
public class CustomPipelineRunDTO {


    @ApiModelProperty(value = "PIPELINE运行ID")
    private String runId;

    @ApiModelProperty(value = "PIPELINE任务ID")
    private String taskId;

    @ApiModelProperty(value = "pId")
    private String pId;

    @Field("pipelineInfo")
    private PipelineInfo pipelineInfo;

    @Field("depositoryInfos")
    private List<DepositoryInfos> depositoryInfos;

    @ApiModelProperty(value = "运行机器标签Key")
    private Map<String,String> nodeSelectorLabel;

    @ApiModelProperty(value = "运行步骤")
    private List<CustomStepDTO> steps;


    @ApiModelProperty(value = "yaml系统参数")
    private Map<String,Object> yamlCommonParams;

    @ApiModelProperty(value = "自定义系统参数")
    private Map<String,Object> customParams;

    @ApiModelProperty(value = "task格式yaml")
    private  String taskYaml;

    @ApiModelProperty(value = "内/外网服务-研发内网:1/研发外网:2")
    private  String network;


    @ApiModelProperty(value = "dryRun")
    private  String dryRun;

   @ApiModelProperty
   private  String buildNum;

    @ApiModelProperty()
    private  String callBackCommonParams;

}
