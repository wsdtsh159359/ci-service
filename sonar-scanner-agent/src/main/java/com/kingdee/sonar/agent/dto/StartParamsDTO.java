package com.kingdee.sonar.agent.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class StartParamsDTO {

    @ApiModelProperty(value = "扫描项目名称")
    private String projectName;

    @ApiModelProperty(value = "扫描项目标识")
    private String projectKey;

    @ApiModelProperty(value = "扫描项目版本")
    private String version;

    @ApiModelProperty(value = "源分支名称")
    private String branch;

    @ApiModelProperty(value = "源码库地址")
    private String repoUrl;

    @ApiModelProperty(value = "源码存储路径")
    private  String codeUrl;

    @ApiModelProperty(value = "class文件存储路径")
    private  String classUrl;

    @ApiModelProperty(value = "sonarqube后端服务标识")
    private String sonarServerKey;

    @ApiModelProperty(value = "质量门禁检查点")
    private String checkPoint;

    @ApiModelProperty(value = "构建编码")
    private String buildNum;

    @ApiModelProperty(value = "产品编码")
    private String productNumber;

    @ApiModelProperty(value = "模块名称")
    private String moduleName;

    @ApiModelProperty(value = "流水线ID")
    private String pipelineRunID;

    @ApiModelProperty(value = "扫描任务id")
    private String cspTaskId;

    @ApiModelProperty(value = "扫描镜像名称")
    private String image;

    @ApiModelProperty(value = "是否差量")
    private String isDiff;

    @ApiModelProperty(value = "要合并的目标分支")
    private String targetBranch;



}
