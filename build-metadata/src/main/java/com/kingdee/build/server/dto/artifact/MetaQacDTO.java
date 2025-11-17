package com.kingdee.build.server.dto.artifact;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class MetaQacDTO {

    @ApiModelProperty(value = "制品Id,工程名.代码分支.构建号",example = "drp-bbc.patch.20221116151831986")
    private String artMetaId;

    @ApiModelProperty(value = " 制品类型类型，镜像的传image",example = "image")
    private String type;

    @ApiModelProperty(value = "制品属性列表",example = "[     \n" +
            "   {\n" +
            "         \"metaKey\": \"qac_cp_xp_003\",\n" +
            "         \"metaValue\": \"pass\",\n" +
            "         \"metaDesc\": \"制品质量门禁通过\"\n" +
            "   }\n" +
            "]")
    private List<ArtMetaListDTO> artMetaList;

}
