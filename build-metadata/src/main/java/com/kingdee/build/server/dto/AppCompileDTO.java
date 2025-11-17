package com.kingdee.build.server.dto;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value = "编译期单元测试服务启动编译DTO对象")
public class AppCompileDTO {


    @ApiModelProperty(value = "流水线执行id")
    private String runId;

    @ApiModelProperty(value = "任务id")
    private String taskId;

    @ApiModelProperty(value = "产品编码")
    private String productNum;


    @ApiModelProperty(value = "代码仓库地址")
    private String scmUrl;


    @ApiModelProperty(value = "分支名称")
    private String branchName;

    @ApiModelProperty(value = "领域名称",example = "xk")
    private String domainName="xk";


    @ApiModelProperty(value = "应用全名称",example = "fi-er")
    private String appName;


    @ApiModelProperty(value = "历史补丁版本",example = "5.0.013")
    private String hotfixVersion;


}
