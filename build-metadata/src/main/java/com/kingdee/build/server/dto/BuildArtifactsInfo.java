package com.kingdee.build.server.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;


@Data
@ApiModel(value = "构建制品信息")
public class BuildArtifactsInfo {

    @ApiModelProperty(value = "构建制品详情")
    private List<BuildArtifacts> artifactList;
}
