package com.kingdee.build.server.dto;

import io.swagger.annotations.ApiModel;
import lombok.Data;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.io.Serializable;
import java.util.Map;


@Data
@ApiModel(value = "苍穹星瀚构建jdk配置")
@Document("build_jdk_version")
public class BuildJdkVersion implements Serializable {

    @Field("domainName")
    String  domainName;

    @Field("jdkVersionConf")
    Map<String,String> jdkVersionConf;


}
