package com.kingdee.build.agent.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value = "构建过程")
public class BuildProcess {

    @ApiModelProperty(value = "构建编号")
    private String buildNum;


    @ApiModelProperty(value = "构建执行任务名称")
    private String buildName;

    @ApiModelProperty(value = "构建执行模版任务名称")
    private String buildTemplateName;

    @ApiModelProperty(value = "构建镜像")
    private String buildImage;

    @ApiModelProperty(value = "构建镜像版本")
    private String buildImageVersion;


    @ApiModelProperty(value = "构建脚本地址")
    private String scriptUrl;

    @ApiModelProperty(value = "构建脚本分支")
    private String scriptBranch;

    @ApiModelProperty(value = "构建脚本commitId")
    private String commitId;


    @ApiModelProperty(value = "构建脚本commitId")
    private String scriptCommitId;


    @ApiModelProperty(value = "构建开始时间")
    private Long startTime;

    @ApiModelProperty(value = "构建结束时间")
    private Long endTime;


    @ApiModelProperty(value = "构建总耗时长(秒)")
    private Integer buildTotalTime;

    @ApiModelProperty(value = "调用类型")
    private String invokeType;
}
