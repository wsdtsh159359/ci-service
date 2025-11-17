package com.kingdee.build.kubefed.agent.service.impl;


import com.google.common.collect.Maps;

import com.kingdee.build.kubefed.agent.config.LoadBalanceRoundRobbin;
import com.kingdee.build.kubefed.agent.dto.BizAppRunParamsDTO;
import com.kingdee.build.kubefed.agent.dto.BizBosExtRunParamsDTO;
import com.kingdee.build.kubefed.agent.dto.CosmicBuildArtifactsOptions;
import com.kingdee.build.kubefed.agent.kubefed.pipelinerun.FederatedPipelineRun;
import com.kingdee.build.kubefed.agent.kubefed.pipelinerun.FederatedPipelineRunList;
import com.kingdee.build.kubefed.agent.kubefed.pipelinerun.FederatedPipelineRunSpec;
import com.kingdee.build.kubefed.agent.kubefed.pipelinerun.FederatedPipelineRunTemplate;
import com.kingdee.build.kubefed.agent.kubefed.spec.placement.Clusters;
import com.kingdee.build.kubefed.agent.kubefed.spec.placement.Placement;
import com.kingdee.build.kubefed.agent.kubefed.taskRun.FederatedTaskRun;
import com.kingdee.build.kubefed.agent.kubefed.taskRun.FederatedTaskRunList;
import com.kingdee.build.kubefed.agent.service.KubeFedPipelineRun;
import com.kingdee.build.kubefed.agent.service.LogService;
import com.kingdee.build.kubefed.agent.util.YamlUtil2;
import io.fabric8.kubernetes.api.model.*;
import io.fabric8.kubernetes.client.ConfigBuilder;
import io.fabric8.kubernetes.client.KubernetesClient;
import io.fabric8.kubernetes.client.KubernetesClientBuilder;
import io.fabric8.kubernetes.client.VersionInfo;
import io.fabric8.kubernetes.client.dsl.CertificatesAPIGroupDSL;
import io.fabric8.kubernetes.client.dsl.MixedOperation;
import io.fabric8.kubernetes.client.dsl.NonNamespaceOperation;
import io.fabric8.tekton.client.TektonClient;
import io.fabric8.tekton.pipeline.v1beta1.*;
import io.fabric8.tekton.v1beta1.internal.pipeline.pkg.apis.pipeline.pod.Template;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.RandomStringUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;


/**
*@author 高伟
*@data  2022/9/11 16:59
*@description 联邦资源： Tekton PipelineRun实现类
**/
@Service
@Slf4j
public class KubeFedPipelineRunImpl implements KubeFedPipelineRun {

    @Resource
    private LogService logService;
    @Value(value = "${pipeline.log-service.uri}")
    private String wsURI;
    @Value(value = "${k8s.build.nameSpace}")
    private String nameSpace;
    @Resource
    private LoadBalanceRoundRobbin loadBalanceRoundRobbin;

    @Override
    public FederatedPipelineRun createBizAppRun(String runName, String runId, String taskId, String invokeType,String context, KubernetesClient masterClient,KubernetesClient workClient, String pipelineName, BizAppRunParamsDTO bizAppRunParamsDTO) {
        FederatedPipelineRun fpr=new FederatedPipelineRun();
        fpr.setApiVersion("types.kubefed.io/v1beta1");
        fpr.setKind("FederatedPipelineRun");
        ObjectMeta objectMeta=new ObjectMeta();
        objectMeta.setNamespace(nameSpace);
        objectMeta.setName(runName);
        fpr.setMetadata(objectMeta);
        String apiVersion="tekton.dev/v1beta1";
        PipelineRunSpec runSpec=generateSpec(runId,taskId,invokeType,apiVersion,pipelineName, bizAppRunParamsDTO);
        FederatedPipelineRunSpec spec=getSpec(context,runSpec);
        fpr.setSpec(spec);
//        String ftrYaml = YamlUtil2.toYaml(fpr);
//        System.out.println(ftrYaml);
        NonNamespaceOperation<FederatedPipelineRun, FederatedPipelineRunList, io.fabric8.kubernetes.client.dsl.Resource<FederatedPipelineRun>> dummyClient = masterClient.resources(FederatedPipelineRun.class,FederatedPipelineRunList.class);
        FederatedPipelineRun run=dummyClient.createOrReplace(fpr);
        if(run!=null){
            try {
                String uri=wsURI+"?runId="+runId+"&&taskId="+taskId;
                TektonClient tektonClient=workClient.adapt(TektonClient.class);
                logService.sendLogByWebSocket(workClient,tektonClient,pipelineName,runName,runId,uri);
            }catch (Exception e){
                e.printStackTrace();
            }
        }else{
            throw new RuntimeException("创建Tekton构建容器失败！");
        }
        return fpr;
    }

