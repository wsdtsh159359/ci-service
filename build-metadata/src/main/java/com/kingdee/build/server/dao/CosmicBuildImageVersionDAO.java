package com.kingdee.build.server.dao;


import com.kingdee.build.server.dto.CosmicBuildImageVersion;
import com.mongodb.client.result.UpdateResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;

/**
*@author 高伟
*@data  2022/4/1 19:49
*@description
**/
@Component
public class CosmicBuildImageVersionDAO {

    /** 设置集合名称 */
    private static final String COLLECTION_NAME = "cosmic_build_image_version";

    @Autowired
    private MongoTemplate mongoTemplate;

    public CosmicBuildImageVersion save(CosmicBuildImageVersion cosmicBuildImageVersion) {

        // 存储用户信息,如果文档信息已经存在就执行更新
        CosmicBuildImageVersion imageVersion = mongoTemplate.save(cosmicBuildImageVersion, COLLECTION_NAME);
        // 输出存储结果
        return imageVersion;
    }

    /**
     * 根据领域名称查询构建镜像版本
     * @param domainName 领域名称
     * @param featureName 特性名称
     * @return
     */
    public CosmicBuildImageVersion  findByDomainAndBranch(String domainName,String featureName) {
        Criteria criteria = new Criteria();
        criteria.and("domainName").is(domainName);
        criteria.and("featureName").is(featureName);
        Query query = new Query(criteria);
        CosmicBuildImageVersion dto=mongoTemplate.findOne(query, CosmicBuildImageVersion.class);
        return dto;
    }

    /**
     * 更新依赖镜像版本
     * @param cosmicBuildImageVersion
     * @return
     */
    public UpdateResult updateBuildImageVersion(CosmicBuildImageVersion cosmicBuildImageVersion){
        Criteria criteria = new Criteria();
        criteria.and("domainName").is(cosmicBuildImageVersion.getDomainName());
        criteria.and("featureName").is(cosmicBuildImageVersion.getFeatureName());
        Query query = new Query(criteria);
        Update update = new Update();
        update.set("buildImageVersion", cosmicBuildImageVersion.getBuildImageVersion());
        return mongoTemplate.upsert(query, update, COLLECTION_NAME);
    }



}
