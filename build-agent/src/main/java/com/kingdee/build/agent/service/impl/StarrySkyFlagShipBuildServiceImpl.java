package com.kingdee.build.agent.service.impl;


import com.kingdee.build.agent.dto.BizAppRunParamsDTO;
import com.kingdee.build.agent.dto.BuildPrepare;
import com.kingdee.build.agent.dto.StandardParamsDTO;
import com.kingdee.build.agent.feign.BuildServerFeign;
import com.kingdee.build.agent.service.StarrySkyFlagShipBuildService;
import com.kingdee.build.agent.toolchain.tekton.ConstallationPipeline;
import com.kingdee.build.agent.toolchain.tekton.ConstallationPipelineRun;
import com.kingdee.build.agent.toolchain.tekton.TaskRunInterface;
import com.kingdee.build.agent.util.DateUtil;
import com.kingdee.build.agent.vo.DataResult;
import com.kingdee.build.agent.vo.DataResultBuild;
import io.fabric8.tekton.client.TektonClient;
import io.fabric8.tekton.pipeline.v1beta1.PipelineRun;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.RandomStringUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Map;

@Service(value = "StarrySkyFlagShipBuildServic")
@Slf4j
public class StarrySkyFlagShipBuildServiceImpl implements StarrySkyFlagShipBuildService {

    @Resource
    private BuildServerFeign buildServerFeign;
    @Resource(name = "bizBosExtPipeline")
    private ConstallationPipeline bizBosExtPipeline;
    @Resource
    private ConstallationPipelineRun constallationPipelineRun;
    @Resource
    private TektonClient tektonClient;
    @Resource
    private TaskRunInterface taskRunInterface;
    @Value(value = "${build.script.url}")
    private String scriptUrl;
    @Value(value = "${build.script.branch}")
    private String scriptBranch;
    @Value(value = "${pipeline.log-service.uri}")
    private String wsURI;

