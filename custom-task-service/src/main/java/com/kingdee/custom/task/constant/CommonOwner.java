package com.kingdee.custom.task.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum CommonOwner {

    BUILD_SERVER_OWNER("devops值班人");



    private final String name;
}
