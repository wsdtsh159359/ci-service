package com.kingdee.sonar.agent.util;


import com.kingdee.sonar.agent.kubefed.pipelinerun.FederatedPipelineRun;
import com.kingdee.sonar.agent.kubefed.pipelinerun.FederatedPipelineRunList;
import com.kingdee.sonar.agent.kubefed.pipelinerun.FederatedPipelineRunSpec;
import com.kingdee.sonar.agent.kubefed.pipelinerun.FederatedPipelineRunTemplate;
import com.kingdee.sonar.agent.kubefed.spec.placement.Clusters;
import com.kingdee.sonar.agent.kubefed.spec.placement.Placement;
import io.fabric8.kubernetes.api.model.ObjectMeta;
import io.fabric8.kubernetes.client.KubernetesClient;
import io.fabric8.kubernetes.client.dsl.NonNamespaceOperation;
import io.fabric8.kubernetes.client.dsl.Resource;
import io.fabric8.tekton.pipeline.v1beta1.*;
import io.fabric8.tekton.v1beta1.internal.pipeline.pkg.apis.pipeline.pod.Template;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class FederatedPipelineRunUtil {

    /**
     * 执行任务
     * @param masterClient K8S主机群client
     * @param context 子集群上下文
     * @param runName 运行任务名称
     * @param nameSpace k8S命名空间
     * @param nodeSelector 选择Node
     * @param params  执行参数
     * @param pipelineName 任务模版名称
     * @param workspaceBindingList 工作空间绑定卷
     * @return
     */
    public  static  FederatedPipelineRun exec(KubernetesClient masterClient, String context,String runName, String nameSpace, Map<String, String> nodeSelector, Map<String, String> params, String pipelineName, List<WorkspaceBinding> workspaceBindingList){

        FederatedPipelineRun fpr=new FederatedPipelineRun();
        fpr.setApiVersion("types.kubefed.io/v1beta1");
        fpr.setKind("FederatedPipelineRun");
        ObjectMeta objectMeta=new ObjectMeta();
        objectMeta.setNamespace(nameSpace);
        objectMeta.setName(runName);
        fpr.setMetadata(objectMeta);
        String apiVersion="tekton.dev/v1beta1";
        PipelineRunSpec runSpec=generateSpec(nodeSelector, params, pipelineName, workspaceBindingList);
        FederatedPipelineRunSpec spec=getSpec(context,runSpec);
        fpr.setSpec(spec);
//        String ftrYaml = YamlUtil2.toYaml(fpr);
//        System.out.println(ftrYaml);
        NonNamespaceOperation<FederatedPipelineRun, FederatedPipelineRunList, Resource<FederatedPipelineRun>> dummyClient = masterClient.resources(FederatedPipelineRun.class,FederatedPipelineRunList.class);
        dummyClient.createOrReplace(fpr);
        return fpr;
    }

    private static FederatedPipelineRunSpec getSpec(String context, PipelineRunSpec runSpec){
        FederatedPipelineRunSpec spec=new FederatedPipelineRunSpec();
        spec.setPlacement(getPlacement(context));
        spec.setTemplate(getTemplate(runSpec));
        return spec;
    }

    private static FederatedPipelineRunTemplate getTemplate(PipelineRunSpec runSpec){
        FederatedPipelineRunTemplate federatedPipelineRunTemplate =new FederatedPipelineRunTemplate();
        federatedPipelineRunTemplate.setSpec(runSpec);
        return federatedPipelineRunTemplate;
    }

    private static Placement getPlacement(String contextName){
        Placement placement=new Placement();
        List<Clusters> clusters=new ArrayList<>();
        Clusters c1=new Clusters();
        c1.setName(contextName);
        clusters.add(c1);
        placement.setClusters(clusters);
        return placement;
    }


    /**
     * 生成Spec
     * @param nodeSelector
     * @param params
     * @param pipelineName
     * @param workspaceBindingList
     * @return
     */
    private static PipelineRunSpec generateSpec(Map<String, String> nodeSelector, Map<String, String> params, String pipelineName, List<WorkspaceBinding> workspaceBindingList) {
        PipelineRunSpec spec=new PipelineRunSpec();
        spec.setPipelineRef(new PipelineRef(null,null,pipelineName,null,null));
        spec.setPodTemplate(getPodTemplate(nodeSelector));
        spec.setParams(getParams(params));
        if(workspaceBindingList!=null){
            spec.setWorkspaces(workspaceBindingList);
        }
        return  spec;
    }


//    private List<WorkspaceBinding> getWorkspaces(String cloudName, String appName) {
//        List<WorkspaceBinding> list=new ArrayList<>();
//        if(cloudName.equals("bd")&&appName.equals("bd")){
//            WorkspaceBinding shared=new WorkspaceBinding();
//            shared.setName("shared-workspace");
//            PersistentVolumeClaimVolumeSource volumeSource=new PersistentVolumeClaimVolumeSource();
//            volumeSource.setClaimName("cosmic-source-claim");
//            volumeSource.setReadOnly(false);
//            shared.setPersistentVolumeClaim(volumeSource);
//            shared.setSubPath("source");
//            list.add(shared);
//        }
//        WorkspaceBinding dockerConfig=new WorkspaceBinding();
//        dockerConfig.setName("dockerconfig");
//        SecretVolumeSource dockerVolumeSource=new SecretVolumeSource();
//        dockerVolumeSource.setSecretName("dockerconfig");
//        dockerConfig.setSecret(dockerVolumeSource);
//        list.add(dockerConfig);
//        WorkspaceBinding kubeConfig=new WorkspaceBinding();
//        kubeConfig.setName("kubeconfig");
//        SecretVolumeSource kubeVolumeSource=new SecretVolumeSource();
//        kubeVolumeSource.setSecretName("k8s-kubeconfig");
//        kubeConfig.setSecret(kubeVolumeSource);
//        list.add(kubeConfig);
//        return  list;
//    }

    /**
     * 设置PodTemplate，这里主要是需要根据label调度到我们的构建资源机器上
     * @return
     */
    private  static Template getPodTemplate(Map<String, String> nodeSelector){
        Template template=new Template();
        template.setNodeSelector(nodeSelector);
        return template;
    }

    private static  List<Param> getParams(Map<String,String> params) {
        List<Param> list=new ArrayList<>();
        params.forEach((key, value) -> {
            list.add(new Param(key,new ArrayOrString(value)));
        });
        return list;
    }




}
