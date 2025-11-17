package com.kingdee.build.agent.service.impl;

import com.kingdee.build.agent.config.WSocketClient;
import com.kingdee.build.agent.constant.BuildToolType;
import com.kingdee.build.agent.constant.CommonOwner;
import com.kingdee.build.agent.constant.ErrorCode;
import com.kingdee.build.agent.dto.DevopsCallbackDTO;
import com.kingdee.build.agent.feign.BuildServerFeign;
import com.kingdee.build.agent.service.LogService;
import com.kingdee.build.agent.util.*;
import io.fabric8.kubernetes.api.model.Container;
import io.fabric8.kubernetes.api.model.Pod;
import io.fabric8.kubernetes.api.model.PodSpec;
import io.fabric8.kubernetes.client.KubernetesClient;
import io.fabric8.kubernetes.client.dsl.LogWatch;
import io.fabric8.tekton.client.TektonClient;
import io.fabric8.tekton.pipeline.v1beta1.PipelineRun;
import io.fabric8.tekton.pipeline.v1beta1.PipelineRunStatus;
import io.fabric8.tekton.pipeline.v1beta1.PipelineSpec;
import io.fabric8.tekton.pipeline.v1beta1.TaskRun;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang.RandomStringUtils;
import org.apache.commons.lang.StringUtils;
import org.java_websocket.enums.ReadyState;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.*;
import java.net.URISyntaxException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
*@author 高伟
*@data  2021/12/14 16:43
*@description 日志服务
**/
@Service
@Log4j2
public class TektonLogServiceImpl implements LogService {

    @Resource
    private KubernetesClient kubernetesClient;
    @Resource
    private TektonClient tektonClient;
    @Value(value = "${pipeline.log-service.uri}")
    private String wsURI;

    @Value(value = "${build.testFilePath}")
    private String testFilePath;

    @Resource
    private BuildServerFeign buildServerFeign;


    @Override
    public String queryBuildLog(String namespace,String podName,String containerNam)throws Exception {
        Pod pod=kubernetesClient.pods().inNamespace(namespace).withName(podName).get();
        PodSpec podSpec=pod.getSpec();
        List<Container> list=podSpec.getContainers();

        for (Container ct:list){
            log.info(kubernetesClient.pods().inNamespace(namespace).withName(podName).inContainer(ct. getName()).tailingLines(1000).getLog());
        }
        return "success";
    }

    @Override
    @Async("asyncThreadPoolTaskExecutor")
    public void sendLogByWebSocket(String pipelineName,String pipelineRunName,String runId,String ws) throws Exception{
        Thread logWatchTask;
        PipelineRun pipelineRun=tektonClient.v1beta1().pipelineRuns().inNamespace("tekton-pipelines").withName(pipelineRunName).get();
        //循环5分钟，获取pipelineRun信息，如果不为空，跳出循环
//        for (int i = 0; i < 600; i++) {
//            pipelineRun=tektonClient.v1beta1().pipelineRuns().inNamespace("tekton-pipelines").withName(pipelineRunName).get();
//            if (pipelineRun!=null&&pipelineRun.getMetadata().getName()!=null) {
//                break;
//            }
//            try {
//                Thread.sleep(1000);
//            } catch (InterruptedException e) {
//                log.error("获取tekton pipelineRun异常！当前runId："+runId);
//                e.printStackTrace();
//            }
//        }
        WSocketClient client = new WSocketClient(ws);
        boolean readyState = client.connectBlocking(120, TimeUnit.SECONDS);
        if (!readyState) {
            log.error("连接接websocket异常,runId:{}",runId);
            return;
        }
        StringBuilder base = new StringBuilder();
        base.append("[").append(DateUtil.getTimePattern()).append("]")
                .append("[INFO").append("]")
                .toString();
        String start;
//        if(pipelineRun==null){
//            start=new StringBuilder().append(base.toString()).append(" <b>任务开始</b>\n")
//                    .append(base.toString()).append(" <b>采用多容器化分阶段的方式，启动容器需要一点时间，请耐心稍待一会儿才会有日志输出，请知悉!</b>\n")
//                    .append(base.toString()).append(" <b>因容器资源紧张，启动容器已超过最长10分钟的超时时间，请取消任务，稍等一会儿后重新触发，谢谢！").append(CommonOwner.BUILD_SERVER_OWNER.getName()).append("协助处理，谢谢！</b>")
//                    .append("<br/>\n")
//                    .toString();
//            log.error("获取tekton pipelineRun结果为空！当前runId："+runId);
//        }else {
        start = new StringBuilder().append(base.toString()).append(" <b>任务开始</b>\n")
                    .append(base.toString()).append(" <b>采用多容器化分阶段的方式，启动容器需要一点时间，请耐心稍待一会儿才会有日志输出，请知悉!</b>\n")
                    .append(base.toString()).append(" <b>启动容器默认设置了最长10分钟的超时时间，如果有异常，请云之家联系").append(CommonOwner.BUILD_SERVER_OWNER.getName()).append("协助处理，谢谢！</b>")
                    .append("<br/>\n")
                    .toString();

//
//        while (!client.getReadyState().equals(ReadyState.OPEN)) {
//        }
        client.send(start);
//        if(pipelineRun!=null){
        PipelineRunLogWatch logWatch = new PipelineRunLogWatch(kubernetesClient, tektonClient, pipelineRun, pipelineName, client, runId);
        logWatchTask = new Thread(logWatch);
        logWatchTask.start();
        logWatchTask.join();
//        }
        String end = new StringBuilder()
                .append("[").append(DateUtil.getTimePattern()).append("]")
                .append("[INFO").append("]")
                .append(" <b>任务结束</b>\n")
                .toString();
        if (client.isOpen()) {
            client.send(end);
            client.close();
        }
    }

