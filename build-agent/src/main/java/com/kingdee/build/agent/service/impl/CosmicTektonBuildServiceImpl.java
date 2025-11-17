package com.kingdee.build.agent.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.gson.Gson;
import com.kingdee.build.agent.config.WSocketClient;
import com.kingdee.build.agent.constant.TektonPipelineName;
import com.kingdee.build.agent.dto.*;
import com.kingdee.build.agent.dto.custom.CustomPipelineRunDTO;
import com.kingdee.build.agent.feign.BuildServerFeign;
import com.kingdee.build.agent.service.CosmicBuildService;
import com.kingdee.build.agent.service.LogService;
import com.kingdee.build.agent.toolchain.tekton.ConstallationPipeline;
import com.kingdee.build.agent.toolchain.tekton.ConstallationPipelineRun;
import com.kingdee.build.agent.toolchain.tekton.CosmicPipelineRun;
import com.kingdee.build.agent.toolchain.tekton.PipelineRunInterface;
import com.kingdee.build.agent.util.DateUtil;
import com.kingdee.build.agent.vo.DataResult;
import com.kingdee.build.agent.vo.DataResultBuild;
import io.fabric8.tekton.client.TektonClient;
import io.fabric8.tekton.pipeline.v1beta1.PipelineRun;
import io.fabric8.tekton.pipeline.v1beta1.PipelineRunList;
import io.fabric8.tekton.pipeline.v1beta1.TaskRun;
import io.fabric8.tekton.pipeline.v1beta1.TaskRunList;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.RandomStringUtils;
import org.apache.commons.lang.StringUtils;
import org.java_websocket.enums.ReadyState;
import org.jfrog.artifactory.client.Artifactory;
import org.jfrog.artifactory.client.ItemHandle;
import org.jfrog.artifactory.client.model.Item;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * @author 高伟
 * @data 2021/3/24 14:12
 * @description 标准构建实现类
 **/
@Service(value = "cosmicTektonBuildService")
@Slf4j
public class CosmicTektonBuildServiceImpl implements CosmicBuildService {


    @Resource
    private BuildServerFeign buildServerFeign;
    @Resource(name = "bizBosExtPipeline")
    private ConstallationPipeline bizBosExtPipeline;
    @Resource
    private ConstallationPipelineRun constallationPipelineRun;
    @Resource
    private CosmicPipelineRun cosmicPipelineRun;
    @Resource
    private TektonClient tektonClient;
    @Value(value = "${build.script.url}")
    private String scriptUrl;
    @Value(value = "${build.script.branch}")
    private String scriptBranch;
    @Value(value = "${pipeline.log-service.uri}")
    private String wsURI;
    @Value(value = "${build.isTestEnv}")
    private boolean isTestEnv;

    @Resource
    private Artifactory artifactory;

    @Resource
    private PipelineRunInterface pipelineRunInterface;

    @Resource
    private LogService logService;

    @Override
    public DataResult<String> bosAppBuild(String runId, String taskId, String templateName, StandardParamsDTO standardParamsDTO) throws IOException {
        String runName = getRunName(standardParamsDTO.getCloudName(), standardParamsDTO.getAppName());
        String currentDayUrl = new StringBuilder().append("http://172.17.52.104:30197/#/namespaces/tekton-pipelines/pipelineruns/")
                .append(runName)
                .toString();
        BizAppRunParamsDTO bizAppRunParamsDTO = generate(standardParamsDTO,currentDayUrl,templateName);
        //更新构建记录，更改状态为准备运行
        updateBuildPrepare(runName, templateName, runId, taskId);
        PipelineRun run =cosmicPipelineRun.createBosAppRun(runName, runId, taskId, standardParamsDTO.getInvokeType(), tektonClient, templateName, bizAppRunParamsDTO);
        if (run != null) {
            return DataResultBuild.success(currentDayUrl);
        } else {
            throw new RuntimeException("创建运行流水线失败");
        }
    }


