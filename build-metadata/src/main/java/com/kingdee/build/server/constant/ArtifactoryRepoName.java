package com.kingdee.build.server.constant;


import lombok.AllArgsConstructor;
import lombok.Getter;

/**
*@author 高伟
*@data  2021/3/30 16:46
*@description 制品仓库名称
**/
@Getter
@AllArgsConstructor
public enum ArtifactoryRepoName {

    //苍穹标准构建仓库
    COSMIC_STANDARD_BUILD("cosmic-build-artifacts");

    private String name;
}
