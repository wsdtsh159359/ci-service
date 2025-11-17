package com.kingdee.build.agent.service.impl;

import com.kingdee.build.agent.constant.CodeJfrogConstant;
import com.kingdee.build.agent.dto.CosmicBuildArtifactsOptions;
import com.kingdee.build.agent.dto.JdyAppRunParamsDTO;
import com.kingdee.build.agent.dto.StandardParamsDTO;
import com.kingdee.build.agent.dto.stars.ArtMetaDTO;
import com.kingdee.build.agent.feign.BuildServerFeign;
import com.kingdee.build.agent.util.DateUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;


import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Map;

@Service
@Slf4j
public class JdyBuildCommonServiceImpl extends AbstractBuildCommonService {

    @Value(value = "${build.script.url}")
    private String scriptUrl;
    @Value(value = "${build.script.branch}")
    private String scriptBranch;
    @Value(value = "${pipeline.log-service.uri}")
    private String wsURI;
    @Value(value = "${build.isTestEnv}")
    private boolean isTestEnv;

    @Resource
    CosmicTektonBuildServiceImpl cosmicTektonBuildService;

    @Resource
    private BuildServerFeign buildServerFeign;
    @Override
    public JdyAppRunParamsDTO generateParamDto(StandardParamsDTO standardParamsDTO, String currentDayUrl) {
        JdyAppRunParamsDTO bizAppRunParamsDTO = new JdyAppRunParamsDTO();
        bizAppRunParamsDTO.setProductNum(standardParamsDTO.getProductNum() == null ? "JDY" : standardParamsDTO.getProductNum());
        String buildType = standardParamsDTO.getBuildType();
        bizAppRunParamsDTO.setBuildType(buildType);
        String branchType = standardParamsDTO.getBranchType();
        String branchName = standardParamsDTO.getBranchName();
        bizAppRunParamsDTO.setTagName(branchName);
        ArtMetaDTO artMetaDTO = getArtMeta(branchName);
        bizAppRunParamsDTO.setArtMetaDTO(artMetaDTO);
        CosmicBuildArtifactsOptions options = new CosmicBuildArtifactsOptions();
        Map<String, Object> addProperties = standardParamsDTO.getAddProperties();
        if (addProperties != null) {
            if (addProperties.get("buildEnv") != null) {
                options.setBuildEnv(addProperties.get("buildEnv").toString());
                bizAppRunParamsDTO.setCosmicBuildArtifactsOptions(options);
            }
            if (addProperties.get("moduleName") != null) {
                String moduleName = addProperties.get("moduleName").toString();
                bizAppRunParamsDTO.setModuleName(moduleName);
            }
            if (addProperties.get("dockerFileName") != null) {
                String dockerFileName = addProperties.get("dockerFileName").toString();
                bizAppRunParamsDTO.setDockerFileName(dockerFileName);
            }

            if (addProperties.get("codePath") != null) {
                String codePath = addProperties.get("codePath").toString();
                bizAppRunParamsDTO.setCodePath(codePath);
            }

            if (addProperties.get("buildScriptPath") != null) {
                String buildScriptPath = addProperties.get("buildScriptPath").toString();
                bizAppRunParamsDTO.setBuildScriptPath(buildScriptPath);
            }

            if (addProperties.get("isBuildImage") != null) {
                String isBuildImage = addProperties.get("isBuildImage").toString();
                bizAppRunParamsDTO.setIsBuildImage(isBuildImage);
            }
        }
        String imageTagName = "";
        LocalDateTime localDateTime = LocalDateTime.now();
        String buildNum = DateUtil.formatDateTime(localDateTime, DateUtil.DATETIMEPATTERN);
        if ("tag".equals(branchType)) {
            imageTagName = branchName;
        } else {
            imageTagName = branchName + "_" + buildNum;
        }
        String builIimageVersion = getImageVersionByDomain("jdy",standardParamsDTO.getBuildType());
        bizAppRunParamsDTO.setImageTagName(imageTagName);
        bizAppRunParamsDTO.setUpdateProcessUrl(standardParamsDTO.getUpdateProcessUrl());
        bizAppRunParamsDTO.setUpdateArtifactsUrl(standardParamsDTO.getUpdateArtifactsUrl());
        bizAppRunParamsDTO.setUpdateResultUrl(standardParamsDTO.getUpdateResultUrl());
        bizAppRunParamsDTO.setBuildTime(DateUtil.nowTimeMillis() + "");
        bizAppRunParamsDTO.setBuildImageVersion(builIimageVersion);
        bizAppRunParamsDTO.setScriptUrl(scriptUrl);
        bizAppRunParamsDTO.setScriptBranch(scriptBranch);
        bizAppRunParamsDTO.setCloudName(standardParamsDTO.getCloudName());
        bizAppRunParamsDTO.setAppName(standardParamsDTO.getAppName());
        bizAppRunParamsDTO.setBranchName(standardParamsDTO.getBranchName());
        bizAppRunParamsDTO.setBranchType(standardParamsDTO.getBranchType());
        bizAppRunParamsDTO.setScmUrl(standardParamsDTO.getScmUrl());
        bizAppRunParamsDTO.setBuildNum(buildNum);
        bizAppRunParamsDTO.setJfrogKey(getJfrogKey(standardParamsDTO.getDomainName()));
        bizAppRunParamsDTO.setCurrentDayLogUrl(currentDayUrl);
        String codeJfrogUrl = CodeJfrogConstant.JDY_CODEJFROG.getName();
        String sourcePath = getArtifactoryBranchString(standardParamsDTO.getBranchName(), bizAppRunParamsDTO.getCloudName(), bizAppRunParamsDTO.getAppName());
        bizAppRunParamsDTO.setCodeSourceUrl(new StringBuilder().append(codeJfrogUrl).append(sourcePath).append("/").append("resource.zip").toString());
        bizAppRunParamsDTO.setUnittestSourceUrl(new StringBuilder().append(codeJfrogUrl).append(sourcePath).append("/").append("test-resource.zip").toString());
        bizAppRunParamsDTO.setSourcePath(sourcePath);
        String artifactoryUrl = getArtifactoryUrl(standardParamsDTO.getBranchName(), standardParamsDTO.getDomainName(), standardParamsDTO.getCloudName(), standardParamsDTO.getAppName(), buildNum);
        bizAppRunParamsDTO.setArtifactoryUrl(artifactoryUrl);
        return bizAppRunParamsDTO;
    }


