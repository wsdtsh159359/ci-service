package com.kingdee.build.server.service.impl;


import cn.hutool.core.util.RandomUtil;
import com.kingdee.build.server.constant.CommonOwner;
import com.kingdee.build.server.dao.CosmicBuildRecordDAO;
import com.kingdee.build.server.dto.*;
import com.kingdee.build.server.feign.BuildAgentFeign;
import com.kingdee.build.server.feign.BuildKubefedAgentFeign;
import com.kingdee.build.server.service.BuildRecordService;
import com.kingdee.build.server.service.StarrySkyFlagShipBuildService;
import com.kingdee.build.server.util.CommonUtil;
import com.kingdee.build.server.vo.DataResult;
import com.kingdee.build.server.vo.DataResultBuild;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
@Slf4j
public class StarrySkyFlagShipBuildServiceImpl implements StarrySkyFlagShipBuildService {



    @Resource
    private CosmicBuildRecordDAO cosmicBuildRecordDAO;

    @Resource
    private CommonUtil commonUtil;


    @Resource
    private BuildAgentFeign buildAgentFeign;

    @Resource
    private BuildKubefedAgentFeign buildKubefedAgentFeign;
    @Resource
    private BuildRecordService buildRecordService;

    @Value(value = "${tekton.updateProcessUrl}")
    private String updateProcessUrl;

    @Value(value = "${tekton.updateResultUrl}")
    private String updateResultUrl;

    @Value(value = "${tekton.updateArtifactsUrl}")
    private String updateArtifactsUrl;

    @Value(value = "${build.openKuFed}")
    private String openKuFed;