    @Override
    @Async("asyncThreadPoolTaskExecutor")
    public void sendCustomLogByWebSocket(String taskRunName, String runId, String ws) throws Exception {
        Thread logWatchTask;
        TaskRun taskRun=tektonClient.v1beta1().taskRuns().inNamespace("tekton-pipelines").withName(taskRunName).get();
        WSocketClient client = new WSocketClient(ws);
        client.connect();
        StringBuilder base=new StringBuilder();
        base.append("[").append(DateUtil.getTimePattern()).append("]")
                .append("[INFO").append("]")
                .toString();
        String start=new StringBuilder().append(base.toString()).append(" <b>任务开始</b>\n")
                .append(base.toString()).append(" <b>当前任务采用多容器化分的方式，启动容器需要一点时间，请耐心稍待一会儿才会有日志输出，请知悉!</b>\n")
                .append(base.toString()).append(" <b>启动容器默认设置了最长5分钟的超时时间，如果有异常，请云之家联系").append(CommonOwner.BUILD_SERVER_OWNER.getName()).append("协助处理，谢谢！</b>")
                .append("<br/>\n")
                .toString();
        while (!client.getReadyState().equals(ReadyState.OPEN)) {
        }
        client.send(start);
        CustomScriptRunLogWatch logWatch=new CustomScriptRunLogWatch(kubernetesClient, tektonClient,taskRun,client,runId);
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
    }





    @Override
    public void sendErrLog(String runId,String taskId,String log) throws Exception{
        String uri=wsURI+"?runId="+runId+"&&taskId="+taskId;
        WSocketClient client = new WSocketClient(uri);
        client.connect();
        while (!client.getReadyState().equals(ReadyState.OPEN)) {
        }
        StringBuilder start=new StringBuilder();
        start.append(log).append("\n");
        client.send(start.toString());
        client.close();
    }


    @Override
    public void sendInfoLog(String runId, String taskId, String log) throws Exception {
        String uri=wsURI+"?runId="+runId+"&&taskId="+taskId;
        WSocketClient client = new WSocketClient(uri);
        client.connect();
        while (!client.getReadyState().equals(ReadyState.OPEN)) {
        }
        client.send(log);
        client.close();
    }

    public LogWatch getLogWatch(String namespace, String podName, String containerName) {
        return kubernetesClient
                .pods()
                .inNamespace(namespace)
                .withName(podName)
                .inContainer(containerName)
                .tailingLines(500)
                .watchLog();
    }


    @Override
    public void testLogService() throws URISyntaxException, IOException {
        String random = RandomStringUtils.randomAlphabetic(5);
        String runId = random + System.currentTimeMillis();
        String taskId = "log-test";
        String uri=wsURI+"?runId="+runId+"&&taskId="+taskId;
        WSocketClient client = new WSocketClient(uri);
        client.connect();
        //读取日志文件
        StringBuilder base=new StringBuilder();
        base.append("[").append(DateUtil.getTimePattern()).append("]")
                .append("[INFO").append("]")
                .toString();
        String start=new StringBuilder().append(base.toString()).append(" <b>任务开始</b>\n")
                .append(base.toString()).append(" <b>构建采用多容器化分阶段的方式，启动容器需要一点时间，请耐心稍待一会儿才会有日志输出，请知悉!</b>\n")
                .append(base.toString()).append(" <b>启动容器默认设置了最长5分钟的超时时间，如果有异常，请云之家联系").append(CommonOwner.BUILD_SERVER_OWNER.getName()).append("协助处理，谢谢！</b>\n")
                .append("<br/>\n")
                .toString();
        while (!client.getReadyState().equals(ReadyState.OPEN)) {
        }
        client.send(start);
        String log=FileUtils.readFileToString(new File(testFilePath), StandardCharsets.UTF_8);;
        BufferedReader br = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(log.getBytes(Charset.forName("utf8"))), Charset.forName("utf8")));
        String line;
        StringBuffer strbuf=new StringBuffer();
        while ( (line = br.readLine()) != null ) {
            if(!line.trim().equals("")){
                strbuf.append(line+"\r\n");
            }
        }
        client.send(strbuf.toString());
        String end=new StringBuilder()
                .append("[").append(DateUtil.getTimePattern()).append("]")
                .append("[INFO").append("]")
                .append(" <b>任务结束</b>\n")
                .toString();
        client.send(end);
        if(client.isOpen()){
            client.close();
        }
    }


    public static String fileToString(String path) throws IOException {
        return FileUtils.readFileToString(new File(path), StandardCharsets.UTF_8);
    }

    public static void main(String[] args)throws IOException {
        System.out.println(fileToString("D:\\micro-workspace\\gaowei\\build-service\\build-agent\\src\\main\\resources\\log\\log.txt"));
    }
}

