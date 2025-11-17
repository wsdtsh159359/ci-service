package com.kingdee.build.agent.toolchain.tekton.impl;

import com.google.common.collect.Lists;
import com.kingdee.build.agent.constant.CommonOwner;
import com.kingdee.build.agent.toolchain.tekton.ConstallationPipeline;
import io.fabric8.kubernetes.api.model.ObjectMeta;
import io.fabric8.tekton.client.TektonClient;
import io.fabric8.tekton.pipeline.v1beta1.*;
import org.springframework.stereotype.Service;

import java.util.List;

@Service(value = "bizBosExtPipeline")
public class BizBosExtPipelineImpl implements ConstallationPipeline {
    @Override
    public Pipeline createBizBosExtPipeline(TektonClient tektonClient, String name, List<String> appNames, List<String> scmUrls) {
        Pipeline pipeline = new Pipeline();
        String apiVersion = "tekton.dev/v1beta1";
        String kind = "Pipeline";
        pipeline.setApiVersion(apiVersion);
        pipeline.setKind(kind);
        ObjectMeta meta = new ObjectMeta();
        meta.setName(name);
        meta.setNamespace("tekton-pipelines");
        pipeline.setMetadata(meta);
        PipelineSpec spec = new PipelineSpec();
        spec.setDescription("星瀚特殊应用biz-bos-ext合并构建流水线模版，负责人"+ CommonOwner.BUILD_SERVER_OWNER.getName());
        spec.setParams(getBizBosExtParams(appNames));
        spec.setTasks(getBizBosExtTasks(appNames));
        spec.setWorkspaces(getWorkspaces());
        spec.setFinally(getFinally());
        pipeline.setSpec(spec);
        Pipeline pipe = tektonClient.v1beta1().pipelines().inNamespace("tekton-pipelines").createOrReplace();
        return pipe;
    }

    private List<PipelineTask> getFinally() {
        List<PipelineTask> list = Lists.newArrayList();
        PipelineTask finarlly = new PipelineTask();
        finarlly.setName("package");
        finarlly.setTaskRef(new TaskRef(null, null, "biz-bos-ext-package-and-upload-artifactory"));
        List<WorkspacePipelineTaskBinding> workspaces = Lists.newArrayList();
        WorkspacePipelineTaskBinding source = new WorkspacePipelineTaskBinding();
        source.setName("source");
        source.setWorkspace("shared-workspace");
        workspaces.add(source);
        finarlly.setWorkspaces(workspaces);
        List<Param> params = Lists.newArrayList();
        Param runId = new Param("runId", new ArrayOrString(null, "$(params.runId)", null, null));
        params.add(runId);
        Param taskId = new Param("taskId", new ArrayOrString(null, "$(params.taskId)", null, null));
        params.add(taskId);
        Param invokeType = new Param("invokeType", new ArrayOrString(null, "$(params.invokeType)", null, null));
        params.add(invokeType);
        Param artifactoryUrl = new Param("artifactoryUrl", new ArrayOrString(null, "$(params.artifactoryUrl)", null, null));
        params.add(artifactoryUrl);
        Param currentDayLogUrl = new Param("currentDayLogUrl", new ArrayOrString(null, "$(params.currentDayLogUrl)", null, null));
        params.add(currentDayLogUrl);
        Param phone = new Param("phone", new ArrayOrString(null, "$(params.phone)", null, null));
        params.add(phone);
        Param triggerName = new Param("triggerName", new ArrayOrString(null, "$(params.triggerName)", null, null));
        params.add(triggerName);
        Param buildImageVersion = new Param("buildImageVersion", new ArrayOrString(null, "$(params.buildImageVersion)", null, null));
        params.add(buildImageVersion);
        Param aggregateTasksStatus = new Param("aggregateTasksStatus", new ArrayOrString(null, "$(tasks.status)", null, null));
        params.add(aggregateTasksStatus);
        Param cloudName = new Param("cloudName", new ArrayOrString(null, "$(params.cloudName)", null, null));
        params.add(cloudName);
        Param branch = new Param("branch", new ArrayOrString(null, "$(params.branch)", null, null));
        params.add(branch);
        Param buildNum = new Param("buildNum", new ArrayOrString(null, "$(params.buildNum)", null, null));
        params.add(buildNum);
        finarlly.setParams(params);
        list.add(finarlly);
        return list;
    }