    @Override
    public DataResult<String> startBizAppBuild(DevopsStartParamsDTO devopsStartParamsDTO,String template,boolean isJdk17Compile) throws Exception{

        String runId = devopsStartParamsDTO.getRunId();
        String random = RandomUtil.randomString(5);
        if (StringUtils.isBlank(runId)) {
            runId = random + System.currentTimeMillis();
            devopsStartParamsDTO.setRunId(runId);
        }
        String taskId = devopsStartParamsDTO.getTaskId();
        if (StringUtils.isBlank(taskId)) {
            taskId = random + System.currentTimeMillis();
            devopsStartParamsDTO.setTaskId(taskId);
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
        //1、分支规范检查，过滤不合规的分支构建
        List<DepositoryInfos> list = devopsStartParamsDTO.getDepositoryInfos();
        if (list == null || list.size() == 0) {
            throw new RuntimeException("当前源码仓库信息为空，请仔细检查源码仓库配置信息！");
        }
        DepositoryInfos infos = list.get(0);
        String branchName = infos.getBranchName();
        String hotfixVersion="";
//        if(branchName.startsWith("hotfix")) {
//            Object obj=devopsStartParamsDTO.getCustomParams().get("hotfixVersion");
//            if(obj==null){
//                commonUtil.sendHotfixNonVersionMsg(devopsStartParamsDTO.getRunId(), devopsStartParamsDTO.getTaskId());
//            }else{
//                hotfixVersion=obj.toString();
//                commonUtil.checkBuildImage(devopsStartParamsDTO.getRunId(),devopsStartParamsDTO.getTaskId(),"xkqj",hotfixVersion);
//            }
//        }
        //特殊分支hotfix镜像依赖版本检查
        if(branchName.startsWith("hotfix_")) {
            Object obj=devopsStartParamsDTO.getCustomParams().get("hotfixVersion");
            if(obj!=null){
                if(StringUtils.isNotBlank(obj.toString())){
                    hotfixVersion=obj.toString();
                }else{
                    hotfixVersion=commonUtil.getHotfixVersionByBranchName(branchName);
                }
            }else{
                hotfixVersion=commonUtil.getHotfixVersionByBranchName(branchName);
            }
//            commonUtil.checkBuildImage(devopsStartParamsDTO.getRunId(),devopsStartParamsDTO.getTaskId(),"devops",hotfixVersion);
        }
        StandardParamsDTO standardParamsDTO = commonUtil.generate(devopsStartParamsDTO.getRunId() ,devopsStartParamsDTO.getTaskId(),devopsStartParamsDTO.getCustomParams(), hotfixVersion,infos, devopsStartParamsDTO.getWebhookInfo(), devopsStartParamsDTO.getPipelineInfo().getAppName(),devopsStartParamsDTO.getPipelineInfo().getProductCode(),devopsStartParamsDTO.getPipelineInfo().getDomainCode());
//        branchNameCheck(branchName,runId,taskId);
        //2、存储构建请求基础信息
        standardParamsDTO=commonUtil.setTargetBranchParam(standardParamsDTO,devopsStartParamsDTO);
        if (isJdk17Compile) {
            standardParamsDTO.setUpdateResultUrl(commonUtil.getUpdateJdk17CompileResultUrl());
        }
        CosmicBuildRecord record = commonUtil.create(devopsStartParamsDTO, standardParamsDTO);
        CosmicBuildRecord history = cosmicBuildRecordDAO.findByOptions(devopsStartParamsDTO.getRunId(), devopsStartParamsDTO.getTaskId());
        if (history != null) {
            cosmicBuildRecordDAO.remove(devopsStartParamsDTO.getRunId(), devopsStartParamsDTO.getTaskId());
        }
        cosmicBuildRecordDAO.save(record);
        //3、发送build-agent执行任务
        DataResult<String> result;
        log.info("当前标识："+openKuFed);
        if(openKuFed.equals("true")){
            log.info("启用联邦接口");
            result = buildKubefedAgentFeign.appBuild(devopsStartParamsDTO.getRunId(), devopsStartParamsDTO.getTaskId(), template, standardParamsDTO);
        }else{
            log.info("不启用联邦接口");
            result = buildAgentFeign.appBuild(devopsStartParamsDTO.getRunId(), devopsStartParamsDTO.getTaskId(), template, standardParamsDTO);
        }
        log.info("当前请求调用任务结果:" + result);
        if (result.getSuccess()) {
            return DataResultBuild.success(result.getData());
        } else {
            String log="构建服务异常，请云之家联系"+ CommonOwner.BUILD_SERVER_OWNER.getName() +"排查分析处理！";
            buildAgentFeign.sendErrLog(devopsStartParamsDTO.getRunId(),devopsStartParamsDTO.getTaskId(),log);
            throw new RuntimeException("调用Build-agent服务异常，无法启动构建流水线！");
        }
    }

    @Override
    public DataResult<String> startStaticResourceBuild(DevopsStartParamsDTO dto) {
        log.info("开始请求星空旗舰版静态资源构建:");
        DepositoryInfos infos = dto.getDepositoryInfos().get(0);
        StandardParamsDTO standardParamsDTO = commonUtil.generate(dto.getRunId(),dto.getTaskId(),dto.getCustomParams(),"",infos, dto.getWebhookInfo(), dto.getPipelineInfo().getAppName(),dto.getPipelineInfo().getProductCode(),dto.getPipelineInfo().getDomainCode());
        String branchName = infos.getBranchName();
        //2、存储构建请求基础信息
        CosmicBuildRecord record = commonUtil.create(dto, standardParamsDTO);
        CosmicBuildRecord history = cosmicBuildRecordDAO.findByOptions(dto.getRunId(), dto.getTaskId());
        if (history != null) {
            cosmicBuildRecordDAO.remove(dto.getRunId(), dto.getTaskId());
        }
        cosmicBuildRecordDAO.save(record);
        String template="cosmic-static-resource-pipeline";
        DataResult<String> result = buildKubefedAgentFeign.staticResourceBuild(dto.getRunId(), dto.getTaskId(), template, standardParamsDTO);
        log.info("请求星空旗舰版静态资源构建结果:" + result);
        if (result.getSuccess()) {
            return DataResultBuild.success(result.getData());
        } else {
            String log="构建服务异常，调用Build-agent服务异常，无法启动构建流水线！请云之家联系"+CommonOwner.BUILD_SERVER_OWNER.getName()+"排查分析处理！";
            buildAgentFeign.sendErrLog(dto.getRunId(),dto.getTaskId(),log);
            throw new RuntimeException("调用Build-agent服务异常，无法启动构建流水线！");
        }
    }

    @Override
    public DataResult<String> startBizAppCompile4UniteTest(AppCompileDTO appCompileDTO, String template) throws Exception {
        String runId = appCompileDTO.getRunId();
        String random = RandomUtil.randomString(5);
        if (StringUtils.isBlank(runId)) {
            runId = random + System.currentTimeMillis();
            appCompileDTO.setRunId(runId);
        }
        String taskId = appCompileDTO.getTaskId();
        if (StringUtils.isBlank(taskId)) {
            taskId = random + System.currentTimeMillis();
            appCompileDTO.setTaskId(taskId);
        }
        //构建镜像版本检查
        String hotfixVersion=appCompileDTO.getHotfixVersion();
        if(StringUtils.isNotBlank(hotfixVersion)){
            commonUtil.checkBuildImage(appCompileDTO.getRunId(),appCompileDTO.getTaskId(),"xkqj",hotfixVersion);
        }

        StandardParamsDTO standardParamsDTO = commonUtil.generate4UnitTest(appCompileDTO);

        //3、发送build-agent执行任务
        DataResult<String> result;
        result = buildKubefedAgentFeign.appCompile4UnitTest(appCompileDTO.getRunId(), appCompileDTO.getTaskId(), template, standardParamsDTO);
        log.info("当前请求调用任务结果:" + result);
        if (result.getSuccess()) {
            return DataResultBuild.success(result.getData());
        } else {
            String log="构建服务异常，请云之家联系"+CommonOwner.BUILD_SERVER_OWNER.getName()+"排查分析处理！";
            buildAgentFeign.sendErrLog(appCompileDTO.getRunId(),appCompileDTO.getTaskId(),log);
            throw new RuntimeException("调用Build-agent服务异常，无法启动构建流水线！");
        }
    }

    @Override
    public DataResult newAppCreateSmokeCloudContainer(String cloudName,String appName) {
        return buildAgentFeign.newAppCreateSmokeCloudContainer(cloudName,appName);
    }

    @Override
    public DataResult<Boolean> delete(String runName) {
        return buildKubefedAgentFeign.delete(runName);
    }

    @Override
    public void deleteAll() {
        buildKubefedAgentFeign.deleteAllPipelineRun();
    }
}
