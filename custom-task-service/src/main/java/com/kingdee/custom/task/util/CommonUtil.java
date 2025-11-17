package com.kingdee.custom.task.util;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONPath;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.kingdee.custom.task.dao.DevopsCallbackDAO;
import com.kingdee.custom.task.dto.AppTokenRequest;
import com.kingdee.custom.task.dto.BuildDevopsCallbackDTO;
import com.kingdee.custom.task.dto.DevopsCallbackDTO;
import com.kingdee.custom.task.util.httputil.CosmicHttpClientUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;


@Component
@Slf4j
public class CommonUtil {


    @Resource
    private DevopsCallbackDAO devopsCallbackDAO;

    @Value(value = "${devops.callback.apiUrl}")
    private String apiUrl;

    @Value(value = "${cosmic.appId}")
    private String appId;

    @Value(value = "${cosmic.user}")
    private String user;

    @Value(value = "${cosmic.accountId}")
    private String accountId;

    @Value(value = "${cosmic.appKey}")
    private String appKey;

    @Value(value = "${cosmic.appSecuret}")
    private String appSecuret;

    @Value(value = "${cosmic.tenantid}")
    private String tenantid;

    @Value(value = "${tekton.updateProcessUrl}")
    private String updateProcessUrl;

//    @Value(value = "${tekton.updateResultUrl}")
//    private String updateResultUrl;

    @Value(value = "${tekton.updateArtifactsUrl}")
    private String updateArtifactsUrl;



    /**
     * 请求调用devops平台PIPELINE回调接口
     */
    public void invokeBuildPipelineCallback(BuildDevopsCallbackDTO buildDevopsCallbackDTO) throws Exception {
        String body = new Gson().toJson(buildDevopsCallbackDTO, BuildDevopsCallbackDTO.class);
        AppTokenRequest appTokenRequest = new AppTokenRequest();
        appTokenRequest.setAppId(appId);
        appTokenRequest.setUser(user);
        appTokenRequest.setAccountId(accountId);
        appTokenRequest.setAppKey(appKey);
        log.info("开始发送回调请求:");
        log.info("请求数据:"+body);
        String result= CosmicHttpClientUtil.summaryPost(apiUrl, appTokenRequest, body);
        JsonObject jsonObject=new Gson().fromJson(result,JsonObject.class);
        DevopsCallbackDTO devopsCallbackDTO =new DevopsCallbackDTO();
        devopsCallbackDTO.setRunId(buildDevopsCallbackDTO.getRunId());
        devopsCallbackDTO.setTaskId(buildDevopsCallbackDTO.getTaskId());
        devopsCallbackDTO.setPid(buildDevopsCallbackDTO.getPid());
        if(jsonObject!=null){
            JsonElement jsonElement=jsonObject.get("success");
            if(jsonElement!=null){
                boolean status=jsonObject.get("success").getAsBoolean();
                if(!status){
                    //记录异常请求信息
                    devopsCallbackDAO.save(devopsCallbackDTO);
                }else{
                    DevopsCallbackDTO dto=devopsCallbackDAO.findByOptions(devopsCallbackDTO.getRunId(),devopsCallbackDTO.getTaskId());
                    if(dto!=null){
                        devopsCallbackDAO.remove(devopsCallbackDTO.getRunId(),devopsCallbackDTO.getTaskId());
                    }
                }
            }else{
                devopsCallbackDAO.save(devopsCallbackDTO);
            }
        }else{
            devopsCallbackDAO.save(devopsCallbackDTO);
        }
        log.info("回调请求结果:"+result);
    }

    public void invokePipelineCallback(DevopsCallbackDTO devopsCallbackDTO) throws Exception {
        String body = new Gson().toJson(devopsCallbackDTO, DevopsCallbackDTO.class);
        AppTokenRequest appTokenRequest = new AppTokenRequest();
        appTokenRequest.setAppId(appId);
        appTokenRequest.setUser(user);
        appTokenRequest.setAccountId(accountId);
        appTokenRequest.setAppKey(appKey);
        log.info("开始发送回调请求:");
        log.info("请求数据:"+body);
        String result= CosmicHttpClientUtil.summaryPost(apiUrl, appTokenRequest, body);
        JsonObject jsonObject=new Gson().fromJson(result,JsonObject.class);
        if(jsonObject!=null){
            JsonElement jsonElement=jsonObject.get("success");
            if(jsonElement!=null){
                boolean status=jsonObject.get("success").getAsBoolean();
                if(!status){
                    //记录异常请求信息
                    devopsCallbackDAO.save(devopsCallbackDTO);
                }else{
                    DevopsCallbackDTO dto=devopsCallbackDAO.findByOptions(devopsCallbackDTO.getRunId(),devopsCallbackDTO.getTaskId());
                    if(dto!=null){
                        devopsCallbackDAO.remove(devopsCallbackDTO.getRunId(),devopsCallbackDTO.getTaskId());
                    }
                }
            }else{
                devopsCallbackDAO.save(devopsCallbackDTO);
            }
        }else{
            devopsCallbackDAO.save(devopsCallbackDTO);
        }
        log.info("回调请求结果:"+result);

    }
}
