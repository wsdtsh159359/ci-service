package com.kingdee.build.agent.toolchain.tekton.impl;


import com.google.common.collect.Maps;
import com.kingdee.build.agent.dto.BizAppRunParamsDTO;
import com.kingdee.build.agent.dto.BizBosExtRunParamsDTO;
import com.kingdee.build.agent.dto.CosmicBuildArtifactsOptions;
import com.kingdee.build.agent.service.LogService;
import com.kingdee.build.agent.toolchain.tekton.ConstallationPipelineRun;
import com.kingdee.build.agent.util.CommonUtil;
import com.kingdee.build.agent.util.YamlUtil2;
import io.fabric8.kubernetes.api.model.ObjectMeta;
import io.fabric8.kubernetes.api.model.PersistentVolumeClaimVolumeSource;
import io.fabric8.kubernetes.api.model.SecretVolumeSource;
import io.fabric8.tekton.client.TektonClient;
import io.fabric8.tekton.pipeline.v1beta1.*;
import io.fabric8.tekton.v1beta1.internal.pipeline.pkg.apis.pipeline.pod.Template;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.RandomStringUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;


/**
*@author 高伟
*@data  2022/4/6 16:59
*@description 星瀚PipelineRun实现类
**/
@Service
@Slf4j
public class ConstallationPipelineRunImpl implements ConstallationPipelineRun {

    @Resource
    private LogService logService;
    @Value(value = "${pipeline.log-service.uri}")
    private String wsURI;
//    @Value(value = "${pipeline.prompt}")
//    private String promptUrl;

    @Override
    public PipelineRun createBizAppRun(String runName,String runId,String taskId,String invokeType,TektonClient tkn, String pipelineName, BizAppRunParamsDTO bizAppRunParamsDTO) {
        String apiVersion="tekton.dev/v1beta1";
        String kind="PipelineRun";
        String nameSpace="tekton-pipelines";
        ObjectMeta objectMeta=new ObjectMeta();
        objectMeta.setNamespace(nameSpace);
        objectMeta.setName(runName);
        PipelineRun pipelineRun=new PipelineRun();
        pipelineRun.setApiVersion(apiVersion);
        pipelineRun.setKind(kind);
        pipelineRun.setMetadata(objectMeta);
        pipelineRun.setSpec(generateSpec(runId,taskId,invokeType,apiVersion,pipelineName, bizAppRunParamsDTO));
        PipelineRun pipelineRun1=tkn.v1beta1().pipelineRuns().inNamespace("tekton-pipelines").createOrReplace(pipelineRun);
        log.info("开始打印yaml:");
        String ftrYaml = YamlUtil2.toYaml(pipelineRun1);
        System.out.println(ftrYaml);
        if(pipelineRun1!=null){
            try {
                String uri=wsURI+"?runId="+runId+"&&taskId="+taskId;
                logService.sendLogByWebSocket(pipelineName,runName,runId,uri);
            }catch (Exception e){
                e.printStackTrace();
            }
        }else{
            throw new RuntimeException("创建Tekton构建容器失败");
        }
        return pipelineRun1;
    }



    @Override
    public PipelineRun createXkqjSmokeContainer(String runName, TektonClient tkn, String pipelineName,String cloudName,String appName) {
        String apiVersion="tekton.dev/v1beta1";
        String kind="PipelineRun";
        String nameSpace="tekton-pipelines";
        ObjectMeta objectMeta=new ObjectMeta();
        objectMeta.setNamespace(nameSpace);
        objectMeta.setName(runName);
        PipelineRun pipelineRun=new PipelineRun();
        pipelineRun.setApiVersion(apiVersion);
        pipelineRun.setKind(kind);
        pipelineRun.setMetadata(objectMeta);
        PipelineRunSpec spec=new PipelineRunSpec();
        spec.setPipelineRef(new PipelineRef(apiVersion,pipelineName));
        spec.setPodTemplate(getPodTemplate());
        spec.setServiceAccountName("build-bot");
        List<Param> list=new ArrayList<>();
        Param cloudNameStr=new Param("cloudName",new ArrayOrString(cloudName));
        list.add(cloudNameStr);
        Param appNameStr=new Param("appName",new ArrayOrString(appName));
        list.add(appNameStr);
        spec.setParams(list);
        pipelineRun.setSpec(spec);
        return tkn.v1beta1().pipelineRuns().inNamespace("tekton-pipelines").createOrReplace(pipelineRun);
    }

