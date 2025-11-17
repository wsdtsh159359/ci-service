package com.kingdee.build.server.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ArtifactTypeEnum {

    IMAGE("image"),
    JAR("jar"),
    DM("dm");

    private String type;
}
