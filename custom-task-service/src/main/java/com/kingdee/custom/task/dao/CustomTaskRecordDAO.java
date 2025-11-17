package com.kingdee.custom.task.dao;
import com.alibaba.cloud.commons.lang.StringUtils;
import com.kingdee.custom.task.dto.*;
import com.mongodb.client.result.DeleteResult;
import com.mongodb.client.result.UpdateResult;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.jetty.util.StringUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
public class CustomTaskRecordDAO {

    /**
     * 设置集合名称
     */
    private static final String COLLECTION_NAME = "custom_task_record";

    @Autowired
    private MongoTemplate mongoTemplate;

    /**
     * 保存记录
     * @param customTaskRecord
     * @return
     */
    public CustomTaskRecord save(CustomTaskRecord customTaskRecord) {
        // 存储任务信息,如果文档信息已经存在就执行更新
        CustomTaskRecord record = mongoTemplate.save(customTaskRecord, COLLECTION_NAME);
        // 输出存储结果
        return record;
    }


    /**
     * 删除记录
     *
     * @param runId
     * @param taskId
     * @return
     */
    public Object remove(String runId, String taskId) {
        Criteria criteria = new Criteria();
        criteria.and("runId").is(runId);
        criteria.and("taskId").is(taskId);
        Query query = new Query(criteria);
        // 执行删除查找到的匹配的全部文档信息
        DeleteResult result = mongoTemplate.remove(query, COLLECTION_NAME);
        // 输出结果信息
        String resultInfo = "成功删除 " + result.getDeletedCount() + " 条文档信息";
        log.info(resultInfo);
        return resultInfo;
    }

    /**
     * 查找记录
     * @param runId
     * @param taskId
     * @return
     */
    public CustomTaskRecord findByOptions(String runId, String taskId) {
        Query query = new Query();
        query.addCriteria(Criteria.where("runId").is(runId)
                .and("taskId").is(taskId)
        );
        CustomTaskRecord dto = mongoTemplate.findOne(query, CustomTaskRecord.class);
        return dto;
    }

    /**
     * 更新构建制品信息
     * @param runId
     * @param taskId
     * @param buildResultInfo
     * @return
     */
    public UpdateResult updateBuildArtifacts(String runId, String taskId, BuildResultInfo buildResultInfo) {
        Query query = new Query();
        query.addCriteria(Criteria.where("runId").is(runId)
                .and("taskId").is(taskId)
        );
        Update update = new Update();
        boolean hasUpdateFields = false;
        List<BuildArtifacts> artifactList = buildResultInfo.getArtifactList();
        if (artifactList != null) {
            update.set("buildResult.artifactList", buildResultInfo.getArtifactList());
            hasUpdateFields = true;
        }
        List<DetailListDTO> detailList = buildResultInfo.getDetailList();
        if (detailList != null) {
            update.set("buildResult.detailList", buildResultInfo.getDetailList());
            hasUpdateFields = true;
        }
        String logUrl = buildResultInfo.getLogUrl();
        if(StringUtils.isNotEmpty(logUrl)){
            update.set("buildResult.logUrl",logUrl);
            hasUpdateFields = true;
        }
        String resultUrl = buildResultInfo.getResultUrl();
        if(StringUtils.isNotEmpty(resultUrl)){
            update.set("buildResult.resultUrl",resultUrl);
            hasUpdateFields = true;
        }
        String reason = buildResultInfo.getReason();
        if(StringUtils.isNotEmpty(reason)){
            update.set("buildResult.reason",reason);
            hasUpdateFields = true;
        }
        if (!hasUpdateFields) {
            return null;
        }
        return mongoTemplate.upsert(query, update, COLLECTION_NAME);
    }

    /**
     * 任务取消更新state状态
     * @param runId
     * @param taskId
     * @param state
     * @return
     */
    public UpdateResult updateCancelBuildResult(String runId, String taskId, Integer state){
        Query query = new Query();
        query.addCriteria(Criteria.where("runId").is(runId)
                .and("taskId").is(taskId)
        );
        Update update = new Update();
        update.set("buildResult.state", state);
        return mongoTemplate.upsert(query, update, COLLECTION_NAME);
    }

    public UpdateResult updateBuildResult(String runId, String taskId, Integer state, BuildResultInfo buildResultInfo, long endTime, int seconds) {
        Query query = new Query();
        query.addCriteria(Criteria.where("runId").is(runId)
                .and("taskId").is(taskId)
        );
        Update update = new Update();
        update.set("buildProcess.endTime", endTime);
        update.set("buildProcess.buildTotalTime", seconds);
        update.set("buildResult.state", state);
        //update.set("buildResult.buildFailInfo.taskName", buildResultInfo.getTaskName());
        //update.set("buildResult.buildFailInfo.failType", buildResultInfo.getFailType());
        //update.set("buildResult.buildFailInfo.reason", buildResultInfo.getReason());
        update.set("buildResult.artifactsUrl", buildResultInfo.getArtifactoryUrl());
        update.set("buildResult.logUrl", buildResultInfo.getCurrentDayLogUrl());
        update.set("buildResult.codeSourceUrl", buildResultInfo.getCodeSourceUrl());
        update.set("buildResult.unittestSourceUrl", buildResultInfo.getUnittestSourceUrl());
        update.set("buildResult.commitId", buildResultInfo.getCommitId());
        return mongoTemplate.upsert(query, update, COLLECTION_NAME);
    }

    public UpdateResult updateTaskResultState(String runId, String taskId, Integer state) {
        Query query = new Query();
        query.addCriteria(Criteria.where("runId").is(runId)
                .and("taskId").is(taskId)
        );
        Update update = new Update();
        update.set("buildResult.state", state);
        return mongoTemplate.upsert(query, update, COLLECTION_NAME);
    }


    public UpdateResult updateBuildProcessInfo(String runId, String taskId, Integer state, BuildProcess buildProcess) {
        Query query = new Query();
        query.addCriteria(Criteria.where("runId").is(runId)
                .and("taskId").is(taskId)
        );
        Update update = new Update();
        update.set("buildResult.state", state);
        update.set("buildProcess.buildNum", buildProcess.getBuildNum());
        update.set("buildProcess.commitId", buildProcess.getCommitId());
        update.set("buildProcess.invokeType", buildProcess.getInvokeType());
        return mongoTemplate.upsert(query, update, COLLECTION_NAME);
    }

}