    @Override
    public PipelineRun createBizBosExtRun(String runName, String runId, String taskId,String invokeType, TektonClient tkn, String pipelineName, BizBosExtRunParamsDTO bizBosExtRunParamsDTO) {
        String apiVersion="tekton.dev/v1beta1";
        String kind="PipelineRun";
        String nameSpace="tekton-pipelines";
        ObjectMeta objectMeta=new ObjectMeta();
        objectMeta.setNamespace(nameSpace);
        objectMeta.setName(runName);
        PipelineRun pipelineRun=new PipelineRun();
        pipelineRun.setApiVersion(apiVersion);
        pipelineRun.setKind(kind);
        pipelineRun.setMetadata(objectMeta);
        pipelineRun.setSpec(bizBosExtSpec(runId,taskId,invokeType,apiVersion,pipelineName, bizBosExtRunParamsDTO));
        PipelineRun pipelineRun1=tkn.v1beta1().pipelineRuns().inNamespace("tekton-pipelines").createOrReplace(pipelineRun);
//        String ftrYaml = YamlUtil2.toYaml(pipelineRun1);
//        log.info("开始打印yaml:");
//        System.out.println(ftrYaml);
        if(pipelineRun1!=null){
            try {
                String uri=wsURI+"?runId="+runId+"&&taskId="+taskId;
                logService.sendLogByWebSocket(pipelineName,runName,runId,uri);
            }catch (Exception e){
                e.printStackTrace();
            }
        }else{
            throw new RuntimeException("创建Tekton构建容器失败");
        }
        return pipelineRun1;
    }

    @Override
    public PipelineRun uploadHistoryDependency(String patchVersion,TektonClient tkn) {
        String apiVersion="tekton.dev/v1beta1";
        String kind="PipelineRun";
        String nameSpace="tekton-pipelines";
        ObjectMeta objectMeta=new ObjectMeta();
        objectMeta.setNamespace(nameSpace);
        String firstRandomStr = RandomStringUtils.randomAlphanumeric(1).toLowerCase();
        String secondRandomStr = RandomStringUtils.randomAlphanumeric(5).toLowerCase();
        objectMeta.setName(new StringBuilder().append("cosmic-history-dependency-upload-").append(firstRandomStr).append("-").append(secondRandomStr).toString());
        PipelineRun pipelineRun=new PipelineRun();
        pipelineRun.setApiVersion(apiVersion);
        pipelineRun.setKind(kind);
        pipelineRun.setMetadata(objectMeta);
        PipelineRunSpec spec=new PipelineRunSpec();
        spec.setPipelineRef(new PipelineRef(apiVersion,"upload-history-build-dependency-pipe"));
        spec.setPodTemplate(getPodTemplate());
        List<Param> paramslist=new ArrayList<>();
        Param str=new Param("patchVersion",new ArrayOrString(patchVersion));
        paramslist.add(str);
        spec.setParams(paramslist);
        List<WorkspaceBinding> list=new ArrayList<>();
        WorkspaceBinding dockerConfig=new WorkspaceBinding();
        dockerConfig.setName("dockerconfig");
        SecretVolumeSource dockerVolumeSource=new SecretVolumeSource();
        dockerVolumeSource.setSecretName("dockerconfig");
        dockerConfig.setSecret(dockerVolumeSource);
        list.add(dockerConfig);
        WorkspaceBinding kubeConfig=new WorkspaceBinding();
        kubeConfig.setName("kubeconfig");
        SecretVolumeSource kubeVolumeSource=new SecretVolumeSource();
        kubeVolumeSource.setSecretName("k8s-kubeconfig");
        kubeConfig.setSecret(kubeVolumeSource);
        list.add(kubeConfig);
        spec.setWorkspaces(list);
        pipelineRun.setSpec(spec);
        PipelineRun pipelineRun1=tkn.v1beta1().pipelineRuns().inNamespace("tekton-pipelines").createOrReplace(pipelineRun);
        return pipelineRun1;

    }