    @Override
    public DataResult<String> standardBizAppBuild(String runId, String taskId, String templateName, StandardParamsDTO standardParamsDTO) throws IOException{
        BizAppRunParamsDTO bizAppRunParamsDTO = new BizAppRunParamsDTO();
        bizAppRunParamsDTO.setProductNum(standardParamsDTO.getProductNum());
        bizAppRunParamsDTO.setBuildType(standardParamsDTO.getBuildType());
        LocalDateTime localDateTime=LocalDateTime.now();
        String buildNum = DateUtil.formatDateTime(localDateTime,DateUtil.DATETIMEPATTERN);
        bizAppRunParamsDTO.setUpdateProcessUrl(standardParamsDTO.getUpdateProcessUrl());
        bizAppRunParamsDTO.setUpdateArtifactsUrl(standardParamsDTO.getUpdateArtifactsUrl());
        bizAppRunParamsDTO.setUpdateResultUrl(standardParamsDTO.getUpdateResultUrl());
        bizAppRunParamsDTO.setBuildTime(DateUtil.nowTimeMillis() + "");
        bizAppRunParamsDTO.setTriggerName(standardParamsDTO.getTriggerName());
        bizAppRunParamsDTO.setTriggerPhone(standardParamsDTO.getPhone());
        String artifactoryUrl = getArtifactoryUrl(standardParamsDTO.getBuildType(),standardParamsDTO.getBranchName(), standardParamsDTO.getDomainName(), standardParamsDTO.getCloudName(), standardParamsDTO.getAppName(), buildNum);
        bizAppRunParamsDTO.setArtifactoryUrl(artifactoryUrl);
        String imageVersion = getImageVersionByDomainAndBranch(standardParamsDTO.getDomainName(), standardParamsDTO.getHotfixVersion(), standardParamsDTO.getBranchName());
        if (StringUtils.isBlank(imageVersion)) {
            return DataResultBuild.fail("当前Docker构建镜像版本不存在，无法构建！");
        }
        bizAppRunParamsDTO.setBuildImageVersion(imageVersion);
        bizAppRunParamsDTO.setScriptUrl(scriptUrl);
        bizAppRunParamsDTO.setScriptBranch(scriptBranch);
        bizAppRunParamsDTO.setCloudName(standardParamsDTO.getCloudName());
        bizAppRunParamsDTO.setAppName(standardParamsDTO.getAppName());
        bizAppRunParamsDTO.setSqlBuildVersion("1.x");
        bizAppRunParamsDTO.setBranchName(standardParamsDTO.getBranchName());
        bizAppRunParamsDTO.setScmUrl(standardParamsDTO.getScmUrl());
        bizAppRunParamsDTO.setBuildNum(buildNum);
        bizAppRunParamsDTO.setJfrogKey("xk");
        String dlType = standardParamsDTO.getBranchName().startsWith("hotfix") ? "hotfix" : "develop";
        bizAppRunParamsDTO.setDlType(dlType);
        bizAppRunParamsDTO.setDependcyFeatureName(getFeatureName(standardParamsDTO.getBranchName(), standardParamsDTO.getHotfixVersion(), standardParamsDTO.getDomainName()));
        bizAppRunParamsDTO.setCosmicBuildArtifactsOptions(standardParamsDTO.getCosmicBuildArtifactsOptions());
        String runName = getRunName(bizAppRunParamsDTO.getCloudName(), bizAppRunParamsDTO.getAppName());
        String currentDayUrl = new StringBuilder().append("http://172.17.52.104:30197/#/namespaces/tekton-pipelines/pipelineruns/")
                .append(runName)
                .toString();
        bizAppRunParamsDTO.setCurrentDayLogUrl(currentDayUrl);
        String codeJfrogUrl = "http://xkci.kingdee.com:31000/artifactory/cosmic-sonarscan-resource/";
        String sourcePath = getArtifactoryBranchString(standardParamsDTO.getBranchName(), bizAppRunParamsDTO.getCloudName(), bizAppRunParamsDTO.getAppName());
        bizAppRunParamsDTO.setCodeSourceUrl(new StringBuilder().append(codeJfrogUrl).append(sourcePath).append("/").append("resource.zip").toString());
        bizAppRunParamsDTO.setUnittestSourceUrl(new StringBuilder().append(codeJfrogUrl).append(sourcePath).append("/").append("test-resource.zip").toString());
        bizAppRunParamsDTO.setSourcePath(sourcePath);
        Map<String, Object> addProperties = standardParamsDTO.getAddProperties();
        if (addProperties != null && addProperties.get("targetBranch") != null) {
            String targetBranch = addProperties.get("targetBranch").toString();
            bizAppRunParamsDTO.setTargetBranch(targetBranch);
        }
        //更新构建记录，更改状态为准备运行
//        String template = "biz-app-build-pipeline";
        BuildPrepare buildPrepare = new BuildPrepare();
        buildPrepare.setBuildName(runName);
        buildPrepare.setBuildTemplateName(templateName);
        buildServerFeign.updatePrepareInfo(runId, taskId, 1, buildPrepare);
        PipelineRun run = constallationPipelineRun.createBizAppRun(runName, runId, taskId, standardParamsDTO.getInvokeType(), tektonClient, templateName, bizAppRunParamsDTO);

        if (run != null) {
            return DataResultBuild.success(currentDayUrl);
        } else {
            throw new RuntimeException("创建运行流水线失败");
        }
    }

    @Override
    public DataResult newAppCreateSmokeCloudContainer(String cloudName,String appName) {
        String runName=getRunName("new","smoke","container");
        constallationPipelineRun.createXkqjSmokeContainer(runName,tektonClient,"starry-sky-flagship-save-container",cloudName,appName);
        return DataResultBuild.success();
    }