    @Override
    public DataResult<String> startBosClientBuild(String runId, String taskId, String template, StandardParamsDTO standardParamsDTO) {
        String runName = getRunName(standardParamsDTO.getCloudName(), standardParamsDTO.getAppName());
        String currentDayUrl = new StringBuilder().append("http://172.17.52.104:30197/#/namespaces/tekton-pipelines/pipelineruns/")
                .append(runName)
                .toString();
        standardParamsDTO.setDomainName("bos");
        BizAppRunParamsDTO bizAppRunParamsDTO = generate(standardParamsDTO,currentDayUrl,template);
        updateBuildPrepare(runName, template, runId, taskId);
        PipelineRun run =cosmicPipelineRun.createBosClientRun(runName, runId, taskId, standardParamsDTO.getInvokeType(), tektonClient, template, bizAppRunParamsDTO);
        if (run != null) {
            return DataResultBuild.success(currentDayUrl);
        } else {
            throw new RuntimeException("创建运行流水线失败");
        }
    }


    @Override
    public DataResult<String> staticResourceBuild(String runId, String taskId, String template, StandardParamsDTO standardParamsDTO) {
        String runName = getRunName(standardParamsDTO.getCloudName(), standardParamsDTO.getAppName());
        String currentDayUrl = new StringBuilder().append("http://172.17.52.104:30197/#/namespaces/tekton-pipelines/pipelineruns/")
                .append(runName)
                .toString();
        BizAppRunParamsDTO bizAppRunParamsDTO = generate(standardParamsDTO,currentDayUrl,template);
        updateBuildPrepare(runName, template, runId, taskId);
        PipelineRun run =cosmicPipelineRun.createStaticResourceRun(runName, runId, taskId, standardParamsDTO.getInvokeType(), tektonClient, template, bizAppRunParamsDTO);
        if (run != null) {
            return DataResultBuild.success(currentDayUrl);
        } else {
            throw new RuntimeException("创建运行流水线失败");
        }
    }

    @Override
    public DataResult<String> standardBizAppBuild(String runId, String taskId, String template, StandardParamsDTO standardParamsDTO) {
        String runName = getRunName(standardParamsDTO.getCloudName(), standardParamsDTO.getAppName());
        String currentDayUrl = new StringBuilder().append("http://172.17.52.104:30197/#/namespaces/tekton-pipelines/pipelineruns/")
                .append(runName)
                .toString();
        BizAppRunParamsDTO bizAppRunParamsDTO = generate(standardParamsDTO,currentDayUrl,template);
        //更新构建记录，更改状态为准备运行
        updateBuildPrepare(runName, template, runId, taskId);
        PipelineRun run = constallationPipelineRun.createBizAppRun(runName, runId, taskId, standardParamsDTO.getInvokeType(), tektonClient, template, bizAppRunParamsDTO);
        if (run != null) {
            return DataResultBuild.success(currentDayUrl);
        } else {
            throw new RuntimeException("创建运行流水线失败");
        }

    }

    @Override
    public DataResult<String> rmCustomControlBuild(String runId, String taskId, String templateName, StandardParamsDTO standardParamsDTO) throws IOException {
        String runName = getRunName(standardParamsDTO.getCloudName(), standardParamsDTO.getAppName());
        String currentDayUrl = new StringBuilder().append("http://172.17.52.104:30197/#/namespaces/tekton-pipelines/pipelineruns/")
                .append(runName)
                .toString();
        log.info("当前请求构建runId:"+runId);
        log.info("当前请求构建runId:"+taskId);
        BizAppRunParamsDTO bizAppRunParamsDTO = generate(standardParamsDTO,currentDayUrl,templateName);
        updateBuildPrepare(runName, templateName, runId, taskId);
        PipelineRun run = constallationPipelineRun.createBizAppRun(runName, runId, taskId, standardParamsDTO.getInvokeType(), tektonClient, templateName, bizAppRunParamsDTO);
        if (run != null) {
            return DataResultBuild.success(currentDayUrl);
        } else {
            throw new RuntimeException("创建运行流水线失败");
        }
    }

    private void updateBuildPrepare(String runName, String template, String runId, String taskId){
        BuildPrepare buildPrepare = new BuildPrepare();
        buildPrepare.setBuildName(runName);
        buildPrepare.setBuildTemplateName(template);
        buildServerFeign.updatePrepareInfo(runId, taskId, 1, buildPrepare);
    }

