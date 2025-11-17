package com.kingdee.build.server.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.kingdee.build.server.constant.CommonOwner;
import com.kingdee.build.server.constant.TektonPipelineName;
import com.kingdee.build.server.dao.CosmicBuildRecordDAO;
import com.kingdee.build.server.dto.*;
import com.kingdee.build.server.feign.BuildAgentFeign;
import com.kingdee.build.server.feign.BuildKubefedAgentFeign;
import com.kingdee.build.server.service.CosmicStandardBuildService;
import com.kingdee.build.server.util.CommonUtil;
import com.kingdee.build.server.util.DateUtil;
import com.kingdee.build.server.vo.DataResult;
import com.kingdee.build.server.vo.DataResultBuild;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.RandomStringUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

import java.util.*;


/**
 * @author 高伟
 * @data 2022/4/7 16:37
 * @description
 **/
@Service
@Slf4j
public class CosmicStandardBuildServiceImpl implements CosmicStandardBuildService {

    @Resource
    private CosmicBuildRecordDAO cosmicBuildRecordDAO;

    @Resource
    private CommonUtil commonUtil;


    @Resource
    private BuildAgentFeign buildAgentFeign;
    @Resource
    private BuildKubefedAgentFeign buildKubefedAgentFeign;





    @Override
    public DataResult<String> startBosAppBuild(DevopsStartParamsDTO dto) {
        DevopsStartParamsDTO devopsStartParamsDTO=commonUtil.paramsCheck(dto);
        DepositoryInfos infos = devopsStartParamsDTO.getDepositoryInfos().get(0);
        StandardParamsDTO standardParamsDTO = commonUtil.generate(dto.getRunId() ,dto.getTaskId(),devopsStartParamsDTO.getCustomParams(),"",infos, devopsStartParamsDTO.getWebhookInfo(), devopsStartParamsDTO.getPipelineInfo().getAppName(),devopsStartParamsDTO.getPipelineInfo().getProductCode(),devopsStartParamsDTO.getPipelineInfo().getDomainCode());
        String targetBranch = commonUtil.getTargetBranch(dto);
        Map<String, Object> addProperties = standardParamsDTO.getAddProperties();
        if (addProperties == null) {
            addProperties = new HashMap<String, Object>();
        }
        addProperties.put("targetBranch", targetBranch);
        standardParamsDTO.setAddProperties(addProperties);
        String branchName = infos.getBranchName();
        //只有构建输出制品包的才检查分支名称，编译的不检查,先屏蔽掉不检查
//        if("build".equalsIgnoreCase(dto.getCustomParams().get("buildType").toString())){
//            if("bos-trd".equalsIgnoreCase(dto.getPipelineInfo().getAppName())){
//                bosTrdBranchNameCheck(devopsStartParamsDTO.getRunId(), devopsStartParamsDTO.getTaskId(), branchName);
//            }else {
//                branchNameCheck(devopsStartParamsDTO.getRunId(), devopsStartParamsDTO.getTaskId(), branchName);
//            }
//        }
        //2、存储构建请求基础信息
        CosmicBuildRecord record = commonUtil.create(devopsStartParamsDTO, standardParamsDTO);
        CosmicBuildRecord history = cosmicBuildRecordDAO.findByOptions(devopsStartParamsDTO.getRunId(), devopsStartParamsDTO.getTaskId());
        if (history != null) {
            cosmicBuildRecordDAO.remove(devopsStartParamsDTO.getRunId(), devopsStartParamsDTO.getTaskId());
        }
        cosmicBuildRecordDAO.save(record);
        //3、发送build-agent执行任务
        String appName=dto.getPipelineInfo().getAppName();
        String template=commonUtil.getTemplateName(appName);
        DataResult<String> result = buildAgentFeign.bosAppBuild(devopsStartParamsDTO.getRunId(), devopsStartParamsDTO.getTaskId(), template, standardParamsDTO);
        log.info("当前请求调用任务结果:" + result);
        if (result.getSuccess()) {
            return DataResultBuild.success(result.getData());
        } else {
            String log="构建服务异常，调用Build-agent服务异常，无法启动构建流水线！请云之家联系"+ CommonOwner.BUILD_SERVER_OWNER.getName() +"排查分析处理！";
            buildAgentFeign.sendErrLog(devopsStartParamsDTO.getRunId(),devopsStartParamsDTO.getTaskId(),log);
            throw new RuntimeException("调用Build-agent服务异常，无法启动构建流水线！");
        }
    }