    /**
     * 生成Spec
     * @param apiVersion
     * @param pipelineName
     * @param bizAppRunParamsDTO
     * @return
     */
    private PipelineRunSpec generateSpec(String runId,String taskId,String invokeType,String apiVersion, String pipelineName, BizAppRunParamsDTO bizAppRunParamsDTO) {
        PipelineRunSpec spec=new PipelineRunSpec();
        spec.setServiceAccountName("build-bot");
        spec.setPipelineRef(new PipelineRef(apiVersion,pipelineName));
        spec.setPodTemplate(getPodTemplate());
        spec.setParams(getParams(runId,taskId,invokeType,bizAppRunParamsDTO));
        spec.setWorkspaces(getWorkspaces(bizAppRunParamsDTO.getCloudName(),bizAppRunParamsDTO.getAppName()));
        return  spec;
    }

    private PipelineRunSpec bizBosExtSpec(String runId, String taskId, String invokeType,String apiVersion,String pipelineName, BizBosExtRunParamsDTO bizBosExtRunParamsDTO){
        PipelineRunSpec spec=new PipelineRunSpec();
        spec.setServiceAccountName("build-bot");
        spec.setPipelineRef(new PipelineRef(apiVersion,pipelineName));
        spec.setPodTemplate(getPodTemplate());
        spec.setParams(getBizBosExtParams(runId,taskId,invokeType,bizBosExtRunParamsDTO));
        spec.setWorkspaces(getBizBosExtWorkspaces());
        return  spec;
    }

    private List<WorkspaceBinding> getBizBosExtWorkspaces() {
        List<WorkspaceBinding> list=new ArrayList<>();
        WorkspaceBinding shared=new WorkspaceBinding();
        shared.setName("shared-workspace");
        PersistentVolumeClaimVolumeSource volumeSource=new PersistentVolumeClaimVolumeSource();
        volumeSource.setClaimName("cosmic-source-claim");
        volumeSource.setReadOnly(false);
        shared.setPersistentVolumeClaim(volumeSource);
        shared.setSubPath("source");
        list.add(shared);
        WorkspaceBinding dockerConfig=new WorkspaceBinding();
        dockerConfig.setName("dockerconfig");
        SecretVolumeSource dockerVolumeSource=new SecretVolumeSource();
        dockerVolumeSource.setSecretName("dockerconfig");
        dockerConfig.setSecret(dockerVolumeSource);
        list.add(dockerConfig);
        WorkspaceBinding kubeConfig=new WorkspaceBinding();
        kubeConfig.setName("kubeconfig");
        SecretVolumeSource kubeVolumeSource=new SecretVolumeSource();
        kubeVolumeSource.setSecretName("k8s-kubeconfig");
        kubeConfig.setSecret(kubeVolumeSource);
        list.add(kubeConfig);
        return  list;
    }


    /**
     * 设置workspace
     * @return
     */
    private List<WorkspaceBinding> getWorkspaces(String cloudName,String appName) {
        List<WorkspaceBinding> list=new ArrayList<>();
        if(cloudName.equals("bd")&&appName.equals("bd")){
            WorkspaceBinding shared=new WorkspaceBinding();
            shared.setName("shared-workspace");
            PersistentVolumeClaimVolumeSource volumeSource=new PersistentVolumeClaimVolumeSource();
            volumeSource.setClaimName("cosmic-source-claim");
            volumeSource.setReadOnly(false);
            shared.setPersistentVolumeClaim(volumeSource);
            shared.setSubPath("source");
            list.add(shared);
        }
        if(cloudName.equals("dmp")&&appName.equals("front-tdesign")){
            WorkspaceBinding gitCliShared=new WorkspaceBinding();
            gitCliShared.setName("git-basic-auth");
            SecretVolumeSource gitSecretVolumeSource=new SecretVolumeSource();
            gitSecretVolumeSource.setSecretName("git-basic-auth-secret");
            gitCliShared.setSecret(gitSecretVolumeSource);
            list.add(gitCliShared);
        }
        WorkspaceBinding dockerConfig=new WorkspaceBinding();
        dockerConfig.setName("dockerconfig");
        SecretVolumeSource dockerVolumeSource=new SecretVolumeSource();
        dockerVolumeSource.setSecretName("dockerconfig");
        dockerConfig.setSecret(dockerVolumeSource);
        list.add(dockerConfig);
        WorkspaceBinding kubeConfig=new WorkspaceBinding();
        kubeConfig.setName("kubeconfig");
        SecretVolumeSource kubeVolumeSource=new SecretVolumeSource();
        kubeVolumeSource.setSecretName("k8s-kubeconfig");
        kubeConfig.setSecret(kubeVolumeSource);
        list.add(kubeConfig);
        return  list;
    }


