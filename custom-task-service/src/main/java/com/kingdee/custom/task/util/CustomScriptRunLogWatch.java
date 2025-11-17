package com.kingdee.custom.task.util;

import com.google.common.collect.Sets;
import com.kingdee.custom.task.config.WSocketClient;
import com.kingdee.custom.task.config.WebTermOutputStream;
import com.kingdee.custom.task.constant.CommonOwner;
import com.kingdee.custom.task.constant.K8sNameSpaceConstant;
import io.fabric8.knative.internal.pkg.apis.Condition;
import io.fabric8.kubernetes.api.model.*;
import io.fabric8.kubernetes.client.KubernetesClient;
import io.fabric8.kubernetes.client.dsl.LogWatch;
import io.fabric8.kubernetes.client.dsl.PodResource;
import io.fabric8.kubernetes.client.dsl.PrettyLoggable;
import io.fabric8.tekton.client.TektonClient;
import io.fabric8.tekton.pipeline.v1beta1.TaskRun;
import org.apache.commons.lang.StringUtils;

import java.io.*;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Stream;


public class CustomScriptRunLogWatch implements Runnable{

    private static final Logger LOGGER = Logger.getLogger(CustomScriptRunLogWatch.class.getName());

    private static final String TASK_RUN_LABEL_NAME = "tekton.dev/taskRun";


    private TaskRun taskRun;

    private KubernetesClient kubernetesClient;
    private TektonClient tektonClient;

    private Exception exception;
    private WSocketClient client;
    private String runId;


    public CustomScriptRunLogWatch(KubernetesClient kubernetesClient, TektonClient tektonClient, TaskRun taskRun, WSocketClient client, String runId) {
        this.kubernetesClient = kubernetesClient;
        this.tektonClient = tektonClient;
        this.taskRun = taskRun;
        this.client =client;
        this.runId = runId;
    }

    /**
     * @return the exception if the task run failed to succeed
     */
    public Exception getException() {
        return exception;
    }