    @Override
    public DataResult<String> startStaticResourceBuild(DevopsStartParamsDTO dto) {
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
        DataResult<String> result = buildAgentFeign.staticResourceBuild(dto.getRunId(), dto.getTaskId(), template, standardParamsDTO);
        log.info("当前请求调用任务结果:" + result);
        if (result.getSuccess()) {
            return DataResultBuild.success(result.getData());
        } else {
            String log="构建服务异常，调用Build-agent服务异常，无法启动构建流水线！请云之家联系"+CommonOwner.BUILD_SERVER_OWNER.getName()+"排查分析处理！";
            buildAgentFeign.sendErrLog(dto.getRunId(),dto.getTaskId(),log);
            throw new RuntimeException("调用Build-agent服务异常，无法启动构建流水线！");
        }
    }

    @Override
    public DataResult<String> startBosClientBuild(DevopsStartParamsDTO dto) {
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
        String template="cosmic-front-pipeline";
        if("ncp".equalsIgnoreCase(standardParamsDTO.getAppName())){
            template="cosmic-ncp-pipeline";
        }
        DataResult<String> result = buildAgentFeign.bosClientBuild(dto.getRunId(), dto.getTaskId(), template, standardParamsDTO);
        log.info("当前请求调用任务结果:" + result);
        if (result.getSuccess()) {
            return DataResultBuild.success(result.getData());
        } else {
            String log="构建服务异常，调用Build-agent服务异常，无法启动构建流水线！请云之家联系"+CommonOwner.BUILD_SERVER_OWNER.getName()+"排查分析处理！";
            buildAgentFeign.sendErrLog(dto.getRunId(),dto.getTaskId(),log);
            throw new RuntimeException("调用Build-agent服务异常，无法启动构建流水线！");
        }
    }

    @Override
    public DataResult<String> startBizAppBuild(DevopsStartParamsDTO dto,String template,boolean isJdk17Compile) {
        DevopsStartParamsDTO devopsStartParamsDTO=commonUtil.paramsCheck(dto);
        //构建镜像版本检查
        String hotfixVersion=null;
        DepositoryInfos infos = devopsStartParamsDTO.getDepositoryInfos().get(0);
        String branchName = infos.getBranchName();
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
        StandardParamsDTO standardParamsDTO = commonUtil.generate(dto.getRunId(),dto.getTaskId(),devopsStartParamsDTO.getCustomParams(), hotfixVersion,infos, devopsStartParamsDTO.getWebhookInfo(), devopsStartParamsDTO.getPipelineInfo().getAppName(),devopsStartParamsDTO.getPipelineInfo().getProductCode(),devopsStartParamsDTO.getPipelineInfo().getDomainCode());
//        branchNameCheck(devopsStartParamsDTO.getRunId(),devopsStartParamsDTO.getTaskId(),branchName);
        standardParamsDTO=commonUtil.setTargetBranchParam(standardParamsDTO,dto);
        if (isJdk17Compile) {
            standardParamsDTO.setUpdateResultUrl(commonUtil.getUpdateJdk17CompileResultUrl());
        }
        String appName = devopsStartParamsDTO.getPipelineInfo().getAppName();
        if (appName != null && appName.equals("biz-bos-ext")) {
            standardParamsDTO.setCloudName(appName.split("-", 2)[0]);
            standardParamsDTO.setAppName(appName.split("-", 2)[1]);
        }
        //2、存储构建请求基础信息
        CosmicBuildRecord record = commonUtil.create(devopsStartParamsDTO, standardParamsDTO);
        CosmicBuildRecord history = cosmicBuildRecordDAO.findByOptions(devopsStartParamsDTO.getRunId(), devopsStartParamsDTO.getTaskId());
        if (history != null) {
            cosmicBuildRecordDAO.remove(devopsStartParamsDTO.getRunId(), devopsStartParamsDTO.getTaskId());
        }
        cosmicBuildRecordDAO.save(record);
        //3、发送build-agent执行任务

        DataResult<String> result = buildAgentFeign.startBizAppBuild(devopsStartParamsDTO.getRunId(), devopsStartParamsDTO.getTaskId(), template, standardParamsDTO);
        log.info("当前请求调用任务结果:" + result);
        if (result.getSuccess()) {
            return DataResultBuild.success(result.getData());
        } else {
            String log="构建服务异常，请云之家联系"+CommonOwner.BUILD_SERVER_OWNER.getName()+"排查分析处理！";
            buildAgentFeign.sendErrLog(devopsStartParamsDTO.getRunId(),devopsStartParamsDTO.getTaskId(),log);
            throw new RuntimeException("调用Build-agent服务异常，无法启动构建流水线！");
        }
    }