    /**
     * 拼接参数
     * @param bizAppRunParamsDTO
     * @return
     */
    private List<Param> getParams(String runIdStr,String taskIdStr,String invokeTypeStr,BizAppRunParamsDTO bizAppRunParamsDTO) {

        List<Param> list=new ArrayList<>();
        Param productNum=new Param("productNum",new ArrayOrString(bizAppRunParamsDTO.getProductNum()));
        list.add(productNum);
        Param buildType=new Param("buildType",new ArrayOrString(bizAppRunParamsDTO.getBuildType()));
        list.add(buildType);
        Param updateArtifactsUrlStr=new Param("updateArtifactsUrl",new ArrayOrString(bizAppRunParamsDTO.getUpdateArtifactsUrl()));
        list.add(updateArtifactsUrlStr);
        Param updateProcessUrlStr=new Param("updateProcessUrl",new ArrayOrString(bizAppRunParamsDTO.getUpdateProcessUrl()));
        list.add(updateProcessUrlStr);
        Param updateResultUrl=new Param("updateResultUrl",new ArrayOrString(bizAppRunParamsDTO.getUpdateResultUrl()));
        list.add(updateResultUrl);
        Param invokeType=new Param("invokeType",new ArrayOrString(invokeTypeStr));
        list.add(invokeType);
        Param uploadPath=new Param("uploadPath",new ArrayOrString(bizAppRunParamsDTO.getSourcePath()));
        list.add(uploadPath);
        Param codeSourceUrl=new Param("codeSourceUrl",new ArrayOrString(bizAppRunParamsDTO.getCodeSourceUrl()));
        list.add(codeSourceUrl);
        Param unittestSourceUrl=new Param("unittestSourceUrl",new ArrayOrString(bizAppRunParamsDTO.getUnittestSourceUrl()));
        list.add(unittestSourceUrl);
        Param currentDayLogUrl=new Param("currentDayLogUrl",new ArrayOrString(bizAppRunParamsDTO.getCurrentDayLogUrl()));
        list.add(currentDayLogUrl);
        Param phone=new Param("phone",new ArrayOrString(bizAppRunParamsDTO.getTriggerPhone()));
        list.add(phone);
        Param runId=new Param("runId",new ArrayOrString(runIdStr));
        list.add(runId);
        Param taskId=new Param("taskId",new ArrayOrString(taskIdStr));
        list.add(taskId);
        CosmicBuildArtifactsOptions options=bizAppRunParamsDTO.getCosmicBuildArtifactsOptions();
        Param packageType=new Param("packageType",new ArrayOrString(options.getPackageType()));
        list.add(packageType);
        Param includeUnittest=new Param("includeUnittest",new ArrayOrString(String.valueOf(options.getIncludeUnittest())));
        list.add(includeUnittest);
        Param includeDemo=new Param("includeDemo",new ArrayOrString(String.valueOf(options.getIncludeDemo())));
        list.add(includeDemo);
        String webAppScope=options.getWebappScope();
        if(StringUtils.isBlank(webAppScope)){
            webAppScope="false";
        }
        if(!StringUtils.isBlank(options.getCustomControlName())){
            Param customeControlName=new Param("customControlName",new ArrayOrString(String.valueOf(options.getCustomControlName())));
            list.add(customeControlName);
        }
        if(!StringUtils.isBlank(options.getCustomControlAppName())){
            Param customeControlAppName=new Param("customControlAppName",new ArrayOrString(String.valueOf(options.getCustomControlAppName())));
            list.add(customeControlAppName);
        }
        if(!StringUtils.isBlank(options.getLogLevel())){
            Param logLevel=new Param("logLevel",new ArrayOrString(options.getLogLevel()));
            list.add(logLevel);
        }
        Param webappScope=new Param("webappScope",new ArrayOrString(webAppScope));
        list.add(webappScope);
        Param buildTime=new Param("buildTime",new ArrayOrString(bizAppRunParamsDTO.getBuildTime()));
        list.add(buildTime);
        Param triggerName=new Param("triggerName",new ArrayOrString(bizAppRunParamsDTO.getTriggerName()));
        list.add(triggerName);
        Param artifactoryUrl=new Param("artifactoryUrl",new ArrayOrString(bizAppRunParamsDTO.getArtifactoryUrl()));
        list.add(artifactoryUrl);
        String domainCode = bizAppRunParamsDTO.getDomainCode();
        if(StringUtils.isNotEmpty(domainCode) && "hrpro".equals(domainCode)){
            Param buildImageName=new Param("buildImageName",new ArrayOrString("172.17.54.12:1180/devops/hrprobuild"));
            list.add(buildImageName);
        }
        Param buildImageVersion=new Param("buildImageVersion",new ArrayOrString(bizAppRunParamsDTO.getBuildImageVersion()));
        list.add(buildImageVersion);
        Param scriptUrl=new Param("scriptUrl",new ArrayOrString(bizAppRunParamsDTO.getScriptUrl()));
        list.add(scriptUrl);
        Param scriptBranch=new Param("scriptBranch",new ArrayOrString(bizAppRunParamsDTO.getScriptBranch()));
        list.add(scriptBranch);
        Param cloudName=new Param("cloudName",new ArrayOrString(bizAppRunParamsDTO.getCloudName()));
        list.add(cloudName);
        Param appName=new Param("appName",new ArrayOrString(bizAppRunParamsDTO.getAppName()));
        list.add(appName);
        Param sqlBuildVersion=new Param("sql_build_version",new ArrayOrString(bizAppRunParamsDTO.getSqlBuildVersion()));
        list.add(sqlBuildVersion);
        Param branchName=new Param("branch",new ArrayOrString(bizAppRunParamsDTO.getBranchName()));
        list.add(branchName);
        String branchType=getByBranchName(bizAppRunParamsDTO.getBranchName());
        Param branchTypeStr=new Param("branchType",new ArrayOrString(branchType));
        list.add(branchTypeStr);
        Param scmUrl=new Param("scmUrl",new ArrayOrString(bizAppRunParamsDTO.getScmUrl()));
        list.add(scmUrl);
        Param buildNum=new Param("buildNum",new ArrayOrString(bizAppRunParamsDTO.getBuildNum()));
        list.add(buildNum);
        Param jfrogKey=new Param("jfrogKey",new ArrayOrString(bizAppRunParamsDTO.getJfrogKey()));
        list.add(jfrogKey);
        Param dlType=new Param("dlType",new ArrayOrString(bizAppRunParamsDTO.getDlType()));
        list.add(dlType);
        Param dependcyFeatureName=new Param("dependcyFeatureName",new ArrayOrString(bizAppRunParamsDTO.getDependcyFeatureName()));
        list.add(dependcyFeatureName);
        Param isStartCspScan=new Param("isStartCspScan",new ArrayOrString(String.valueOf(CommonUtil.isStartCspScan(bizAppRunParamsDTO.getBranchName()))));
        list.add(isStartCspScan);
        if(bizAppRunParamsDTO.getSourcePath()!=null){
            Param artifactsPath=new Param("artifactsPath",new ArrayOrString(bizAppRunParamsDTO.getSourcePath()));
            list.add(artifactsPath);
        }
        Param targetBranch=new Param("targetBranch",new ArrayOrString(bizAppRunParamsDTO.getTargetBranch()));
        list.add(targetBranch);
        return list;
    }



