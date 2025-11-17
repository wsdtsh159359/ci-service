package com.kingdee.build.server.dao;


import com.kingdee.build.server.dto.*;
import com.kingdee.build.server.vo.RecordSummaryVO;
import com.mongodb.client.result.DeleteResult;
import com.mongodb.client.result.UpdateResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.*;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author 高伟
 * @data 2022/4/1 19:49
 * @description
 **/
@Slf4j
@Component
public class CosmicBuildRecordDAO {

    /**
     * 设置集合名称
     */
    private static final String COLLECTION_NAME = "cosmic_build_record";

    @Autowired
    private MongoTemplate mongoTemplate;

    public CosmicBuildRecord save(CosmicBuildRecord cosmicBuildRecord) {

        // 存储构建信息,如果文档信息已经存在就执行更新
        CosmicBuildRecord record = mongoTemplate.save(cosmicBuildRecord, COLLECTION_NAME);
        // 输出存储结果
        return record;
    }

    /**
     * 根据条件查询构建记录
     *
     * @param runId  流水线运行ID
     * @param taskId 任务ID
     * @return
     */
    public CosmicBuildRecord findByOptions(String runId, String taskId) {
        Query query = new Query();
        query.addCriteria(Criteria.where("pipelineParams.runId").is(runId)
                .and("pipelineParams.taskId").is(taskId)
        );
        CosmicBuildRecord dto = mongoTemplate.findOne(query, CosmicBuildRecord.class);
        return dto;
    }

    public List<RecordSummaryVO> queryGroupByAppName(String appName) {
        Criteria criteria = new Criteria();
        criteria.and("pipelineParams.appName").is(appName)
                .and("buildResult.state").is(3);
        MatchOperation matchOperation = Aggregation.match(criteria);
        ProjectionOperation projectionOperation = Aggregation.project("id", "pipelineParams", "buildProcess");
        GroupOperation groupOperation = Aggregation.group("pipelineParams.appName")
                .first("pipelineParams.appName").as("appName")
//                .first("buildResult.state").as("state")
                .count().as("totalNum")
                .avg("buildProcess.buildTotalTime").as("avg")
                .max("buildProcess.buildTotalTime").as("max")
                .min("buildProcess.buildTotalTime").as("min");
        AggregationResults<RecordSummaryVO> results = mongoTemplate.aggregate(Aggregation.newAggregation(
                CosmicBuildRecord.class, matchOperation, projectionOperation, groupOperation), RecordSummaryVO.class);
        return results.getMappedResults();
    }

    /**
     * 更新构建准备信息
     *
     * @param runId
     * @param taskId
     * @param state
     */
    public UpdateResult updatePrepareInfo(String runId, String taskId, Integer state, BuildPrepare buildPrepare) {
        Query query = new Query();
        query.addCriteria(Criteria.where("pipelineParams.runId").is(runId)
                .and("pipelineParams.taskId").is(taskId)
        );
        Update update = new Update();
        update.set("buildResult.state", state);
        update.set("buildProcess.buildName", buildPrepare.getBuildName());
        update.set("buildProcess.buildTemplateName", buildPrepare.getBuildTemplateName());
        return mongoTemplate.upsert(query, update, COLLECTION_NAME);
    }

    /**
     * 更新构建过程信息
     *
     * @param runId
     * @param taskId
     * @param state
     * @param buildProcess
     * @return
     */
    public UpdateResult updateBuildProcessInfo(String runId, String taskId, Integer state, BuildProcess buildProcess) {
        Query query = new Query();
        query.addCriteria(Criteria.where("pipelineParams.runId").is(runId)
                .and("pipelineParams.taskId").is(taskId)
        );
        Update update = new Update();
        update.set("buildResult.state", state);
        update.set("buildProcess.buildNum", buildProcess.getBuildNum());
        update.set("buildProcess.commitId", buildProcess.getCommitId());
        update.set("buildProcess.buildImage", buildProcess.getBuildImage());
        update.set("buildProcess.buildImageVersion", buildProcess.getBuildImageVersion());
        update.set("buildProcess.scriptUrl", buildProcess.getScriptUrl());
        update.set("buildProcess.scriptBranch", buildProcess.getScriptBranch());
        update.set("buildProcess.scriptcommitId", buildProcess.getScriptCommitId());
        update.set("buildProcess.invokeType", buildProcess.getInvokeType());
        return mongoTemplate.upsert(query, update, COLLECTION_NAME);
    }

