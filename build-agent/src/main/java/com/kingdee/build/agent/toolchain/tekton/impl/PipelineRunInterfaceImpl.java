package com.kingdee.build.agent.toolchain.tekton.impl;
import com.kingdee.build.agent.service.LogService;
import com.kingdee.build.agent.util.YamlUtil2;
import io.fabric8.tekton.client.TektonClient;
import io.fabric8.tekton.pipeline.v1beta1.EmbeddedTask;
import com.kingdee.build.agent.dto.custom.CustomPipelineRunDTO;
import com.kingdee.build.agent.dto.custom.CustomStepDTO;
import com.kingdee.build.agent.toolchain.tekton.PipelineRunInterface;
import io.fabric8.kubernetes.api.model.ObjectMeta;
import io.fabric8.tekton.pipeline.v1beta1.*;
import io.fabric8.tekton.v1beta1.internal.pipeline.pkg.apis.pipeline.pod.Template;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.RandomStringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
@Slf4j
public class PipelineRunInterfaceImpl implements PipelineRunInterface {

    @Resource
    private TektonClient tektonClient;

    @Resource
    private LogService logService;
    @Value(value = "${pipeline.log-service.uri}")
    private String wsURI;

    @Value(value = "${pipeline.callbackUrl}")
    private String callbackUrl;

    @Override
    public void execCustomScript(CustomPipelineRunDTO customPipelineRunDTO) {
        String apiVersion="tekton.dev/v1beta1";
        String kind="PipelineRun";
        PipelineRun pipelineRun = new PipelineRun();
        pipelineRun.setApiVersion(apiVersion);
        pipelineRun.setKind(kind);
        ObjectMeta meta = new ObjectMeta();
        String random= RandomStringUtils.randomAlphanumeric(5).toLowerCase();
        String runName=new StringBuilder().append("custom-script").append("-").append("exec-").append(random).toString();
        meta.setName(runName);
        meta.setNamespace("tekton-pipelines");
        pipelineRun.setMetadata(meta);
        PipelineRunSpec pipelineRunSpec=new PipelineRunSpec();
        Template template=new Template();
        template.setNodeSelector(customPipelineRunDTO.getNodeSelectorLabel());
        pipelineRunSpec.setPodTemplate(template);
        List<Param> list=getParamList(customPipelineRunDTO.getParams());
        pipelineRunSpec.setParams(list);
        PipelineSpec pipelineSpec=new PipelineSpec();
        pipelineSpec.setDescription("这个流水线是用于执行自定义脚本");
        pipelineSpec.setFinally(getFinally(customPipelineRunDTO));
        pipelineSpec.setParams(getParamSpec(customPipelineRunDTO.getParams()));
        pipelineSpec.setTasks(getPipelineTasks(customPipelineRunDTO));
        pipelineRunSpec.setPipelineSpec(pipelineSpec);
        pipelineRun.setSpec(pipelineRunSpec);
        log.info("开始打印yaml:");
        String ftrYaml = YamlUtil2.toYaml(pipelineRun);
        System.out.println(ftrYaml);
        tektonClient.v1beta1().pipelineRuns().inNamespace("tekton-pipelines").createOrReplace(pipelineRun);
    }


    List<PipelineTask> getFinally(CustomPipelineRunDTO customPipelineRunDTO){
        List<PipelineTask> list=new ArrayList<>();
        StringBuilder baseName=new StringBuilder().append("finally-operate");
        List<CustomStepDTO> stepDTOList=customPipelineRunDTO.getSteps();
        String taskName=baseName.toString();
        PipelineTask task=new PipelineTask();
        task.setName(taskName);
        //获取任务运行结果及制品信息
        task.setParams(getFinallyParams(customPipelineRunDTO.getRunId(),customPipelineRunDTO.getTaskId()));
        task.setTaskSpec(getFinallyTaskSpec(customPipelineRunDTO.getRunId(),customPipelineRunDTO.getTaskId()));
        list.add(task);
        return list;
    }

    private  List<Param> getFinallyParams(String runId,String taskId){
        List<Param> finallyParams=new ArrayList<>();
        Param runIdParam=new Param("runId",new ArrayOrString(runId));
        finallyParams.add(runIdParam);
        Param taskIdParam=new Param("taskId",new ArrayOrString(taskId));
        finallyParams.add(taskIdParam);
        Param status=new Param("aggregateTasksStatus",new ArrayOrString("$(tasks.status)"));
        finallyParams.add(status);
        return finallyParams;
    }

