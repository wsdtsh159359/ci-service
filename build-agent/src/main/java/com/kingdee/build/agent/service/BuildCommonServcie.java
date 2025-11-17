package com.kingdee.build.agent.service;

import com.kingdee.build.agent.dto.StandardParamsDTO;
import com.kingdee.build.agent.dto.stars.ArtMetaDTO;

public interface BuildCommonServcie<R> {
    String getCurrentDayUrl(String productType,String cloudName,String appName);


    String getRunName(String productType,String cloudName,String appName);

    R generateParamDto(StandardParamsDTO standardParamsDTO, String currentDayUrl);

    ArtMetaDTO getArtMeta(String branchName);
}
