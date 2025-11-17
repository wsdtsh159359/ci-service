package com.kingdee.custom.task.dto;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.List;

@Data
@ApiModel(value = "构建结果")
public class BuildResult {

    @Field("state")
    @ApiModelProperty(value = "构建状态")
    private Integer state;

//    @Field("buildFailInfo")
//    @ApiModelProperty(value = "构建失败信息")
//    private BuildFailInfo buildFailInfo;

    @Field("artifactsUrl")
    @ApiModelProperty(value = "zip制品地址")
    private String artifactsUrl;

    @Field("artifactList")
    @ApiModelProperty(value = "制品详细信息")
    private List<BuildArtifacts> artifactList;

    @Field("codeSourceUrl")
    @ApiModelProperty(value = "源码包地址")
    private String codeSourceUrl;

    @Field("unittestSourceUrl")
    @ApiModelProperty(value = "单元测试源码包地址")
    private String unittestSourceUrl;

    @Field("logUrl")
    @ApiModelProperty(value = "日志地址")
    private String logUrl;

    @ApiModelProperty(value = "reason")
    private String reason;

    @ApiModelProperty(value = "resultUrl")
    private String resultUrl;

    @ApiModelProperty(value = "detailList")
    private List<DetailListDTO> detailList;
}
