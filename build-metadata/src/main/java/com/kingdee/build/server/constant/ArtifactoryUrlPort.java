package com.kingdee.build.server.constant;


import lombok.AllArgsConstructor;
import lombok.Getter;

/**
*@author 高伟
*@data  2021/3/30 15:45
*@description 制品库地址
**/
@Getter
@AllArgsConstructor
public enum ArtifactoryUrlPort {

    OTHER(31083),
    HR(31083),
    SCM(31083),
    FI(31083),
    BASELINE(31091);

    private Integer value;
}
