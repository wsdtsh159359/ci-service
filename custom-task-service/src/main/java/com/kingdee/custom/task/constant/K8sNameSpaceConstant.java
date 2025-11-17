package com.kingdee.custom.task.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum K8sNameSpaceConstant {

    CUSTOM_SCRIPT_PIPELINES("custom-script-pipelines");
    private final String name;
}
