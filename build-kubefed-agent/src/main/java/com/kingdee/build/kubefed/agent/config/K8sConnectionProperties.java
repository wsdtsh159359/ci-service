package com.kingdee.build.kubefed.agent.config;


import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Data
@EnableConfigurationProperties(K8sConnectionProperties.class)
@ConfigurationProperties(prefix = "k8s.connect")
@Configuration
public class K8sConnectionProperties {


    /**
     * 是否启用测试K8S集群调试功能
     */
    private Boolean openTest=false;

    /**
     * K8S上下文集合，以逗号隔开
     */
    private String contexts;

    /**
     * K8S集群配置
     */
    private Map<String,K8sConnection> config;
}
