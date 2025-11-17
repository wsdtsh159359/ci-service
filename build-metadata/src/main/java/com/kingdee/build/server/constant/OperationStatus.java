package com.kingdee.build.server.constant;


import lombok.AllArgsConstructor;
import lombok.Getter;

/**
*@author 高伟
*@data  2021/3/26 15:44
*@description 运行状态
**/
@Getter
@AllArgsConstructor
public enum OperationStatus {

    RUNNING("运行中"),
    UNSTABLE("不稳定"),
    SUCCESS("运行成功"),
    FAIL("运行失败");

    private String message;
}
