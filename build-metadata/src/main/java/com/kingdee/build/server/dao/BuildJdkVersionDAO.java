package com.kingdee.build.server.dao;


import com.kingdee.build.server.dto.BuildJdkVersion;
import com.mongodb.client.result.UpdateResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;

/**
*@author
*@data  2024/11/25 19:49
*@description
**/
@Component
public class BuildJdkVersionDAO {

    /** 设置集合名称 */
    private static final String COLLECTION_NAME = "build_jdk_version";

    @Autowired
    private MongoTemplate mongoTemplate;

    public BuildJdkVersion save(BuildJdkVersion buildJdkVersion) {

        // 存储用户信息,如果文档信息已经存在就执行更新
        BuildJdkVersion jdkVersion = mongoTemplate.save(buildJdkVersion, COLLECTION_NAME);
        // 输出存储结果
        return jdkVersion;
    }

    /**
     * 根据领域名称查询构建镜像版本
     * @param domainName 领域名称
     * @return
     */
    public BuildJdkVersion  findByDomain(String domainName) {
        Criteria criteria = new Criteria();
        criteria.and("domainName").is(domainName);
        Query query = new Query(criteria);
        BuildJdkVersion dto=mongoTemplate.findOne(query, BuildJdkVersion.class);
        return dto;
    }

    /**
     * 更新jdk版本
     * @param buildJdkVersion
     * @return
     */
    public UpdateResult updateBuildJdkVersion(BuildJdkVersion buildJdkVersion){
        Criteria criteria = new Criteria();
        criteria.and("domainName").is(buildJdkVersion.getDomainName());
        Query query = new Query(criteria);
        Update update = new Update();
        update.set("jdkVersionConf", buildJdkVersion.getJdkVersionConf());
        return mongoTemplate.upsert(query, update, COLLECTION_NAME);
    }



}
