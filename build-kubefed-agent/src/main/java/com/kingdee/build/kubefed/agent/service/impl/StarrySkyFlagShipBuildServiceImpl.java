package com.kingdee.build.kubefed.agent.service.impl;



import com.kingdee.build.kubefed.agent.config.K8sConnectionProperties;
import com.kingdee.build.kubefed.agent.config.LoadBalanceRoundRobbin;
import com.kingdee.build.kubefed.agent.config.WSocketClient;
import com.kingdee.build.kubefed.agent.constant.K8sConfigConstant;
import com.kingdee.build.kubefed.agent.dto.BizAppRunParamsDTO;
import com.kingdee.build.kubefed.agent.dto.BuildPrepare;
import com.kingdee.build.kubefed.agent.dto.CancelBuildDto;
import com.kingdee.build.kubefed.agent.dto.StandardParamsDTO;
import com.kingdee.build.kubefed.agent.feign.KubeFedBuildFeign;
import com.kingdee.build.kubefed.agent.kubefed.pipelinerun.FederatedPipelineRun;
import com.kingdee.build.kubefed.agent.service.KubeFedPipelineRun;
import com.kingdee.build.kubefed.agent.service.StarrySkyFlagShipBuildService;
import com.kingdee.build.kubefed.agent.util.DateUtil;
import com.kingdee.build.kubefed.agent.vo.DataResult;
import com.kingdee.build.kubefed.agent.vo.DataResultBuild;
import io.fabric8.kubernetes.client.Config;
import io.fabric8.kubernetes.client.ConfigBuilder;
import io.fabric8.kubernetes.client.KubernetesClient;
import io.fabric8.kubernetes.client.KubernetesClientBuilder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.RandomStringUtils;
import org.apache.commons.lang.StringUtils;
import org.java_websocket.enums.ReadyState;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.TimeUnit;


@Service(value = "StarrySkyFlagShipBuildServic")
@Slf4j
public class StarrySkyFlagShipBuildServiceImpl implements StarrySkyFlagShipBuildService {

    @Resource
    private KubeFedBuildFeign kubeFedBuildFeign;
    @Resource
    private KubeFedPipelineRun kubeFedPipelineRun;

    @Resource
    private KubernetesClient kubernetesClient;

    @Resource
    private K8sConnectionProperties k8sConnectionProperties;

    @Value(value = "${build.script.url}")
    private String scriptUrl;
    @Value(value = "${build.script.branch}")
    private String scriptBranch;

    private String wsURI;
    @Value(value = "${k8s.build.nameSpace}")

    @Resource
    private LoadBalanceRoundRobbin loadBalanceRoundRobbin;


