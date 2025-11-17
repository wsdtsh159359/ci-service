package com.kingdee.build.agent.toolchain.tekton.impl;

import com.kingdee.build.agent.dto.MavenMutiProjectParamsDTO;
import com.kingdee.build.agent.toolchain.tekton.MavenPipelineRunInterface;
import com.kingdee.build.agent.util.DateUtil;
import io.fabric8.kubernetes.api.model.ObjectMeta;
import io.fabric8.kubernetes.api.model.PersistentVolumeClaimVolumeSource;
import io.fabric8.kubernetes.api.model.SecretVolumeSource;
import io.fabric8.tekton.client.TektonClient;
import io.fabric8.tekton.pipeline.v1beta1.*;
import io.fabric8.tekton.v1beta1.internal.pipeline.pkg.apis.pipeline.pod.Template;
import org.apache.commons.lang.RandomStringUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * @author 高伟
 * @data 2022/3/10 10:41
 * @description
 **/
@Service
public class MavenPipelineRunInterfaceImpl implements MavenPipelineRunInterface {

    @Override
    public PipelineRun createMavenMutiProjectRun(TektonClient tkn, String pipelineName, MavenMutiProjectParamsDTO mavenMutiProjectParamsDTO) {
        String apiVersion = "tekton.dev/v1beta1";
        String kind = "PipelineRun";
        String nameSpace = "tekton-pipelines";
        String randomStr = RandomStringUtils.randomAlphanumeric(8).toLowerCase();
        String runName = new StringBuilder().append(mavenMutiProjectParamsDTO.getAppName()).append("-").append(randomStr).toString();
        ObjectMeta objectMeta = new ObjectMeta();
        objectMeta.setNamespace(nameSpace);
        objectMeta.setName(runName);
        PipelineRun pipelineRun = new PipelineRun();
        pipelineRun.setApiVersion(apiVersion);
        pipelineRun.setKind(kind);
        pipelineRun.setMetadata(objectMeta);
        pipelineRun.setSpec(generateSpec(apiVersion, pipelineName, mavenMutiProjectParamsDTO));
        return tkn.v1beta1().pipelineRuns().inNamespace("tekton-pipelines").createOrReplace(pipelineRun);
    }


    private PipelineRunSpec generateSpec(String apiVersion, String pipelineName, MavenMutiProjectParamsDTO mavenMutiProjectParamsDTO) {
        PipelineRunSpec spec = new PipelineRunSpec();
        spec.setPipelineRef(new PipelineRef(apiVersion, pipelineName));
        Template template=new Template();
        Map<String,String> map=new HashMap<>();
        map.put("use","build");
        template.setNodeSelector(map);
        spec.setPodTemplate(template);
        spec.setParams(getParams(mavenMutiProjectParamsDTO));
        spec.setWorkspaces(getWorkspaces());
        return spec;
    }

    private List<WorkspaceBinding> getWorkspaces() {
        List<WorkspaceBinding> list = new ArrayList<>();
        WorkspaceBinding shared = new WorkspaceBinding();
        shared.setName("shared-workspace");
        PersistentVolumeClaimVolumeSource volumeSource = new PersistentVolumeClaimVolumeSource();
        volumeSource.setClaimName("mvn-source-claim");
        volumeSource.setReadOnly(false);
        shared.setPersistentVolumeClaim(volumeSource);
        shared.setSubPath("source");
        list.add(shared);
        WorkspaceBinding repo = new WorkspaceBinding();
        repo.setName("maven-repo");
        repo.setSubPath("repo");
        repo.setPersistentVolumeClaim(volumeSource);
        list.add(repo);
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

    private List<Param> getParams(MavenMutiProjectParamsDTO mavenMutiProjectParamsDTO) {
        List<Param> list = new ArrayList<>();
        Param url = new Param("url", new ArrayOrString(mavenMutiProjectParamsDTO.getScmUrl()));
        list.add(url);
        Param revision = new Param("revision", new ArrayOrString(mavenMutiProjectParamsDTO.getBranchName()));
        list.add(revision);
        Param sslVerify = new Param("sslVerify", new ArrayOrString("false"));
        list.add(sslVerify);
        Param moduleName = new Param("moduleName", new ArrayOrString(mavenMutiProjectParamsDTO.getAppName()));
        list.add(moduleName);
        Param imageUrl = new Param("imageUrl", new ArrayOrString("172.17.54.12:1180/devops"));
        list.add(imageUrl);
        Param imageTag = new Param("imageTag", new ArrayOrString(DateUtil.formatNow("yyyyMMddHHmmss")));
        list.add(imageTag);
        Param pathToYamlFile = new Param("pathToYamlFile", new ArrayOrString("src/main/resources/deploy/" + mavenMutiProjectParamsDTO.getDeployEnv() + "/deploy.yaml"));
        list.add(pathToYamlFile);
        return list;
    }
}