    private String getArtifactoryBranchString(String branchName, String cloudName, String appName) {
        StringBuilder str = new StringBuilder();
        str.append(branchName).append("/").append(cloudName).append("/").append(appName);
        return str.toString();
    }

    /**
     * 获取制品库地址
     */
    private String getArtifactoryUrl(String branchName, String key, String cloudName, String appName, String buildNum) {
        String artifactoryUrl = "";
        if (isTestEnv) {
            artifactoryUrl = cosmicTektonBuildService.getDomainJfrogSvcUrl("test");
        } else {
            artifactoryUrl = cosmicTektonBuildService.getDomainJfrogSvcUrl(key);
        }
        String branchString = getArtifactoryBranchString(branchName, cloudName, appName);
        String url = new StringBuilder().append(artifactoryUrl).append("/artifactory/cosmic-build-artifacts/").append(branchString).append("/").append(buildNum).toString();
        return url;
    }

    private String getJfrogKey(String domainName) {
        String jFrogKey = "";
        if (!isTestEnv) {
            jFrogKey = domainName;
        } else {
            jFrogKey = "test";
        }
        return jFrogKey;
    }

    /**
     * 获取构建镜像版本
     * @param domainName
     * @param buildType
     * @return
     */
    private String getImageVersionByDomain(String domainName, String buildType) {
        String imageVersion = buildServerFeign.queryByDomainAndBranch(domainName, buildType).getData();
        log.info("当前获取到的构建镜像版本："+imageVersion);
        return imageVersion;
    }

}
