package com.kingdee.custom.task.util;

import com.google.common.base.Strings;
import com.kingdee.custom.task.config.WSocketClient;
import io.fabric8.kubernetes.api.model.ListOptions;
import io.fabric8.kubernetes.api.model.OwnerReference;
import io.fabric8.kubernetes.client.KubernetesClient;
import io.fabric8.tekton.client.TektonClient;
import io.fabric8.tekton.pipeline.v1beta1.Pipeline;
import io.fabric8.tekton.pipeline.v1beta1.PipelineRun;
import io.fabric8.tekton.pipeline.v1beta1.PipelineTask;
import io.fabric8.tekton.pipeline.v1beta1.TaskRun;

import java.util.List;
import java.util.logging.Logger;

/**
*@author 高伟
*@data  2022/9/9 9:18
*@description
**/
public class PipelineRunLogWatch implements Runnable{

    private static final Logger LOGGER = Logger.getLogger(PipelineRunLogWatch.class.getName());

    private static final String PIPELINE_TASK_LABEL_NAME = "tekton.dev/pipelineTask";
    private static final String PIPELINE_RUN_LABEL_NAME = "tekton.dev/pipelineRun";

    private final PipelineRun pipelineRun;

    private KubernetesClient kubernetesClient;
    private TektonClient tektonClient;
    private Exception exception;
    private String pipelineName;
    private WSocketClient client;
    private String runId;



    //ConcurrentHashMap<String, TaskRun> taskRunsOnWatch = new ConcurrentHashMap<String, TaskRun>();
    //ConcurrentHashMap<String, Boolean> taskRunsWatchDone = new ConcurrentHashMap<String, Boolean>();



    public PipelineRunLogWatch(KubernetesClient kubernetesClient, TektonClient tektonClient, PipelineRun pipelineRun,String pipelineName,WSocketClient client,String runId) {
        this.kubernetesClient = kubernetesClient;
        this.tektonClient = tektonClient;
        this.pipelineRun = pipelineRun;
        this.pipelineName = pipelineName;
        this.client = client;
        this.runId = runId;
    }

    /**
     * @return
     */
    public Exception getException() {
        return exception;
    }

    @Override
    public void run() {
        String pipelineRunName = pipelineRun.getMetadata().getName();
        String pipelineRunUid = pipelineRun.getMetadata().getUid();
        String ns = pipelineRun.getMetadata().getNamespace();
               Pipeline pipeline =(Pipeline)tektonClient.v1beta1().pipelines().inNamespace(ns).withName(pipelineName).get();
                List<PipelineTask> pipelineTasks =pipeline.getSpec().getTasks();
                if(pipelineTasks!=null&&pipelineTasks.size()>0){
                    for (PipelineTask pt: pipelineTasks){
                        String pipelineTaskName = pt.getName();
                        boolean printStartLog=pipelineTaskName.equals("package")||pipelineTaskName.equals("fetch-code");
                        if(printStartLog){
                            String startPackage="  <b>----------【拉取代码】执行开始----------</b>";
                            logMessage(startPackage);
                        }
                        ListOptions lo = new ListOptions();
                        String selector = String.format("%s=%s,%s=%s", PIPELINE_TASK_LABEL_NAME, pipelineTaskName, PIPELINE_RUN_LABEL_NAME, pipelineRunName);
                        lo.setLabelSelector(selector);
                        for (int i = 0; i < 300; i++) {
                            boolean taskComplete = false;
                            List<TaskRun> taskRunList = tektonClient.v1beta1().taskRuns().inNamespace(ns).list(lo).getItems();
                            for (TaskRun tr : taskRunList) {
//                                String trName = tr.getMetadata().getName();
                                if (Strings.isNullOrEmpty(tr.getMetadata().getNamespace())) {
                                    tr.getMetadata().setNamespace(ns);
                                }
                                List<OwnerReference> ownerReferences = tr.getMetadata().getOwnerReferences();
                                for (OwnerReference or : ownerReferences) {
                                    if (or.getUid().equals(pipelineRunUid)) {
                                        if(this.client.isOpen()){
                                            TaskRunLogWatch logWatch = new TaskRunLogWatch(kubernetesClient, tektonClient, tr,client,runId);
                                            Thread logWatchTask = new Thread(logWatch);
                                            logWatchTask.start();
                                            try {
                                                logWatchTask.join();
                                            } catch (InterruptedException exception) {
                                            }
                                            taskComplete = true;
                                        }else{
                                            LOGGER.warning("websocket链接异常，无法发送");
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
                    }
                }else{
                    LOGGER.info("[Tekton] PipelineTask is Null ");
                }
    }

    protected void logMessage(String text) {
        try {
//            this.consoleLog.write((text + "\n").getBytes(StandardCharsets.UTF_8));

            if(this.client.isOpen()){
                String line=new StringBuilder().append(StrUtils.getLogHead()).append(text).append("\n").toString();
                this.client.send(line);
            }
        } catch (Exception e) {
            LOGGER.warning("failed to log to console: " + e);
        }
    }


    private String convertTaskNameToChinese(String taskName){
        String name="";
        if(taskName.equalsIgnoreCase("fetch-code")){
            name="代码拉取";
        }else if(taskName.equalsIgnoreCase("package")){
            name="编译打包";
        }
        return name;
    }


}


