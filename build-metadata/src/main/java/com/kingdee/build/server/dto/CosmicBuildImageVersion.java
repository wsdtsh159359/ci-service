package com.kingdee.build.server.dto;

import io.swagger.annotations.ApiModel;
import lombok.Data;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.io.Serializable;


@Data
@ApiModel(value = "苍穹星瀚Docker构建镜像版本")
@Document("cosmic_build_image_version")
public class CosmicBuildImageVersion implements Serializable {

    @Field("domainName")
    String  domainName;

    @Field("featureName")
    String featureName;

    @Field("buildImageVersion")
    String buildImageVersion;


}
