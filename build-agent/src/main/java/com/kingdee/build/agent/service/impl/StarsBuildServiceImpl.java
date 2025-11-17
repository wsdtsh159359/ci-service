package com.kingdee.build.agent.service.impl;

import com.kingdee.build.agent.constant.StarsReleaseType;
import com.kingdee.build.agent.constant.TektonPipelineName;
import com.kingdee.build.agent.dto.BizAppRunParamsDTO;
import com.kingdee.build.agent.dto.BuildPrepare;
import com.kingdee.build.agent.dto.CosmicBuildArtifactsOptions;
import com.kingdee.build.agent.dto.StandardParamsDTO;
import com.kingdee.build.agent.dto.stars.ArtMetaDTO;
import com.kingdee.build.agent.feign.BuildServerFeign;
import com.kingdee.build.agent.service.StarsBuildService;
import com.kingdee.build.agent.toolchain.tekton.StarsPipelineRun;
import com.kingdee.build.agent.util.DateUtil;
import com.kingdee.build.agent.vo.DataResult;
import com.kingdee.build.agent.vo.DataResultBuild;
import io.fabric8.tekton.client.TektonClient;
import io.fabric8.tekton.pipeline.v1beta1.PipelineRun;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.RandomStringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@Slf4j
public class StarsBuildServiceImpl implements StarsBuildService {



    @Value(value = "${build.script.url}")
    private String scriptUrl;
    @Value(value = "${build.script.branch}")
    private String scriptBranch;
    @Value(value = "${pipeline.log-service.uri}")
    private String wsURI;
    @Resource
    private BuildServerFeign buildServerFeign;
    @Resource
    private StarsPipelineRun starsPipelineRun;

    @Resource
    private TektonClient tektonClient;

    @Override
    public DataResult<String> appBuild(String runId, String taskId, String templateName, StandardParamsDTO standardParamsDTO) throws IOException {
        String firstRandomStr = RandomStringUtils.randomAlphanumeric(1).toLowerCase();
        String secondRandomStr = RandomStringUtils.randomAlphanumeric(5).toLowerCase();
        String runName = new StringBuilder().append("stars").append("-").append(standardParamsDTO.getCloudName()).append("-").append(standardParamsDTO.getAppName()).append("-").append("build").append("-").append(firstRandomStr).append("-").append(secondRandomStr).toString();
        String currentDayUrl = new StringBuilder().append("http://172.17.52.104:30197/#/namespaces/tekton-pipelines/pipelineruns/")
                .append(runName)
                .toString();
        BizAppRunParamsDTO bizAppRunParamsDTO = starsGenerate(standardParamsDTO,currentDayUrl,templateName);
        //更新构建记录，更改状态为准备运行
        BuildPrepare buildPrepare = new BuildPrepare();
        buildPrepare.setBuildName(runName);
        buildPrepare.setBuildTemplateName(templateName);
        buildServerFeign.updatePrepareInfo(runId, taskId, 1, buildPrepare);
        PipelineRun run = starsPipelineRun.createAppBuildRun(runName, runId, taskId,tektonClient, templateName, bizAppRunParamsDTO);
        if (run != null) {
            return DataResultBuild.success(currentDayUrl);
        } else {
            throw new RuntimeException("创建运行流水线失败");
        }
    }

    @Override
    public DataResult<String> frontBuild(String runId, String taskId, String template, StandardParamsDTO standardParamsDTO) {
        String firstRandomStr = RandomStringUtils.randomAlphanumeric(1).toLowerCase();
        String secondRandomStr = RandomStringUtils.randomAlphanumeric(5).toLowerCase();
        String runName = new StringBuilder().append("stars").append("-").append("front").append("-").append("client").append("-").append("build").append("-").append(firstRandomStr).append("-").append(secondRandomStr).toString();
        String currentDayUrl = new StringBuilder().append("http://172.17.52.104:30197/#/namespaces/tekton-pipelines/pipelineruns/")
                .append(runName)
                .toString();
        standardParamsDTO.setDomainName("xc");
        BizAppRunParamsDTO bizAppRunParamsDTO = starsGenerate(standardParamsDTO,currentDayUrl,template);
        BuildPrepare buildPrepare = new BuildPrepare();
        buildPrepare.setBuildName(runName);
        buildPrepare.setBuildTemplateName(template);
        buildServerFeign.updatePrepareInfo(runId, taskId, 1, buildPrepare);
        PipelineRun run =starsPipelineRun.createFrontBuildRun(runName, runId, taskId, standardParamsDTO.getInvokeType(), tektonClient, template, bizAppRunParamsDTO);
        if (run != null) {
            return DataResultBuild.success(currentDayUrl);
        } else {
            throw new RuntimeException("创建运行流水线失败");
        }
    }

