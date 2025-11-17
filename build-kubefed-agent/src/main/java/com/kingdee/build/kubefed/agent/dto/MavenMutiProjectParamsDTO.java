package com.kingdee.build.kubefed.agent.dto;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value = "maven多模块工程参数DTO")
public class MavenMutiProjectParamsDTO {



    @ApiModelProperty(value = "代码分支名称")
    private  String branchName;

    @ApiModelProperty(value = "代码库地址")
    private  String scmUrl;

   @ApiModelProperty(value = "应用名称")
    private  String appName;

    @ApiModelProperty(value = "要部署的环境prod/test")
    private String deployEnv;
}
