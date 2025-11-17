package com.kingdee.build.server.service.impl;

import com.kingdee.build.server.constant.CommonOwner;
import com.kingdee.build.server.constant.TektonPipelineName;
import com.kingdee.build.server.dao.CosmicBuildRecordDAO;
import com.kingdee.build.server.dto.CosmicBuildRecord;
import com.kingdee.build.server.dto.DepositoryInfos;
import com.kingdee.build.server.dto.DevopsStartParamsDTO;
import com.kingdee.build.server.dto.StandardParamsDTO;
import com.kingdee.build.server.feign.BuildAgentFeign;
import com.kingdee.build.server.service.JdyBuildService;
import com.kingdee.build.server.util.CommonUtil;
import com.kingdee.build.server.vo.DataResult;
import com.kingdee.build.server.vo.DataResultBuild;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
@Slf4j
public class JdyBuildServiceImpl implements JdyBuildService {


    @Resource
    private CosmicBuildRecordDAO cosmicBuildRecordDAO;

    @Resource
    private CommonUtil commonUtil;

    @Resource
    private BuildAgentFeign buildAgentFeign;

    @Override
    public DataResult<String> appBuild(DevopsStartParamsDTO devopsStartParamsDTO) throws Exception{
        DepositoryInfos infos = devopsStartParamsDTO.getDepositoryInfos().get(0);
        StandardParamsDTO standardParamsDTO = commonUtil.jdyGenerate(devopsStartParamsDTO.getCustomParams(),"",infos, devopsStartParamsDTO.getWebhookInfo(), devopsStartParamsDTO.getPipelineInfo().getAppName(),devopsStartParamsDTO.getPipelineInfo().getProductCode());
        CosmicBuildRecord record = commonUtil.create(devopsStartParamsDTO, standardParamsDTO);
        CosmicBuildRecord history = cosmicBuildRecordDAO.findByOptions(devopsStartParamsDTO.getRunId(), devopsStartParamsDTO.getTaskId());
        if (history != null) {
            cosmicBuildRecordDAO.remove(devopsStartParamsDTO.getRunId(), devopsStartParamsDTO.getTaskId());
        }
        cosmicBuildRecordDAO.save(record);
        String template= TektonPipelineName.JDY_MVN_BUILD.getName();
        DataResult<String> result = buildAgentFeign.jdyAppBuild(devopsStartParamsDTO.getRunId(), devopsStartParamsDTO.getTaskId(), template, standardParamsDTO);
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
    public DataResult<String> oldAppBuild(DevopsStartParamsDTO devopsStartParamsDTO) throws Exception{
        DepositoryInfos infos = devopsStartParamsDTO.getDepositoryInfos().get(0);
        StandardParamsDTO standardParamsDTO = commonUtil.jdyGenerate(devopsStartParamsDTO.getCustomParams(),"",infos, devopsStartParamsDTO.getWebhookInfo(), devopsStartParamsDTO.getPipelineInfo().getAppName(),devopsStartParamsDTO.getPipelineInfo().getProductCode());
        CosmicBuildRecord record = commonUtil.create(devopsStartParamsDTO, standardParamsDTO);
        CosmicBuildRecord history = cosmicBuildRecordDAO.findByOptions(devopsStartParamsDTO.getRunId(), devopsStartParamsDTO.getTaskId());
        if (history != null) {
            cosmicBuildRecordDAO.remove(devopsStartParamsDTO.getRunId(), devopsStartParamsDTO.getTaskId());
        }
        cosmicBuildRecordDAO.save(record);
        String template= TektonPipelineName.JDY_OLD_APP_MVN_BUILD.getName();
        DataResult<String> result = buildAgentFeign.jdyAppBuild(devopsStartParamsDTO.getRunId(), devopsStartParamsDTO.getTaskId(), template, standardParamsDTO);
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
    public DataResult<String> frontBuild(DevopsStartParamsDTO devopsStartParamsDTO) throws Exception{
        DepositoryInfos infos = devopsStartParamsDTO.getDepositoryInfos().get(0);
        StandardParamsDTO standardParamsDTO = commonUtil.jdyGenerate(devopsStartParamsDTO.getCustomParams(),"",infos, devopsStartParamsDTO.getWebhookInfo(), devopsStartParamsDTO.getPipelineInfo().getAppName(),devopsStartParamsDTO.getPipelineInfo().getProductCode());
        CosmicBuildRecord record = commonUtil.create(devopsStartParamsDTO, standardParamsDTO);
        CosmicBuildRecord history = cosmicBuildRecordDAO.findByOptions(devopsStartParamsDTO.getRunId(), devopsStartParamsDTO.getTaskId());
        if (history != null) {
            cosmicBuildRecordDAO.remove(devopsStartParamsDTO.getRunId(), devopsStartParamsDTO.getTaskId());
        }
        cosmicBuildRecordDAO.save(record);
        String template= TektonPipelineName.JDY_FRONT_BUILD.getName();
        DataResult<String> result = buildAgentFeign.jdyFrontBuild(devopsStartParamsDTO.getRunId(), devopsStartParamsDTO.getTaskId(), template, standardParamsDTO);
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