    /**
     * 更新构建结果信息
     *
     * @param runId
     * @param taskId
     * @param state
     * @param buildResultInfo
     * @return
     */
    public UpdateResult updateBuildResult(String runId, String taskId, Integer state, BuildResultInfo buildResultInfo, long endTime, int seconds) {
        Query query = new Query();
        query.addCriteria(Criteria.where("pipelineParams.runId").is(runId)
                .and("pipelineParams.taskId").is(taskId)
        );
        Update update = new Update();
        update.set("buildResult.state", state);
        update.set("buildResult.buildFailInfo.taskName", buildResultInfo.getTaskName());
        update.set("buildResult.buildFailInfo.failType", buildResultInfo.getFailType());
        update.set("buildResult.buildFailInfo.reason", buildResultInfo.getReason());
        update.set("buildResult.artifactsUrl", buildResultInfo.getArtifactoryUrl());
        update.set("buildResult.logUrl", buildResultInfo.getCurrentDayLogUrl());
        update.set("buildProcess.endTime", endTime);
        update.set("buildProcess.buildTotalTime", seconds);
//        update.set("buildResult.artifactList", buildResultInfo.getArtifacts());
        update.set("buildResult.codeSourceUrl", buildResultInfo.getCodeSourceUrl());
        update.set("buildResult.unittestSourceUrl", buildResultInfo.getUnittestSourceUrl());
        update.set("webhookInfo.authorName", buildResultInfo.getAuthorName());
        update.set("webhookInfo.commitId", buildResultInfo.getCommitId());
        update.set("webhookInfo.commitDate", buildResultInfo.getCommitDate());
        update.set("webhookInfo.email", buildResultInfo.getEmail());
        return mongoTemplate.upsert(query, update, COLLECTION_NAME);
    }

    public UpdateResult updateCancelBuildResult(String runId, String taskId, Integer state){
        Query query = new Query();
        query.addCriteria(Criteria.where("pipelineParams.runId").is(runId)
                .and("pipelineParams.taskId").is(taskId)
        );
        Update update = new Update();
        update.set("buildResult.state", state);
        return mongoTemplate.upsert(query, update, COLLECTION_NAME);
    }

    /**
     * 更新构建制品信息
     * @param runId
     * @param taskId
     * @param buildArtifactsInfo
     * @return
     */
    public UpdateResult updateBuildArtifacts(String runId, String taskId, BuildArtifactsInfo buildArtifactsInfo){
        Query query = new Query();
        query.addCriteria(Criteria.where("pipelineParams.runId").is(runId)
                .and("pipelineParams.taskId").is(taskId)
        );
        Update update = new Update();
        update.set("buildResult.artifactList", buildArtifactsInfo.getArtifactList());
        return mongoTemplate.upsert(query, update, COLLECTION_NAME);
    }

    /**
     * 取消构建
     *
     * @param runId
     * @param taskId
     * @param state
     * @return
     */
    public UpdateResult cancelBuild(String runId, String taskId, Integer state) {
        Criteria criteria = new Criteria();
        criteria.and("pipelineParams.runId").is(runId);
        criteria.and("pipelineParams.taskId").is(taskId);
        Query query = new Query(criteria);
        Update update = new Update();
        update.set("buildResult.state", state);
        update.set("buildResult.artifactsUrl", "");
        update.set("buildResult.logUrl", "");
        update.set("buildResult.sourceUrl", "");
        return mongoTemplate.upsert(query, update, COLLECTION_NAME);
    }

    /**
     * 删除文档
     *
     * @param runId
     * @param taskId
     * @return
     */
    public Object remove(String runId, String taskId) {
        Criteria criteria = new Criteria();
        criteria.and("pipelineParams.runId").is(runId);
        criteria.and("pipelineParams.taskId").is(taskId);
        Query query = new Query(criteria);
        // 执行删除查找到的匹配的全部文档信息
        DeleteResult result = mongoTemplate.remove(query, COLLECTION_NAME);
        // 输出结果信息
        String resultInfo = "成功删除 " + result.getDeletedCount() + " 条文档信息";
        log.info(resultInfo);
        return resultInfo;
    }

}