    /**
     * 获取制品库地址
     * @param buildType   构建类型:build/review
     * @param branchName 分支名称
     * @param key        制品库标识
     * @param cloudName  云名称
     * @param appName    应用名称
     * @param buildNum   构建编号
     * @return
     */
    private String getArtifactoryUrl(String buildType,String branchName, String key, String cloudName, String appName, String buildNum) {
        String url="";
        if("build".equals(buildType)){
            String artifactoryUrl = "http://xkci.kingdee.com:31000";
            String branchString = getArtifactoryBranchString(branchName, cloudName, appName);
            url = new StringBuilder().append(artifactoryUrl).append("/artifactory/cosmic-build-artifacts/")
                    .append(branchString).append("/").append(buildNum).toString();
        }
        return url;
    }


    /**
     * 制品库分支特殊处理名称
     *
     * @param branchName 分支名称
     * @param originCloudName  云名称
     * @param appName    应用名称
     * @return
     */
    private String getArtifactoryBranchString(String branchName, String originCloudName, String appName) {
        StringBuilder str = new StringBuilder();
        String cloudName;
        if("bos-ext".equals(originCloudName)){
            cloudName="biz-bos-ext";
        }else{
            cloudName=originCloudName;
        }
        if (branchName.contains("feature")) {
            str.append("feature/").append(cloudName).append("/").append(appName).append("/").append(branchName);
        } else if (branchName.contains("hotfix")) {
            str.append("hotfix/").append(cloudName).append("/").append(appName).append("/").append(branchName);
        } else {
            str.append(branchName).append("/").append(cloudName).append("/").append(appName);
        }
        return str.toString();

    }


    /**
     * 根据领域名称和分支名称获取构建镜像版本
     *
     * @param domainName
     * @param hotfixVersion
     * @param branchName
     * @return
     */
    private String getImageVersionByDomainAndBranch(String domainName, String hotfixVersion, String branchName) {
        String featureName = getFeatureName(branchName, hotfixVersion, domainName);
        String version;
        if (StringUtils.isBlank(hotfixVersion)) {
            version = buildServerFeign.queryByDomainAndBranch(domainName, featureName).getData();
        } else {
            version = hotfixVersion;
        }
        return version;
    }


    /**
     * 根据分支名称获取特性名称
     *
     * @param branch        分支名称
     * @param hotfixVersion hotfix版本
     * @return String
     */
    private String getFeatureName(String branch, String hotfixVersion, String domainName) {
        StringBuilder featureName = new StringBuilder();
        if (branch.equals("master") || branch.equals("origin/master")) {
            featureName.append("patch");
        } else if (branch.equals("release") || branch.equals("origin/release")) {
            featureName.append("baseline");
        } else if (branch.startsWith("hotfix") || branch.startsWith("origin/hotfix")) {
            featureName.append("hotfix").append(hotfixVersion);
        } else if (branch.equals("feature_dev") || branch.equals("origin/feature_dev")) {
            featureName.append("feature_dev");
        } else if (branch.equals("feature_sit") || branch.equals("origin/feature_sit")) {
            featureName.append("feature_sit");
        } else {
            featureName.append("dev");
        }
        return featureName.toString();

    }


    private String getRunName(String cloudName, String appName) {
        String firstRandomStr = RandomStringUtils.randomAlphanumeric(1).toLowerCase();
        String secondRandomStr = RandomStringUtils.randomAlphanumeric(5).toLowerCase();
        String runName = new StringBuilder()
                .append("xkqj")
                .append("-")
                .append(cloudName)
                .append("-")
                .append(appName)
                .append("-")
                .append("build")
                .append("-")
                .append(firstRandomStr)
                .append("-")
                .append(secondRandomStr)
                .toString();
        return runName;
    }

    private String getRunName(String cloudName, String appName,String type) {
        String firstRandomStr = RandomStringUtils.randomAlphanumeric(1).toLowerCase();
        String secondRandomStr = RandomStringUtils.randomAlphanumeric(5).toLowerCase();
        String runName = new StringBuilder()
                .append("xkqj")
                .append("-")
                .append(cloudName)
                .append("-")
                .append(appName)
                .append("-")
                .append(type)
                .append("-")
                .append(firstRandomStr)
                .append("-")
                .append(secondRandomStr)
                .toString();
        return runName;
    }
}
