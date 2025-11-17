package com.kingdee.build.agent.toolchain.tekton.impl;

import com.google.common.collect.Maps;
import com.kingdee.build.agent.dto.BizAppRunParamsDTO;
import com.kingdee.build.agent.dto.CosmicBuildArtifactsOptions;
import com.kingdee.build.agent.service.LogService;
import com.kingdee.build.agent.toolchain.tekton.StarsPipelineRun;
import com.kingdee.build.agent.util.CommonUtil;
import com.kingdee.build.agent.util.YamlUtil2;
import io.fabric8.kubernetes.api.model.HostPathVolumeSource;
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
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class StarsPipelineRunImpl implements StarsPipelineRun {

    @Resource
    private LogService logService;
    @Value(value = "${pipeline.log-service.uri}")
    private String wsURI;

    @Override
    public PipelineRun createAppBuildRun(String runName, String runId, String taskId, TektonClient tkn, String pipelineName, BizAppRunParamsDTO bizAppRunParamsDTO) {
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
        pipelineRun.setSpec(generateSpec(runId,taskId,apiVersion,pipelineName, bizAppRunParamsDTO));
        PipelineRun pipelineRun1=tkn.v1beta1().pipelineRuns().inNamespace("tekton-pipelines").createOrReplace(pipelineRun);
//        log.info("开始打印yaml:");
//        String ftrYaml = YamlUtil2.toYaml(pipelineRun1);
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
    public PipelineRun createFrontBuildRun(String runName, String runId, String taskId, String invokeType, TektonClient tkn, String pipelineName, BizAppRunParamsDTO bizAppRunParamsDTO) {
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
        pipelineRun.setSpec(generateFrontSpec(runId,taskId,apiVersion,pipelineName, bizAppRunParamsDTO));
        PipelineRun pipelineRun1=tkn.v1beta1().pipelineRuns().inNamespace("tekton-pipelines").createOrReplace(pipelineRun);
//        log.info("开始打印yaml:");
//        String ftrYaml = YamlUtil2.toYaml(pipelineRun1);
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

    private PipelineRunSpec generateSpec(String runId, String taskId , String apiVersion, String pipelineName, BizAppRunParamsDTO bizAppRunParamsDTO) {
        PipelineRunSpec spec=new PipelineRunSpec();
        spec.setServiceAccountName("build-bot");
        spec.setPipelineRef(new PipelineRef(apiVersion,pipelineName));
        spec.setPodTemplate(getPodTemplate());
        spec.setParams(createAppParams(runId,taskId,bizAppRunParamsDTO));
        spec.setWorkspaces(getWorkspaces());
        return  spec;
    }

    private PipelineRunSpec generateFrontSpec(String runId, String taskId , String apiVersion, String pipelineName, BizAppRunParamsDTO bizAppRunParamsDTO) {
        PipelineRunSpec spec=new PipelineRunSpec();
        spec.setServiceAccountName("build-bot");
        spec.setPipelineRef(new PipelineRef(apiVersion,pipelineName));
        spec.setPodTemplate(getFrontPodTemplate());
        spec.setParams(createFrontParams(runId,taskId,bizAppRunParamsDTO));
        spec.setWorkspaces(getFrontWorkspaces());
        return  spec;
    }




    private List<WorkspaceBinding> getWorkspaces() {
        List<WorkspaceBinding> list=new ArrayList<>();
        WorkspaceBinding shared = new WorkspaceBinding();
        shared.setName("shared-workspace");
        PersistentVolumeClaimVolumeSource volumeSource = new PersistentVolumeClaimVolumeSource();
        //其他项目使用NFS静态挂载
        volumeSource.setClaimName("xc-cicd-claim");
        volumeSource.setReadOnly(false);
        shared.setPersistentVolumeClaim(volumeSource);
        list.add(shared);
        WorkspaceBinding dockerConfig=new WorkspaceBinding();
        dockerConfig.setName("xc-dockerconfig");
        SecretVolumeSource dockerVolumeSource=new SecretVolumeSource();
        dockerVolumeSource.setSecretName("xc-dockerconfig");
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

    private List<WorkspaceBinding> getFrontWorkspaces() {
        List<WorkspaceBinding> list=new ArrayList<>();
        WorkspaceBinding shared = new WorkspaceBinding();
        shared.setName("shared-workspace");
        PersistentVolumeClaimVolumeSource volumeSource = new PersistentVolumeClaimVolumeSource();
        //星辰前端项目使用local pv指定机器挂载
        volumeSource.setClaimName("stars-front-pvc-local");
        volumeSource.setReadOnly(false);
        shared.setPersistentVolumeClaim(volumeSource);
        list.add(shared);
        WorkspaceBinding dockerConfig=new WorkspaceBinding();
        dockerConfig.setName("xc-dockerconfig");
        SecretVolumeSource dockerVolumeSource=new SecretVolumeSource();
        dockerVolumeSource.setSecretName("xc-dockerconfig");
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



    private Template getPodTemplate(){
        Template template=new Template();
        Map<String, String> nodeSelector= Maps.newHashMap();
        nodeSelector.put("for", "stars");
        template.setNodeSelector(nodeSelector);
        return template;
    }

    private Template getFrontPodTemplate(){
        Template template=new Template();
        Map<String, String> nodeSelector= Maps.newHashMap();
        nodeSelector.put("stars", "front");
        template.setNodeSelector(nodeSelector);
        return template;
    }




    /**
     * 拼接参数
     * @param bizAppRunParamsDTO
     * @return
     */
    private List<Param> getParams(String runIdStr,String taskIdStr,BizAppRunParamsDTO bizAppRunParamsDTO) {

        List<Param> list=new ArrayList<>();
        if("bos-dev-platform".equals(bizAppRunParamsDTO.getAppName())){
            list=createFrontParams(runIdStr,taskIdStr,bizAppRunParamsDTO);
        }else {
            list=createAppParams(runIdStr,taskIdStr,bizAppRunParamsDTO);
        }
        return list;
    }





    private List<Param> createFrontParams(String runIdStr,String taskIdStr,BizAppRunParamsDTO bizAppRunParamsDTO){
        List<Param> list=new ArrayList<>();
        Param runId = new Param("runId", new ArrayOrString(runIdStr));
        list.add(runId);
        Param scmUrl = new Param("scmUrl", new ArrayOrString(bizAppRunParamsDTO.getScmUrl()));
        list.add(scmUrl);
        Param cloudName = new Param("cloudName", new ArrayOrString(bizAppRunParamsDTO.getCloudName()));
        list.add(cloudName);
        Param appName = new Param("appName", new ArrayOrString(bizAppRunParamsDTO.getAppName()));
        list.add(appName);
        Param taskId = new Param("taskId", new ArrayOrString(taskIdStr));
        list.add(taskId);
        Param branchName = new Param("branch", new ArrayOrString(bizAppRunParamsDTO.getBranchName()));
        list.add(branchName);
        Param buildNum = new Param("buildNum", new ArrayOrString(bizAppRunParamsDTO.getBuildNum()));
        list.add(buildNum);
        if(bizAppRunParamsDTO.getCosmicBuildArtifactsOptions()!=null){
            if(bizAppRunParamsDTO.getCosmicBuildArtifactsOptions().getBuildEnv()!=null){
                Param buildEnv = new Param("buildEnv", new ArrayOrString(bizAppRunParamsDTO.getCosmicBuildArtifactsOptions().getBuildEnv()));
                list.add(buildEnv);
            }
        }
        Param updateResultUrl = new Param("updateResultUrl", new ArrayOrString(bizAppRunParamsDTO.getUpdateResultUrl()));
        list.add(updateResultUrl);
        return list;
    }


    private List<Param> createAppParams(String runIdStr,String taskIdStr,BizAppRunParamsDTO bizAppRunParamsDTO){
        List<Param> list=new ArrayList<>();
        if(bizAppRunParamsDTO.getTagName()!=null){
            Param tagName = new Param("tagName", new ArrayOrString(bizAppRunParamsDTO.getTagName()));
            list.add(tagName);
        }
        Param metakey = new Param("metaKey", new ArrayOrString(bizAppRunParamsDTO.getArtMetaDTO().getMetaKey()));
        list.add(metakey);
        Param metaValue = new Param("metaValue", new ArrayOrString(bizAppRunParamsDTO.getArtMetaDTO().getMetaValue()));
        list.add(metaValue);
        Param metaDesc = new Param("metaDesc", new ArrayOrString(bizAppRunParamsDTO.getArtMetaDTO().getMetaDesc()));
        list.add(metaDesc);
        Param productNum = new Param("productNum", new ArrayOrString(bizAppRunParamsDTO.getProductNum()));
        list.add(productNum);
        Param buildType = new Param("buildType", new ArrayOrString(bizAppRunParamsDTO.getBuildType()));
        list.add(buildType);
        Param updateArtifactsUrlStr = new Param("updateArtifactsUrl", new ArrayOrString(bizAppRunParamsDTO.getUpdateArtifactsUrl()));
        list.add(updateArtifactsUrlStr);
        Param updateProcessUrlStr = new Param("updateProcessUrl", new ArrayOrString(bizAppRunParamsDTO.getUpdateProcessUrl()));
        list.add(updateProcessUrlStr);
        Param updateResultUrl = new Param("updateResultUrl", new ArrayOrString(bizAppRunParamsDTO.getUpdateResultUrl()));
        list.add(updateResultUrl);
        Param buildTime = new Param("buildTime", new ArrayOrString(bizAppRunParamsDTO.getBuildTime()));
        list.add(buildTime);
        Param codeSourceUrl = new Param("codeSourceUrl", new ArrayOrString(bizAppRunParamsDTO.getCodeSourceUrl()));
        list.add(codeSourceUrl);
        Param unittestSourceUrl = new Param("unittestSourceUrl", new ArrayOrString(bizAppRunParamsDTO.getUnittestSourceUrl()));
        list.add(unittestSourceUrl);
        if(bizAppRunParamsDTO.getCosmicBuildArtifactsOptions()!=null){
            if(bizAppRunParamsDTO.getCosmicBuildArtifactsOptions().getBuildEnv()!=null){
                Param buildEnv = new Param("buildEnv", new ArrayOrString(bizAppRunParamsDTO.getCosmicBuildArtifactsOptions().getBuildEnv()));
                list.add(buildEnv);
            }
        }
        Param runId = new Param("runId", new ArrayOrString(runIdStr));
        list.add(runId);
        Param taskId = new Param("taskId", new ArrayOrString(taskIdStr));
        list.add(taskId);
        Param buildImageVersion = new Param("buildImageVersion", new ArrayOrString(bizAppRunParamsDTO.getBuildImageVersion()));
        list.add(buildImageVersion);
        Param scriptUrl = new Param("scriptUrl", new ArrayOrString(bizAppRunParamsDTO.getScriptUrl()));
        list.add(scriptUrl);
        Param scriptBranch = new Param("scriptBranch", new ArrayOrString(bizAppRunParamsDTO.getScriptBranch()));
        list.add(scriptBranch);
        Param cloudName = new Param("cloudName", new ArrayOrString(bizAppRunParamsDTO.getCloudName()));
        list.add(cloudName);
        Param appName = new Param("appName", new ArrayOrString(bizAppRunParamsDTO.getAppName()));
        list.add(appName);
        Param branchName = new Param("branch", new ArrayOrString(bizAppRunParamsDTO.getBranchName()));
        list.add(branchName);
        Param branchType = new Param("runType", new ArrayOrString(bizAppRunParamsDTO.getBranchType()));
        list.add(branchType);
        Param scmUrl = new Param("scmUrl", new ArrayOrString(bizAppRunParamsDTO.getScmUrl()));
        list.add(scmUrl);
        Param buildNum = new Param("buildNum", new ArrayOrString(bizAppRunParamsDTO.getBuildNum()));
        list.add(buildNum);
        Param isStartCspScan = new Param("isStartCspScan", new ArrayOrString(String.valueOf(CommonUtil.isOpenStarsCspScan(bizAppRunParamsDTO.getBranchName(),bizAppRunParamsDTO.getBranchType()))));
        list.add(isStartCspScan);
        return list;
    }
}
