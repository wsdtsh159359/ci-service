package com.kingdee.build.server.dto;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


@ApiModel(value = "构建失败信息")
@Data
public class BuildFailInfo {

    @ApiModelProperty(value = "构建失败的task名称")
    private String taskName;

    @ApiModelProperty(value = "构建失败的类型1.研发代码问题、 2.制品库问题、3.gitlab问题、4.构建脚本问题、5.cicid服务问题、6.网络问题")
    private Integer failType;

    @ApiModelProperty(value = "构建失败的原因")
    private String reason;


}