    private List<PipelineTask> getBizBosExtTasks(List<String> appNames) {
        List<PipelineTask> taskList = Lists.newArrayList();
        PipelineTask fetchScript = fetchScript();
        taskList.add(fetchScript);
        addBizBosExtTasks(taskList, appNames);
        return taskList;
    }


    private void addBizBosExtTasks(List<PipelineTask> list, List<String> appNames) {
        PipelineTask addBuild;
        List<String> runAfter;
        List<WorkspacePipelineTaskBinding> workspaces;
        List<Param> params;
        for (String app : appNames) {
            addBuild = new PipelineTask();
            addBuild.setName(app + "-build");
            addBuild.setTaskRef(new TaskRef(null, null, "constallation-biz-bos-ext-build"));
            runAfter = Lists.newArrayList();
            runAfter.add("fetch-script");
            addBuild.setRunAfter(runAfter);
            workspaces = Lists.newArrayList();
            WorkspacePipelineTaskBinding source = new WorkspacePipelineTaskBinding();
            source.setName("source");
            source.setWorkspace("shared-workspace");
            workspaces.add(source);
            addBuild.setWorkspaces(workspaces);
            params = Lists.newArrayList();
            Param triggerName = new Param("triggerName", new ArrayOrString(null, "$(params.triggerName)", null, null));
            params.add(triggerName);
            Param buildImageVersion = new Param("buildImageVersion", new ArrayOrString(null, "$(params.buildImageVersion)", null, null));
            params.add(buildImageVersion);
            Param cloudName = new Param("cloudName", new ArrayOrString(null, "$(params.cloudName)", null, null));
            params.add(cloudName);
            Param appName = new Param("appName", new ArrayOrString(null, "$(params.appName)", null, null));
            params.add(appName);
            Param branch = new Param("branch", new ArrayOrString(null, "$(params.branch)", null, null));
            params.add(branch);
            Param scmUrl = new Param("scmUrl", new ArrayOrString(null, "$(params.scmUrl)", null, null));
            params.add(scmUrl);
            Param buildNum = new Param("buildNum", new ArrayOrString(null, "$(params.buildNum)", null, null));
            params.add(buildNum);
            addBuild.setParams(params);
            list.add(addBuild);
        }
    }

    private PipelineTask fetchScript() {
        PipelineTask fetchScript = new PipelineTask();
        fetchScript.setName("fetch-script");
        List<Param> params = Lists.newArrayList();
        String runIdValue = "$(params.runId)";
        Param runId = new Param("runId", new ArrayOrString(null, runIdValue, null, null));
        params.add(runId);
        Param taskId = new Param("taskId", new ArrayOrString(null, "$(params.taskId)", null, null));
        params.add(taskId);
        Param invokeType = new Param("invokeType", new ArrayOrString(null, "$(params.invokeType)", null, null));
        params.add(invokeType);
        Param buildImageVersion = new Param("buildImageVersion", new ArrayOrString(null, "$(params.buildImageVersion)", null, null));
        params.add(buildImageVersion);
        Param scriptUrl = new Param("scriptUrl", new ArrayOrString(null, "$(params.scriptUrl)", null, null));
        params.add(scriptUrl);
        Param scriptBranch = new Param("scriptBranch", new ArrayOrString(null, "$(params.scriptBranch)", null, null));
        params.add(scriptBranch);
        Param cloudName = new Param("cloudName", new ArrayOrString(null, "$(params.cloudName)", null, null));
        params.add(cloudName);
        Param branch = new Param("branch", new ArrayOrString(null, "$(params.branch)", null, null));
        params.add(branch);
        Param buildNum = new Param("buildNum", new ArrayOrString(null, "$(params.buildNum)", null, null));
        params.add(buildNum);
        fetchScript.setParams(params);
        fetchScript.setRetries(1);
        fetchScript.setTaskRef(new TaskRef(null, null, "ext-pull-script"));
        List<WorkspacePipelineTaskBinding> fetchScriptWorkspaces = Lists.newArrayList();
        WorkspacePipelineTaskBinding source = new WorkspacePipelineTaskBinding();
        source.setName("source");
        source.setWorkspace("shared-workspace");
        fetchScriptWorkspaces.add(source);
        fetchScript.setWorkspaces(fetchScriptWorkspaces);
        return fetchScript;
    }

