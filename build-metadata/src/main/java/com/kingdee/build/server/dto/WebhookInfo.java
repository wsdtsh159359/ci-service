package com.kingdee.build.server.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@ApiModel(value = "Webhook传递信息")
@AllArgsConstructor
@NoArgsConstructor
public class WebhookInfo {


    @ApiModelProperty(value = "触发人(如果是webhook则取代码提交人，如果手动构建则取pipeline流水线的启动人)")
    private String triggerName;

    @ApiModelProperty(value = "代码提交人名称")
    private String authorName;

    @ApiModelProperty(value = "提交ID")
    private String commitId;

    @ApiModelProperty(value = "最新代码提交时间")
    private String commitDate;

    @ApiModelProperty(value = "代码提交人名称email")
    private String email;

    @ApiModelProperty(value = "触发人电话号码")
    private String phone;
}