    private EmbeddedTask getFinallyTaskSpec(String runId,String taskId){
        EmbeddedTask embeddedTask=new EmbeddedTask();
        embeddedTask.setParams(getFinallyParamSpec());
        embeddedTask.setSteps(getFinallySteps(runId,taskId));
        return embeddedTask;
    }


    private List<ParamSpec> getFinallyParamSpec(){
        List<ParamSpec> list=new ArrayList<>();
        ParamSpec run=new ParamSpec(new ArrayOrString("null"),null,"runId",null);
        list.add(run);
        ParamSpec task=new ParamSpec(new ArrayOrString("null"),null,"taskId",null);
        list.add(task);
        ParamSpec status=new ParamSpec(new ArrayOrString("null"),null,"aggregateTasksStatus",null);
        list.add(status);
        return list;
    }

    private List<Step> getFinallySteps(String runId,String taskId){
        List<Step> steps=new ArrayList<>();
        Step step = new Step();
        step.setImage("172.17.54.12:1180/open-source/ubuntu:20230713");
        step.setImagePullPolicy("IfNotPresent");
        step.setName("invoke-cosmic-pipeline");
        String script="#!/usr/bin/env bash\n" +
                "set -xe\n" +
                "failTaskName=\"null\"\n" +
                "failType=0\n" +
                "reason=\"null\"\n" +
                "if [ $(params.aggregateTasksStatus) == \"Failed\" ]\n" +
                "then\n" +
                "    state=\"4\"\n" +
                "elif [ $(params.aggregateTasksStatus) == \"Succeeded\" ]\n" +
                "then\n" +
                "     state=\"3\"\n" +
                "else\n" +
                "     state=\"5\"\n" +
                "fi\n" +
                "echo \"TODO 回调pipeline\"\n" +
                "callbackUrl="+callbackUrl+"\n"+
                "curl -X POST \"$callbackUrl/build-metadata/custom/invokePipelineCallback\" -H \"accept: */*\" -H \"Content-Type: application/json\" -d \"{\\\"runId\\\":"+runId+",\\\"state\\\":$state,\\\"taskId\\\":"+taskId+"}\"";
                ;
        step.setScript(script);
        steps.add(step);
        return steps;
    }

    public static void main(String[] args) {
        String runId="1";
        String taskId="2";
        String sc= "curl -X POST \"$callbackUrl/build-metadata/custom/invokePipelineCallback\" -H \"accept: */*\" -H \"Content-Type: application/json\" -d \"{\\\"runId\\\":"+runId+",\\\"state\\\":$state,\\\"taskId\\\":"+taskId+"}\"";
        System.out.println(sc);
    }




    private List<PipelineTask> getPipelineTasks(CustomPipelineRunDTO customPipelineRunDTO){
        List<PipelineTask> list=new ArrayList<>();
        StringBuilder baseName=new StringBuilder().append("step-1");
        List<CustomStepDTO> stepDTOList=customPipelineRunDTO.getSteps();
        String taskName=baseName.toString();
        PipelineTask task=new PipelineTask();
        task.setName(taskName);
        task.setParams(getParamList(customPipelineRunDTO.getParams()));
        task.setTaskSpec(getTaskSpec(customPipelineRunDTO.getParams(),stepDTOList));
        list.add(task);
        return list;
    }

    private EmbeddedTask getTaskSpec(Map<String,String> params,List<CustomStepDTO> list){
        EmbeddedTask embeddedTask=new EmbeddedTask();
        embeddedTask.setParams(getParamSpec(params));
        embeddedTask.setSteps(getSteps(list));
        return embeddedTask;
    }

    private List<Step> getSteps(List<CustomStepDTO> list){
        List<Step> steps=new ArrayList<>();
        for (CustomStepDTO dto:list) {
            Step step = new Step();
            step.setImage(dto.getImageName());
            step.setImagePullPolicy("IfNotPresent");
            step.setName(dto.getName());
            step.setWorkingDir(dto.getWorkDir());
            step.setScript(dto.getScript());
            steps.add(step);
        }
        return steps;
    }




    private List<Param> getParamList(Map<String, String> params){
        List<Param> list=new ArrayList<>();
        params.forEach((key,value)->{
            list.add(new Param(key,new ArrayOrString(value)));
        });
        return list;
    }

    private List<ParamSpec> getParamSpec(Map<String,java.lang.String> params){
        List<ParamSpec> list=new ArrayList<>();
        params.forEach((key,value)->{
            list.add(new ParamSpec(new ArrayOrString("null"),null,key,null));
        });
        return list;
    }
}
