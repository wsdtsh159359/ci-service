package com.kingdee.build.server.dto;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.data.mongodb.core.mapping.Field;


@Data
@ApiModel(value = "构建制品详细信息")
public class BuildArtifacts {


    @Field("name")
    @ApiModelProperty(value = "制品名称")
    private String name;

    @Field("url")
    @ApiModelProperty(value = "制品链接地址")
    private String url;

    @Field("type")
    @ApiModelProperty(value = "类型（jar：应用仓库/dm：元数据/resource：静态资源")
    private String type;

    @Field("size")
    @ApiModelProperty(value = "文件大小（非必填，单位：kb/M/G）")
    private String size;


}
