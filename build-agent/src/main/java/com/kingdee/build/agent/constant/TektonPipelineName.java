package com.kingdee.build.agent.constant;


import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum TektonPipelineName {

    BOS_MVN_BUILD("bos-mvn-app-build-pipeline"),
    BOS_GRADLE_BUILD("bos-gradle-app-build-pipeline"),
    BOS_TRD_BUILD("bos-trd-app-build-pipeline"),
    BOS_MVN_IMAGE("20230317"),
    BIZ_GRADLE_BUILD("biz-app-build-pipeline"),
    /**
     * 星辰GRADEL构建
     */
    STARS_GRADLE_BUILD("stars-app-build-pipeline"),

    STARS_FRONT_BUILD("stars-front-pipeline"),
    /**
     * 更新本地开发环境依赖
     */
    UPDATE_LOCAL_DEV("update-local-dev-pipeline"),

    REBUILD_BUILD_IMAGE("create-constallation-build-image-pipeline")
    ;


    private final String name;

}
