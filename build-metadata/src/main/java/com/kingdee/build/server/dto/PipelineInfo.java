package com.kingdee.build.server.dto;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value = "pipeline流水线基本信息")
public class PipelineInfo {

    @ApiModelProperty(value = "应用名称")
    private String appName;

    @ApiModelProperty(value = "产品编码")
    private String productCode="P000398";

    @ApiModelProperty(value = "产品名称")
    private String productName="苍穹/星瀚";

    @ApiModelProperty(value = "项目组名称")
    private String projectName;

    @ApiModelProperty(value = "项目组编码标识")
    private String projectCode;

    @ApiModelProperty(value = "领域标识")
    private String domainCode;


    @ApiModelProperty(value = "分支类型")
    private String appBranchType;

}