    @Override
    public FederatedPipelineRun createStaticResourceRun(String runName, String runId, String taskId, String invokeType, String context, KubernetesClient masterClient, KubernetesClient workClient, String pipelineName, BizAppRunParamsDTO bizAppRunParamsDTO) {
        FederatedPipelineRun fpr=new FederatedPipelineRun();
        fpr.setApiVersion("types.kubefed.io/v1beta1");
        fpr.setKind("FederatedPipelineRun");
        ObjectMeta objectMeta=new ObjectMeta();
        objectMeta.setNamespace(nameSpace);
        objectMeta.setName(runName);
        fpr.setMetadata(objectMeta);
        String apiVersion="tekton.dev/v1beta1";
        PipelineRunSpec runSpec=generateSpec(runId,taskId,invokeType,apiVersion,pipelineName, bizAppRunParamsDTO);
        FederatedPipelineRunSpec spec=getSpec(context,runSpec);
        fpr.setSpec(spec);
        String ftrYaml = YamlUtil2.toYaml(fpr);
//        System.out.println(ftrYaml);
        NonNamespaceOperation<FederatedPipelineRun, FederatedPipelineRunList, io.fabric8.kubernetes.client.dsl.Resource<FederatedPipelineRun>> dummyClient = masterClient.resources(FederatedPipelineRun.class,FederatedPipelineRunList.class);
        FederatedPipelineRun run=dummyClient.createOrReplace(fpr);
        if(run!=null){
            log.info("创建星空旗舰版静态资源构建容器成功:");
//            log.info("构建容器名称:"+run.getMetadata().getName());
//            log.info("构建容器yaml:");
//            log.info(ftrYaml);
            try {
                String uri=wsURI+"?runId="+runId+"&&taskId="+taskId;
                TektonClient tektonClient=workClient.adapt(TektonClient.class);
                logService.sendLogByWebSocket(workClient,tektonClient,pipelineName,runName,runId,uri);
            }catch (Exception e){
                e.printStackTrace();
            }
        }else{
            log.info("创建星空旗舰版静态资源构建容器失败");
            throw new RuntimeException("创建Tekton构建容器失败！");
        }
        return fpr;
    }

    @Override
    public FederatedPipelineRun createBizAppCompile(String runName, String runId, String taskId, String context, KubernetesClient masterClient, String pipelineName, BizAppRunParamsDTO bizAppRunParamsDTO) {
        FederatedPipelineRun fpr=new FederatedPipelineRun();
        fpr.setApiVersion("types.kubefed.io/v1beta1");
        fpr.setKind("FederatedPipelineRun");
        ObjectMeta objectMeta=new ObjectMeta();
        objectMeta.setNamespace(nameSpace);
        objectMeta.setName(runName);
        fpr.setMetadata(objectMeta);
        String apiVersion="tekton.dev/v1beta1";
        PipelineRunSpec runSpec=generateSpec(runId,taskId,null,apiVersion,pipelineName, bizAppRunParamsDTO);
        FederatedPipelineRunSpec spec=getSpec(context,runSpec);
        fpr.setSpec(spec);

        NonNamespaceOperation<FederatedPipelineRun, FederatedPipelineRunList, io.fabric8.kubernetes.client.dsl.Resource<FederatedPipelineRun>> dummyClient = masterClient.resources(FederatedPipelineRun.class,FederatedPipelineRunList.class);
        dummyClient.createOrReplace(fpr);
        //TODO 通知编译期单元测试服务：编译容器已经启动
        return fpr;
    }