    @Override
    public DataResult<String> startRmCustomControlBuild(DevopsStartParamsDTO dto) {
        DevopsStartParamsDTO devopsStartParamsDTO=commonUtil.paramsCheck(dto);
        DepositoryInfos infos = devopsStartParamsDTO.getDepositoryInfos().get(0);
        String branchName = infos.getBranchName();
        StandardParamsDTO standardParamsDTO = commonUtil.generate(dto.getRunId(),dto.getTaskId(),devopsStartParamsDTO.getCustomParams(), null,infos, devopsStartParamsDTO.getWebhookInfo(), devopsStartParamsDTO.getPipelineInfo().getAppName(),devopsStartParamsDTO.getPipelineInfo().getProductCode(),devopsStartParamsDTO.getPipelineInfo().getDomainCode());
        CosmicBuildRecord record = commonUtil.create(devopsStartParamsDTO, standardParamsDTO);
        CosmicBuildRecord history = cosmicBuildRecordDAO.findByOptions(devopsStartParamsDTO.getRunId(), devopsStartParamsDTO.getTaskId());
        if (history != null) {
            cosmicBuildRecordDAO.remove(devopsStartParamsDTO.getRunId(), devopsStartParamsDTO.getTaskId());
        }
        cosmicBuildRecordDAO.save(record);
        String template = TektonPipelineName.DMP_RM_BUILD.getName();
        DataResult<String> result = buildAgentFeign.rmCustomControlBuild(devopsStartParamsDTO.getRunId(), devopsStartParamsDTO.getTaskId(), template, standardParamsDTO);
        log.info("当前请求agent调用任务结果:" + result);
        if (result.getSuccess()) {
            return DataResultBuild.success(result.getData());
        } else {
            String log="构建服务异常，请云之家联系"+CommonOwner.BUILD_SERVER_OWNER.getName()+"排查分析处理！";
            buildAgentFeign.sendErrLog(devopsStartParamsDTO.getRunId(),devopsStartParamsDTO.getTaskId(),log);
            throw new RuntimeException("调用Build-agent服务异常，无法启动构建流水线！");
        }
    }

    @Override
    public DataResult<String> startBizBdBdExtAppBuild(DevopsStartParamsDTO devopsStartParamsDTO,String template,boolean isJdk17Compile) {
        String runId = devopsStartParamsDTO.getRunId();
        String random = RandomStringUtils.randomAlphabetic(5);
        if (StringUtils.isBlank(runId)) {
            runId = random + System.currentTimeMillis();
            devopsStartParamsDTO.setRunId(runId);
        }
        String taskId = devopsStartParamsDTO.getTaskId();
        if (StringUtils.isBlank(taskId)) {
            taskId = random + System.currentTimeMillis();
            devopsStartParamsDTO.setTaskId(taskId);
        }
        List<DepositoryInfos> list = devopsStartParamsDTO.getDepositoryInfos();
        if (list == null || list.size() == 0) {
            throw new RuntimeException("当前源码仓库信息为空，请仔细检查源码仓库配置信息！");
        }
//        TaskParams taskParams = devopsStartParamsDTO.getCustomParams();
        String hotfixVersion=null;
        DepositoryInfos infos = list.get(0);
        String branchName = infos.getBranchName();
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
        }

