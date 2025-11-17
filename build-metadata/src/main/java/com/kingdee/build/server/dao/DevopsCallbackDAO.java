package com.kingdee.build.server.dao;


import com.kingdee.build.server.dto.CosmicBuildRecord;
import com.kingdee.build.server.dto.DevopsCallbackDTO;
import com.mongodb.client.result.DeleteResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author 高伟
 * @data 2022/4/1 19:49
 * @description
 **/
@Slf4j
@Component
public class DevopsCallbackDAO {

    /**
     * 设置集合名称
     */
    private static final String COLLECTION_NAME = "devops_callback_record";



    @Autowired
    private MongoTemplate mongoTemplate;


    public DevopsCallbackDTO save(DevopsCallbackDTO devopsCallbackDTO) {
        // 存储构建信息,如果文档信息已经存在就执行更新
        DevopsCallbackDTO record = mongoTemplate.save(devopsCallbackDTO, COLLECTION_NAME);
        // 输出存储结果
        return record;
    }



    public DevopsCallbackDTO findByOptions(String runId, String taskId) {
        Query query = new Query();
        query.addCriteria(Criteria.where("runId").is(runId)
                .and("taskId").is(taskId)
        );
        DevopsCallbackDTO dto = mongoTemplate.findOne(query, DevopsCallbackDTO.class);
        return dto;
    }


    public List<DevopsCallbackDTO> findLimitedList(){
        Query query = new Query();
        //一次性取10条，避免大量请求发送devops平台引发异常
        query.limit(10);
        return mongoTemplate.find(query,DevopsCallbackDTO.class);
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
}
