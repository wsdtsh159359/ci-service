package com.kingdee.build.agent.toolchain.tekton.impl;

import com.google.common.collect.Maps;
import com.kingdee.build.agent.dto.BizAppRunParamsDTO;
import com.kingdee.build.agent.dto.CosmicBuildArtifactsOptions;
import com.kingdee.build.agent.service.LogService;
import com.kingdee.build.agent.toolchain.tekton.CosmicPipelineRun;
import com.kingdee.build.agent.util.CommonUtil;
import com.kingdee.build.agent.util.YamlUtil2;
import io.fabric8.kubernetes.api.model.Duration;
import io.fabric8.kubernetes.api.model.ObjectMeta;
import io.fabric8.kubernetes.api.model.PersistentVolumeClaimVolumeSource;
import io.fabric8.kubernetes.api.model.SecretVolumeSource;
import io.fabric8.tekton.client.TektonClient;
import io.fabric8.tekton.pipeline.v1beta1.*;
import io.fabric8.tekton.v1beta1.internal.pipeline.pkg.apis.pipeline.pod.Template;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class CosmicPipelineRunImpl implements CosmicPipelineRun {


    @Resource
    private LogService logService;
    @Value(value = "${pipeline.log-service.uri}")
    private String wsURI;
    @Value(value = "${build.isTestEnv}")
    private boolean isTestEnv;

    @Value(value = "${cosmicV6.list}")
    private List<String> cosmicV6List;

    @Value(value = "${build.pipelineRunTimeOut}")
    private Long pipelineRunTimeOut;

    @Override
    public PipelineRun createBosAppRun(String runName, String runId, String taskId, String invokeType, TektonClient tkn, String pipelineName, BizAppRunParamsDTO bizAppRunParamsDTO) {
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
        //        log.info("开始打印yaml:");
//        String ftrYaml = YamlUtil2.toYaml(pipelineRun1);
//        System.out.println(ftrYaml);

        return pipelineRun1;
    }


    @Override
    public PipelineRun createBosClientRun(String runName, String runId, String taskId, String invokeType, TektonClient tkn, String pipelineName, BizAppRunParamsDTO bizAppRunParamsDTO) {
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
        pipelineRun.setSpec(createBosClientSpec(runId,taskId,apiVersion,pipelineName, bizAppRunParamsDTO));
//        log.info("开始打印yaml:");
//        String ftrYaml = YamlUtil2.toYaml(pipelineRun);
//        System.out.println(ftrYaml);
        PipelineRun pipelineRun1=tkn.v1beta1().pipelineRuns().inNamespace("tekton-pipelines").createOrReplace(pipelineRun);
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
    public PipelineRun createStaticResourceRun(String runName, String runId, String taskId, String invokeType, TektonClient tkn, String pipelineName, BizAppRunParamsDTO bizAppRunParamsDTO) {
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
        pipelineRun.setSpec(createStaticResourceSpec(runId,taskId,apiVersion,pipelineName, bizAppRunParamsDTO));
//        log.info("开始打印yaml:");
//        String ftrYaml = YamlUtil2.toYaml(pipelineRun);
//        System.out.println(ftrYaml);
        PipelineRun pipelineRun1=tkn.v1beta1().pipelineRuns().inNamespace("tekton-pipelines").createOrReplace(pipelineRun);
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

    /**
     * 生成Spec
     * @param apiVersion
     * @param pipelineName
     * @param bizAppRunParamsDTO
     * @return
     */
    private PipelineRunSpec generateSpec(String runId, String taskId, String invokeType, String apiVersion, String pipelineName, BizAppRunParamsDTO bizAppRunParamsDTO) {
        PipelineRunSpec spec=new PipelineRunSpec();
        spec.setServiceAccountName("build-bot");
        spec.setPipelineRef(new PipelineRef(apiVersion,pipelineName));
        spec.setPodTemplate(getPodTemplate());
        spec.setParams(getParams(runId,taskId,invokeType,bizAppRunParamsDTO));
        spec.setWorkspaces(getMvnWorkspaces(bizAppRunParamsDTO.getCloudName(),bizAppRunParamsDTO.getAppName(),bizAppRunParamsDTO.getBranchName()));
        spec.setTimeout(new Duration(java.time.Duration.ofHours(pipelineRunTimeOut)));
        return  spec;
    }


    private PipelineRunSpec createBosClientSpec(String runId, String taskId, String apiVersion, String pipelineName, BizAppRunParamsDTO bizAppRunParamsDTO) {
        PipelineRunSpec spec=new PipelineRunSpec();
        spec.setServiceAccountName("build-bot");
        spec.setPipelineRef(new PipelineRef(apiVersion,pipelineName));
        spec.setPodTemplate(getPodTemplate());
        spec.setParams(getBosClientParams(runId,taskId,bizAppRunParamsDTO));
        spec.setWorkspaces(getWorkspaces(bizAppRunParamsDTO.getCloudName(),bizAppRunParamsDTO.getAppName()));
        return  spec;
    }

    public  PipelineRunSpec createStaticResourceSpec(String runId, String taskId, String apiVersion, String pipelineName, BizAppRunParamsDTO bizAppRunParamsDTO){
        PipelineRunSpec spec=new PipelineRunSpec();
        spec.setServiceAccountName("build-bot");
        spec.setPipelineRef(new PipelineRef(apiVersion,pipelineName));
        spec.setPodTemplate(getStaticResourcePodTemplate());
        spec.setParams(getStaticResourceParams(runId,taskId,bizAppRunParamsDTO));
        spec.setWorkspaces(getWorkspaces(bizAppRunParamsDTO.getCloudName(),bizAppRunParamsDTO.getAppName()));
        return spec;
    }


    private Template getStaticResourcePodTemplate(){
        Template template=new Template();
        Map<String, String> nodeSelector= Maps.newHashMap();
        nodeSelector.put("for","staticResource");
        template.setNodeSelector(nodeSelector);
        return template;
    }


    private Template getPodTemplate(){
        Template template=new Template();
        Map<String, String> nodeSelector= Maps.newHashMap();
        nodeSelector.put("use","build");
        template.setNodeSelector(nodeSelector);
//        template.setHostNetwork(true);
        template.setSchedulerName("crane-scheduler");
        return template;
    }

    private List<WorkspaceBinding> getWorkspaces(String cloudName,String appName) {
        List<WorkspaceBinding> list=new ArrayList<>();
        WorkspaceBinding shared=new WorkspaceBinding();
        //资源云和olap及前端构建不挂载mvn缓存jar包
        if(!cloudName.equals("kdec")){
            if(!appName.contains("olap")&&!cloudName.equals("webapp")&&!appName.equals("client")){
                shared.setName("mvn-local-repo");
                PersistentVolumeClaimVolumeSource volumeSource=new PersistentVolumeClaimVolumeSource();
                volumeSource.setClaimName("mvn-repo-claim");
                volumeSource.setReadOnly(false);
                shared.setPersistentVolumeClaim(volumeSource);
                list.add(shared);
            }

        }
//        shared.setSubPath("source");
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


    private List<WorkspaceBinding> getMvnWorkspaces(String cloudName, String appName, String branchName) {
        List<WorkspaceBinding> list = new ArrayList<>();
        WorkspaceBinding shared = new WorkspaceBinding();
        //资源云和olap及前端构建不挂载mvn缓存jar包
        if (!cloudName.equals("kdec")) {
            if (!appName.contains("olap") && !cloudName.equals("webapp") && !appName.equals("client")) {
                shared.setName("mvn-local-repo");
                PersistentVolumeClaimVolumeSource volumeSource = new PersistentVolumeClaimVolumeSource();
                String ptVersion = CommonUtil.getVersionByBranchName(branchName);
                if (StringUtils.isNotEmpty(ptVersion) && cosmicV6List.contains(ptVersion)) {
                    volumeSource.setClaimName("mvn-repo" + ptVersion + "-claim");
                } else {
                    volumeSource.setClaimName("mvn-repo-claim");
                }
                volumeSource.setReadOnly(false);
                shared.setPersistentVolumeClaim(volumeSource);
                list.add(shared);
            }

        }
        WorkspaceBinding dockerConfig = new WorkspaceBinding();
        dockerConfig.setName("dockerconfig");
        SecretVolumeSource dockerVolumeSource = new SecretVolumeSource();
        dockerVolumeSource.setSecretName("dockerconfig");
        dockerConfig.setSecret(dockerVolumeSource);
        list.add(dockerConfig);
        WorkspaceBinding kubeConfig = new WorkspaceBinding();
        kubeConfig.setName("kubeconfig");
        SecretVolumeSource kubeVolumeSource = new SecretVolumeSource();
        kubeVolumeSource.setSecretName("k8s-kubeconfig");
        kubeConfig.setSecret(kubeVolumeSource);
        list.add(kubeConfig);
        return list;
    }


    /**
     * 拼接参数
     * @param bizAppRunParamsDTO
     * @return
     */
    private List<Param> getParams(String runIdStr, String taskIdStr, String invokeTypeStr, BizAppRunParamsDTO bizAppRunParamsDTO) {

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
//        unittestpackageType
        Param unittestpackageType=new Param("unittestPackageType",new ArrayOrString(String.valueOf(options.getUnittestPackageType())));
        list.add(unittestpackageType);
        Param includeDemo=new Param("includeDemo",new ArrayOrString(String.valueOf(options.getIncludeDemo())));
        list.add(includeDemo);
        String webAppScope=options.getWebappScope();
        if(StringUtils.isBlank(webAppScope)){
            webAppScope="false";
        }
        Param webappScope=new Param("webappScope",new ArrayOrString(webAppScope));
        list.add(webappScope);
        Param buildTime=new Param("buildTime",new ArrayOrString(bizAppRunParamsDTO.getBuildTime()));
        list.add(buildTime);
        Param triggerName=new Param("triggerName",new ArrayOrString(bizAppRunParamsDTO.getTriggerName()));
        list.add(triggerName);
        Param artifactoryUrl=new Param("artifactoryUrl",new ArrayOrString(bizAppRunParamsDTO.getArtifactoryUrl()));
        list.add(artifactoryUrl);
        //判断是否olap应用，如果是则传buildImageName
        if(bizAppRunParamsDTO.getAppName().contains("olap")){
            Param buildImageName=new Param("buildImageName",new ArrayOrString("172.17.54.12:1180/devops/dwbuild"));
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
        Param scmUrl=new Param("scmUrl",new ArrayOrString(bizAppRunParamsDTO.getScmUrl()));
        list.add(scmUrl);
        Param buildNum=new Param("buildNum",new ArrayOrString(bizAppRunParamsDTO.getBuildNum()));
        list.add(buildNum);
        Param jfrogKey=new Param("jfrogKey",new ArrayOrString(bizAppRunParamsDTO.getJfrogKey()));
        list.add(jfrogKey);
        if(bizAppRunParamsDTO.getMvnEnv()!=null){
            Param mvnEnv=new Param("mvnEnv",new ArrayOrString(bizAppRunParamsDTO.getMvnEnv()));
            list.add(mvnEnv);
        }
        Param dlType=new Param("dlType",new ArrayOrString(bizAppRunParamsDTO.getDlType()));
        list.add(dlType);
        Param dependcyFeatureName=new Param("dependcyFeatureName",new ArrayOrString(bizAppRunParamsDTO.getDependcyFeatureName()));
        list.add(dependcyFeatureName);
        Param isStartCspScan=new Param("isStartCspScan",new ArrayOrString(String.valueOf(CommonUtil.isStartCspScan(bizAppRunParamsDTO.getBranchName()))));
        list.add(isStartCspScan);
        Param isTest=new Param("isTestEnv",new ArrayOrString(String.valueOf(isTestEnv)));
        list.add(isTest);
        if (bizAppRunParamsDTO.getJdkVersion() != null) {
            Param jdkVersion = new Param("jdkVersion", new ArrayOrString(bizAppRunParamsDTO.getJdkVersion()));
            list.add(jdkVersion);
        }
        return list;
    }


    private List<Param> getStaticResourceParams(String runIdStr, String taskIdStr, BizAppRunParamsDTO bizAppRunParamsDTO) {
        List<Param> list=new ArrayList<>();
        Param runId=new Param("runId",new ArrayOrString(runIdStr));
        list.add(runId);
        Param jfrogKey=new Param("jfrogKey",new ArrayOrString(bizAppRunParamsDTO.getJfrogKey()));
        list.add(jfrogKey);
        Param taskId=new Param("taskId",new ArrayOrString(taskIdStr));
        list.add(taskId);
        Param appName=new Param("appName",new ArrayOrString(bizAppRunParamsDTO.getAppName()));
        list.add(appName);
        Param scmUrl=new Param("scmUrl",new ArrayOrString(bizAppRunParamsDTO.getScmUrl()));
        list.add(scmUrl);
        Param buildNum=new Param("buildNum",new ArrayOrString(bizAppRunParamsDTO.getBuildNum()));
        list.add(buildNum);
        Param updateResultUrl=new Param("updateResultUrl",new ArrayOrString(bizAppRunParamsDTO.getUpdateResultUrl()));
        list.add(updateResultUrl);
        Param buildTime=new Param("buildTime",new ArrayOrString(bizAppRunParamsDTO.getBuildTime()));
        list.add(buildTime);
        Param triggerName=new Param("triggerName",new ArrayOrString(bizAppRunParamsDTO.getTriggerName()));
        list.add(triggerName);
        Param branchName=new Param("branch",new ArrayOrString(bizAppRunParamsDTO.getBranchName()));
        list.add(branchName);
        Param artifactoryUrl=new Param("artifactoryUrl",new ArrayOrString(bizAppRunParamsDTO.getArtifactoryUrl()));
        Param uploadPath=new Param("uploadPath",new ArrayOrString(bizAppRunParamsDTO.getSourcePath()));
        list.add(uploadPath);
        list.add(artifactoryUrl);
        Param updateArtifactsUrl=new Param("updateArtifactsUrl",new ArrayOrString(bizAppRunParamsDTO.getUpdateArtifactsUrl()));
        list.add(updateArtifactsUrl);
        Param updateProcessUrl=new Param("updateProcessUrl",new ArrayOrString(bizAppRunParamsDTO.getUpdateProcessUrl()));
        list.add(updateProcessUrl);
        Param productNum=new Param("productNum",new ArrayOrString(bizAppRunParamsDTO.getProductNum()));
        list.add(productNum);
        Param scriptUrl=new Param("scriptUrl",new ArrayOrString(bizAppRunParamsDTO.getScriptUrl()));
        list.add(scriptUrl);
        Param scriptBranch=new Param("scriptBranch",new ArrayOrString(bizAppRunParamsDTO.getScriptBranch()));
        list.add(scriptBranch);
        return list;


    }



    private List<Param> getBosClientParams(String runIdStr, String taskIdStr, BizAppRunParamsDTO bizAppRunParamsDTO) {

        List<Param> list=new ArrayList<>();
        Param runId=new Param("runId",new ArrayOrString(runIdStr));
        list.add(runId);
        Param jfrogKey=new Param("jfrogKey",new ArrayOrString(bizAppRunParamsDTO.getJfrogKey()));
        list.add(jfrogKey);
        Param scmUrl=new Param("scmUrl",new ArrayOrString(bizAppRunParamsDTO.getScmUrl()));
        list.add(scmUrl);
        Param taskId=new Param("taskId",new ArrayOrString(taskIdStr));
        list.add(taskId);
        Param buildNum=new Param("buildNum",new ArrayOrString(bizAppRunParamsDTO.getBuildNum()));
        list.add(buildNum);
        Param updateResultUrl=new Param("updateResultUrl",new ArrayOrString(bizAppRunParamsDTO.getUpdateResultUrl()));
        list.add(updateResultUrl);
        Param buildTime=new Param("buildTime",new ArrayOrString(bizAppRunParamsDTO.getBuildTime()));
        list.add(buildTime);
        Param triggerName=new Param("triggerName",new ArrayOrString(bizAppRunParamsDTO.getTriggerName()));
        list.add(triggerName);
        Param branchName=new Param("branch",new ArrayOrString(bizAppRunParamsDTO.getBranchName()));
        list.add(branchName);
        Param artifactoryUrl=new Param("artifactoryUrl",new ArrayOrString(bizAppRunParamsDTO.getArtifactoryUrl()));
        list.add(artifactoryUrl);
        Param uploadPath=new Param("uploadPath",new ArrayOrString(bizAppRunParamsDTO.getSourcePath()));
        list.add(uploadPath);
        Param updateArtifactsUrl=new Param("updateArtifactsUrl",new ArrayOrString(bizAppRunParamsDTO.getUpdateArtifactsUrl()));
        list.add(updateArtifactsUrl);
        Param updateProcessUrl=new Param("updateProcessUrl",new ArrayOrString(bizAppRunParamsDTO.getUpdateProcessUrl()));
        list.add(updateProcessUrl);
        return list;
    }


    public static void main(String[] args) {
        String s="stable_sp_5.0.011";
        String []str=s.split("_");
        String a=new StringBuilder().append(str[0]).append("_").append(str[str.length-1].replaceAll("\\.","_")).toString();
        System.out.println(a);

    }




}
