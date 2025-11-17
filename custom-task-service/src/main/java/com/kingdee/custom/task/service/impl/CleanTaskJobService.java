package com.kingdee.custom.task.service.impl;

import com.kingdee.custom.task.config.K8sConnectionProperties;
import com.kingdee.custom.task.constant.K8sNameSpaceConstant;
import io.fabric8.kubernetes.client.Config;
import io.fabric8.kubernetes.client.ConfigBuilder;
import io.fabric8.kubernetes.client.KubernetesClient;
import io.fabric8.kubernetes.client.KubernetesClientBuilder;
import io.fabric8.tekton.client.TektonClient;
import io.fabric8.tekton.pipeline.v1beta1.PipelineRun;
import io.fabric8.tekton.pipeline.v1beta1.PipelineRunList;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Slf4j
public class CleanTaskJobService {
    @javax.annotation.Resource
    private K8sConnectionProperties k8sConnectionProperties;

    //@Scheduled(cron = "0 0/15 * * * ?")
    public void cleanCompleteTaskJob() {
        log.info("定时清理已完成的任务");
        String context=k8sConnectionProperties.getOpenTest()?"test-context":"master-context";
        String masterUrL=k8sConnectionProperties.getConfig().get(context).getMasterUrl();
        String token=k8sConnectionProperties.getConfig().get(context).getToken();
        Config config = new ConfigBuilder()
                .withTrustCerts(true)
                .withMasterUrl(masterUrL)
                .withOauthToken(token)
                .build();
        KubernetesClient workClient = null;
        TektonClient tektonClient = null;
        try {
            workClient = new KubernetesClientBuilder().withConfig(config).build();
            tektonClient=workClient.adapt(TektonClient.class);
            PipelineRunList runList = tektonClient.v1beta1().pipelineRuns().inNamespace(K8sNameSpaceConstant.CUSTOM_SCRIPT_PIPELINES.getName()).list();
            if(runList!=null){
                List<PipelineRun> rlist=runList.getItems();
                String runName;
                if(rlist!=null&&rlist.size()>0){
                    for (PipelineRun run: rlist) {
                        if(run.getStatus()!=null && run.getStatus().getCompletionTime()!=null){
                            runName = run.getMetadata() != null ? run.getMetadata().getName() : null;
                            if (runName != null) {
                                tektonClient.v1beta1().pipelineRuns().inNamespace(K8sNameSpaceConstant.CUSTOM_SCRIPT_PIPELINES.getName()).withName(runName).delete();
                                log.info("已删除 PipelineRun: {}", runName);
                            }
                        }
                    }
                }
            }
        }catch (Exception e) {
            log.error("清理已完成任务时发生异常", e);
        } finally {
            if (tektonClient != null) {
                tektonClient.close();
            }
            if (workClient != null) {
                workClient.close();
            }
            log.info("定时清理已完成的任务结束");
        }
    }
}