    private List<Param> getBizBosExtParams(String runIdStr,String taskIdStr,String invokeTypeStr,BizBosExtRunParamsDTO bizBosExtRunParamsDTO) {
        List<Param> list=new ArrayList<>();
        Param runId=new Param("runId",new ArrayOrString(runIdStr));
        list.add(runId);
        Param taskId=new Param("taskId",new ArrayOrString(taskIdStr));
        list.add(taskId);
        Param invokeType=new Param("invokeType",new ArrayOrString(invokeTypeStr));
        list.add(invokeType);
        Param artifactoryUrl=new Param("artifactoryUrl",new ArrayOrString(bizBosExtRunParamsDTO.getArtifactoryUrl()));
        list.add(artifactoryUrl);
        Param currentDayLogUrl=new Param("currentDayLogUrl",new ArrayOrString(bizBosExtRunParamsDTO.getCurrentDayLogUrl()));
        list.add(currentDayLogUrl);
        Param phone=new Param("phone",new ArrayOrString(bizBosExtRunParamsDTO.getTriggerPhone()));
        list.add(phone);
        Param triggerName=new Param("triggerName",new ArrayOrString(bizBosExtRunParamsDTO.getTriggerName()));
        list.add(triggerName);
        Param buildImageVersion=new Param("buildImageVersion",new ArrayOrString(bizBosExtRunParamsDTO.getBuildImageVersion()));
        list.add(buildImageVersion);
        Param cloudName=new Param("cloudName",new ArrayOrString(bizBosExtRunParamsDTO.getCloudName()));
        list.add(cloudName);
        Param branchName=new Param("branch",new ArrayOrString(bizBosExtRunParamsDTO.getBranchName()));
        list.add(branchName);
        String branchType=getByBranchName(bizBosExtRunParamsDTO.getBranchName());
        Param branchTypeStr=new Param("branchType",new ArrayOrString(branchType));
        list.add(branchTypeStr);
        Param scriptUrl=new Param("scriptUrl",new ArrayOrString(bizBosExtRunParamsDTO.getScriptUrl()));
        list.add(scriptUrl);
        Param scriptBranch=new Param("scriptBranch",new ArrayOrString(bizBosExtRunParamsDTO.getScriptBranch()));
        list.add(scriptBranch);
        Param buildNum=new Param("buildNum",new ArrayOrString(bizBosExtRunParamsDTO.getBuildNum()));
        list.add(buildNum);
        Param jfrogKey=new Param("jfrogKey",new ArrayOrString(bizBosExtRunParamsDTO.getJfrogKey()));
        list.add(jfrogKey);
        Param dependcyFeatureName=new Param("dependcyFeatureName",new ArrayOrString(bizBosExtRunParamsDTO.getDependcyFeatureName()));
        list.add(dependcyFeatureName);
        List<String> appList=bizBosExtRunParamsDTO.getAppName();
        Param app;
        Param scm;
        String baseScmUrl="http://gitlab.kingdee.com/biz-bos-ext/";
        for (String str:appList){
            app=new Param("app-"+str,new ArrayOrString(str));
            list.add(app);
            scm=new Param("scmUrl-"+str,new ArrayOrString(new StringBuilder().append(baseScmUrl).append(str).append(".git").toString()));
            list.add(scm);
        }
        return list;
    }