    @Override
    public void createSmokeCloudContainer(String context,String runName,String cloudName,String appName,KubernetesClient masterClient) {
        FederatedPipelineRun fpr=new FederatedPipelineRun();
        fpr.setApiVersion("types.kubefed.io/v1beta1");
        fpr.setKind("FederatedPipelineRun");
        ObjectMeta objectMeta=new ObjectMeta();
        objectMeta.setNamespace(nameSpace);
        objectMeta.setName(runName);
        fpr.setMetadata(objectMeta);
        PipelineRunSpec runSpec=new PipelineRunSpec();
        runSpec.setPipelineRef(new PipelineRef(null,null,"starry-sky-flagship-save-container",null,null));
        runSpec.setPodTemplate(getPodTemplate());

        List<Param> list=new ArrayList<>();
        Param appNameStr=new Param("appName",new ArrayOrString(appName));
        list.add(appNameStr);
        Param cloudNameStr=new Param("cloudName",new ArrayOrString(cloudName));
        list.add(cloudNameStr);
        runSpec.setParams(list);
        FederatedPipelineRunSpec spec=getSpec(context,runSpec);
        fpr.setSpec(spec);
        String ftrYaml = YamlUtil2.toYaml(fpr);
        System.out.println(ftrYaml);
        NonNamespaceOperation<FederatedPipelineRun, FederatedPipelineRunList, io.fabric8.kubernetes.client.dsl.Resource<FederatedPipelineRun>> dummyClient = masterClient.resources(FederatedPipelineRun.class,FederatedPipelineRunList.class);
        dummyClient.createOrReplace(fpr);
    }

    @Override
    public void deleteAllPipelineRun(KubernetesClient kubernetesClient) {
        NonNamespaceOperation<FederatedPipelineRun, FederatedPipelineRunList, io.fabric8.kubernetes.client.dsl.Resource<FederatedPipelineRun>> dummyClient = kubernetesClient.resources(FederatedPipelineRun.class,FederatedPipelineRunList.class);
        dummyClient.delete(dummyClient.list().getItems());
    }

    @Override
    public Boolean delete(KubernetesClient kubernetesClient, String runName) {
        NonNamespaceOperation<FederatedPipelineRun, FederatedPipelineRunList, io.fabric8.kubernetes.client.dsl.Resource<FederatedPipelineRun>> dummyClient = kubernetesClient.resources(FederatedPipelineRun.class,FederatedPipelineRunList.class);
        dummyClient = ((MixedOperation<FederatedPipelineRun, FederatedPipelineRunList, io.fabric8.kubernetes.client.dsl.Resource<FederatedPipelineRun>>) dummyClient).inNamespace("tekton-pipelines");
        List<StatusDetails> list= dummyClient.withName(runName).delete();
        return list.size()>0;
    }


    @Override
    public void querySuccessedPipelineRuns(KubernetesClient kubernetesClient,KubernetesClient workClient) {
        TektonClient tektonClient=workClient.adapt(TektonClient.class);
        PipelineRunList runList = tektonClient.v1beta1().pipelineRuns().inNamespace("tekton-pipelines").list();
        if(runList!=null){
            List<PipelineRun> rlist=runList.getItems();
            String completeTime;
            String runName;
            if(rlist!=null&&rlist.size()>0){
                NonNamespaceOperation<FederatedPipelineRun, FederatedPipelineRunList, io.fabric8.kubernetes.client.dsl.Resource<FederatedPipelineRun>> dummyClient = kubernetesClient.resources(FederatedPipelineRun.class,FederatedPipelineRunList.class);
                dummyClient = ((MixedOperation<FederatedPipelineRun, FederatedPipelineRunList, io.fabric8.kubernetes.client.dsl.Resource<FederatedPipelineRun>>) dummyClient).inNamespace("tekton-pipelines");
                for (PipelineRun run: rlist) {
                    completeTime=run.getStatus().getCompletionTime();
                    if(completeTime!=null){
                        runName=run.getMetadata().getName();
                        dummyClient.withName(runName).delete();
                    }
                }
            }
        }
    }