    private List<PipelineWorkspaceDeclaration> getWorkspaces() {
        List<PipelineWorkspaceDeclaration> list = Lists.newArrayList();
        PipelineWorkspaceDeclaration shared = new PipelineWorkspaceDeclaration();
        shared.setDescription("共享卷");
        shared.setName("shared-workspace");
        list.add(shared);
        PipelineWorkspaceDeclaration dockerconfig = new PipelineWorkspaceDeclaration();
        dockerconfig.setDescription("docker配置");
        dockerconfig.setName("dockerconfig");
        list.add(dockerconfig);
        PipelineWorkspaceDeclaration kubeconfig = new PipelineWorkspaceDeclaration();
        kubeconfig.setDescription("k8s配置");
        kubeconfig.setName("kubeconfig");
        list.add(kubeconfig);
        return list;
    }

    private List<ParamSpec> getBizBosExtParams(List<String> appNames) {
        List<ParamSpec> specs = Lists.newArrayList();
        ParamSpec runIdStr = new ParamSpec(null, "", "runId", null);
        specs.add(runIdStr);
        ParamSpec taskIdStr = new ParamSpec(null, "", "taskId", null);
        specs.add(taskIdStr);
        ParamSpec invokeTypeStr = new ParamSpec(null, "", "invokeType", null);
        specs.add(invokeTypeStr);
        ParamSpec artifactoryUrl = new ParamSpec(null, "", "artifactoryUrl", null);
        specs.add(artifactoryUrl);
        ParamSpec currentDayLogUrl = new ParamSpec(null, "", "currentDayLogUrl", null);
        specs.add(currentDayLogUrl);
        ParamSpec phone = new ParamSpec(null, "", "phone", null);
        specs.add(phone);
        ParamSpec triggerName = new ParamSpec(null, "", "triggerName", null);
        specs.add(triggerName);
        ParamSpec buildImageVersion = new ParamSpec(null, "", "buildImageVersion", null);
        specs.add(buildImageVersion);
        ParamSpec cloudName = new ParamSpec(null, "", "cloudName", null);
        specs.add(cloudName);
        ParamSpec branch = new ParamSpec(null, "", "branch", null);
        specs.add(branch);
        ParamSpec buildNum = new ParamSpec(null, "", "buildNum", null);
        specs.add(buildNum);
        ParamSpec scriptUrl = new ParamSpec(null, "", "scriptUrl", null);
        specs.add(scriptUrl);
        ParamSpec scriptBranch = new ParamSpec(null, "", "scriptBranch", null);
        specs.add(scriptBranch);
        ParamSpec app;
        ParamSpec scm;
        for (String str : appNames) {
            app = new ParamSpec(null, "", "app-" + str, null);
            specs.add(app);
            scm = new ParamSpec(null, "", "scmUrl-" + str, null);
            specs.add(scm);
        }
        return specs;

    }


//    private void outPutConfigTxYaml(Pipeline map) throws IOException {
//        File file = new File("D:\\micro-workspace\\gaowei\\micro-service\\build-agent\\src\\main\\resources\\yaml\\map.yaml");
//        if (file.exists()) {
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
//                } else if (javaBean == null) {
//                    return null;
//                } else {
//                    return super.representJavaBeanProperty(javaBean, property, propertyValue, customTag);
//                }
//            }
//        };
//        representer.addClassTag(Pipeline.class, Tag.MAP);
//
//        Yaml yaml = new Yaml(representer, options);
//        yaml.dump(map, writer);
//    }


}
