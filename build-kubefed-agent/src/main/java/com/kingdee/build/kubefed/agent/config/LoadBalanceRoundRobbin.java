package com.kingdee.build.kubefed.agent.config;


import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;

/**
 * 轮询算法，调度请求到多个K8S集群上
 * @author 高伟 工号47205
 * @date 2022/07/18
 */
@Component
public class LoadBalanceRoundRobbin {

    private Integer  index = 0;


    @Resource
    private K8sConnectionProperties k8sConnectionProperties;

    /**
     * 绝对均衡算法
     * @return
     */
    public String roundRobin(String context){
        String k8sContext;
        if(StringUtils.isBlank(context)){
            List<String> contexts= Arrays.asList(k8sConnectionProperties.getContexts().split(","));
            synchronized(index){
                if (index >= contexts.size()){
                    index = 0;
                }
                k8sContext= contexts.get(index);
                //轮询+1
                index ++;
            }
        }else{
            k8sContext= context;
        }

        return k8sContext;
    }

}
