package com.kingdee.custom.task.constant;


import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum TektonPipelineName {
    //custom_script_finally_task("custom-script-finally-task"),
    custom_build_finally_task("custom-build-finally-task");

    private final String name;

}
