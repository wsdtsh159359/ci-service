package com.kingdee.build.server.util;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONPath;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.kingdee.build.server.constant.CommonOwner;
import com.kingdee.build.server.constant.QacConstant;
import com.kingdee.build.server.constant.TektonPipelineName;
import com.kingdee.build.server.constant.UrlContextConstant;
import com.kingdee.build.server.dao.DevopsCallbackDAO;
import com.kingdee.build.server.dto.*;
import com.kingdee.build.server.dto.artifact.HasPassedQacDTO;
import com.kingdee.build.server.feign.BuildAgentFeign;
import com.kingdee.build.server.util.httputil.CosmicHttpClientUtil;
import com.kingdee.build.server.util.httputil.HttpClientUtil;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.apache.commons.lang.RandomStringUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.*;
import java.util.concurrent.TimeUnit;


@Component
@Slf4j
public class CommonUtil {


    @Resource
    private DevopsCallbackDAO devopsCallbackDAO;

    @Value(value = "${devops.callback.apiUrl}")
    private String apiUrl;

    @Value(value = "${devops.relyCosmicVersion.apiUrl}")
    private String cosmicVersionApiUrl;

    @Value(value = "${cosmic.serverUrl}")
    private String cosmicServerUrl;

    @Value(value = "${cosmic.appId}")
    private String appId;

    @Value(value = "${cosmic.user}")
    private String user;

    @Value(value = "${cosmic.accountId}")
    private String accountId;

    @Value(value = "${cosmic.appKey}")
    private String appKey;

    @Value(value = "${cosmic.appSecuret}")
    private String appSecuret;

    @Value(value = "${cosmic.tenantid}")
    private String tenantid;


    @Resource
    private BuildAgentFeign buildAgentFeign;

    @Value(value = "${tekton.updateProcessUrl}")
    private String updateProcessUrl;

    @Value(value = "${tekton.updateResultUrl}")
    private String updateResultUrl;

    @Value(value = "${tekton.updateArtifactsUrl}")
    private String updateArtifactsUrl;

    @Value(value = "${tekton.updateJdk17CompileResultUrl}")
    private String updateJdk17CompileResultUrl;


