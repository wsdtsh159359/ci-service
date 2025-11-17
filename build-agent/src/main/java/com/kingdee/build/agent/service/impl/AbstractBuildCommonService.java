package com.kingdee.build.agent.service.impl;

import com.kingdee.build.agent.constant.StarsReleaseType;
import com.kingdee.build.agent.dto.stars.ArtMetaDTO;
import com.kingdee.build.agent.service.BuildCommonServcie;
import org.apache.commons.lang.RandomStringUtils;
import org.springframework.stereotype.Service;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
abstract class AbstractBuildCommonService implements BuildCommonServcie {

    @Override
    public String getCurrentDayUrl(String productType, String cloudName, String appName) {
        String runName = getRunName(productType, cloudName, appName);
        String currentDayUrl = new StringBuilder().append("http://172.17.52.104:30197/#/namespaces/tekton-pipelines/pipelineruns/")
                .append(runName)
                .toString();
        return currentDayUrl;
    }

    @Override
    public String getRunName(String productType, String cloudName, String appName) {
        String firstRandomStr = RandomStringUtils.randomAlphanumeric(1).toLowerCase();
        String secondRandomStr = RandomStringUtils.randomAlphanumeric(5).toLowerCase();
        String runName = new StringBuilder().append(productType).append("-").append(cloudName).append("-").append(appName).append("-").append("build").append("-").append(firstRandomStr).append("-").append(secondRandomStr).toString();
        return runName;
    }

    @Override
    public ArtMetaDTO getArtMeta(String branchName) {
        ArtMetaDTO dto = new ArtMetaDTO();
        dto.setMetaValue("true");
        //敏态标准分支/tag名称匹配规则
        String asrPattern = "^[A-Za-z]*\\d{4}$";
        //敏态紧急分支/tag名称匹配规则
        String ahrPattern = "^[A-Za-z]*\\d{4}[ah]{2}\\d+$";
        //稳态标准分支/tag名称匹配规则
        String ssrPattern = "^[A-Za-z]*\\d{4}[ss]{2}\\d+$";
        //稳态紧急分支/tag名称匹配规则
        String shrPattern = "^[A-Za-z]*\\d{4}[sh]{2}\\d+$";
        if (matchReleaseType(asrPattern, branchName)) {
            dto.setMetaKey(StarsReleaseType.ASR.getType());
            dto.setMetaDesc(StarsReleaseType.ASR.getDesc());
        } else if (matchReleaseType(ahrPattern, branchName)) {
            dto.setMetaKey(StarsReleaseType.AHR.getType());
            dto.setMetaDesc(StarsReleaseType.AHR.getDesc());
        } else if (matchReleaseType(ssrPattern, branchName)) {
            dto.setMetaKey(StarsReleaseType.SSR.getType());
            dto.setMetaDesc(StarsReleaseType.SSR.getDesc());
        } else if (matchReleaseType(shrPattern, branchName)) {
            dto.setMetaKey(StarsReleaseType.SHR.getType());
            dto.setMetaDesc(StarsReleaseType.SHR.getDesc());
        } else if (branchName.startsWith("feat")) {
            dto.setMetaKey(StarsReleaseType.FEAT.getType());
            dto.setMetaDesc(StarsReleaseType.FEAT.getDesc());
        } else {
            dto.setMetaValue("null");
            dto.setMetaKey("null");
            dto.setMetaDesc("null");
        }
        return dto;
    }

    private boolean matchReleaseType(String pattern, String str) {
        Pattern r = Pattern.compile(pattern);
        Matcher m = r.matcher(str);
        return m.matches();
    }
}
