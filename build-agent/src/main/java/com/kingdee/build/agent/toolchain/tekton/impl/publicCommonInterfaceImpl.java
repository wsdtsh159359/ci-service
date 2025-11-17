package com.kingdee.build.agent.toolchain.tekton.impl;

import com.kingdee.build.agent.constant.TektonPipelineName;
import com.kingdee.build.agent.constant.UrlConstant;
import com.kingdee.build.agent.feign.BuildServerFeign;
import com.kingdee.build.agent.service.LogService;
import com.kingdee.build.agent.toolchain.tekton.PublicCommonInterface;
import com.kingdee.build.agent.util.PipelineRunUtil;
import com.kingdee.build.agent.util.YamlUtil2;
import com.kingdee.build.agent.vo.DataResult;
import io.fabric8.kubernetes.api.model.ObjectMeta;
import io.fabric8.kubernetes.api.model.PersistentVolumeClaimVolumeSource;
import io.fabric8.kubernetes.api.model.SecretVolumeSource;
import io.fabric8.tekton.client.TektonClient;
import io.fabric8.tekton.pipeline.v1beta1.*;
import io.fabric8.tekton.v1beta1.internal.pipeline.pkg.apis.pipeline.pod.Template;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class publicCommonInterfaceImpl implements PublicCommonInterface {

        @Resource
        private LogService logService;
        @Value(value = "${pipeline.log-service.uri}")
        private String wsURI;

        @Value(value = "${pipeline.callbackUrl}")
        private String callbackUrl;

        @Resource
        private BuildServerFeign buildServerFeign;


    @Override
    public PipelineRun updateLocalDev(String runName, String runId, String taskId, TektonClient tkn, String domainName, String featureName) throws Exception {
            String apiVersion="tekton.dev/v1beta1";
            String kind="PipelineRun";
            PipelineRun pipelineRun = new PipelineRun();
            pipelineRun.setApiVersion(apiVersion);
            pipelineRun.setKind(kind);
            ObjectMeta meta = new ObjectMeta();
            meta.setName(runName);
            meta.setNamespace("tekton-pipelines");
            pipelineRun.setMetadata(meta);
            PipelineRunSpec pipelineRunSpec=new PipelineRunSpec();
            Template template=new Template();
            Map<String,String> nodeSelect=new HashMap<>();
            nodeSelect.put("use","build");
            template.setNodeSelector(nodeSelect);
            pipelineRunSpec.setPodTemplate(template);
            pipelineRunSpec.setPipelineRef(new PipelineRef(apiVersion, TektonPipelineName.UPDATE_LOCAL_DEV.getName()));
            Map<String,String> paramsMap=new HashMap<>();
            paramsMap.put("runId",runId);
            paramsMap.put("taskId",taskId);
            paramsMap.put("serviceUrl",callbackUrl);
            paramsMap.put("domainName",domainName);
            paramsMap.put("featureName",featureName);
            String bosCurrentVersion=getCosmicVersion();
            paramsMap.put("bosCurrentVersion",bosCurrentVersion);
            List<Param> params= PipelineRunUtil.getParamList(paramsMap);
            pipelineRunSpec.setParams(params);
            pipelineRun.setSpec(pipelineRunSpec);
//            log.info("开始打印yaml:");
//            String ftrYaml = YamlUtil2.toYaml(pipelineRun);
            try {
                    String uri=wsURI+"?runId="+runId+"&&taskId="+taskId;
                    logService.sendLogByWebSocket(TektonPipelineName.UPDATE_LOCAL_DEV.getName(), runName,runId,uri);
            }catch (Exception e){
                    e.printStackTrace();
            }
            return tkn.v1beta1().pipelineRuns().inNamespace("tekton-pipelines").createOrReplace(pipelineRun);
    }

    private String getCosmicVersion() throws Exception {
            DataResult<String> dataResult=buildServerFeign.getCosmicVersion();
            String version;
            if(!dataResult.getSuccess()){
                    throw new RuntimeException("请求devops接口获取星瀚依赖的苍穹最新版本未成功");
            }
            version=dataResult.getData();
            log.info("当前获取到的版本为:"+version);
            return version;
    }


        @Override
        public PipelineRun emePatchRebuildImage(String runName, String patchVersion,TektonClient tkn) {
                PipelineRun pipelineRun=init(runName);
                PipelineRunSpec pipelineRunSpec=pipelineRun.getSpec();
                pipelineRunSpec.setPipelineRef(new PipelineRef(null, TektonPipelineName.REBUILD_BUILD_IMAGE.getName()));
                Map<String,String> paramsMap=new HashMap<>();
                paramsMap.put("patchVersion",patchVersion);
                paramsMap.put("IMAGE","172.17.54.12:1180/devops/build:"+patchVersion);
                List<Param> params= PipelineRunUtil.getParamList(paramsMap);
                pipelineRunSpec.setParams(params);
                List<WorkspaceBinding> workspaceBindings=new ArrayList<>();
                WorkspaceBinding dockerConfig=new WorkspaceBinding();
                dockerConfig.setName("dockerconfig");
                SecretVolumeSource dockerVolumeSource=new SecretVolumeSource();
                dockerVolumeSource.setSecretName("dockerconfig");
                dockerConfig.setSecret(dockerVolumeSource);
                workspaceBindings.add(dockerConfig);
                pipelineRunSpec.setWorkspaces(workspaceBindings);
                pipelineRun.setSpec(pipelineRunSpec);
                return tkn.v1beta1().pipelineRuns().inNamespace("tekton-pipelines").createOrReplace(pipelineRun);
        }


        private PipelineRun init(String runName){
                String apiVersion="tekton.dev/v1beta1";
                String kind="PipelineRun";
                PipelineRun pipelineRun = new PipelineRun();
                pipelineRun.setApiVersion(apiVersion);
                pipelineRun.setKind(kind);
                ObjectMeta meta = new ObjectMeta();
                meta.setName(runName);
                meta.setNamespace("tekton-pipelines");
                pipelineRun.setMetadata(meta);
                PipelineRunSpec pipelineRunSpec=new PipelineRunSpec();
                Template template=new Template();
                Map<String,String> nodeSelect=new HashMap<>();
                nodeSelect.put("use","build");
                template.setNodeSelector(nodeSelect);
                pipelineRunSpec.setPodTemplate(template);
                pipelineRun.setSpec(pipelineRunSpec);
                return pipelineRun;
        }
}
