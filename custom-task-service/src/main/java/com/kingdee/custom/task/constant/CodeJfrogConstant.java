package com.kingdee.custom.task.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum CodeJfrogConstant {

    JDY_CODEJFROG("http://172.17.201.20:31098/artifactory/jdy-resource-repo/");
    private final String name;
}
