package com.kingdee.build.server.constant;


import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum TektonPipelineName {

    BOS_MVN_BUILD("bos-mvn-app-build-pipeline"),
    BOS_BUILD("bos-build-pipeline"),
    BOS_GRADLE_BUILD("bos-gradle-app-build-pipeline"),
    BOS_TRD_BUILD("bos-trd-app-build-pipeline"),
    BOS_MVN_IMAGE("20230317"),
    BIZ_GRADLE_BUILD("biz-app-build-pipeline"),
    STARS_GRADLE_BUILD("stars-app-build-pipeline"),
    JDY_MVN_BUILD("jdy-app-build-pipeline"),
    BIZ_TRD_BUILD("biz-trd-package-pipeline"),
    DMP_RM_BUILD("rm-build-pipeline"),
    JDY_FRONT_BUILD("jdy-front-build-pipeline"),
    JDY_OLD_APP_MVN_BUILD("jdy-old-app-build-pipeline"),
    BIZ_BD_BD_BUILD("bd-bd-build-pipeline"),
    BOS_MVN_COMPILE("bos-mvn-app-compile-pipeline"),
    BD_BD_JDK17_COMPILE("bd-bd-jdk17-compile-pipeline"),
    BIZ_APP_JDK17_COMPILE("biz-app-jdk17-compile-pipeline"),
    BOS_GRADLE_COMPILE("bos-gradle-app-compile-pipeline");
    private final String name;

}