    @Override
    public void run() {
        HashSet<String> runningPhases = Sets.newHashSet("Running", "Succeeded", "Failed");
        String ns = taskRun.getMetadata().getNamespace();
        ListOptions lo = new ListOptions();
        String selector = String.format("%s=%s", TASK_RUN_LABEL_NAME, taskRun.getMetadata().getName());
        lo.setLabelSelector(selector);
        List<Pod> pods = null;
        for (int i = 0; i < 60; i++) {
            pods = kubernetesClient.pods().inNamespace(ns).list(lo).getItems();
            if (pods.size() > 0) {
                break;
            }
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        Pod taskRunPod = null;
        String podName = "";
        for (Pod pod : pods) {
            List<OwnerReference> ownerReferences = pod.getMetadata().getOwnerReferences();
            if (ownerReferences != null && ownerReferences.size() > 0) {
                for (OwnerReference or : ownerReferences) {
                    String orKind = or.getKind();
                    String orName = or.getName();
                    if (orKind.toLowerCase().equals(TektonResourceType.taskrun.toString())
                            && orName.equals(taskRun.getMetadata().getName())){
                        podName = pod.getMetadata().getName();
                        taskRunPod = pod;
                    }
                }
            }
        }

//        final String selectedPodName = podName;
        if (!podName.isEmpty() && taskRunPod != null){
            Predicate<Pod> succeededState = i -> (runningPhases.contains(i.getStatus().getPhase()));
            PodResource pr = kubernetesClient.pods().inNamespace(ns).withName(podName);
            try {
                pr.waitUntilCondition(succeededState,5, TimeUnit.MINUTES);
            } catch ( Exception e) {
                LOGGER.warning("Interrupted Exception Occurred");
                String podException=new StringBuilder().append("<b>----------").append("容器(pod)启动异常:5分钟内未启动成功,请先重试一下，如果还有问题就请云之家联系").append(CommonOwner.BUILD_SERVER_OWNER.getName()).append("协助处理！").append("----------</b>\n").append("<br><br>").toString();
                logErrorMessage(String.format(podException));
                this.client.close();
            }
            List<String> taskRunContainerNames = new ArrayList<String>();
            for (Container c : taskRunPod.getSpec().getContainers()) {
                    taskRunContainerNames.add(c.getName());
            }
            String stepName="";
                String containnerStart=new StringBuilder()
                        .append(StrUtils.getLogHead()).append("  <b>----------").append(stepName).append("脚本任务执行开始").append("----------</b>")
                        .toString();
                logContainerStartMessage(containnerStart);
            Predicate<Pod> containerRunning = i -> {
                    PodStatus podStatus=i.getStatus();
                    if(podStatus!=null){
                        if("Running".equalsIgnoreCase(podStatus.getPhase())){
                            return true;
                        }
                    }
                    return false;
            };

            try {
                pr.waitUntilCondition(containerRunning,5,TimeUnit.MINUTES);
            } catch ( Exception e) {
                LOGGER.warning("Interrupted Exception Occurred");
                String containerException=new StringBuilder().append("<b>----------").append("容器(container)运行超时，请云之家联系").append(CommonOwner.BUILD_SERVER_OWNER.getName()).append("协助处理！").append("----------</b>\n").append("<br><br>").toString();
                logErrorMessage(String.format(containerException));
                this.client.close();
            }
            kubernetesClient.pods().inNamespace(K8sNameSpaceConstant.CUSTOM_SCRIPT_PIPELINES.getName()).withName(podName).tailingLines(10).watchLog(new WebTermOutputStream(this.client));
//                pr.watchLog(new WebTermOutputStream(this.client));
//                sendContainerLog(true,pr.inContainer(containerName).getLog());
        } else {
            String message=new StringBuilder().append("**********************************\n")
                    .append("服务异常，请云之家联系")
                    .append(CommonOwner.BUILD_SERVER_OWNER.getName())
                    .append("**********************************\n")
                    .toString();
            logErrorMessage(message);

//            taskRun = tektonClient.v1beta1().taskRuns().inNamespace(ns).withName(taskRun.getMetadata().getName()).get();
//            logTaskRunFailure(taskRun);
        }
    }

    private void sendContainerLog(boolean success,String log){
        try {
            if(this.client.isOpen()){
                BufferedReader br = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(log.getBytes(Charset.forName("utf8"))), Charset.forName("utf8")));
                String line;
                StringBuffer strbuf=new StringBuffer();
                while ( (line = br.readLine()) != null ) {
                    if(!line.trim().equals("")){
                        line=success?StrUtils.getLogHead()+line:StrUtils.getLogErrorHead()+line;
                        strbuf.append(line+"\r\n");
                    }
                }
                client.send(strbuf.toString());
            }
        }catch (Exception e){
            e.printStackTrace();
        }

    }






    private String getStageName(String podName) {
        String stageName="";
        if (podName.contains("fetch-code")){
            stageName="【【代码拉取】】";
        }else if(podName.contains("package")){
            stageName="【【编译打包】】";
        }
        return stageName;
    }

    /**
     * Lets log any failures in the task run
     *
     * @param taskRun the task run to log
     */
    protected void logTaskRunFailure(TaskRun taskRun) {
        String name = taskRun.getMetadata().getName();
        if (taskRun.getStatus() != null) {
            List<Condition> conditions = taskRun.getStatus().getConditions();
            if (conditions == null || conditions.size() == 0) {
                logMessage("[云容器构建] TaskRun " + name + " has no status conditions");
                return;
            }

            for (Condition condition : conditions) {
                logMessage("[云容器构建] TaskRun " + name + " " + condition.getType() + "/" + condition.getReason() + ": " + condition.getMessage());
            }
        } else {
            logMessage("[云容器构建] TaskRun " + name + " has no status");
        }
    }

    /**
     * Lets check if the pod completed successfully otherwise log a failure message
     *
     * @param pod the pod to log
     */
    protected void logPodFailures(Pod pod) {
        String ns = pod.getMetadata().getNamespace();
        String podName = pod.getMetadata().getName();
        PodStatus status = pod.getStatus();
        String phase = status.getPhase();
        String message = "Pod " + ns + "/" + podName + " Status: " + phase;
        logMessage("[云容器构建] " + message);


        if (!phase.equals("Succeeded")) {
            exception = new Exception(message);
        }
    }

    protected void logErrorMessage(String text) {
        try {
//            this.consoleLogger.write((text + "\n").getBytes(StandardCharsets.UTF_8));
            String line=new StringBuilder().append(StrUtils.getLogErrorHead()).append(text).append("\n").toString();
            this.client.send(line);
        } catch (Exception e) {
            LOGGER.warning("failed to log to console: " + e);
        }
    }

    protected void logMessage(String text) {
        try {
            if(this.client.isOpen()) {
                String line = new StringBuilder().append(StrUtils.getLogHead()).append(text).append("\n").toString();
                this.client.send(line);
            }
        } catch (Exception e) {
            LOGGER.warning("failed to log to console: " + e);
        }
    }


    protected void logContainerStartMessage(String text) {
        try {
            if(this.client.isOpen()) {
                String line = new StringBuilder().append(text).append("\n").toString();
                this.client.send(line);
            }
        } catch (Exception e) {
            LOGGER.warning("failed to log to console: " + e);
        }
    }


    protected void logSuccessMessage(String text) {
        try {
            if(this.client.isOpen()) {
                String line = new StringBuilder().append(StrUtils.getLogSuccessHead()).append(text).append("\n").toString();
                this.client.send(line);
            }
        } catch (Exception e) {
            LOGGER.warning("failed to log to console: " + e);
        }
    }


}
