package com.kingdee.build.kubefed.agent.config;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value = "K8S api连接类")
public class K8sConnection {


    @ApiModelProperty(value = "master地址")
    private String masterUrl;


    @ApiModelProperty(value = "令牌")
    private String token;

}
