package com.kingdee.build.server.dto;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@ApiModel(value = "Pipeline传递过来的参数")
public class PipelineParams {

    @ApiModelProperty(value = "流水线执行id")
    @Field("runId")
    private String runId;

    @ApiModelProperty(value = "任务id")
    @Field("taskId")
    private String taskId;

    @Field("pid")
    @ApiModelProperty(value = "流水线id")
    private String pid;

    @ApiModelProperty(value = "应用名称")
    @Field("appName")
    private String appName;

    @ApiModelProperty(value = "项目组名称")
    private String projectName;

    @ApiModelProperty(value = "项目组编码标识")
    private String projectCode;

    @ApiModelProperty(value = "产品名称")
    private String productName;

    @ApiModelProperty(value = "产品编码")
    private String productCode;


    @ApiModelProperty(value = "领域标识")
    private String domainCode;

    @ApiModelProperty(value = "分支类型")
    private String appBranchType;

    @ApiModelProperty(value = "源码仓库信息")
    @Field("depositoryInfos")
    private List<DepositoryInfos> depositoryInfos;
}
