package com.kingdee.sonar.agent.service.impl;


import com.kingdee.sonar.agent.config.K8sConnectionProperties;
import com.kingdee.sonar.agent.config.LoadBalanceRoundRobbin;
import com.kingdee.sonar.agent.config.SonarqubeServerProperties;
import com.kingdee.sonar.agent.constant.K8sConfigConstant;
import com.kingdee.sonar.agent.dto.StartParamsDTO;
import com.kingdee.sonar.agent.kubefed.pipelinerun.FederatedPipelineRun;
import com.kingdee.sonar.agent.kubefed.pipelinerun.FederatedPipelineRunList;
import com.kingdee.sonar.agent.service.CosmicSonarScannerService;
import com.kingdee.sonar.agent.util.FederatedPipelineRunUtil;
import io.fabric8.kubernetes.api.model.StatusDetails;
import io.fabric8.kubernetes.client.Config;
import io.fabric8.kubernetes.client.ConfigBuilder;
import io.fabric8.kubernetes.client.KubernetesClient;
import io.fabric8.kubernetes.client.KubernetesClientBuilder;
import io.fabric8.kubernetes.client.dsl.MixedOperation;
import io.fabric8.kubernetes.client.dsl.NonNamespaceOperation;
import io.fabric8.tekton.client.TektonClient;
import io.fabric8.tekton.pipeline.v1beta1.PipelineRun;
import io.fabric8.tekton.pipeline.v1beta1.PipelineRunList;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.RandomStringUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class CosmicSonarScannerServiceImpl implements CosmicSonarScannerService {


    @Resource(name = "masterK8sClient")
    private KubernetesClient kubernetesClient;

    @Resource
    private LoadBalanceRoundRobbin loadBalanceRoundRobbin;

    @Resource
    private K8sConnectionProperties k8sConnectionProperties;

    @Resource
    private SonarqubeServerProperties sonarqubeServerProperties;

    @Value(value = "${invoke.callback.url}")
    private String callbackUrl;

    @Override
    public String execFullScan(StartParamsDTO startParamsDTO) {
        log.info("是否开启测试："+k8sConnectionProperties.getOpenTest());
        String context=loadBalanceRoundRobbin.roundRobin(k8sConnectionProperties.getOpenTest()? K8sConfigConstant.Test.context:getContextByProductNumber(startParamsDTO.getProductNumber()));
        String nameSpace="tekton-pipelines";
        Map<String,String> nodeSelector=new HashMap<>();
        nodeSelector.put("use","build");
        Map<String,String> params=new HashMap<>();
        params.put("codeUrl",startParamsDTO.getCodeUrl());
        params.put("classUrl",startParamsDTO.getClassUrl());
        Map<String,String> serverInfo=sonarqubeServerProperties.getServerInfo();
        if(serverInfo==null){
            throw new RuntimeException("nacos配置参数：sonarqube服务信息配置错误，请仔细检查！");
        }
        String sonarServerKey=startParamsDTO.getSonarServerKey();
        params.put("SONAR_HOST_URL",serverInfo.get(sonarServerKey));
        Map<String,String> loginInfo=sonarqubeServerProperties.getLoginInfo();
        if(loginInfo==null){
            throw new RuntimeException("nacos配置参数：sonarqube服务token配置错误，请仔细检查！");
        }
        params.put("SONAR_LOGIN",loginInfo.get(startParamsDTO.getSonarServerKey()));
        params.put("projectKey",startParamsDTO.getProjectKey());
        params.put("projectName",startParamsDTO.getProjectName());
        params.put("moduleName",startParamsDTO.getModuleName());
        params.put("version",startParamsDTO.getVersion());
        params.put("branch",startParamsDTO.getBranch());
        params.put("buildNum",startParamsDTO.getBuildNum());
        params.put("sonarServerKey",startParamsDTO.getSonarServerKey());
        params.put("checkPoint",startParamsDTO.getCheckPoint());
        params.put("productNumber",startParamsDTO.getProductNumber());
        params.put("pipelineRunID",startParamsDTO.getPipelineRunID());
        params.put("cspTaskId",startParamsDTO.getCspTaskId());
        params.put("image",StringUtils.isBlank(startParamsDTO.getImage())?"172.17.54.12:1180/devops/review:1.1":startParamsDTO.getImage());
        params.put("callbackUrl",callbackUrl);
        String pipelineName="cosmic-sonar-full-scan-pipeline";
        String runName=getRunName(startParamsDTO.getModuleName());
        FederatedPipelineRunUtil.exec(kubernetesClient,context,runName,nameSpace,nodeSelector, params,pipelineName, null);
        String logUrlIpAddr=getByContext(context);
        String currentUrl = new StringBuilder().append(logUrlIpAddr).append("/#/namespaces/tekton-pipelines/pipelineruns/")
                .append(runName)
                .toString();
        return currentUrl;
    }

    public static void main(String[] args)throws Exception {
        Map<String,String> map=new HashMap<>();
        map.put("SONAR-BOS-20I\u003dVBQBS4+S","a");
        String encodedString = "SONAR-BOS-20I=VBQBS4+S";
//        String decodedString = URLDecoder.decode(encodedString, "UTF-8");
        System.out.println(map.get(encodedString));
    }

    @Override
    public String execBranchDiffScan(StartParamsDTO startParamsDTO) {
        log.info("是否开启测试："+k8sConnectionProperties.getOpenTest());
        String context=loadBalanceRoundRobbin.roundRobin(k8sConnectionProperties.getOpenTest()? K8sConfigConstant.Test.context:getContextByProductNumber(startParamsDTO.getProductNumber()));
        String nameSpace="tekton-pipelines";
        Map<String,String> nodeSelector=new HashMap<>();
        nodeSelector.put("use","build");
        Map<String,String> params=new HashMap<>();
        params.put("repoUrl",startParamsDTO.getRepoUrl());
        params.put("codeUrl",startParamsDTO.getCodeUrl());
        params.put("classUrl",startParamsDTO.getClassUrl());
        Map<String,String> serverInfo=sonarqubeServerProperties.getServerInfo();
        if(serverInfo==null){
            throw new RuntimeException("nacos配置参数：sonarqube服务信息配置错误，请仔细检查！");
        }
        params.put("SONAR_HOST_URL",serverInfo.get(startParamsDTO.getSonarServerKey()));
        Map<String,String> loginInfo=sonarqubeServerProperties.getLoginInfo();
        if(loginInfo==null){
            throw new RuntimeException("nacos配置参数：sonarqube服务token配置错误，请仔细检查！");
        }
        params.put("SONAR_LOGIN",loginInfo.get(startParamsDTO.getSonarServerKey()));
        params.put("projectKey",startParamsDTO.getProjectKey());
        params.put("projectName",startParamsDTO.getProjectName());
        params.put("moduleName",startParamsDTO.getModuleName());
        params.put("version",startParamsDTO.getVersion());
        params.put("branch",startParamsDTO.getBranch());
        params.put("targetBranch",startParamsDTO.getTargetBranch());
        params.put("buildNum",startParamsDTO.getBuildNum());
        params.put("sonarServerKey",startParamsDTO.getSonarServerKey());
        params.put("checkPoint",startParamsDTO.getCheckPoint());
        params.put("productNumber",startParamsDTO.getProductNumber());
        params.put("pipelineRunID",startParamsDTO.getPipelineRunID());
        params.put("cspTaskId",startParamsDTO.getCspTaskId());
        params.put("image",StringUtils.isBlank(startParamsDTO.getImage())?"172.17.54.12:1180/devops/review:1.1":startParamsDTO.getImage());
        params.put("callbackUrl",callbackUrl);
        String pipelineName="cosmic-sonar-diff-scan-pipeline";
        String runName=getRunName(startParamsDTO.getModuleName());
        FederatedPipelineRunUtil.exec(kubernetesClient,context,runName,nameSpace,nodeSelector, params,pipelineName, null);
        String logUrlIpAddr=getByContext(context);
        String currentUrl = new StringBuilder().append(logUrlIpAddr).append("/#/namespaces/tekton-pipelines/pipelineruns/")
                .append(runName)
                .toString();
        return currentUrl;
    }

    private String getByContext(String context){
        String ip="";
        if(context.equals(K8sConfigConstant.Test.context)){
            ip="http://172.17.52.97:30197";
        }else if(context.equals(K8sConfigConstant.Xkqj.context)){
            ip="http://172.17.202.17:30197";
        }else{
            ip="http://172.17.201.20:30197";
        }
        return ip;

    }


    private String getRunName(String moduleName){

        String firstRandomStr = RandomStringUtils.randomAlphanumeric(1).toLowerCase();
        String secondRandomStr = RandomStringUtils.randomAlphanumeric(5).toLowerCase();
        return new StringBuilder().append(moduleName).append("-sonar-").append(firstRandomStr).append(secondRandomStr).toString();
    }

    private String getContextByProductNumber(String productCode){
        String contenxt="";
        if ("XKQJB".equals(productCode)){
            contenxt=K8sConfigConstant.Xkqj.context;
        }else{
            contenxt= K8sConfigConstant.Master.context;
        }
        return contenxt;
    }


    @Override
    public void cleanCosmicCompleteJob() {
        String context=loadBalanceRoundRobbin.roundRobin(k8sConnectionProperties.getOpenTest()?K8sConfigConstant.Test.context:K8sConfigConstant.Master.context);
        System.out.println("当前context："+context);
        execCleanWork(context);
    }


    @Override
    public void cleanStarryCompleteJob() {
        String context=loadBalanceRoundRobbin.roundRobin(k8sConnectionProperties.getOpenTest()?K8sConfigConstant.Test.context:K8sConfigConstant.Xkqj.context);
        execCleanWork(context);
    }

    private void execCleanWork(String context){
        String masterUrL=k8sConnectionProperties.getConfig().get(context).getMasterUrl();
        String token=k8sConnectionProperties.getConfig().get(context).getToken();
        Config config = new ConfigBuilder()
                .withTrustCerts(true)
                .withMasterUrl(masterUrL)
                .withOauthToken(token)
                .build();
        KubernetesClient workClient = new KubernetesClientBuilder().withConfig(config).build();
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
}