    public void sendMsg(Integer state, BuildResultInfo buildResultInfo) throws UnsupportedEncodingException {
        String content = "";
        if (state == 3) {
            content = new StringBuilder()
                    .append("【构建成功】:")
                    .append(buildResultInfo.getTriggerName())
                    .append("同学，你于")
                    .append(DateUtil.formatNow("yyyy-MM-dd HH:mm:ss")).append("在")
                    .append(buildResultInfo.getScmUrl()).append("的")
                    .append(buildResultInfo.getBranchName()).append("分支提交代码申请构建,")
                    .append("请点击")
                    .append(URLEncoder.encode(buildResultInfo.getArtifactoryUrl(), "UTF-8"))
                    .append("查看制品信息！")
                    .toString();

        } else if (state == 4) {
            content = new StringBuilder()
                    .append("【构建失败】:")
                    .append(buildResultInfo.getTriggerName())
                    .append("同学，你于")
                    .append(DateUtil.formatNow("yyyy-MM-dd HH:mm:ss")).append("在")
                    .append(buildResultInfo.getScmUrl()).append("的")
                    .append(buildResultInfo.getBranchName()).append("分支提交代码构建失败,")
                    .append("请注意查看日志分析：")
                    .append(URLEncoder.encode(buildResultInfo.getCurrentDayLogUrl(), "UTF-8"))
                    .append("。请注意在云桌面安装使用最新版本火狐或者谷歌chrome浏览器方可打开该地址")
                    .toString();
        } else if (state == 2) {
            content = new StringBuilder()
                    .append("【构建异常】:")
                    .append(buildResultInfo.getTriggerName())
                    .append("同学，你于")
                    .append(DateUtil.formatNow("yyyy-MM-dd HH:mm:ss")).append("在")
                    .append(buildResultInfo.getScmUrl()).append("的")
                    .append(buildResultInfo.getBranchName()).append("提交代码构建")
                    .append("请注意查看当天日志分析：")
                    .append(buildResultInfo.getCurrentDayLogUrl())
                    .toString();

        } else if (state == 5) {
            content = new StringBuilder()
                    .append("【构建取消】:")
                    .append(buildResultInfo.getTriggerName())
                    .append("同学，你于")
                    .append(DateUtil.formatNow("yyyy-MM-dd HH:mm:ss")).append("在")
                    .append(buildResultInfo.getScmUrl()).append("的")
                    .append(buildResultInfo.getBranchName()).append("提交代码构建的请求已经取消，请知悉！")
                    .toString();
        }
        String url = new StringBuilder()
                .append("http://rdcrp.kingdee.com/cd/sendMsgToYZJPerson?phoneNumbers=")
                .append(buildResultInfo.getPhone())
                .append("&content=")
                .append(content)
                .toString();
        //创建OkHttpClient对象
        OkHttpClient okHttpClient = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .build();

        final Request request = new Request.Builder()
                .url(url)
                .get()
                .build();

        Call call = okHttpClient.newCall(request);
        //异步操作
        call.enqueue(new Callback() {
            //请求错误回调方法
            @Override
            public void onFailure(Call call, IOException e) {
                log.info("云之家接口请求连接失败");
            }

            //异步请求(非主线程)
            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.code() == 200) {
                    log.info(response.body().string());
                }
            }
        });
    }

    public void checkBuildImage(String runId,String taskId,String productKey,String tag){
        String logMsg = "构建任务无法启动:查询Harobor镜像仓库异常，请云之家联系" + CommonOwner.BUILD_SERVER_OWNER.getName();
        if(StringUtils.isBlank(tag)){
            logMsg = "构建任务无法启动:当前构建镜像版本为空，请在构建服务节点手动输入正确的hotfix构建镜像版本,或者输出正常的hotfix分支名称,示例：hotfix_0.0.0_xx！当前错误镜像版本:"+tag ;
            buildAgentFeign.sendErrLog(runId, taskId, logMsg);
            throw new RuntimeException("当前构建镜像版本不存在，请输出正确的构建镜像版本！");
        }
        else {
            StringBuilder sb = new StringBuilder().append("http://172.17.54.12:1180/api/repositories/").append(productKey).append("/build/tags/").append(tag);
            OkHttpClient httpClient = new OkHttpClient();
            Request request = new Request.Builder()
                    .url(sb.toString())
                    .build();

            try {
                Response response = httpClient.newCall(request).execute();
                String str = response.body().string();
                if (str != null) {
                    JsonObject returnData = new JsonParser().parse(str).getAsJsonObject();
                    JsonElement jsonElement = returnData.get("name");
                    if (jsonElement == null) {
                        logMsg = "构建任务无法启动:当前构建镜像版本不存在！错误版本：" + tag;
                        buildAgentFeign.sendErrLog(runId, taskId, logMsg);
                        throw new RuntimeException("当前构建镜像版本不存在！");
                    }
                }
            } catch (Exception e) {
                logMsg = "网络异常:连接Harobor镜像仓库API异常！请多重试几次,谢谢！！！！";
                buildAgentFeign.sendErrLog(runId, taskId, logMsg);
                throw new RuntimeException("网络异常:连接Harobor镜像仓库API异常！请多重试几次,谢谢！！");
            }

        }
    }

    public void sendHotfixNonVersionMsg(String runId,String taskId){
        String logMsg="Hotfix分支构建,请在流程配置->应用构建中指定版本，否则启动流水线就会报错！";
        buildAgentFeign.sendErrLog(runId,taskId,logMsg);
    }


    public String getCosmicAccessToken()throws Exception{
        String requestUrl=apiUrl+UrlContextConstant.GET_APP_TOKEN;
        HashMap<String, String> body = new HashMap<>(7);
        body.put("appId",appId);
        body.put("appSecuret",appSecuret);
        body.put("tenantid",tenantid);
        body.put("accountId",accountId);
        body.put("language","zh_CN");
        String json=new Gson().toJson(body);
        HttpClientUtil.doPost(requestUrl, json, null);
        return "";
    }








    /**
     * 生成业务标准构建DTO对象
     *
     * @param taskParams
     * @param depositoryInfos
     * @param webhookInfo
     * @param appName
     * @return
     */
    public StandardParamsDTO generate(String runId,String taskId,Map<String,Object> taskParams, String hotfixVersion, DepositoryInfos depositoryInfos, WebhookInfo webhookInfo, String appName,String productNum,String domainCode) {
        StandardParamsDTO dto = new StandardParamsDTO();
        dto.setRunId(runId);
        dto.setRunId(taskId);
        dto.setProductNum(productNum);
        if(taskParams!=null&&taskParams.size()>0){
            Object buildType=taskParams.get("buildType");
            if(buildType==null){
                dto.setBuildType("build");
            }else{
                if("".equals(buildType.toString())){
                    dto.setBuildType("build");
                }else{
                    dto.setBuildType(buildType.toString());
                }
            }
            CosmicBuildArtifactsOptions options = new CosmicBuildArtifactsOptions();
            if(taskParams.get("packageType")!=null){
                options.setPackageType(taskParams.get("packageType").toString());
            }
            Object obj=taskParams.get("unittestPackageType");
            if(obj!=null){
                options.setUnittestPackageType(taskParams.get("unittestPackageType").toString());
            }
            if(taskParams.get("includeUnittest")!=null){
                options.setIncludeUnittest(Boolean.parseBoolean(taskParams.get("includeUnittest").toString()));
            }
            if(taskParams.get("includeDemo")!=null){
                options.setIncludeDemo(Boolean.parseBoolean(taskParams.get("includeDemo").toString()));
            }
            //自定义控件名称
            if(taskParams.get("customControlName")!=null){
                options.setCustomControlName(taskParams.get("customControlName").toString());
            }
            //日志等级info/debug
            if(taskParams.get("logLevel")!=null){
                options.setLogLevel(taskParams.get("logLevel").toString());
            }
            //自定义控件所属应用名称
            if(taskParams.get("customControlAppName")!=null){
                options.setCustomControlAppName(taskParams.get("customControlAppName").toString());
            }
            options.setWebappScope(taskParams.get("webappScope")!=null?taskParams.get("webappScope").toString():"");
            dto.setCosmicBuildArtifactsOptions(options);
            if(taskParams.get("domainName")!=null){
                dto.setDomainName(taskParams.get("domainName").toString());
            }
        }
        if(depositoryInfos!=null){
            dto.setScmUrl(depositoryInfos.getUrl());
            dto.setBranchName(depositoryInfos.getBranchName());
        }
        if(appName!=null){
            dto.setCloudName(getCloudName(appName));
            dto.setAppName(getAppName(appName));
        }
        if(StringUtils.isNotBlank(hotfixVersion)){
             dto.setHotfixVersion(hotfixVersion);
        }
        if(webhookInfo!=null){
            dto.setTriggerName(webhookInfo.getTriggerName());
            dto.setCommitId(webhookInfo.getCommitId());
            dto.setCommitDate(webhookInfo.getCommitDate());
            dto.setEmail(webhookInfo.getEmail());
            dto.setPhone(webhookInfo.getPhone());
        }
        if (StringUtils.isNotEmpty(domainCode)) {
            dto.setDomainCode(domainCode);
        }
        dto.setUpdateProcessUrl(updateProcessUrl);
        dto.setUpdateResultUrl(updateResultUrl);
        dto.setUpdateArtifactsUrl(updateArtifactsUrl);
        return dto;
    }


    public StandardParamsDTO starsGenerate(Map<String,Object> taskParams, String hotfixVersion, DepositoryInfos depositoryInfos, WebhookInfo webhookInfo, String appName,String productNum) {
        StandardParamsDTO dto = new StandardParamsDTO();
        dto.setDomainName("xc");
        dto.setProductNum(productNum);
        if(taskParams!=null&&taskParams.size()>0){
            Object buildType=taskParams.get("buildType");
            dto.setBuildType(buildType.toString());
            dto.setAddProperties(taskParams);
        }
        if(depositoryInfos!=null){
            dto.setScmUrl(depositoryInfos.getUrl());
            dto.setBranchName(depositoryInfos.getBranchName());
            dto.setBranchType(depositoryInfos.getRunType());
        }
        if(appName!=null){
            dto.setCloudName(appName.split("-",2)[0]);
            dto.setAppName(appName.split("-",2)[1]);
        }
        
        dto.setUpdateProcessUrl(updateProcessUrl);
        dto.setUpdateResultUrl(updateResultUrl);
        dto.setUpdateArtifactsUrl(updateArtifactsUrl);
        return dto;
    }

    public StandardParamsDTO jdyGenerate(Map<String,Object> taskParams, String hotfixVersion, DepositoryInfos depositoryInfos, WebhookInfo webhookInfo, String appName,String productNum) {
        StandardParamsDTO dto = new StandardParamsDTO();
        dto.setProductNum(productNum);
        if(taskParams!=null&&taskParams.size()>0){
            Object buildType=taskParams.get("buildType");
            if (buildType != null) {
                dto.setBuildType(buildType.toString());
            }
            if (taskParams.get("domainName") != null) {
                dto.setDomainName(taskParams.get("domainName").toString());
            }
            dto.setAddProperties(taskParams);
        }
        if(depositoryInfos!=null){
            dto.setScmUrl(depositoryInfos.getUrl());
            dto.setBranchName(depositoryInfos.getBranchName());
            String runType=depositoryInfos.getRunType();
            dto.setBranchType(runType);
        }

        if(appName!=null){
            dto.setCloudName(appName.split("-",2)[0]);
            dto.setAppName(appName.split("-",2)[1]);
        }
        dto.setUpdateProcessUrl(updateProcessUrl);
        dto.setUpdateResultUrl(updateResultUrl);
        dto.setUpdateArtifactsUrl(updateArtifactsUrl);
        return dto;
    }



    /**
     * 生成业务标准编译DTO对象
     *
     * @param appCompileDTO
     * @return
     */
    public StandardParamsDTO generate4UnitTest(AppCompileDTO appCompileDTO) {
        StandardParamsDTO dto = new StandardParamsDTO();
        dto.setProductNum(appCompileDTO.getProductNum());
        dto.setScmUrl(appCompileDTO.getScmUrl());
        dto.setBranchName(appCompileDTO.getBranchName());
        dto.setDomainName(appCompileDTO.getDomainName());
        dto.setCloudName(getCloudName(appCompileDTO.getAppName()));
        dto.setAppName(getAppName(appCompileDTO.getAppName()));
        dto.setHotfixVersion(appCompileDTO.getHotfixVersion());
        return dto;
    }




    private String getCloudName(String appName){
        String cloudName="";
        if(appName.startsWith("biz-bos-ext")) {
            cloudName = "biz-bos-ext";
        }else if(appName.equalsIgnoreCase("bos-dev-platform")||appName.equalsIgnoreCase("nocode-dev-platform")){
            cloudName = "webapp";
        }else{
            cloudName=appName.split("-",2)[0];
        }
        return cloudName;
    }

    private String getAppName(String appName){
        String gitAppName="";
        if(appName.startsWith("biz-bos-ext")) {
            String[] b = appName.split("-");
            gitAppName = b[b.length - 1];
        } else if(appName.equalsIgnoreCase("bos-dev-platform")){
            gitAppName = "public";
        } else if(appName.equalsIgnoreCase("nocode-dev-platform")){
            gitAppName = "ncp";
        }else if(appName.contains("-")){
            gitAppName=appName.split("-",2)[1];
        }else{
            gitAppName=appName;
        }
        return gitAppName;
    }




    /**
     * 创建构建记录对象
     *
     * @param dto
     * @param sdto
     * @return
     */
    public CosmicBuildRecord create(DevopsStartParamsDTO dto, StandardParamsDTO sdto) {
        CosmicBuildRecord record = new CosmicBuildRecord();
        PipelineParams params = new PipelineParams();
        params.setRunId(dto.getRunId());
        params.setTaskId(dto.getTaskId());
        params.setPid(dto.getPid());
        PipelineInfo pipelineInfo=dto.getPipelineInfo();
        if(pipelineInfo!=null){
            params.setAppName(pipelineInfo.getAppName());
            params.setProductCode(pipelineInfo.getProductCode());
            params.setProductName(pipelineInfo.getProductName());
            params.setProjectName(pipelineInfo.getProjectName());
            params.setProjectCode(pipelineInfo.getProjectCode());
            params.setDomainCode(pipelineInfo.getDomainCode());
            params.setAppBranchType(pipelineInfo.getAppBranchType());
        }

        params.setDepositoryInfos(dto.getDepositoryInfos());
        record.setPipelineParams(params);
        TaskParams taskParams = new TaskParams();
        CosmicBuildArtifactsOptions cosmicBuildArtifactsOptions=sdto.getCosmicBuildArtifactsOptions();
        if(cosmicBuildArtifactsOptions!=null){
            taskParams.setPackageType(cosmicBuildArtifactsOptions.getPackageType());
            taskParams.setIncludeUnittest(cosmicBuildArtifactsOptions.getIncludeUnittest());
            taskParams.setIncludeDemo(cosmicBuildArtifactsOptions.getIncludeDemo());
            taskParams.setWebappScope(cosmicBuildArtifactsOptions.getWebappScope());
        }
        taskParams.setDomainName(sdto.getDomainName());
        taskParams.setHotfixVersion(sdto.getHotfixVersion());
        taskParams.setBuildType(sdto.getBuildType()==null?"build":sdto.getBuildType());
        record.setTaskParams(taskParams);
        record.setWebhookInfo(dto.getWebhookInfo());
        BuildProcess process = new BuildProcess();
        process.setStartTime(DateUtil.nowTimeMillis());
        record.setBuildProcess(process);
        BuildResult result = new BuildResult();
        result.setState(0);
        record.setBuildResult(result);
        return record;
    }






    /**
     * 请求调用devops平台PIPELINE回调接口
     */
    public void invokePipelineCallback(DevopsCallbackDTO devopsCallbackDTO) throws Exception {
        String body = new Gson().toJson(devopsCallbackDTO, DevopsCallbackDTO.class);
        AppTokenRequest appTokenRequest = new AppTokenRequest();
        appTokenRequest.setAppId(appId);
        appTokenRequest.setUser(user);
        appTokenRequest.setAccountId(accountId);
        appTokenRequest.setAppKey(appKey);
        log.info("开始发送回调请求:");
        log.info("请求数据:"+body);
        String result= CosmicHttpClientUtil.summaryPost(apiUrl, appTokenRequest, body);
        JsonObject jsonObject=new Gson().fromJson(result,JsonObject.class);
        if(jsonObject!=null){
            JsonElement jsonElement=jsonObject.get("success");
            if(jsonElement!=null){
                boolean status=jsonObject.get("success").getAsBoolean();
                if(!status){
                    //记录异常请求信息
                    devopsCallbackDAO.save(devopsCallbackDTO);
                }else{
                    DevopsCallbackDTO dto=devopsCallbackDAO.findByOptions(devopsCallbackDTO.getRunId(),devopsCallbackDTO.getTaskId());
                    if(dto!=null){
                        devopsCallbackDAO.remove(devopsCallbackDTO.getRunId(),devopsCallbackDTO.getTaskId());
                    }
                }
            }else{
                devopsCallbackDAO.save(devopsCallbackDTO);
            }
        }else{
            devopsCallbackDAO.save(devopsCallbackDTO);
        }
        log.info("回调请求结果:"+result);

    }

    public String getLatestRelyCosmicVersion() throws Exception {
        AppTokenRequest appTokenRequest = new AppTokenRequest();
        appTokenRequest.setAppId(appId);
        appTokenRequest.setUser(user);
        appTokenRequest.setAccountId(accountId);
        appTokenRequest.setAppKey(appKey);
        log.info("开始发起调用查询星瀚依赖苍穹版本的API请求:");
        String result=CosmicHttpClientUtil.summaryGet(cosmicVersionApiUrl,appTokenRequest,null);
        JsonObject jsonObject=new Gson().fromJson(result,JsonObject.class);
        String version;
        if(jsonObject!=null){
            JsonElement jsonElement=jsonObject.get("success");
            if(jsonElement!=null){
                boolean status=jsonObject.get("success").getAsBoolean();
                if(!status){
                    throw new RuntimeException("请求devops接口返回状态不成功:"+ status);
                }else{
                    JsonElement jsonDataElement=jsonObject.get("data");
                    if(jsonDataElement!=null){
                        JsonObject jsonData=jsonDataElement.getAsJsonObject();
                        version=jsonData.get("patchVersion").getAsString();
                    }else{
                        throw new RuntimeException("请求devops接口返回业务数据data属性值为空");
                    }
                }
            }else{
                throw new RuntimeException("请求devops接口返回状态为空");
            }
        }else{
            throw new RuntimeException("请求devops接口异常，没有业务数据返回");
        }
        return  version;
    }





    public DevopsStartParamsDTO paramsCheck(DevopsStartParamsDTO devopsStartParamsDTO){
        //检查仓库信息
        List<DepositoryInfos> list = devopsStartParamsDTO.getDepositoryInfos();
        if (list == null || list.size() == 0) {
            throw new RuntimeException("当前源码仓库信息为空，请仔细检查源码仓库配置信息！");
        }else{
            String msg="";
            for(DepositoryInfos info: list) {
                String url=info.getUrl();
                if(StringUtils.isBlank(url)){
                    msg="当前仓库地址为空，请检查流水线配置！";
                    buildAgentFeign.sendErrLog(devopsStartParamsDTO.getRunId(),devopsStartParamsDTO.getTaskId(),msg);
                    throw new RuntimeException(msg);
                }
                String branchName=info.getBranchName();
                if(StringUtils.isBlank(branchName)){
                    msg="当前仓库分支为空，请检查流水线配置！";
                    throw new RuntimeException(msg);
                }
            }
        }
        WebhookInfo webhookInfo=devopsStartParamsDTO.getWebhookInfo();
        String triggerName="devops";
        if(webhookInfo!=null){
            String trigger=webhookInfo.getTriggerName();
            if(StringUtils.isBlank(trigger)){
                webhookInfo.setTriggerName(triggerName);
            }
        }else{
            webhookInfo=new WebhookInfo();
            webhookInfo.setTriggerName(triggerName);
            webhookInfo.setPhone("172999999999");
            devopsStartParamsDTO.setWebhookInfo(webhookInfo);
        }
        return devopsStartParamsDTO;
    }

    public String getHotfixVersionByBranchName(String branchName){
        return  branchName.split("_")[1];
    }




    public String getTemplateName(String appName){
        String template="";
        if(!StringUtils.isBlank(appName)){
            if (appName.contains("olap")||appName.contains("kdec")) {
                //平台特殊应用
                template = TektonPipelineName.BOS_GRADLE_BUILD.getName();
            }else if(appName.equalsIgnoreCase("trans-tc")||appName.equalsIgnoreCase("bos-glossary")){
                //北研应用
                template = TektonPipelineName.BOS_GRADLE_BUILD.getName();
            }else if(appName.equalsIgnoreCase("bos-trd")||appName.equalsIgnoreCase("bos-qing-trdlibs")){
                template = TektonPipelineName.BOS_TRD_BUILD.getName();
            }else if(appName.equalsIgnoreCase("bos-build")||appName.equalsIgnoreCase("bos-qing-build")){
                template = TektonPipelineName.BOS_BUILD.getName();
            }else {
                template = TektonPipelineName.BOS_MVN_BUILD.getName();
            }
        }else{
            throw new RuntimeException("当前应用名称为空，请仔细检查接口请求参数！");
        }
        log.info("当前请求模版名称:"+template);
        return template;
    }

    public String getUpdateJdk17CompileResultUrl(){
        return updateJdk17CompileResultUrl;
    }

    /**
     * 获取目标分支
     * @param dto
     * @return
     */
    public String getTargetBranch(DevopsStartParamsDTO dto) {
        String result = "";
        Object commonParams = dto.getCommonParams();
        if (commonParams != null) {
            Object targetBranchOjb = JSONPath.read(JSON.toJSONString(commonParams), "$.webHook.object_attributes.target_branch");
            if (targetBranchOjb != null) {
                result = targetBranchOjb.toString();
            }
        }
        return result;
    }


    public StandardParamsDTO setTargetBranchParam(StandardParamsDTO standardParamsDTO, DevopsStartParamsDTO devopsStartParamsDTO) {
        if (standardParamsDTO == null) {
            return null;
        }
        String targetBranch = getTargetBranch(devopsStartParamsDTO);
        Map<String, Object> addProperties = standardParamsDTO.getAddProperties();
        if (addProperties == null) {
            addProperties = new HashMap<String, Object>();
        }
        if (StringUtils.isEmpty(targetBranch)) {
            targetBranch = "null";
        }
        addProperties.put("targetBranch", targetBranch);
        standardParamsDTO.setAddProperties(addProperties);
        return  standardParamsDTO;
    }


}
