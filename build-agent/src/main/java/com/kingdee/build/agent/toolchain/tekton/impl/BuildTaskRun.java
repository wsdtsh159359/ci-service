package com.kingdee.build.agent.toolchain.tekton.impl;


import com.kingdee.build.agent.toolchain.tekton.TaskRunInterface;
import io.fabric8.kubernetes.api.model.ObjectMeta;
import io.fabric8.kubernetes.api.model.PersistentVolumeClaimVolumeSource;
import io.fabric8.tekton.client.TektonClient;
import io.fabric8.tekton.pipeline.v1beta1.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.RandomStringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
@Slf4j
public class BuildTaskRun implements TaskRunInterface {


    @Resource
    private TektonClient tektonClient;





    @Override
    public TaskRun cleanCosmicWorkSpace(TektonClient tkn, String taskName, String cloudName, String appName, String branch, String buildNum) {
        String apiVersion = "tekton.dev/v1beta1";
        String kind = "TaskRun";
        TaskRun taskRun = new TaskRun();
        taskRun.setApiVersion(apiVersion);
        taskRun.setKind(kind);
        ObjectMeta meta = new ObjectMeta();
        String randomStr = RandomStringUtils.randomAlphanumeric(8).toLowerCase();
        String taskRunName = new StringBuilder().append(taskName).append("-").append(randomStr).toString();
        meta.setName(taskRunName);
        meta.setNamespace("tekton-pipelines");
        taskRun.setMetadata(meta);
        TaskRunSpec taskRunSpec = getRunSpec(cloudName, appName, branch, buildNum);
        taskRun.setSpec(taskRunSpec);
        TaskRun newTaskRun = tkn.v1beta1()
                .taskRuns()
                .inNamespace("tekton-pipelines")
                .createOrReplace(taskRun);
        return newTaskRun;
    }


    @Override
    public TaskRun getByName(String nameSpace, String taskRunName) {

        return tektonClient.v1beta1().taskRuns().inNamespace(nameSpace).withName(taskRunName).get();
    }


    @Override
    public void cleanHistoryBuildArtifacts(String serverId, String repositoryPath) {
        String apiVersion = "tekton.dev/v1beta1";
        String kind = "TaskRun";
        TaskRun taskRun = new TaskRun();
        taskRun.setApiVersion(apiVersion);
        taskRun.setKind(kind);
        ObjectMeta meta = new ObjectMeta();
        String randomStr = RandomStringUtils.randomAlphanumeric(8).toLowerCase();
        meta.setName(new StringBuilder().append("clean").append("-").append(serverId).append(randomStr).toString());
        meta.setNamespace("tekton-pipelines");
        taskRun.setMetadata(meta);
        TaskRunSpec taskRunSpec = new TaskRunSpec();
        TaskRef ref = new TaskRef();
        ref.setName("clean-jfrog-history-build-artifacts");
        taskRunSpec.setTaskRef(ref);
        List<Param> params = new ArrayList<>();
        Param cloudName = new Param("serverId", new ArrayOrString(serverId));
        params.add(cloudName);
        Param appName = new Param("repositoryPath", new ArrayOrString(repositoryPath));
        params.add(appName);
        taskRunSpec.setParams(params);
        taskRun.setSpec(taskRunSpec);
        tektonClient.v1beta1()
                .taskRuns()
                .inNamespace("tekton-pipelines")
                .createOrReplace(taskRun);
    }

    @Override
    public void deleteAllInNs(String nameSpace) {
        tektonClient.v1beta1().taskRuns().inNamespace(nameSpace).delete();
    }








    @Override
    public List<TaskRun> listByTaskName(String nameSpace, String taskName) {
        tektonClient.v1beta1().taskRuns().inNamespace("nameSpace").list();
        return null;
    }


    private TaskRunSpec getRunSpec(String cloudNameStr, String appNameStr, String branchNameStr, String buildNumStr) {
        TaskRunSpec taskRunSpec = new TaskRunSpec();
        TaskRef ref = new TaskRef();
        ref.setName("clean-workspace");
        taskRunSpec.setTaskRef(ref);
        List<WorkspaceBinding> workspaces = new ArrayList<>();
        WorkspaceBinding source = new WorkspaceBinding();
        source.setName("source");
        PersistentVolumeClaimVolumeSource volumeSource = new PersistentVolumeClaimVolumeSource();
        volumeSource.setClaimName("cosmic-source-claim");
        source.setPersistentVolumeClaim(volumeSource);
        workspaces.add(source);
        taskRunSpec.setWorkspaces(workspaces);
        List<Param> params = new ArrayList<>();
        Param cloudName = new Param("cloudName", new ArrayOrString(cloudNameStr));
        params.add(cloudName);
        Param appName = new Param("appName", new ArrayOrString(appNameStr));
        params.add(appName);
        Param branchName = new Param("branch", new ArrayOrString(branchNameStr));
        params.add(branchName);
        Param buildNum = new Param("buildNum", new ArrayOrString(buildNumStr));
        params.add(buildNum);
        taskRunSpec.setParams(params);
        return taskRunSpec;
    }


//    public static void outPutConfigTxYaml(TaskRun  task) throws IOException {
//        File file=new File("D:\\micro-workspace\\micro-service\\build-service\\src\\main\\resources\\yaml\\output.yml");
//        if(file.exists()){
//            file.delete();
//        }
//        PrintWriter writer = new PrintWriter(file);
//        DumperOptions options = new DumperOptions();
//        options.setIndent(2);
//        options.setPrettyFlow(true);
//        options.setDefaultFlowStyle(DumperOptions.FlowStyle.BLOCK);
//
//        Representer representer = new Representer() {
//            @Override
//            protected NodeTuple representJavaBeanProperty(Object javaBean, Property property, Object propertyValue, Tag customTag) {
//                if (propertyValue == null) {
//                    return null;
//                }else if(javaBean==null){
//                    return null;
//                }
//                else {
//                    return super.representJavaBeanProperty(javaBean, property, propertyValue, customTag);
//                }
//            }
//        };
//        representer.addClassTag(TaskRun.class, Tag.MAP);
//
//        Yaml yaml = new Yaml(representer, options);
//        yaml.dump(task, writer);
//    }


}