    private  FederatedPipelineRunSpec getSpec(String context, PipelineRunSpec runSpec){
        FederatedPipelineRunSpec spec=new FederatedPipelineRunSpec();
        spec.setPlacement(getPlacement(context));
        spec.setTemplate(getTemplate(runSpec));
        return spec;
    }

    private FederatedPipelineRunTemplate getTemplate(PipelineRunSpec runSpec){
        FederatedPipelineRunTemplate federatedPipelineRunTemplate =new FederatedPipelineRunTemplate();
        federatedPipelineRunTemplate.setSpec(runSpec);
        return federatedPipelineRunTemplate;
    }

    private  Placement getPlacement(String contextName){
        Placement placement=new Placement();
        List<Clusters> clusters=new ArrayList<>();
        Clusters c1=new Clusters();
        c1.setName(contextName);
        clusters.add(c1);
        placement.setClusters(clusters);
        return placement;
    }

    private PipelineRunSpec appCompileGenerateSpec(String runId,String taskId,String invokeType,String pipelineName, BizAppRunParamsDTO bizAppRunParamsDTO) {
        PipelineRunSpec spec=new PipelineRunSpec();
        spec.setPipelineRef(new PipelineRef(null,null,pipelineName,null,null));
        spec.setPodTemplate(getPodTemplate());
        spec.setParams(getParams(runId,taskId,invokeType,bizAppRunParamsDTO));
        spec.setWorkspaces(getWorkspaces(bizAppRunParamsDTO.getCloudName(),bizAppRunParamsDTO.getAppName()));
        return  spec;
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
        spec.setPipelineRef(new PipelineRef(null,null,pipelineName,null,null));
        spec.setPodTemplate(getPodTemplate());
        spec.setParams(getParams(runId,taskId,invokeType,bizAppRunParamsDTO));
        spec.setWorkspaces(getWorkspaces(bizAppRunParamsDTO.getCloudName(),bizAppRunParamsDTO.getAppName()));
        return  spec;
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
            if(bizAppRunParamsDTO.getProductNum()!=null){
                Param productNum=new Param("productNum",new ArrayOrString(bizAppRunParamsDTO.getProductNum()));
                list.add(productNum);
            }
            if(bizAppRunParamsDTO.getBuildType()!=null){
                Param buildType=new Param("buildType",new ArrayOrString(bizAppRunParamsDTO.getBuildType()));
                list.add(buildType);
            }
            if(bizAppRunParamsDTO.getUpdateArtifactsUrl()!=null){
                Param updateArtifactsUrlStr=new Param("updateArtifactsUrl",new ArrayOrString(bizAppRunParamsDTO.getUpdateArtifactsUrl()));
                list.add(updateArtifactsUrlStr);
            }
            if(bizAppRunParamsDTO.getUpdateProcessUrl()!=null){
                Param updateProcessUrlStr=new Param("updateProcessUrl",new ArrayOrString(bizAppRunParamsDTO.getUpdateProcessUrl()));
                list.add(updateProcessUrlStr);
            }
            if(bizAppRunParamsDTO.getUpdateResultUrl()!=null){
                Param updateResultUrl=new Param("updateResultUrl",new ArrayOrString(bizAppRunParamsDTO.getUpdateResultUrl()));
                list.add(updateResultUrl);
            }
            if(invokeTypeStr!=null){
                Param invokeType=new Param("invokeType",new ArrayOrString(invokeTypeStr));
                list.add(invokeType);
            }
            if(bizAppRunParamsDTO.getSourcePath()!=null){
                Param uploadPath=new Param("uploadPath",new ArrayOrString(bizAppRunParamsDTO.getSourcePath()));
                list.add(uploadPath);
            }
            if(bizAppRunParamsDTO.getCodeSourceUrl()!=null){
                Param codeSourceUrl=new Param("codeSourceUrl",new ArrayOrString(bizAppRunParamsDTO.getCodeSourceUrl()));
                list.add(codeSourceUrl);
            }
            if(bizAppRunParamsDTO.getUnittestSourceUrl()!=null){
                Param unittestSourceUrl=new Param("unittestSourceUrl",new ArrayOrString(bizAppRunParamsDTO.getUnittestSourceUrl()));
                list.add(unittestSourceUrl);
            }
            if(bizAppRunParamsDTO.getReportUrl()!=null){
                Param reportUrl=new Param("reportUrl",new ArrayOrString(bizAppRunParamsDTO.getReportUrl()));
                list.add(reportUrl);
            }
            if(bizAppRunParamsDTO.getCurrentDayLogUrl()!=null){
                Param currentDayLogUrl=new Param("currentDayLogUrl",new ArrayOrString(bizAppRunParamsDTO.getCurrentDayLogUrl()));
                list.add(currentDayLogUrl);
            }
            if(bizAppRunParamsDTO.getTriggerPhone()!=null){
                Param phone=new Param("phone",new ArrayOrString(bizAppRunParamsDTO.getTriggerPhone()));
                list.add(phone);
            }
            if(runIdStr!=null){
                Param runId=new Param("runId",new ArrayOrString(runIdStr));
                list.add(runId);
            }
            if(taskIdStr!=null){
                Param taskId=new Param("taskId",new ArrayOrString(taskIdStr));
                list.add(taskId);
            }
            CosmicBuildArtifactsOptions options=bizAppRunParamsDTO.getCosmicBuildArtifactsOptions();
            if(options!=null){
                String packageTypeStr=options.getPackageType();
                String pts="null";
                if(!StringUtils.isBlank(packageTypeStr)){
                    pts=packageTypeStr;
                }
                Param packageType=new Param("packageType",new ArrayOrString(pts));
                list.add(packageType);
                Param includeUnittest=new Param("includeUnittest",new ArrayOrString(String.valueOf(options.getIncludeUnittest())));
                list.add(includeUnittest);
                Param includeDemo=new Param("includeDemo",new ArrayOrString(String.valueOf(options.getIncludeDemo())));
                list.add(includeDemo);
                String webAppScope=options.getWebappScope();
                if(StringUtils.isBlank(webAppScope)){
                    webAppScope="false";
                }
                Param webappScope=new Param("webappScope",new ArrayOrString(webAppScope));
                list.add(webappScope);
                if(!StringUtils.isBlank(options.getLogLevel())){
                    Param logLevel=new Param("logLevel",new ArrayOrString(options.getLogLevel()));
                    list.add(logLevel);
                }
            }
            if(bizAppRunParamsDTO.getBuildTime()!=null){
                Param buildTime=new Param("buildTime",new ArrayOrString(bizAppRunParamsDTO.getBuildTime()));
                list.add(buildTime);
            }
            if(bizAppRunParamsDTO.getTriggerName()!=null){
                Param triggerName=new Param("triggerName",new ArrayOrString(bizAppRunParamsDTO.getTriggerName()));
                list.add(triggerName);
            }
            if(bizAppRunParamsDTO.getArtifactoryUrl()!=null){
                Param artifactoryUrl=new Param("artifactoryUrl",new ArrayOrString(bizAppRunParamsDTO.getArtifactoryUrl()));
                list.add(artifactoryUrl);
            }
            if(bizAppRunParamsDTO.getBuildImageVersion()!=null){
                Param buildImageVersion=new Param("buildImageVersion",new ArrayOrString(bizAppRunParamsDTO.getBuildImageVersion()));
                list.add(buildImageVersion);
            }
            if(bizAppRunParamsDTO.getScriptUrl()!=null){
                Param scriptUrl=new Param("scriptUrl",new ArrayOrString(bizAppRunParamsDTO.getScriptUrl()));
                list.add(scriptUrl);
            }
            if(bizAppRunParamsDTO.getScriptBranch()!=null){
                Param scriptBranch=new Param("scriptBranch",new ArrayOrString(bizAppRunParamsDTO.getScriptBranch()));
                list.add(scriptBranch);
            }
            if(bizAppRunParamsDTO.getCloudName()!=null){
                Param cloudName=new Param("cloudName",new ArrayOrString(bizAppRunParamsDTO.getCloudName()));
                list.add(cloudName);
            }
            if(bizAppRunParamsDTO.getAppName()!=null){
                Param appName=new Param("appName",new ArrayOrString(bizAppRunParamsDTO.getAppName()));
                list.add(appName);
            }
            if(bizAppRunParamsDTO.getSqlBuildVersion()!=null){
                Param sqlBuildVersion=new Param("sql_build_version",new ArrayOrString(bizAppRunParamsDTO.getSqlBuildVersion()));
                list.add(sqlBuildVersion);
            }
            if(bizAppRunParamsDTO.getBranchName()!=null){
                Param branchName=new Param("branch",new ArrayOrString(bizAppRunParamsDTO.getBranchName()));
                list.add(branchName);
            }
            if(bizAppRunParamsDTO.getScmUrl()!=null){
                Param scmUrl=new Param("scmUrl",new ArrayOrString(bizAppRunParamsDTO.getScmUrl()));
                list.add(scmUrl);
            }
            if(bizAppRunParamsDTO.getBuildNum()!=null){
                Param buildNum=new Param("buildNum",new ArrayOrString(bizAppRunParamsDTO.getBuildNum()));
                list.add(buildNum);
            }
            if(bizAppRunParamsDTO.getJfrogKey()!=null){
                Param jfrogKey=new Param("jfrogKey",new ArrayOrString(bizAppRunParamsDTO.getJfrogKey()));
                list.add(jfrogKey);
            }
            if(bizAppRunParamsDTO.getDlType()!=null){
                Param dlType=new Param("dlType",new ArrayOrString(bizAppRunParamsDTO.getDlType()));
                list.add(dlType);
            }
            if(bizAppRunParamsDTO.getSourcePath()!=null){
                Param artifactsPath=new Param("artifactsPath",new ArrayOrString(bizAppRunParamsDTO.getSourcePath()));
                list.add(artifactsPath);
            }
            if(bizAppRunParamsDTO.getDependcyFeatureName()!=null){
                Param dependcyFeatureName=new Param("dependcyFeatureName",new ArrayOrString(bizAppRunParamsDTO.getDependcyFeatureName()));
                list.add(dependcyFeatureName);
            }
            if(bizAppRunParamsDTO.getTargetBranch()!=null){
                Param targetBranch=new Param("targetBranch",new ArrayOrString(bizAppRunParamsDTO.getTargetBranch()));
                list.add(targetBranch);
            }
            if (bizAppRunParamsDTO.getDependcyPullPath() != null) {
                Param dependcyPullPath = new Param("dependcyPullPath", new ArrayOrString(bizAppRunParamsDTO.getDependcyPullPath()));
                list.add(dependcyPullPath);
            }
            return list;
    }



    private List<Param> getBizBosExtParams(String runIdStr, String taskIdStr, String invokeTypeStr, BizBosExtRunParamsDTO bizBosExtRunParamsDTO) {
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
        Param scriptUrl=new Param("scriptUrl",new ArrayOrString(bizBosExtRunParamsDTO.getScriptUrl()));
        list.add(scriptUrl);
        Param scriptBranch=new Param("scriptBranch",new ArrayOrString(bizBosExtRunParamsDTO.getScriptBranch()));
        list.add(scriptBranch);
        Param buildNum=new Param("buildNum",new ArrayOrString(bizBosExtRunParamsDTO.getBuildNum()));
        list.add(buildNum);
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

    /**
     * 设置PodTemplate，这里主要是需要根据label调度到我们的构建资源机器上
     * @return
     */
    private Template getPodTemplate(){
        Template template=new Template();
        Map<String, String> nodeSelector= Maps.newHashMap();
        nodeSelector.put("use","build");
        template.setNodeSelector(nodeSelector);
        return template;
    }

    public static void main(String[] args) {
        String randomStr= RandomStringUtils.randomAlphanumeric(1).toLowerCase();
        System.out.println(randomStr);
    }
}