    public BizAppRunParamsDTO starsGenerate(StandardParamsDTO standardParamsDTO, String currentDayUrl, String templateName){
        BizAppRunParamsDTO bizAppRunParamsDTO = new BizAppRunParamsDTO();
        bizAppRunParamsDTO.setProductNum(standardParamsDTO.getProductNum()==null?"P000398":standardParamsDTO.getProductNum());
        String buildType=standardParamsDTO.getBuildType();
        bizAppRunParamsDTO.setBuildType(buildType);
        String branchName=standardParamsDTO.getBranchName();
        bizAppRunParamsDTO.setTagName(branchName);
        ArtMetaDTO artMetaDTO=getArtMeta(branchName);
        bizAppRunParamsDTO.setArtMetaDTO(artMetaDTO);
        CosmicBuildArtifactsOptions options=new CosmicBuildArtifactsOptions();
        Map<String,Object> addProperties=standardParamsDTO.getAddProperties();
        if(addProperties!=null){
            if(addProperties.get("buildEnv")!=null){
                options.setBuildEnv(addProperties.get("buildEnv").toString());
                bizAppRunParamsDTO.setCosmicBuildArtifactsOptions(options);
            }
        }
        LocalDateTime localDateTime=LocalDateTime.now();
        String buildNum = DateUtil.formatDateTime(localDateTime,DateUtil.DATETIMEPATTERN);
        bizAppRunParamsDTO.setUpdateProcessUrl(standardParamsDTO.getUpdateProcessUrl());
        bizAppRunParamsDTO.setUpdateArtifactsUrl(standardParamsDTO.getUpdateArtifactsUrl());
        bizAppRunParamsDTO.setUpdateResultUrl(standardParamsDTO.getUpdateResultUrl());
        bizAppRunParamsDTO.setBuildTime(DateUtil.nowTimeMillis() + "");
        bizAppRunParamsDTO.setBuildImageVersion("null");
        bizAppRunParamsDTO.setScriptUrl(scriptUrl);
        bizAppRunParamsDTO.setScriptBranch(scriptBranch);
        bizAppRunParamsDTO.setCloudName(standardParamsDTO.getCloudName());
        bizAppRunParamsDTO.setAppName(standardParamsDTO.getAppName());
        bizAppRunParamsDTO.setBranchName(standardParamsDTO.getBranchName());
        bizAppRunParamsDTO.setBranchType(standardParamsDTO.getBranchType());
        bizAppRunParamsDTO.setScmUrl(standardParamsDTO.getScmUrl());
        bizAppRunParamsDTO.setBuildNum(buildNum);
        bizAppRunParamsDTO.setCurrentDayLogUrl(currentDayUrl);
        String codeJfrogUrl = "http://172.17.201.20:31098/artifactory/xc-resource-repo/";
        String sourcePath = new StringBuilder().append(bizAppRunParamsDTO.getAppName()).append("/").append(standardParamsDTO.getBranchName()).toString();
//                getArtifactoryBranchString(standardParamsDTO.getBranchName(), bizAppRunParamsDTO.getCloudName(), bizAppRunParamsDTO.getAppName());
        bizAppRunParamsDTO.setCodeSourceUrl(new StringBuilder().append(codeJfrogUrl).append(sourcePath).append("/").append("resource.zip").toString());
        bizAppRunParamsDTO.setUnittestSourceUrl(new StringBuilder().append(codeJfrogUrl).append(sourcePath).append("/").append("test-resource.zip").toString());
        bizAppRunParamsDTO.setSourcePath(sourcePath);
        return bizAppRunParamsDTO;
    }

    private ArtMetaDTO getArtMeta(String branchName){
        ArtMetaDTO dto=new ArtMetaDTO();
        dto.setMetaValue("true");
        //敏态标准分支/tag名称匹配规则
        String asrPattern = "^[A-Za-z]*\\d{4}$";
        //敏态紧急分支/tag名称匹配规则
        String ahrPattern="^[A-Za-z]*\\d{4}[ah]{2}\\d+$";
        //稳态标准分支/tag名称匹配规则
        String ssrPattern="^[A-Za-z]*\\d{4}[ss]{2}\\d+$";
        //稳态紧急分支/tag名称匹配规则
        String shrPattern="^[A-Za-z]*\\d{4}[sh]{2}\\d+$";
        if(matchReleaseType(asrPattern,branchName)){
            dto.setMetaKey(StarsReleaseType.ASR.getType());
            dto.setMetaDesc(StarsReleaseType.ASR.getDesc());
        }else if(matchReleaseType(ahrPattern,branchName)){
            dto.setMetaKey(StarsReleaseType.AHR.getType());
            dto.setMetaDesc(StarsReleaseType.AHR.getDesc());
        }else if(matchReleaseType(ssrPattern,branchName)){
            dto.setMetaKey(StarsReleaseType.SSR.getType());
            dto.setMetaDesc(StarsReleaseType.SSR.getDesc());
        }else if(matchReleaseType(shrPattern,branchName)){
            dto.setMetaKey(StarsReleaseType.SHR.getType());
            dto.setMetaDesc(StarsReleaseType.SHR.getDesc());
        }else if(branchName.startsWith("feat")){
            dto.setMetaKey(StarsReleaseType.FEAT.getType());
            dto.setMetaDesc(StarsReleaseType.FEAT.getDesc());
        } else{
            dto.setMetaValue("null");
            dto.setMetaKey("null");
            dto.setMetaDesc("null");
        }
        return dto;
    }


    private boolean matchReleaseType(String pattern,String str){
        Pattern r = Pattern.compile(pattern);
        Matcher m = r.matcher(str);
        return m.matches();
    }

    private String getArtifactoryBranchString(String branchName, String cloudName, String appName) {
        StringBuilder str = new StringBuilder();
        if (branchName.contains("feature")) {
            str.append("feature/").append(cloudName).append("/").append(appName).append("/").append(branchName);
        } else {
            str.append(branchName).append("/").append(cloudName).append("/").append(appName);
        }
        return str.toString();

    }



}
