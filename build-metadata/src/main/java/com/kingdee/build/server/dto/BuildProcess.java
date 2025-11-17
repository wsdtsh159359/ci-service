package com.kingdee.build.server.dto;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.data.mongodb.core.mapping.Field;

/**
*@author 高伟
*@data  2022/4/11 16:26
*@description
**/

@Data
@ApiModel(value = "构建过程")
public class BuildProcess {

    @Field("buildNum")
    @ApiModelProperty(value = "构建编号")
    private String buildNum;


    @Field("buildName")
    @ApiModelProperty(value = "构建执行任务名称")
    private String buildName;

    @Field("buildTemplateName")
    @ApiModelProperty(value = "构建执行模版任务名称")
    private String buildTemplateName;

    @Field("buildImage")
    @ApiModelProperty(value = "构建镜像")
    private String buildImage;

    @Field("buildImageVersion")
    @ApiModelProperty(value = "构建镜像版本")
    private String buildImageVersion;


    @Field("scriptUrl")
    @ApiModelProperty(value = "构建脚本地址")
    private String scriptUrl;

    @Field("scriptBranch")
    @ApiModelProperty(value = "构建脚本分支")
    private String scriptBranch;

    @Field("commitId")
    @ApiModelProperty(value = "构建脚本commitId")
    private String commitId;


    @Field("scriptCommitId")
    @ApiModelProperty(value = "构建脚本commitId")
    private String scriptCommitId;


    @Field("startTime")
    @ApiModelProperty(value = "构建开始时间")
    private Long startTime;

    @Field("endTime")
    @ApiModelProperty(value = "构建结束时间")
    private Long endTime;


    @Field("buildTotalTime")
    @ApiModelProperty(value = "构建总耗时长(秒)")
    private Integer buildTotalTime;

    @Field("invokeType")
    @ApiModelProperty(value = "调用类型")
    private String invokeType;
}
