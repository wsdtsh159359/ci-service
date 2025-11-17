package com.kingdee.custom.task.constant;


import lombok.AllArgsConstructor;
import lombok.Getter;


@Getter
@AllArgsConstructor
public enum OperationStatus {

    RUNNING("运行中"),
    UNSTABLE("不稳定"),
    SUCCESS("运行成功"),
    FAIL("运行失败");

    private String message;
}
