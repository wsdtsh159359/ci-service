package com.kingdee.build.agent.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum StarsReleaseType {

    FEAT("deploy_type_feat","特性分支"),
    ASR("deploy_type_asr","敏态标准"),
    AHR("deploy_type_ahr","敏态紧急"),
    SSR("deploy_type_ssr","稳态标准"),
    SHR("deploy_type_shr","稳态紧急");
    private String type;
    private String desc;


}
