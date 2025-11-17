package com.kingdee.build.server.dto;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.Serializable;

/**
 * @Author: chris_min
 * @Date: 2021/9/17 15:36
 */
@Data
@Component
public class AppTokenRequest implements Serializable {
    @Value("${cosmic.appId}")
    private String appId;
    @Value("${cosmic.appSecuret}")
    private String appSecuret;

    @Value("${cosmic.accountId}")
    private String accountId;
    @Value("${cosmic.user}")
    private String user;
    @Value("${cosmic.appKey}")
    private String appKey;

    private String language = "zh_CN";
}