    private String getByBranchName(String branchName) {
        String branchType="";
        if(branchName.startsWith("feature")&&!"feature_dev".equalsIgnoreCase(branchName)&&!"feature_sit".equalsIgnoreCase(branchName)){
            branchType="feature";
        } else if (branchName.equals("patch")) {
            branchType="patch";
        }else if (branchName.equals("release")) {
            branchType = "release";
        }else if (branchName.equals("feature_dev")) {
            branchType = "feature_dev";
        }else if (branchName.equals("feature_sit")) {
            branchType="feature_sit";
        }else if (branchName.startsWith("hotfix_")) {
            if(branchName.contains("presit")){
                branchType = "hotfix_presit";
            }else {
                branchType = "hotfix";
            }
        }else if (branchName.startsWith("ptc_")) {
            branchType="ptc";
        }else if (branchName.startsWith("cp_")) {
            branchType="cp";
        }else if (branchName.startsWith("patch_")) {
            branchType="patch_";
        }else if (branchName.startsWith("stable_ptc")) {
            branchType = "stable_ptc";
        }else if (branchName.startsWith("stable_sp")) {
            branchType = "stable_sp";
        }
        return  branchType;
    }

    /**
     * 设置PodTemplate，这里主要是需要根据label调度到我们的构建资源机器上
     * @return
     */
    private Template getPodTemplate(){
        Template template=new Template();
        Map<String, String> nodeSelector= Maps.newHashMap();
        nodeSelector.put("use","build");
        template.setNodeSelector(nodeSelector);
        template.setSchedulerName("crane-scheduler");
        return template;
    }

    public static void main(String[] args) {
        Long start=System.currentTimeMillis();
        Long end=System.currentTimeMillis();
        Long hs=end-start;
        System.out.println(hs);
    }

}