    public BizAppRunParamsDTO generate(StandardParamsDTO standardParamsDTO,String currentDayUrl,String templateName)  {
        BizAppRunParamsDTO bizAppRunParamsDTO = new BizAppRunParamsDTO();
        bizAppRunParamsDTO.setProductNum(standardParamsDTO.getProductNum()==null?"P000398":standardParamsDTO.getProductNum());
        bizAppRunParamsDTO.setBuildType(standardParamsDTO.getBuildType());
        LocalDateTime localDateTime=LocalDateTime.now();
        String buildNum = DateUtil.formatDateTime(localDateTime,DateUtil.DATETIMEPATTERN);
        bizAppRunParamsDTO.setUpdateProcessUrl(standardParamsDTO.getUpdateProcessUrl());
        bizAppRunParamsDTO.setUpdateArtifactsUrl(standardParamsDTO.getUpdateArtifactsUrl());
        bizAppRunParamsDTO.setUpdateResultUrl(standardParamsDTO.getUpdateResultUrl());
        bizAppRunParamsDTO.setBuildTime(DateUtil.nowTimeMillis() + "");
        bizAppRunParamsDTO.setTriggerName(standardParamsDTO.getTriggerName());
        bizAppRunParamsDTO.setTriggerPhone(standardParamsDTO.getPhone());
        String artifactoryUrl = getArtifactoryUrl(standardParamsDTO.getBranchName(), standardParamsDTO.getDomainName(), standardParamsDTO.getCloudName(), standardParamsDTO.getAppName(), buildNum);
        bizAppRunParamsDTO.setArtifactoryUrl(artifactoryUrl);
        String imageVersion = getImageVersion(templateName,standardParamsDTO);
        if(StringUtils.isBlank(imageVersion)){
            try {
                logService.sendErrLog(standardParamsDTO.getRunId(), standardParamsDTO.getTaskId(), "当前获取到的镜像版本为:null,请联系领域CIE进行补丁更新！");
            }catch (Exception e){
                throw new RuntimeException("程序异常！请联系当前值班人处理！");
            }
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
        bizAppRunParamsDTO.setJfrogKey(getJfrogKey(standardParamsDTO.getDomainName(),standardParamsDTO.getBranchName()));
        String dlType = standardParamsDTO.getBranchName().startsWith("hotfix") ? "hotfix" : "develop";
        bizAppRunParamsDTO.setDlType(dlType);
        bizAppRunParamsDTO.setDependcyFeatureName(getFeatureName(standardParamsDTO.getBranchName(), standardParamsDTO.getHotfixVersion(), standardParamsDTO.getDomainName()));
        bizAppRunParamsDTO.setCosmicBuildArtifactsOptions(standardParamsDTO.getCosmicBuildArtifactsOptions());
        bizAppRunParamsDTO.setCurrentDayLogUrl(currentDayUrl);
        String codeJfrogUrl = "http://172.17.201.20:31098/artifactory/cosmic-sonarscan-resource/";
        String sourcePath = getArtifactoryBranchString(standardParamsDTO.getBranchName(), bizAppRunParamsDTO.getCloudName(), bizAppRunParamsDTO.getAppName());
        bizAppRunParamsDTO.setCodeSourceUrl(new StringBuilder().append(codeJfrogUrl).append(sourcePath).append("/").append("resource.zip").toString());
        bizAppRunParamsDTO.setUnittestSourceUrl(new StringBuilder().append(codeJfrogUrl).append(sourcePath).append("/").append("test-resource.zip").toString());
        bizAppRunParamsDTO.setSourcePath(sourcePath);
        bizAppRunParamsDTO.setMvnEnv(getMvnEnv(standardParamsDTO));
        bizAppRunParamsDTO.setJdkVersion(getBosBuildJdkVerion(standardParamsDTO.getBranchName()));
        Map<String, Object> addProperties = standardParamsDTO.getAddProperties();
        if (addProperties != null && addProperties.get("targetBranch") != null) {
            String targetBranch = addProperties.get("targetBranch").toString();
            bizAppRunParamsDTO.setTargetBranch(targetBranch);
        }
        bizAppRunParamsDTO.setDomainCode(standardParamsDTO.getDomainCode());
        return bizAppRunParamsDTO;
    }

    private String getImageVersion(String templateName,StandardParamsDTO standardParamsDTO){
        String imageVersion="";
        String cloudName=standardParamsDTO.getCloudName();
        if("webapp".equals(cloudName)){
            imageVersion="20230109";
        }else if("front-tdesign".equals(standardParamsDTO.getAppName())){
            imageVersion="2024090906";
        }
        else {
            String appName = standardParamsDTO.getAppName();
            if ("bos".equalsIgnoreCase(cloudName)&&"trd".equalsIgnoreCase(appName)) {
                imageVersion="20230419";
            } else {
                imageVersion = templateName.equalsIgnoreCase(TektonPipelineName.BOS_MVN_BUILD.getName()) ? TektonPipelineName.BOS_MVN_IMAGE.getName() : getImageVersionByDomainAndBranch(standardParamsDTO.getDomainName(), standardParamsDTO.getHotfixVersion(), standardParamsDTO.getBranchName());
            }
        }
        return imageVersion;
    }

    private String getMvnEnv(StandardParamsDTO standardParamsDTO){
        String branch = standardParamsDTO.getBranchName();
        Map<String, Object> addProperties = standardParamsDTO.getAddProperties();
        String targetBranch = "";
        if (addProperties != null && addProperties.containsKey("targetBranch")) {
            targetBranch = addProperties.get("targetBranch").toString();
        }
        String mvnEnv;
        String basic="";
        if (branch.equals("patch")||branch.equals("origin/sit")) {
            mvnEnv = "patch";
        }else if(branch.equals("release")||branch.equals("origin/release")) {
            mvnEnv = "release";
        }else if(branch.equals("patch_6.0.0_2023Release2")||branch.equals("origin/patch_6.0.0_2023Release2")){
            mvnEnv = "release";
        }else if(branch.startsWith("hotfix")||branch.startsWith("origin/hotfix")){
            if(branch.equals("hotfix_hwbos2022H2")||branch.equals("origin/hotfix_hwbos2022H2")){
                mvnEnv="hr-hw";
            }else if(branch.equals("hotfix_haixin_bos0519")||branch.equals("origin/hotfix_haixin_bos0519")){
                mvnEnv = "stable-venus-haixin";
            }else if(branch.equals("hotfix_gpt_demo_0521")||branch.equals("origin/hotfix_gpt_demo_0521")){
                mvnEnv = "gptdemo";
            }else if(branch.equals("hotfix_6.0.0_20231010")||branch.equals("origin/hotfix_6.0.0_20231010")) {
                mvnEnv = "release";
            }else if(branch.equals("hotfix_byyy")||branch.equals("origin/hotfix_byyy")){
                    mvnEnv = "byyy";
            }else{
                basic=branch.split("_")[1];
                mvnEnv=basic.replace(".","_");
            }
        }else if(branch.equals("feature_dev")||branch.equals("origin/feature_dev")){
            mvnEnv = "feature_dev";
        }else if(branch.equals("stable_sp_5.0.011")||branch.equals("origin/stable_sp_5.0.011")){
            mvnEnv = "stable-venus";
        }else if(branch.equals("stable_ptc_5.0.011")||branch.equals("origin/stable_ptc_5.0.011")){
            mvnEnv = "stable-venus-ptc";
        }else if(branch.equals("feature_sit")||branch.equals("origin/feature_sit")){
            mvnEnv = "feature_sit";
        }else if(branch.startsWith("feature")||branch.startsWith("origin/feature")){
            mvnEnv = "feature";
        }else if(branch.startsWith("patch_")||branch.startsWith("origin/patch_")){
            basic=branch.split("_")[1];
            mvnEnv=basic.replace(".","_");
        }else if(branch.startsWith("cp")||branch.startsWith("origin/cp")){
            basic = branch.split("_")[1];
            String product=branch.split("_")[2];
            String version=basic.replace(".","");
            mvnEnv=product+version;
        }else if(branch.startsWith("ptc")||branch.startsWith("origin/ptc")){
            basic=branch.split("_")[1];
            mvnEnv=basic.replace(".","_");
        } else if ((branch.startsWith("task") || branch.startsWith("origin/task") || branch.startsWith("cherry-pick") || branch.startsWith("origin/cherry-pick")) && StringUtils.isNotEmpty(targetBranch)) {
            mvnEnv = targetBranch;
        }else{
            mvnEnv = branch;
        }
        return mvnEnv;
    }

    public static void main(String[] args) {
        String branch="cp_6.0.1_xkqjb_20240123";
        String basic = branch.split("_")[1];
        String version=basic.replace(".","");
        String product=branch.split("_")[2];
        String mvnEnv=product+version;
        System.out.println(mvnEnv);
    }



    private String getJfrogKey(String domainName,String branch){
        String jFrogKey="";
        if(!isTestEnv) {
            if("xk".equals(domainName)){
                jFrogKey="xk";
            }else{
                if (branch.equals("release") || branch.startsWith("hotfix_") || branch.startsWith("stable_") || branch.startsWith("patch_")) {
                    jFrogKey = "baseline";
                } else if (branch.startsWith("ptc_") || branch.startsWith("cp_")) {
                    jFrogKey = "special";
                } else {
                    jFrogKey = domainName;
                }
            }
        }else {
            jFrogKey = "test";
        }
        return jFrogKey;
    }

    @Override
    public DataResult<String>  standardBizBosExtAppBuild(String runId, String taskId, BizBosExtParamsDTO bizBosExtParamsDTO) {
        BizBosExtRunParamsDTO bizBosExtRunParamsDTO = new BizBosExtRunParamsDTO();
        LocalDateTime localDateTime=LocalDateTime.now();
        String buildNum = DateUtil.formatDateTime(localDateTime,DateUtil.DATETIMEPATTERN);
        bizBosExtRunParamsDTO.setBuildTime(DateUtil.nowTimeMillis() + "");
        bizBosExtRunParamsDTO.setTriggerName(bizBosExtParamsDTO.getTriggerName());
        bizBosExtRunParamsDTO.setTriggerPhone(bizBosExtParamsDTO.getPhone());
        String artifactoryUrl = getArtifactoryUrl(bizBosExtParamsDTO.getBranchName(), bizBosExtParamsDTO.getDomainName(), "biz", "bos-ext", buildNum);
        bizBosExtRunParamsDTO.setArtifactoryUrl(artifactoryUrl);
        String runName = getRunName("biz", "bos-ext");
        String currentDayUrl = new StringBuilder().append("http://172.17.52.104:30197/#/namespaces/tekton-pipelines/pipelineruns/")
                .append(runName)
                .toString();
        bizBosExtRunParamsDTO.setCurrentDayLogUrl(currentDayUrl);
        bizBosExtRunParamsDTO.setHistoryLogUrl("");
        String buildImageVersion = getImageVersionByDomainAndBranch(bizBosExtParamsDTO.getDomainName(), bizBosExtParamsDTO.getHotfixVersion(), bizBosExtParamsDTO.getBranchName());
        bizBosExtRunParamsDTO.setBuildImageVersion(buildImageVersion);
        bizBosExtRunParamsDTO.setScriptUrl(scriptUrl);
        bizBosExtRunParamsDTO.setScriptBranch(scriptBranch);
        bizBosExtRunParamsDTO.setCloudName("biz-bos-ext");
        bizBosExtRunParamsDTO.setAppName(bizBosExtParamsDTO.getAppName());
        bizBosExtRunParamsDTO.setBranchName(bizBosExtParamsDTO.getBranchName());
        bizBosExtRunParamsDTO.setBuildNum(buildNum);
        bizBosExtRunParamsDTO.setCosmicBuildArtifactsOptions(bizBosExtParamsDTO.getCosmicBuildArtifactsOptions());
        bizBosExtRunParamsDTO.setJfrogKey(getJfrogKey(bizBosExtParamsDTO.getDomainName(),bizBosExtParamsDTO.getBranchName()));
        bizBosExtRunParamsDTO.setDependcyFeatureName(getFeatureName(bizBosExtParamsDTO.getBranchName(), bizBosExtParamsDTO.getHotfixVersion(), bizBosExtParamsDTO.getDomainName()));
        String template = "biz-bos-ext-build-pipeline";
        BuildPrepare buildPrepare = new BuildPrepare();
        buildPrepare.setBuildName(runName);
        buildPrepare.setBuildTemplateName(template);
        buildServerFeign.updatePrepareInfo(runId, taskId, 1, buildPrepare);
        BuildProcess buildProcess=new BuildProcess();
        buildProcess.setBuildNum(buildNum);
        buildProcess.setBuildImageVersion(buildImageVersion);
        buildProcess.setScriptUrl("null");
        buildProcess.setScriptBranch("null");
        buildProcess.setCommitId("null");
        buildProcess.setScriptCommitId("null");
        buildProcess.setInvokeType("build");

        buildServerFeign.updateBuildProcessInfo(runId, taskId, 2,buildProcess);
//        List<String> appNames=bizBosExtParamsDTO.getAppName();
//        bizBosExtPipeline.createBizBosExtPipeline(tektonClient,template,appNames,bizBosExtParamsDTO.getScmUrls());
        PipelineRun run = constallationPipelineRun.createBizBosExtRun(runName, runId, taskId, bizBosExtParamsDTO.getInvokeType(), tektonClient, template, bizBosExtRunParamsDTO);
        if (run != null) {
            return DataResultBuild.success(currentDayUrl);
        } else {
            throw new RuntimeException("创建运行流水线失败");
        }
    }


    private String getRunName(String cloudName, String appName) {
        String firstRandomStr = RandomStringUtils.randomAlphanumeric(1).toLowerCase();
        String secondRandomStr = RandomStringUtils.randomAlphanumeric(5).toLowerCase();
        String runName = new StringBuilder()
                .append("cosmic")
                .append("-")
                .append(cloudName)
                .append("-")
                .append(appName.replaceAll("_","-"))
                .append("-")
                .append("build")
                .append("-")
                .append(firstRandomStr)
                .append("-")
                .append(secondRandomStr)
                .toString();
        return runName;
    }

    @Override
    public DataResult cancelBizAppBuildProcess(CancelBuildDto cancelBuildDto)throws Exception {
        PipelineRun run = tektonClient.v1beta1().pipelineRuns().inNamespace("tekton-pipelines").withName(cancelBuildDto.getRunName()).get();
        if (run != null) {
            Boolean delete = tektonClient.v1beta1().pipelineRuns().inNamespace("tekton-pipelines").withName(cancelBuildDto.getRunName()).delete();
            if(cancelBuildDto.getSendLog()){
                String uri=wsURI+"?runId="+cancelBuildDto.getRunId()+"&&taskId="+cancelBuildDto.getTaskId();
                String start="";
                StringBuilder base=new StringBuilder();
                if(!delete){
                    start=new StringBuilder().append(base.toString()).append(" <b>任务取消失败,请重试！</b>").append("\n").toString();
                }
                if(StringUtils.isNotBlank(start)){
                    WSocketClient client = new WSocketClient(uri);
                    client.connectBlocking(10, TimeUnit.MINUTES);
                    client.send(start);
                    client.close();
                }
            }
            return delete?DataResultBuild.success(delete):DataResultBuild.fail("取消任务失败!");
        } else {
            throw new RuntimeException("查询该任务流水线为空，无法取消！");
        }
    }

    @Override
    public PipelineRun queryByName(String runNam) {
        PipelineRun run=tektonClient.v1beta1().pipelineRuns().inNamespace("tekton-pipelines").withName(runNam).get();
        Gson gson=new Gson();
        String json=gson.toJson(run.getStatus().getPipelineSpec().getTasks());
        return  tektonClient.v1beta1().pipelineRuns().inNamespace("tekton-pipelines").withName(runNam).get();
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
        log.info("当前领域："+domainName);
        log.info("当前输入的hotfix版本信息:"+hotfixVersion);
        log.info("当前输入的分支名称："+branchName);
        String featureName = getFeatureName(branchName, hotfixVersion, domainName);
        String version;
        if(branchName.startsWith("hotfix")&&branchName.contains("presit")){
            log.info("当前查询预集成分支构建镜像版本：");
            version = buildServerFeign.queryByDomainAndBranch(domainName, "hotfix").getData();
        }else {
            if (StringUtils.isBlank(hotfixVersion)) {
                boolean isStableBranch = branchName.startsWith("stable_");
                boolean isSpecialBranch = branchName.startsWith("ptc_") || branchName.startsWith("cp_") || branchName.startsWith("hotfix_");
                boolean isPatchBranch = branchName.startsWith("patch_");
                if (isStableBranch) {
                    version = branchName.substring(branchName.lastIndexOf("_") + 1, branchName.length());
                } else if (isSpecialBranch) {
                    version = branchName.split("_")[1];
                } else {
                    //如果是双周补丁分支patch_x_x，则根据分支名称去查最新构建镜像版本
                    if (isPatchBranch) {
                        featureName = branchName;
                    }
                    version = buildServerFeign.queryByDomainAndBranch(domainName, featureName).getData();
                    //如果查下不到，则取中间版本
                    if(StringUtils.isBlank(version)){
                        if(isSpecialBranch||isPatchBranch) {
                            version = branchName.split("_")[1];
                        }
                    }
                }
            } else {
                version = hotfixVersion;
            }
        }
        log.info("当前获取到的构建镜像版本："+version);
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
        String ftName = "";
        if ("bos".equalsIgnoreCase(domainName)) {
            ftName = "core";
        } else {
            ftName = domainName;
        }
        if (branch.equals("patch") ) {
            featureName.append("patch").append(ftName);
        } else if (branch.equals("release")) {
            featureName.append("baseline");
        } else if (branch.startsWith("hotfix")) {
            if(branch.contains("presit")){
                featureName.append("hotfix/").append(branch);
            }else {
                featureName.append("hotfix/").append(hotfixVersion);
            }
        }else if (branch.startsWith("stable_")) {
            featureName.append("stable/").append(branch);
        }else if (branch.startsWith("ptc_")) {
            featureName.append("ptc/").append(branch.toLowerCase());
        }else if (branch.startsWith("cp_")) {
            featureName.append("cp/").append(branch.toLowerCase());
        }else if (branch.startsWith("patch_")) {
            featureName.append("patch_/").append(branch);
        } else if (branch.equals("feature_dev")) {
            featureName.append("feature_dev");
        } else if (branch.equals("feature_sit")) {
            featureName.append("feature_sit");
        } else {
            featureName.append("dev").append(ftName);
        }
        return featureName.toString();

    }

    @Override
    public void deleteTektonJob(DeleteTektonJobVo deleteTektonJobVo) {
        PipelineRun run = tektonClient.v1beta1().pipelineRuns().inNamespace(deleteTektonJobVo.getWorkspaceName()).withName(deleteTektonJobVo.getPipelineRunName()).get();
        if (run != null) {
           tektonClient.v1beta1().pipelineRuns().inNamespace(deleteTektonJobVo.getWorkspaceName()).withName(deleteTektonJobVo.getPipelineRunName()).delete();
        } else {
            throw new RuntimeException("查询该任务流水线为空，无法取消！");
        }
    }


    @Override
    public void cleanCompletePipelineBuildJob() {
        PipelineRunList runList = tektonClient.v1beta1().pipelineRuns().inNamespace("tekton-pipelines").list();
        if(runList!=null){
            List<PipelineRun> rlist=runList.getItems();
            String completeTime;
            String runName;
            if(rlist!=null&&rlist.size()>0){
                for (PipelineRun run: rlist) {
                    completeTime=run.getStatus().getCompletionTime();
                    if(completeTime!=null){
                        runName=run.getMetadata().getName();
                        //判断是否是构建流水线，如果是则执行删除
                        if(runName.contains("build")){
                            tektonClient.v1beta1().pipelineRuns().inNamespace("tekton-pipelines").withName(runName).delete();
                        }
                    }
                }
            }
        }
    }


    @Override
    public void cleanCompleteCustomTaskJob() {
        TaskRunList runList=tektonClient.v1beta1().taskRuns().inNamespace("tekton-pipelines").list();
        if(runList!=null){
           List<TaskRun> rlist=runList.getItems();
            String completeTime;
            String runName;
            if(rlist!=null&&rlist.size()>0){
                for(TaskRun run: rlist){
                    completeTime=run.getStatus().getCompletionTime();
                    if(completeTime!=null){
                        runName=run.getMetadata().getName();
                        //判断是否是自定义执行脚本流水线，如果是则执行删除
                        if(runName.contains("custom-script")){
                            tektonClient.v1beta1().taskRuns().inNamespace("tekton-pipelines").withName(runName).delete();
                        }
                    }
                }
            }
        }
    }

    @Override
    public DataResult uploadHistoryDependency(String patchVersion) {
        try{
            ItemHandle folderItem = artifactory.repository("cosmic-history-build-dependencies").folder(patchVersion);
            Item item=folderItem.info();
            if(item!=null){
                return DataResultBuild.success("当前版本已经存在，请打开http://172.17.201.20:31064/artifactory/cosmic-history-build-dependencies/查看");
            }else{
                return DataResultBuild.fail("查询失败");
            }
        }catch (Exception e){
            log.info(e.getMessage());
            PipelineRun run = constallationPipelineRun.uploadHistoryDependency(patchVersion,tektonClient);
            return DataResultBuild.success(run);
        }
    }

    @Override
    public void execSingleTask(CustomPipelineRunDTO customPipelineRunDTO) {
        pipelineRunInterface.execCustomScript(customPipelineRunDTO);
    }

    /**
     * 获取制品库地址
     *
     * @param branchName 分支名称
     * @param key        制品库标识
     * @param cloudName  云名称
     * @param appName    应用名称
     * @param buildNum   构建编号
     * @return
     */
    private String getArtifactoryUrl(String branchName, String key, String cloudName, String appName, String buildNum) {
        String artifactoryUrl="";
        if(isTestEnv){
            artifactoryUrl = getDomainJfrogSvcUrl("test");
        }else {
            if ("xk".equals(key)) {
                artifactoryUrl = getDomainJfrogSvcUrl(key);
            } else {
                artifactoryUrl = branchName.equalsIgnoreCase("release") || branchName.startsWith("hotfix") || branchName.startsWith("stable") || branchName.startsWith("patch_") ? "http://172.17.201.20:31091" : getDomainJfrogSvcUrl(key);
                if (branchName.startsWith("ptc_") || branchName.startsWith("cp_")) {
                    artifactoryUrl = getDomainJfrogSvcUrl("special");
                }
            }
        }
        //专属分支和专项分支入special库

        String branchString = getArtifactoryBranchString(branchName, cloudName, appName);
        String url;
        if(cloudName.equals("webapp")){
            url = new StringBuilder().append(artifactoryUrl).append("/artifactory/cosmic-build-artifacts/")
                    .append(branchString).append("/").toString();
        }else{
            url = new StringBuilder().append(artifactoryUrl).append("/artifactory/cosmic-build-artifacts/")
                    .append(branchString).append("/").append(buildNum).toString();
        }
        return url;
    }






    /**
     * 获取领域制品库地址
     *
     * @param key
     * @return
     */
    public  String getDomainJfrogSvcUrl(String key) {
        String url = "";
        if ("fi".equalsIgnoreCase(key)) {
            url = "http://172.17.201.20:31083";
        } else if ("scm".equalsIgnoreCase(key)) {
            url = "http://172.17.201.20:31085";
        } else if ("hr".equalsIgnoreCase(key)) {
            url = "http://172.17.201.20:31087";
        } else if ("other".equalsIgnoreCase(key)) {
            url = "http://172.17.201.20:31093";
        } else if ("bos".equalsIgnoreCase(key)) {
            url = "http://172.17.201.20:31089";
        } else if ("special".equalsIgnoreCase(key)) {
            url = "http://172.17.201.20:31199";
        }else if("xk".equalsIgnoreCase(key)){
            url = "http://172.17.202.23:31000";
        }else if("test".equalsIgnoreCase(key)){
            url = "http://172.17.201.20:31120";
        }else if("hrpro".equalsIgnoreCase(key)){
            url = "http://172.17.201.20:31105";
        }
        return url;
    }

    /**
     * 制品库分支特殊处理名称
     *
     * @param branchName 分支名称
     * @param cloudName  云名称
     * @param appName    应用名称
     * @return
     */
    private String getArtifactoryBranchString(String branchName, String cloudName, String appName) {
        StringBuilder str = new StringBuilder();
        if (branchName.startsWith("feature_")) {
            str.append("feature/").append(cloudName).append("/").append(appName).append("/").append(branchName);
        } else if (branchName.startsWith("hotfix_")) {
            str.append("hotfix/").append(cloudName).append("/").append(appName).append("/").append(branchName);
        }else if (branchName.contains("stable_")) {
            str.append("stable/").append(cloudName).append("/").append(appName).append("/").append(branchName);
        }else if (branchName.startsWith("ptc_")) {
            str.append("ptc/").append(cloudName).append("/").append(appName).append("/").append(branchName);
        }else if (branchName.startsWith("cp_")) {
            str.append("cp/").append(cloudName).append("/").append(appName).append("/").append(branchName);
        }else if (branchName.startsWith("patch_")) {
            str.append("patch_/").append(cloudName).append("/").append(appName).append("/").append(branchName);
        } else {
            str.append(branchName).append("/").append(cloudName).append("/").append(appName);
        }
        return str.toString();

    }

    /**
     * 查找jdk版本
     * @param branchName
     * @return
     */
    public String getBosBuildJdkVerion(String branchName) {
        String jdkVersion = "";
        String jdkVersionConf = buildServerFeign.queryJdkVersionByDomain("bos").getData();
        if (StringUtils.isNotEmpty(jdkVersionConf)) {
            JSONObject jsonObject = JSON.parseObject(jdkVersionConf);
            List<String> jdkConfList = jsonObject.keySet().stream().filter(key -> Pattern.matches(key, branchName)).collect(Collectors.toList());
            if (jdkConfList != null && jdkConfList.size() > 0) {
                jdkVersion = (String) jsonObject.get(jdkConfList.get(0));
            }
        } else {
            log.info("未获取到jdk版本配置");
        }
        return jdkVersion;
    }


}