    @Override
    public DataResult<String> standardBizAppBuild(String runId, String taskId, String templateName, StandardParamsDTO standardParamsDTO) throws IOException {
        BizAppRunParamsDTO bizAppRunParamsDTO = new BizAppRunParamsDTO();
        bizAppRunParamsDTO.setProductNum(standardParamsDTO.getProductNum());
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
        String imageVersion = getImageVersionByDomainAndBranch(standardParamsDTO.getCloudName(),standardParamsDTO.getDomainName(), standardParamsDTO.getHotfixVersion(), standardParamsDTO.getBranchName());
        if (StringUtils.isBlank(imageVersion)) {
            return DataResultBuild.fail("当前Docker构建镜像版本不存在，无法构建！");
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
        bizAppRunParamsDTO.setJfrogKey("xk");
        String dlType = standardParamsDTO.getBranchName().startsWith("hotfix") ? "hotfix" : "develop";
        bizAppRunParamsDTO.setDlType(dlType);
        bizAppRunParamsDTO.setDependcyFeatureName(getFeatureName(standardParamsDTO.getBranchName(), standardParamsDTO.getHotfixVersion(), standardParamsDTO.getDomainName()));
        bizAppRunParamsDTO.setCosmicBuildArtifactsOptions(standardParamsDTO.getCosmicBuildArtifactsOptions());
        String runName = getRunName(bizAppRunParamsDTO.getCloudName(), bizAppRunParamsDTO.getAppName(),"build");
        String currentDayUrl = new StringBuilder().append("http://172.17.202.17:30197/#/namespaces/tekton-pipelines/pipelineruns/")
                .append(runName)
                .toString();
        bizAppRunParamsDTO.setCurrentDayLogUrl(currentDayUrl);
        String codeJfrogUrl = "http://xkci.kingdee.com:31000/artifactory/cosmic-sonarscan-resource/";
        String sourcePath = getArtifactoryBranchString(standardParamsDTO.getBranchName(), bizAppRunParamsDTO.getCloudName(), bizAppRunParamsDTO.getAppName());
        bizAppRunParamsDTO.setCodeSourceUrl(new StringBuilder().append(codeJfrogUrl).append(sourcePath).append("/").append("resource.zip").toString());
        bizAppRunParamsDTO.setUnittestSourceUrl(new StringBuilder().append(codeJfrogUrl).append(sourcePath).append("/").append("test-resource.zip").toString());
        bizAppRunParamsDTO.setSourcePath(sourcePath);
        String targetBranch = "";
        Map<String, Object> addProperties = standardParamsDTO.getAddProperties();
        if (addProperties != null && addProperties.get("targetBranch") != null) {
            targetBranch = addProperties.get("targetBranch").toString();
            bizAppRunParamsDTO.setTargetBranch(targetBranch);
        }
        String dependcyPullPath = "";
        if (StringUtils.isNotEmpty(targetBranch) && !"null".equals(targetBranch)) {
            dependcyPullPath = getFeatureName(targetBranch, standardParamsDTO.getHotfixVersion(), standardParamsDTO.getDomainName());
        } else {
            dependcyPullPath = getFeatureName(standardParamsDTO.getBranchName(), standardParamsDTO.getHotfixVersion(), standardParamsDTO.getDomainName());
        }
        bizAppRunParamsDTO.setDependcyPullPath(dependcyPullPath);
        //更新构建记录，更改状态为准备运行
        BuildPrepare buildPrepare = new BuildPrepare();
        buildPrepare.setBuildName(runName);
        buildPrepare.setBuildTemplateName(templateName);
        kubeFedBuildFeign.updatePrepareInfo(runId, taskId, 1, buildPrepare);
        //获取上下文名称,这里直接指定，否则就轮询获取
        log.info("是否开启测试："+k8sConnectionProperties.getOpenTest());
        String context=loadBalanceRoundRobbin.roundRobin(k8sConnectionProperties.getOpenTest()?K8sConfigConstant.Test.context:K8sConfigConstant.Xkqj.context);
        String masterUrL=k8sConnectionProperties.getConfig().get(context).getMasterUrl();
        String token=k8sConnectionProperties.getConfig().get(context).getToken();
        Config config = new ConfigBuilder()
                .withTrustCerts(true)
                .withMasterUrl(masterUrL)
                .withOauthToken(token)
                .build();
        KubernetesClient workClient = new KubernetesClientBuilder().withConfig(config).build();
        FederatedPipelineRun run = kubeFedPipelineRun.createBizAppRun(runName, runId, taskId, standardParamsDTO.getInvokeType(),context, kubernetesClient, workClient, templateName, bizAppRunParamsDTO);
        if (run != null) {
            return DataResultBuild.success(currentDayUrl);
        } else {
            throw new RuntimeException("创建运行流水线失败");
        }
    }

    @Override
    public DataResult<String> staticResourceBuild(String runId, String taskId, String templateName, StandardParamsDTO standardParamsDTO) throws IOException {

        String runName = getRunName(standardParamsDTO.getCloudName(), standardParamsDTO.getAppName(),"static-build");
        String currentDayUrl = new StringBuilder().append("http://172.17.202.17:30197/#/namespaces/tekton-pipelines/pipelineruns/")
                .append(runName)
                .toString();
        BizAppRunParamsDTO bizAppRunParamsDTO = generate(standardParamsDTO,currentDayUrl);
        updateBuildPrepare(runName, templateName, runId, taskId);
        //获取上下文名称,这里直接指定，否则就轮询获取
        log.info("是否开启测试："+k8sConnectionProperties.getOpenTest());
        String context=loadBalanceRoundRobbin.roundRobin(k8sConnectionProperties.getOpenTest()?K8sConfigConstant.Test.context:K8sConfigConstant.Xkqj.context);
        String masterUrL=k8sConnectionProperties.getConfig().get(context).getMasterUrl();
        String token=k8sConnectionProperties.getConfig().get(context).getToken();
        Config config = new ConfigBuilder()
                .withTrustCerts(true)
                .withMasterUrl(masterUrL)
                .withOauthToken(token)
                .build();
        KubernetesClient workClient = new KubernetesClientBuilder().withConfig(config).build();
        FederatedPipelineRun run =kubeFedPipelineRun.createStaticResourceRun(runName, runId, taskId, standardParamsDTO.getInvokeType(),context, kubernetesClient, workClient, templateName, bizAppRunParamsDTO);
        if (run != null) {
            return DataResultBuild.success(currentDayUrl);
        } else {
            throw new RuntimeException("创建运行流水线失败");
        }
    }

    public void updateBuildPrepare(String runName, String template, String runId, String taskId){
        BuildPrepare buildPrepare = new BuildPrepare();
        buildPrepare.setBuildName(runName);
        buildPrepare.setBuildTemplateName(template);
        kubeFedBuildFeign.updatePrepareInfo(runId, taskId, 1, buildPrepare);
    }



    public BizAppRunParamsDTO generate(StandardParamsDTO standardParamsDTO,String currentDayUrl)  {
        BizAppRunParamsDTO bizAppRunParamsDTO = new BizAppRunParamsDTO();
        bizAppRunParamsDTO.setProductNum(standardParamsDTO.getProductNum());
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
        String imageVersion = getImageVersionByDomainAndBranch(standardParamsDTO.getCloudName(),standardParamsDTO.getDomainName(), standardParamsDTO.getHotfixVersion(), standardParamsDTO.getBranchName());
        if (StringUtils.isBlank(imageVersion)) {
           throw  new RuntimeException("当前Docker构建镜像版本不存在，无法构建！");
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
        bizAppRunParamsDTO.setJfrogKey("xk");
        String dlType = standardParamsDTO.getBranchName().startsWith("hotfix") ? "hotfix" : "develop";
        bizAppRunParamsDTO.setDlType(dlType);
        bizAppRunParamsDTO.setDependcyFeatureName(getFeatureName(standardParamsDTO.getBranchName(), standardParamsDTO.getHotfixVersion(), standardParamsDTO.getDomainName()));
        bizAppRunParamsDTO.setCosmicBuildArtifactsOptions(standardParamsDTO.getCosmicBuildArtifactsOptions());
        String runName = getRunName(bizAppRunParamsDTO.getCloudName(), bizAppRunParamsDTO.getAppName(),"build");
        bizAppRunParamsDTO.setCurrentDayLogUrl(currentDayUrl);
        String codeJfrogUrl = "http://xkci.kingdee.com:31000/artifactory/cosmic-sonarscan-resource/";
        String sourcePath = getArtifactoryBranchString(standardParamsDTO.getBranchName(), bizAppRunParamsDTO.getCloudName(), bizAppRunParamsDTO.getAppName());
        bizAppRunParamsDTO.setCodeSourceUrl(new StringBuilder().append(codeJfrogUrl).append(sourcePath).append("/").append("resource.zip").toString());
        bizAppRunParamsDTO.setUnittestSourceUrl(new StringBuilder().append(codeJfrogUrl).append(sourcePath).append("/").append("test-resource.zip").toString());
        bizAppRunParamsDTO.setSourcePath(sourcePath);
        return bizAppRunParamsDTO;
    }
    @Override
    public DataResult<String> standardBizAppCompile(String runId, String taskId, String templateName, StandardParamsDTO standardParamsDTO) throws IOException {
        BizAppRunParamsDTO bizAppRunParamsDTO = new BizAppRunParamsDTO();
        bizAppRunParamsDTO.setProductNum(standardParamsDTO.getProductNum());
        String imageVersion = getImageVersionByDomainAndBranch(standardParamsDTO.getCloudName(),standardParamsDTO.getDomainName(), standardParamsDTO.getHotfixVersion(), standardParamsDTO.getBranchName());
        if (StringUtils.isBlank(imageVersion)) {
            return DataResultBuild.fail("当前Docker构建镜像版本不存在，无法构建！");
        }
        bizAppRunParamsDTO.setBuildImageVersion(imageVersion);
        bizAppRunParamsDTO.setReportUrl(getJaccoReportUrl(standardParamsDTO.getBranchName(),standardParamsDTO.getCloudName(),standardParamsDTO.getAppName()));
        bizAppRunParamsDTO.setScriptUrl(scriptUrl);
        bizAppRunParamsDTO.setScriptBranch(scriptBranch);
        bizAppRunParamsDTO.setCloudName(standardParamsDTO.getCloudName());
        bizAppRunParamsDTO.setAppName(standardParamsDTO.getAppName());
        bizAppRunParamsDTO.setBranchName(standardParamsDTO.getBranchName());
        bizAppRunParamsDTO.setScmUrl(standardParamsDTO.getScmUrl());
        bizAppRunParamsDTO.setJfrogKey("xk");
        String dlType = standardParamsDTO.getBranchName().startsWith("hotfix") ? "hotfix" : "develop";
        bizAppRunParamsDTO.setDlType(dlType);
        bizAppRunParamsDTO.setDependcyFeatureName(getFeatureName(standardParamsDTO.getBranchName(), standardParamsDTO.getHotfixVersion(), standardParamsDTO.getDomainName()));
        String runName = getRunName(bizAppRunParamsDTO.getCloudName(), bizAppRunParamsDTO.getAppName(),"compile");
        String sourcePath = getArtifactoryBranchString(standardParamsDTO.getBranchName(), bizAppRunParamsDTO.getCloudName(), bizAppRunParamsDTO.getAppName());
        bizAppRunParamsDTO.setSourcePath(sourcePath);
        //获取上下文名称,这里直接指定，否则就轮询获取
        log.info("是否开启测试："+k8sConnectionProperties.getOpenTest());
        String context=loadBalanceRoundRobbin.roundRobin(k8sConnectionProperties.getOpenTest()?K8sConfigConstant.Test.context:K8sConfigConstant.Xkqj.context);
        FederatedPipelineRun run = kubeFedPipelineRun.createBizAppCompile(runName, runId, taskId,context, kubernetesClient, templateName, bizAppRunParamsDTO);
        if (run != null) {
            return DataResultBuild.success(runName);
        } else {
            throw new RuntimeException("创建运行流水线失败");
        }
    }

    @Override
    public DataResult newAppCreateSmokeCloudContainer(String cloudName,String appName) {
        String runName=getRunName("new","container","xkqj");
        String context=K8sConfigConstant.Xkqj.context;
        kubeFedPipelineRun.createSmokeCloudContainer(context,runName,cloudName,appName,kubernetesClient);
        return DataResultBuild.success();
    }

    @Override
    public DataResult<Boolean> delete(String runName) {
       return DataResultBuild.success(kubeFedPipelineRun.delete(kubernetesClient,runName));
    }

    @Override
    public void deleteAll() {
        kubeFedPipelineRun.deleteAllPipelineRun(kubernetesClient);
    }

    @Override
    public DataResult cancelBizAppBuildProcess(CancelBuildDto cancelBuildDto)throws Exception {
            Boolean  delete=kubeFedPipelineRun.delete(kubernetesClient,cancelBuildDto.getRunName());
            String start;
            StringBuilder base=new StringBuilder();
            base.append("[").append(DateUtil.getTimePattern()).append("]")
                .append("[INFO").append("]")
                .toString();
            if(delete){
                start=new StringBuilder().append(base.toString()).append(" <b>任务已取消</b>").append("\n").toString();
            }else{
                start=new StringBuilder().append(base.toString()).append(" <b>任务取消失败,请重试！</b>").append("\n").toString();
            }
            if(cancelBuildDto.getSendLog()){
                String uri=wsURI+"?runId="+cancelBuildDto.getRunId()+"&&taskId="+cancelBuildDto.getTaskId();
                WSocketClient client = new WSocketClient(uri);
                client.connectBlocking(10, TimeUnit.MINUTES);
                client.send(start);
                client.close();

            }
            return delete?DataResultBuild.success(delete):DataResultBuild.fail("取消任务失败!");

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
        String artifactoryUrl = "http://xkci.kingdee.com:31000";
        String branchString = getArtifactoryBranchString(branchName, cloudName, appName);
        if(cloudName.equals("webapp")){
            return new StringBuilder().append(artifactoryUrl).append("/artifactory/cosmic-build-artifacts/")
                    .append(branchString).toString();
        }else{
            return new StringBuilder().append(artifactoryUrl).append("/artifactory/cosmic-build-artifacts/")
                    .append(branchString).append("/").append(buildNum).toString();
        }

    }

    /**
     * 获取jacco报告地址
     * @param branchName
     * @param cloudName
     * @param appName
     * @return
     */
    private String getJaccoReportUrl(String branchName, String cloudName, String appName){
        String artifactoryUrl = "http://xkci.kingdee.com:31000";
        String branchString = getArtifactoryBranchString(branchName, cloudName, appName);
        return new StringBuilder().append(artifactoryUrl).append("/artifactory/cosmic-unittest/")
                .append(branchString).append("/").toString();
    }


    @Override
    public void cleanCompletedPipelineRun() {
        String context=K8sConfigConstant.Xkqj.context;
        String masterUrL=k8sConnectionProperties.getConfig().get(context).getMasterUrl();
        String token=k8sConnectionProperties.getConfig().get(context).getToken();
        Config config = new ConfigBuilder()
                .withTrustCerts(true)
                .withMasterUrl(masterUrL)
                .withOauthToken(token)
                .build();
        KubernetesClient workClient = new KubernetesClientBuilder().withConfig(config).build();
        kubeFedPipelineRun.querySuccessedPipelineRuns(kubernetesClient,workClient);
    }

    /**
     * 制品库分支特殊处理名称
     *
     * @param branchName 分支名称
     * @param originCloudName  云名称
     * @param appName    应用名称
     * @return
     */
    private String getArtifactoryBranchString(String branchName, String originCloudName, String appName) {
        StringBuilder str = new StringBuilder();
        String cloudName;
        if("bos-ext".equals(originCloudName)){
            cloudName="biz-bos-ext";
        }else{
            cloudName=originCloudName;
        }
        if (branchName.startsWith("feature")) {
            str.append("feature/").append(cloudName).append("/").append(appName).append("/").append(branchName);
        } else if (branchName.startsWith("hotfix")) {
            str.append("hotfix/").append(cloudName).append("/").append(appName).append("/").append(branchName);
        } else {
            str.append(branchName).append("/").append(cloudName).append("/").append(appName);
        }

        return str.toString();

    }


    /**
     * 根据领域名称和分支名称获取构建镜像版本
     *
     * @param domainName
     * @param hotfixVersion
     * @param branchName
     * @return
     */
    private String getImageVersionByDomainAndBranch(String cloudName,String domainName, String hotfixVersion, String branchName) {
        String featureName = getFeatureName(branchName, hotfixVersion, domainName);
        String version;
        if("webapp".equals(cloudName)){
            version="20230109";
        }else {
            if (StringUtils.isBlank(hotfixVersion)) {
                version = kubeFedBuildFeign.queryByDomainAndBranch(domainName, featureName).getData();
            } else {
                version = hotfixVersion;
            }
        }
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
        if (branch.equals("master") || branch.equals("origin/master")) {
            featureName.append("patch");
        } else if (branch.equals("release") || branch.equals("origin/release")) {
            featureName.append("baseline");
        } else if (branch.startsWith("hotfix") || branch.startsWith("origin/hotfix")) {
            featureName.append("hotfix/").append(hotfixVersion);
        } else if (branch.equals("feature_sit") || branch.equals("origin/feature_sit")) {
            featureName.append("feature_sit");
        } else {
            featureName.append("feature_dev");
        }
        return featureName.toString();

    }


    private String getRunName(String cloudName, String appName,String type) {
        String firstRandomStr = RandomStringUtils.randomAlphanumeric(1).toLowerCase();
        String secondRandomStr = RandomStringUtils.randomAlphanumeric(5).toLowerCase();
        String runName = new StringBuilder()
                .append("xkqj")
                .append("-")
                .append(cloudName)
                .append("-")
                .append(appName)
                .append("-")
                .append(type)
                .append("-")
                .append(firstRandomStr)
                .append("-")
                .append(secondRandomStr)
                .toString();
        return runName;
    }


}