        StandardParamsDTO standardParamsDTO = commonUtil.generate(devopsStartParamsDTO.getRunId(), devopsStartParamsDTO.getTaskId(),devopsStartParamsDTO.getCustomParams(),hotfixVersion, infos, devopsStartParamsDTO.getWebhookInfo(), devopsStartParamsDTO.getPipelineInfo().getAppName(),devopsStartParamsDTO.getPipelineInfo().getProductCode(),devopsStartParamsDTO.getPipelineInfo().getDomainCode());
//        branchNameCheck(runId,taskId,branchName);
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
        DataResult<String> result = buildAgentFeign.startBizAppBuild(devopsStartParamsDTO.getRunId(), devopsStartParamsDTO.getTaskId(), template, standardParamsDTO);
        log.info("当前请求调用任务结果:" + result);
        if (result.getSuccess()) {
            return DataResultBuild.success(result.getData());
        } else {
            throw new RuntimeException("调用Build-agent服务异常，无法启动构建流水线！");
        }
    }

    @Override
    public DataResult<String> startBizBosExtAppBuild(DevopsStartParamsDTO devopsStartParamsDTO) {
        List<DepositoryInfos> list = devopsStartParamsDTO.getDepositoryInfos();
        if (list == null || list.size() == 0) {
            throw new RuntimeException("当前源码仓库信息为空，请仔细检查源码仓库配置信息！");
        }
        DepositoryInfos infos = list.get(0);
        BizBosExtParamsDTO standardParamsDTO = bizBosExtGenerate(infos.getBranchName(), devopsStartParamsDTO.getCustomParams(), devopsStartParamsDTO);
        String branchName = infos.getBranchName();
        //1.分支命名检查，目前规则是只构建feature_sit、patch、release及hotfix分支
//        bizBosExtbranchNameCheck(branchName);
        //2、存储构建请求基础信息
        CosmicBuildRecord record = createBizBosExtRecord(devopsStartParamsDTO, standardParamsDTO);
        CosmicBuildRecord history = cosmicBuildRecordDAO.findByOptions(devopsStartParamsDTO.getRunId(), devopsStartParamsDTO.getTaskId());
        if (history != null) {
            cosmicBuildRecordDAO.remove(devopsStartParamsDTO.getRunId(), devopsStartParamsDTO.getTaskId());
        }
        cosmicBuildRecordDAO.save(record);
        //3、发送build-agent执行任务
        DataResult<String> result = buildAgentFeign.standardBizBosExtAppBuild(devopsStartParamsDTO.getRunId(), devopsStartParamsDTO.getTaskId(), standardParamsDTO);
        if (result.getSuccess()) {
            return DataResultBuild.success(result.getData());
        } else {
            throw new RuntimeException("调用Build-agent服务异常，无法启动构建流水线！");
        }
    }

    @Override
    public DataResult cancelBizAppBuildProcess(CancelPipelineDto cancelPipelineDto) throws Exception {
        log.info("开始取消业务应用进程");
        String runId=cancelPipelineDto.getRunId();
        String taskId=cancelPipelineDto.getTaskId();
        CosmicBuildRecord record = cosmicBuildRecordDAO.findByOptions(runId, taskId);
        DataResult dr;
        if (record == null) {
            throw new RuntimeException("查询不到构建流水线信息，无法取消!");
        } else {
            Integer state = 5;
            String runName = record.getBuildProcess().getBuildName();
            Integer currentState = record.getBuildResult().getState();
            //运行中的任务
            if (runName != null&& (currentState==1||currentState==2)) {
                //发送取消请求，删除tekton pipeline流水线
                CancelBuildDto dto=new CancelBuildDto();
                dto.setRunId(runId);
                dto.setTaskId(taskId);
                dto.setRunName(runName);
                dto.setAppName(record.getPipelineParams().getAppName());
                dto.setBranch(record.getPipelineParams().getDepositoryInfos().get(0).getBranchName());
                dto.setBuildNum(record.getBuildProcess().getBuildNum());
                dto.setSendLog(true);
                String productCode=record.getPipelineParams().getProductCode();
                //TODO 以产品编码区分，后续要全部调整
                if(!StringUtils.isBlank(productCode)&&"XKQJB".equalsIgnoreCase(productCode)){
                    dr=buildKubefedAgentFeign.cancelBizAppBuildProcess(dto);
                }else{
                    dr= buildAgentFeign.cancelBizAppBuildProcess(dto);
                }
                cosmicBuildRecordDAO.updateCancelBuildResult(runId, taskId, state);
//                try {
//                    commonUtil.sendMsg(state, buildResultInfo);
//                }catch (UnsupportedEncodingException e){
//                    throw  new RuntimeException("调用云之家消息接口异常");
//                }

            }else{
                dr=DataResultBuild.fail("当前任务状态不属于准备或者运行中，无法取消！");
            }
        }
        return dr;
    }

    private String getFromMap(String key,Map<String,Object> map){
        Object obj=map.get(key);
        if(obj!=null){
            String str=map.get(key).toString();
        }else{
            throw new RuntimeException("pipeline传参有问题，请仔细检查！");
        }
        return null;
    }

    @Override
    public DataResult<PipelineDetailsDTO> queryBuildJobDetails(String runId, String taskId) {
        CosmicBuildRecord record = cosmicBuildRecordDAO.findByOptions(runId, taskId);
        if (record == null) {
            throw new RuntimeException("查询不到构建流水线任务信息!");
        } else {
            PipelineDetailsDTO dto = new PipelineDetailsDTO();
            dto.setResult(record.getBuildResult().getState());
            dto.setRunId(record.getPipelineParams().getRunId());
            dto.setTaskId(record.getPipelineParams().getTaskId());
            dto.setLogUrl(record.getBuildResult().getLogUrl());
            dto.setCommonParams(create(record));
            return DataResultBuild.success(dto);
        }
    }


    private CommonParams create(CosmicBuildRecord record) {
        CommonParams commonParams = new CommonParams();
        SourceInfo sourceInfo = new SourceInfo();
        sourceInfo.setImage("172.17.54.12:1180/devops/build:" + record.getBuildProcess().getBuildImageVersion());
        sourceInfo.setBuildNum(record.getBuildProcess().getBuildNum());
        sourceInfo.setUnittestSourceUrl(record.getBuildResult().getUnittestSourceUrl());
        sourceInfo.setCodeSourceUrl(record.getBuildResult().getCodeSourceUrl());
        sourceInfo.setBranch(record.getPipelineParams().getDepositoryInfos().get(0).getBranchName());
        String version = new StringBuilder().append(record.getPipelineParams().getAppName())
                .append(".")
                .append(record.getPipelineParams().getDepositoryInfos().get(0).getBranchName())
                .append(".")
                .append(record.getBuildProcess().getBuildNum())
                .toString();
        sourceInfo.setVersion(version);
        commonParams.setSourceInfo(sourceInfo);
        List<DepositoryInfos> list=record.getPipelineParams().getDepositoryInfos();
        List<CallBackDepositoryInfos> callList=new ArrayList<>();
        for(DepositoryInfos info:list){
            CallBackDepositoryInfos callInfo=new  CallBackDepositoryInfos();
            callInfo.setBranchName(info.getBranchName());
            callInfo.setUrl(info.getUrl());
            callInfo.setCommitId(record.getBuildProcess().getCommitId());
            callList.add(callInfo);
        }
        commonParams.setDepositoryInfos(callList);
        commonParams.setArtifactList(record.getBuildResult().getArtifactList());
        return commonParams;
    }

    public static void main(String[] args) {
        List<String> list=new ArrayList<>();
        list.add("a");
        list.clear();
        list.add("a");

        System.out.println(list.toString());
    }

    private BizBosExtParamsDTO bizBosExtGenerate(String branchName, Map<String,Object> taskParams, DevopsStartParamsDTO devopsStartParamsDTO) {
        BizBosExtParamsDTO dto = new BizBosExtParamsDTO();
        dto.setInvokeType(devopsStartParamsDTO.getInvokeType());
        dto.setBranchName(branchName);
        dto.setDomainName(devopsStartParamsDTO.getPipelineInfo().getDomainCode());
        dto.setCloudName("biz-bos-ext");
        List<DepositoryInfos> depositoryInfos = devopsStartParamsDTO.getDepositoryInfos();
        if(depositoryInfos!=null&&depositoryInfos.size()>0){
            depositoryInfos.clear();
            DepositoryInfos ai=new DepositoryInfos();
            ai.setUrl("http://gitlab.kingdee.com/biz-bos-ext/ai.git");
            ai.setBranchName(branchName);
            depositoryInfos.add(ai);
            DepositoryInfos imsc=new DepositoryInfos();
            imsc.setUrl("http://gitlab.kingdee.com/biz-bos-ext/imsc.git");
            imsc.setBranchName(branchName);
            depositoryInfos.add(imsc);
            DepositoryInfos bd=new DepositoryInfos();
            bd.setUrl("http://gitlab.kingdee.com/biz-bos-ext/bd.git");
            bd.setBranchName(branchName);
            depositoryInfos.add(bd);
            DepositoryInfos bsc=new DepositoryInfos();
            bsc.setUrl("http://gitlab.kingdee.com/biz-bos-ext/bsc.git");
            bsc.setBranchName(branchName);
            depositoryInfos.add(bsc);
            DepositoryInfos data=new DepositoryInfos();
            data.setUrl("http://gitlab.kingdee.com/biz-bos-ext/data.git");
            data.setBranchName(branchName);
            depositoryInfos.add(data);
            DepositoryInfos drp=new DepositoryInfos();
            drp.setUrl("http://gitlab.kingdee.com/biz-bos-ext/drp.git");
            drp.setBranchName(branchName);
            depositoryInfos.add(drp);
            DepositoryInfos fi=new DepositoryInfos();
            fi.setUrl("http://gitlab.kingdee.com/biz-bos-ext/fi.git");
            fi.setBranchName(branchName);
            depositoryInfos.add(fi);
            DepositoryInfos hr=new DepositoryInfos();
            hr.setUrl("http://gitlab.kingdee.com/biz-bos-ext/hr.git");
            hr.setBranchName(branchName);
            depositoryInfos.add(hr);
            DepositoryInfos imc=new DepositoryInfos();
            imc.setUrl("http://gitlab.kingdee.com/biz-bos-ext/imc.git");
            imc.setBranchName(branchName);
            depositoryInfos.add(imc);
            DepositoryInfos macc=new DepositoryInfos();
            macc.setUrl("http://gitlab.kingdee.com/biz-bos-ext/macc.git");
            macc.setBranchName(branchName);
            depositoryInfos.add(macc);
            DepositoryInfos mmc=new DepositoryInfos();
            mmc.setUrl("http://gitlab.kingdee.com/biz-bos-ext/mmc.git");
            mmc.setBranchName(branchName);
            depositoryInfos.add(mmc);
            DepositoryInfos occ=new DepositoryInfos();
            occ.setUrl("http://gitlab.kingdee.com/biz-bos-ext/occ.git");
            occ.setBranchName(branchName);
            depositoryInfos.add(occ);
            DepositoryInfos scm=new DepositoryInfos();
            scm.setUrl("http://gitlab.kingdee.com/biz-bos-ext/scm.git");
            scm.setBranchName(branchName);
            depositoryInfos.add(scm);
            DepositoryInfos scmc=new DepositoryInfos();
            scmc.setUrl("http://gitlab.kingdee.com/biz-bos-ext/scmc.git");
            scmc.setBranchName(branchName);
            depositoryInfos.add(scmc);
            DepositoryInfos ssc=new DepositoryInfos();
            ssc.setUrl("http://gitlab.kingdee.com/biz-bos-ext/ssc.git");
            ssc.setBranchName(branchName);
            depositoryInfos.add(ssc);
            DepositoryInfos taxc=new DepositoryInfos();
            taxc.setUrl("http://gitlab.kingdee.com/biz-bos-ext/taxc.git");
            taxc.setBranchName(branchName);
            depositoryInfos.add(taxc);
            DepositoryInfos tmc=new DepositoryInfos();
            tmc.setUrl("http://gitlab.kingdee.com/biz-bos-ext/tmc.git");
            tmc.setBranchName(branchName);
            depositoryInfos.add(tmc);
        }
        List<String> appNames = new ArrayList<>();
        List<String> scmUrls = new ArrayList<>();
        for (DepositoryInfos info : depositoryInfos) {
            String appName = getAppName(info.getUrl());
            appNames.add(appName);
            String scmUrl = info.getUrl();
            scmUrls.add(scmUrl);
        }
        dto.setScmUrls(scmUrls);
        dto.setAppName(appNames);
        dto.setHotfixVersion(taskParams.get("hotfixVersion").toString());
        CosmicBuildArtifactsOptions options = new CosmicBuildArtifactsOptions();
        options.setPackageType(taskParams.get("packageType").toString());
        options.setIncludeUnittest(Boolean.parseBoolean(taskParams.get("includeUnittest").toString()));
        options.setIncludeDemo(Boolean.parseBoolean(taskParams.get("includeDemo").toString()));
        options.setWebappScope(taskParams.get("webappScope").toString());
        dto.setCosmicBuildArtifactsOptions(options);
        dto.setTriggerName(devopsStartParamsDTO.getWebhookInfo().getTriggerName());
        dto.setPhone(devopsStartParamsDTO.getWebhookInfo().getPhone());
        return dto;
    }

    private String getAppName(String url) {
        String[] app = url.split("/");
        String appName = app[app.length - 1];
        return appName.replace(".git", "").trim();
    }








    /**
     * 分支名称规范检查
     *
     * @param branchName
     */
    private void branchNameCheck(String runId,String taskId,String branchName) {
        boolean allow = branchName.startsWith("task_")||branchName.startsWith("feature_")||branchName.startsWith("cherry") || branchName.equalsIgnoreCase("develop")||branchName.equalsIgnoreCase("patch") || branchName.equalsIgnoreCase("release") || branchName.startsWith("hotfix")||branchName.startsWith("stable");
        if (!allow) {
            String logMsg="分支名称不符合规范，只允许task_,feature_开头 、cherry(苍穹平台)、patch、release、hotfix_,stable_开头等命名分支构建！当前分支名称:"+branchName;
            buildAgentFeign.sendErrLog(runId,taskId,logMsg);
            throw  new RuntimeException("分支名称不符合规范，只允许feature_开头 、cherry(苍穹平台)、patch、release、hotfix_,stable_开头等命名分支构建！当前分支名称:"+"branchNam");
        }
    }


    private void bosTrdBranchNameCheck(String runId,String taskId,String branchName){
        boolean allow = branchName.equalsIgnoreCase("feature")|| branchName.equalsIgnoreCase("feature_dev")|| branchName.equalsIgnoreCase("feature_sit")||branchName.equalsIgnoreCase("patch") || branchName.equalsIgnoreCase("release")||branchName.startsWith("stable");
        if (!allow) {
            String logMsg="分支名称不符合规范，平台三方包只允许feature、feature_dev、feature_sit、patch、release、stable命名分支构建！当前分支名称:"+branchName;
            buildAgentFeign.sendErrLog(runId,taskId,logMsg);
            throw  new RuntimeException("分支名称不符合规范，平台三方包只允许feature、feature_dev、feature_sit、patch、release、stable命名分支构建！当前分支名称:"+"branchNam");
        }
    }

    /**
     * 分支名称规范检查
     *
     * @param branchName
     */
    private void bizBosExtbranchNameCheck(String branchName) {
        boolean allow = branchName.equalsIgnoreCase("feature_sit") || branchName.equalsIgnoreCase("patch") || branchName.equalsIgnoreCase("release") || branchName.startsWith("hotfix")||branchName.startsWith("stable");
        if (!allow) {
            throw new RuntimeException("biz-bos-ext公共应用分支名称不符合规范，只允许feature_sit 、patch、release、hotfix、stable分支构建！");
        }
    }



    /**
     * 创建构建记录对象
     *
     * @param dto
     * @param sdto
     * @return
     */
    private CosmicBuildRecord createBizBosExtRecord(DevopsStartParamsDTO dto, BizBosExtParamsDTO sdto) {
        CosmicBuildRecord record = new CosmicBuildRecord();
        PipelineParams params = new PipelineParams();
        params.setRunId(dto.getRunId());
        params.setTaskId(dto.getTaskId());
        params.setPid(dto.getPid());
        params.setAppName(dto.getPipelineInfo().getAppName());
        params.setProductName(dto.getPipelineInfo().getProductName());
//        params.setProductCode(dto.getPipelineInfo().getProductCode());
//        params.setProjectName(dto.getPipelineInfo().getProjectName());
        params.setProjectCode(dto.getPipelineInfo().getProjectCode());
        params.setDomainCode(dto.getPipelineInfo().getDomainCode());
        params.setAppBranchType(dto.getPipelineInfo().getAppBranchType());
        params.setDepositoryInfos(dto.getDepositoryInfos());
        record.setPipelineParams(params);
        TaskParams taskParams = new TaskParams();
        taskParams.setPackageType(sdto.getCosmicBuildArtifactsOptions().getPackageType());
        taskParams.setIncludeUnittest(sdto.getCosmicBuildArtifactsOptions().getIncludeUnittest());
        taskParams.setIncludeDemo(sdto.getCosmicBuildArtifactsOptions().getIncludeDemo());
        taskParams.setWebappScope(sdto.getCosmicBuildArtifactsOptions().getWebappScope());
        taskParams.setDomainName(sdto.getDomainName());
        taskParams.setHotfixVersion(sdto.getHotfixVersion());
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

    @Override
    public DataResult<String> startBizTrdAppBuild(DevopsStartParamsDTO dto) {
        DevopsStartParamsDTO devopsStartParamsDTO=commonUtil.paramsCheck(dto);
        //构建镜像版本检查
        String hotfixVersion=null;
        DepositoryInfos infos = devopsStartParamsDTO.getDepositoryInfos().get(0);
        StandardParamsDTO standardParamsDTO = commonUtil.generate(dto.getRunId(),dto.getTaskId(),devopsStartParamsDTO.getCustomParams(), hotfixVersion,infos, devopsStartParamsDTO.getWebhookInfo(), devopsStartParamsDTO.getPipelineInfo().getAppName(),devopsStartParamsDTO.getPipelineInfo().getProductCode(),devopsStartParamsDTO.getPipelineInfo().getDomainCode());
        //2、存储构建请求基础信息
        CosmicBuildRecord record = commonUtil.create(devopsStartParamsDTO, standardParamsDTO);
        CosmicBuildRecord history = cosmicBuildRecordDAO.findByOptions(devopsStartParamsDTO.getRunId(), devopsStartParamsDTO.getTaskId());
        if (history != null) {
            cosmicBuildRecordDAO.remove(devopsStartParamsDTO.getRunId(), devopsStartParamsDTO.getTaskId());
        }
        cosmicBuildRecordDAO.save(record);
        //3、发送build-agent执行任务
        String template = TektonPipelineName.BIZ_TRD_BUILD.getName();
        DataResult<String> result = buildAgentFeign.startBizAppBuild(devopsStartParamsDTO.getRunId(), devopsStartParamsDTO.getTaskId(), template, standardParamsDTO);
        log.info("当前请求调用任务结果:" + result);
        if (result.getSuccess()) {
            return DataResultBuild.success(result.getData());
        } else {
            String log="构建服务异常，请云之家联系"+CommonOwner.BUILD_SERVER_OWNER.getName()+"排查分析处理！";
            buildAgentFeign.sendErrLog(devopsStartParamsDTO.getRunId(),devopsStartParamsDTO.getTaskId(),log);
            throw new RuntimeException("调用Build-agent服务异常，无法启动构建流水线！");
        }
    }

    @Override
    public DataResult<String> startBosAppCompile(DevopsStartParamsDTO dto) {
        DevopsStartParamsDTO devopsStartParamsDTO=commonUtil.paramsCheck(dto);
        DepositoryInfos infos = devopsStartParamsDTO.getDepositoryInfos().get(0);
        StandardParamsDTO standardParamsDTO = commonUtil.generate(dto.getRunId() ,dto.getTaskId(),devopsStartParamsDTO.getCustomParams(),"",infos, devopsStartParamsDTO.getWebhookInfo(), devopsStartParamsDTO.getPipelineInfo().getAppName(),devopsStartParamsDTO.getPipelineInfo().getProductCode(),devopsStartParamsDTO.getPipelineInfo().getDomainCode());
        String targetBranch = commonUtil.getTargetBranch(dto);
        Map<String, Object> addProperties = standardParamsDTO.getAddProperties();
        if (addProperties == null) {
            addProperties = new HashMap<String, Object>();
        }
        addProperties.put("targetBranch", targetBranch);
        standardParamsDTO.setAddProperties(addProperties);
        standardParamsDTO.setUpdateResultUrl(commonUtil.getUpdateJdk17CompileResultUrl());
        CosmicBuildRecord record = commonUtil.create(devopsStartParamsDTO, standardParamsDTO);
        CosmicBuildRecord history = cosmicBuildRecordDAO.findByOptions(devopsStartParamsDTO.getRunId(), devopsStartParamsDTO.getTaskId());
        if (history != null) {
            cosmicBuildRecordDAO.remove(devopsStartParamsDTO.getRunId(), devopsStartParamsDTO.getTaskId());
        }
        cosmicBuildRecordDAO.save(record);
        //3、发送build-agent执行任务
        String template=TektonPipelineName.BOS_MVN_COMPILE.getName();
        String appName=dto.getPipelineInfo().getAppName();
        if (!StringUtils.isBlank(appName)) {
            if (appName.contains("olap") || appName.contains("kdec")) {
                template = TektonPipelineName.BOS_GRADLE_COMPILE.getName();
            } else if (appName.equalsIgnoreCase("trans-tc") || appName.equalsIgnoreCase("bos-glossary")) {
                //北研应用
                template = TektonPipelineName.BOS_GRADLE_COMPILE.getName();
            }
        }
        DataResult<String> result = buildAgentFeign.bosAppBuild(devopsStartParamsDTO.getRunId(), devopsStartParamsDTO.getTaskId(), template, standardParamsDTO);
        log.info("当前请求调用任务结果:" + result);
        if (result.getSuccess()) {
            return DataResultBuild.success(result.getData());
        } else {
            String log="构建服务异常，调用Build-agent服务异常，无法启动构建流水线！请云之家联系"+ CommonOwner.BUILD_SERVER_OWNER.getName() +"排查分析处理！";
            buildAgentFeign.sendErrLog(devopsStartParamsDTO.getRunId(),devopsStartParamsDTO.getTaskId(),log);
            throw new RuntimeException("调用Build-agent服务异常，无法启动构建流水线！");
        }
    }


}
