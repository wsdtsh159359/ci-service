package com.kingdee.custom.task.service.impl;

import com.google.common.base.Strings;
import com.kingdee.custom.task.config.WSocketClient;
import com.kingdee.custom.task.constant.CommonOwner;

import com.kingdee.custom.task.constant.K8sNameSpaceConstant;
import com.kingdee.custom.task.service.LogService;
import com.kingdee.custom.task.util.*;
import io.fabric8.kubernetes.api.model.*;
import io.fabric8.kubernetes.client.KubernetesClient;
import io.fabric8.kubernetes.client.dsl.LogWatch;
import io.fabric8.tekton.client.TektonClient;
import io.fabric8.tekton.pipeline.v1beta1.PipelineRun;
import io.fabric8.tekton.pipeline.v1beta1.TaskRun;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang.RandomStringUtils;
import org.java_websocket.enums.ReadyState;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.*;
import java.net.URISyntaxException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
*@author
*@data
*@description 日志服务
**/
@Service
@Log4j2
public class TektonLogServiceImpl implements LogService {

//    @Resource
//    private KubernetesClient kubernetesClient;
//    @Resource
//    private TektonClient tektonClient;

    @Value(value = "${pipeline.log-service.uri}")
    private String wsURI;

    @Value(value = "${build.testFilePath}")
    private String testFilePath;

    private static final String PIPELINE_TASK_LABEL_NAME1 = "tekton.dev/pipelineTask";
    private static final String PIPELINE_RUN_LABEL_NAME = "tekton.dev/pipelineRun";

    private static final String PIPELINE_TASK_LABEL_NAME = "tekton.dev/task";

    @Override
    @Async("asyncThreadPoolTaskExecutor")
    public void sendCustomLogByWebSocket(String pipelineRunName,String taskName, String runId, String ws,String nameSpace,TektonClient tektonClient,KubernetesClient kubernetesClient) throws Exception {
        PipelineRun pipelineRun=tektonClient.v1beta1().pipelineRuns().inNamespace(nameSpace).withName(pipelineRunName).get();
        String pipelineRunUid = pipelineRun.getMetadata().getUid();

        WSocketClient client = new WSocketClient(ws);
        boolean readyState = client.connectBlocking(120, TimeUnit.SECONDS);
        if (!readyState) {
            log.error("连接接websocket异常,runId:{}",runId);
            return;
        }
        StringBuilder base=new StringBuilder();
        base.append("[").append(DateUtil.getTimePattern()).append("]")
                .append("[INFO").append("]")
                .toString();
        String start=new StringBuilder().append(base.toString()).append(" <b>任务开始</b>\n")
                .append(base.toString()).append(" <b>当前任务采用多容器化分的方式，启动容器需要一点时间，请耐心稍待一会儿才会有日志输出，请知悉!</b>\n")
                .append(base.toString()).append(" <b>启动容器默认设置了最长5分钟的超时时间，如果有异常，请云之家联系").append(CommonOwner.BUILD_SERVER_OWNER.getName()).append("协助处理，谢谢！</b>")
                .append("<br/>\n")
                .toString();


        client.send(start);
        ListOptions lo = new ListOptions();
        String selector = String.format("%s=%s,%s=%s", PIPELINE_TASK_LABEL_NAME, taskName, PIPELINE_RUN_LABEL_NAME, pipelineRunName);
        lo.setLabelSelector(selector);
        for (int i = 0; i < 300; i++) {
            boolean taskComplete = false;
            List<TaskRun> taskRunList = tektonClient.v1beta1().taskRuns().inNamespace(K8sNameSpaceConstant.CUSTOM_SCRIPT_PIPELINES.getName()).list(lo).getItems();
            for (TaskRun tr : taskRunList) {
                if (Strings.isNullOrEmpty(tr.getMetadata().getNamespace())) {
                    tr.getMetadata().setNamespace(K8sNameSpaceConstant.CUSTOM_SCRIPT_PIPELINES.getName());
                }
                List<OwnerReference> ownerReferences = tr.getMetadata().getOwnerReferences();
                for (OwnerReference or : ownerReferences) {
                    if (or.getUid().equals(pipelineRunUid)) {
                        if(client.isOpen()){
                            TaskRunLogWatch logWatch = new TaskRunLogWatch(kubernetesClient, tektonClient, tr,client,runId);
                            Thread logWatchTask = new Thread(logWatch);
                            logWatchTask.start();
                            try {
                                logWatchTask.join();
                            } catch (InterruptedException exception) {
                            }
                            taskComplete = true;
                        }else{
                        }
                    }
                }
            }

            if (taskComplete) {
                break;
            }
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                // ignore
                e.printStackTrace();
            }
        }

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

    public LogWatch getLogWatch(String namespace, String podName, String containerName,KubernetesClient kubernetesClient) {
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

