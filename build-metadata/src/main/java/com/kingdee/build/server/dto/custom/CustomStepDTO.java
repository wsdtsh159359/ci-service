package com.kingdee.build.server.dto.custom;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class CustomStepDTO {

    @ApiModelProperty(value = "步骤名称")
    private String name;

    @ApiModelProperty(value = "镜像名称")
    private String imageName;

    @ApiModelProperty(value = "工作空间")
    private String workspace;

    @ApiModelProperty(value = "运行脚本")
    private String script;
}
