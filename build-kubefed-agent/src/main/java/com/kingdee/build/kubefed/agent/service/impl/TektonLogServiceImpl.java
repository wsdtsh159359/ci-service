package com.kingdee.build.kubefed.agent.service.impl;


import com.kingdee.build.kubefed.agent.config.WSocketClient;
import com.kingdee.build.kubefed.agent.constant.CommonOwner;
import com.kingdee.build.kubefed.agent.service.LogService;
import com.kingdee.build.kubefed.agent.util.DateUtil;
import com.kingdee.build.kubefed.agent.util.PipelineRunLogWatch;
import io.fabric8.kubernetes.client.KubernetesClient;
import io.fabric8.tekton.client.TektonClient;
import io.fabric8.tekton.pipeline.v1beta1.PipelineRun;
import lombok.extern.log4j.Log4j2;
import org.java_websocket.enums.ReadyState;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;


/**
*@author 高伟
*@data  2021/12/14 16:43
*@description 日志服务
**/
@Service
@Log4j2
public class TektonLogServiceImpl implements LogService {



    @Override
    @Async("asyncThreadPoolTaskExecutor")
    public void sendLogByWebSocket(KubernetesClient kubernetesClient, TektonClient tektonClient,String pipelineName,String pipelineRunName,String runId,String wsURI) throws Exception{
        Thread logWatchTask;
        PipelineRun pipelineRun=tektonClient.v1beta1().pipelineRuns().inNamespace("tekton-pipelines").withName(pipelineRunName).get();
        //循环5分钟，获取pipelineRun信息，如果不为空，跳出循环
        for (int i = 0; i < 300; i++) {
            pipelineRun=tektonClient.v1beta1().pipelineRuns().inNamespace("tekton-pipelines").withName(pipelineRunName).get();
            if (pipelineRun!=null&&pipelineRun.getMetadata().getName()!=null) {
                break;
            }
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                log.error("获取tekton pipelineRun异常！当前runId："+runId);
                e.printStackTrace();
            }
        }
        if(pipelineRun==null){
            log.error("获取tekton pipelineRun结果为空！当前runId："+runId);
        }
        WSocketClient client = new WSocketClient(wsURI);
        boolean readyState = client.connectBlocking(120, TimeUnit.SECONDS);
        if (!readyState) {
            log.error("连接websocket异常,runId:{}",runId);
            return;
        }
        StringBuilder base=new StringBuilder();
        base.append("[").append(DateUtil.getTimePattern()).append("]")
                .append("[INFO").append("]")
                .toString();
        String start=new StringBuilder().append(base.toString()).append(" <b>任务开始</b>\n")
                .append(base.toString()).append(" <b>构建采用多容器化分阶段的方式，启动容器需要一点时间，请耐心稍待一会儿才会有日志输出，请知悉!</b>\n")
                .append(base.toString()).append(" <b>启动容器默认设置了最长5分钟的超时时间，如果有异常，请云之家联系").append(CommonOwner.BUILD_SERVER_OWNER.getName()).append("协助处理，谢谢！</b>")
                .append("<br/>\n")
                .toString();
//        while (!client.getReadyState().equals(ReadyState.OPEN)) {
//        }
        log.info("当前运行任务RunId："+runId);
        client.send(start);
        log.info("发送消息头："+runId);
        PipelineRunLogWatch logWatch = new PipelineRunLogWatch(kubernetesClient, tektonClient, pipelineRun,pipelineName,client,runId);
        log.info("发送消息体："+runId);
        logWatchTask = new Thread(logWatch);
        logWatchTask.start();
        logWatchTask.join();
        String end=new StringBuilder()
                .append("[").append(DateUtil.getTimePattern()).append("]")
                .append("[INFO").append("]")
                .append(" <b>任务结束</b>\n")
                .toString();
        if(client.isOpen()){
            client.send(end);
            client.close();
        }
        log.info("发送消息尾："+runId);
        tektonClient.close();
    }

    @Override
    public void sendBranchNameErrLog(String runId,String taskId,String log) throws Exception{
//        String uri=wsURI+"?runId="+runId+"&&taskId="+taskId;
//        WSocketClient client = new WSocketClient(uri);
//        client.connect();
//        while (!client.getReadyState().equals(ReadyState.OPEN)) {
//        }
//        StringBuilder start=new StringBuilder();
//        start.append(StrUtils.getLogErrorHead())
//                .append(log).append("\n");
//        client.send(start.toString());
//        client.close();
    }




}

