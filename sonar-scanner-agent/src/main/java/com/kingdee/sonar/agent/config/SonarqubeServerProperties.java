package com.kingdee.sonar.agent.config;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.Map;


/**
* @author 高伟
* @date  2020/12/21 14:23
* @descrption
*/
@Data
@EnableConfigurationProperties(SonarqubeServerProperties.class)
@ConfigurationProperties(prefix = "sonarqube")
@Configuration
public class SonarqubeServerProperties {

   @ApiModelProperty(value = "Sonarqube服务标识及地址")
   private Map<String,String> serverInfo;

   @ApiModelProperty(value = "Sonarqube登陆token")
   private Map<String,String> loginInfo;
}
