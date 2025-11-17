package com.kingdee.custom.task.service.impl;

import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import com.kingdee.custom.task.config.WSocketClient;
import com.kingdee.custom.task.constant.K8sNameSpaceConstant;
import com.kingdee.custom.task.constant.TektonPipelineName;
import com.kingdee.custom.task.dao.CustomTaskRecordDAO;
import com.kingdee.custom.task.dto.*;
import com.kingdee.custom.task.dto.custom.CustomPipelineRunDTO;
import com.kingdee.custom.task.service.CustomScriptService;
import com.kingdee.custom.task.service.LogService;
import com.kingdee.custom.task.util.DateUtil;
import com.kingdee.custom.task.util.YamlUtil2;
import com.kingdee.custom.task.vo.DataResult;
import com.kingdee.custom.task.vo.DataResultBuild;
import io.fabric8.kubernetes.api.model.ObjectMeta;
import io.fabric8.kubernetes.api.model.PersistentVolumeClaimVolumeSource;
import io.fabric8.kubernetes.api.model.SecretVolumeSource;
import io.fabric8.kubernetes.api.model.StatusDetails;
import io.fabric8.kubernetes.client.KubernetesClient;

import io.fabric8.tekton.pipeline.v1beta1.*;
import io.fabric8.tekton.v1beta1.internal.pipeline.pkg.apis.pipeline.pod.Template;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.RandomStringUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;

import io.fabric8.tekton.client.TektonClient;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONArray;
/**
 * @author 高伟
 * @data 2021/3/24 14:12
 * @description 标准构建实现类
 **/
@Service(value = "costomScriptService")
@Slf4j
public class CostomScriptServiceImpl implements CustomScriptService {
    @Resource
    private TektonClient tektonClient;
    @Resource
    private KubernetesClient kubernetesClient;

    @Value(value = "${build.script.url}")
    private String scriptUrl;
    @Value(value = "${build.script.branch}")
    private String scriptBranch;
    @Value(value = "${pipeline.log-service.uri}")
    private String wsURI;
    @Value(value = "${build.isTestEnv}")
    private boolean isTestEnv;

    @Value(value = "${tekton.updateResultUrl}")
    private String updateResultUrl;

    @Value(value = "${tekton.updateArtifactsUrl}")
    private String updateArtifactsUrl;

    @Value(value = "${tekton.updateProcessUrl}")
    private String updateProcessUrl;

    @Value(value = "${tekton.codeSourceUrlPre}")
    private String codeSourceUrlPre;

    @Resource
    private LogService logService;

    @Resource
    CustomTaskRecordDAO customTaskRecordDao;
    @Resource
    CustomScriptCommonServiceImpl customScriptCommonService;

    private void updateBuildPrepare(String runName, String template, String runId, String taskId) {
        BuildPrepare buildPrepare = new BuildPrepare();
        buildPrepare.setBuildName(runName);
        buildPrepare.setBuildTemplateName(template);
        //buildServerFeign.updatePrepareInfo(runId, taskId, 1, buildPrepare);
    }

    @Override
    public DataResult<String> cancelCustomTaskProcess(CancelBuildDto cancelBuildDto) throws Exception {
        return cancelBizAppBuildProcess(cancelBuildDto, tektonClient);
    }


    public DataResult cancelBizAppBuildProcess(CancelBuildDto cancelBuildDto, TektonClient tektonClient) throws Exception {
        log.info("开始取消业务应用进程");
        String runId = cancelBuildDto.getRunId();
        String taskId = cancelBuildDto.getTaskId();
        CustomTaskRecord record = customTaskRecordDao.findByOptions(runId, taskId);
        DataResult dr = DataResultBuild.success();
        if (record == null) {
            throw new RuntimeException("查询不到构建流水线信息，无法取消!");
        } else {
            Integer state = 5;
            String pipelineRunName = record.getBuildProcess().getPipelineRunName();
            Integer buildState = 0;
            BuildResult buildResult=record.getBuildResult();
            if(buildResult!=null){
                buildState=buildResult.getState();
            }
            //运行中的任务
            if (pipelineRunName != null && (buildState == 0 || buildState == 1 || buildState == 2)) {
                //发送取消请求，删除tekton pipeline流水线
                CancelBuildDto dto = new CancelBuildDto();
                dto.setRunId(runId);
                dto.setTaskId(taskId);
                dto.setRunName(pipelineRunName);
                dto.setSendLog(true);
                //String productCode=record.getPipelineParams().getProductCode();
                deletePipelineRun(dto);
                customTaskRecordDao.updateCancelBuildResult(runId, taskId, state);
            } else {
                dr = DataResultBuild.fail("当前任务状态不属于准备或者运行中，无法取消！");
            }
        }
        return dr;
    }

    @Override
    public DataResult deletePipelineRun(CancelBuildDto cancelBuildDto) {
        try {
            String nameSpace = K8sNameSpaceConstant.CUSTOM_SCRIPT_PIPELINES.getName();
            PipelineRun run = tektonClient.v1beta1().pipelineRuns().inNamespace(nameSpace).withName(cancelBuildDto.getRunName()).get();
            if (run != null) {
                List<StatusDetails> list = tektonClient.v1beta1().pipelineRuns().inNamespace(nameSpace).withName(cancelBuildDto.getRunName()).delete();
                boolean delete = list != null && list.size() > 0;
                if (cancelBuildDto.getSendLog()) {
                    String uri = wsURI + "?runId=" + cancelBuildDto.getRunId() + "&&taskId=" + cancelBuildDto.getTaskId();
                    String start = "";
                    StringBuilder base = new StringBuilder();
                    if (!delete) {
                        start = new StringBuilder().append(base.toString()).append(" <b>任务取消失败,请重试！</b>").append("\n").toString();
                    }
                    if (StringUtils.isNotBlank(start)) {
                        WSocketClient client = new WSocketClient(uri);
                        client.connectBlocking(10, TimeUnit.MINUTES);
                        client.send(start);
                        client.close();
                    }
                }
                return delete ? DataResultBuild.success(delete) : DataResultBuild.fail("取消任务失败!");
            } else {
                log.info("查询该任务流水线为空，无法取消！");
                return DataResultBuild.fail("查询该任务流水线为空，无法取消");
            }
        }catch (Exception e){
            log.error(e.getMessage());
            return DataResultBuild.fail("");
        }
    }


    /**
     * 删除已完成的自定义执行脚本流水线
     */
    @Override
    public void cleanCompleteCustomTaskJob() {
        String namespace = customScriptCommonService.getKubernetesClient().getNamespace();
        TaskRunList runList = tektonClient.v1beta1().taskRuns().inNamespace(namespace).list();
        if (runList != null) {
            List<TaskRun> rlist = runList.getItems();
            String completeTime;
            String runName;
            if (rlist != null && rlist.size() > 0) {
                for (TaskRun run : rlist) {
                    completeTime = run.getStatus().getCompletionTime();
                    if (completeTime != null) {
                        runName = run.getMetadata().getName();
                        //判断是否是自定义执行脚本流水线，如果是则执行删除
                        if (runName.contains("custom-script")) {
                            tektonClient.v1beta1().taskRuns().inNamespace("namespace").withName(runName).delete();
                        }
                    }
                }
            }
        }
    }

    //k8s执行
    @Override
    public DataResult<String> execCustomPipelineTask(CustomPipelineRunDTO customPipelineRunDTO) {
        return execCustomPipelineTask(customPipelineRunDTO, kubernetesClient, tektonClient);
    }


    /**
     * 执行自定义流水线
     *
     * @param customPipelineRunDTO
     * @param kubernetesClient
     * @param tektonClient
     * @return
     */
    public DataResult<String> execCustomPipelineTask(CustomPipelineRunDTO customPipelineRunDTO, KubernetesClient kubernetesClient, TektonClient tektonClient) {
        String taskYaml = customPipelineRunDTO.getTaskYaml();
        Task task = customScriptCommonService.getTaskFromYaml(tektonClient, taskYaml);
        if (task == null) {
            return DataResultBuild.fail("解析taskYaml失败");
        }
        String taskName = customScriptCommonService.getTaskName(task);
        if (StringUtils.isEmpty(taskName)) {
            return DataResultBuild.fail("task任务名称为空");
        }
        String runId = customPipelineRunDTO.getRunId();
        String taskId = customPipelineRunDTO.getTaskId();

        String random = RandomStringUtils.randomAlphanumeric(5).toLowerCase();
        String pipelineRunName = new StringBuilder().append("pipelinerun-").append(taskName).append("-").append(random).toString();

        customScriptCommonService.createCustomTaskRecord(customPipelineRunDTO,pipelineRunName);

        List<String> taskParamNames = customScriptCommonService.getTaskParamNames(task);

        String apiVersion = "tekton.dev/v1beta1";
        String kind = "PipelineRun";
        String nameSpace = K8sNameSpaceConstant.CUSTOM_SCRIPT_PIPELINES.getName();
        PipelineRun pipelineRun = new PipelineRun();
        pipelineRun.setApiVersion(apiVersion);
        pipelineRun.setKind(kind);
        ObjectMeta meta = new ObjectMeta();

        meta.setName(pipelineRunName);
        meta.setNamespace(nameSpace);
        pipelineRun.setMetadata(meta);
        PipelineRunSpec pipelineRunSpec = new PipelineRunSpec();
        pipelineRunSpec.setServiceAccountName("gitlab-custom-serviceaccout");

        pipelineRunSpec.setPodTemplate(getPipelineTemplate());
        List<Param> list = getRunParamList(customPipelineRunDTO, taskParamNames);
        pipelineRunSpec.setParams(list);
        PipelineSpec pipelineSpec = new PipelineSpec();
        pipelineSpec.setDescription("这个流水线是用于执行自定义脚本");
        if (hasWorkSpaceConfig(customPipelineRunDTO)) {
            JSONArray workSpaceParamArray=getWorkSpaceParam(customPipelineRunDTO);
            pipelineRunSpec.setWorkspaces(getPipelineRunWorkspaces(workSpaceParamArray));
            pipelineSpec.setWorkspaces(getPipelineWorkspaces(workSpaceParamArray));
        }
        pipelineSpec.setParams(getParamSpec(customPipelineRunDTO));
        pipelineSpec.setTasks(setPipelineTasks(customPipelineRunDTO, taskName, taskParamNames));
        pipelineSpec.setFinally(setFinallyTask(customPipelineRunDTO));
        pipelineRunSpec.setPipelineSpec(pipelineSpec);
        pipelineRun.setSpec(pipelineRunSpec);
        log.info("开始打印yaml:");
        String ftrYaml = YamlUtil2.toYaml(pipelineRun);
        System.out.println(ftrYaml);
        PipelineRun pipelineRun1 = tektonClient.v1beta1().pipelineRuns().inNamespace(nameSpace).createOrReplace(pipelineRun);
        if (pipelineRun1 != null) {
            try {
                String uri = wsURI + "?runId=" + runId + "&&taskId=" + taskId;
                logService.sendCustomLogByWebSocket(pipelineRunName, taskName, runId, uri, nameSpace, tektonClient, kubernetesClient);
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            return DataResultBuild.fail("创建Tekton构建容器失败");
        }
        return DataResultBuild.success("创建Tekton构建容器成功");
    }

    @Override
    public DataResult<String> registerTask(CustomPipelineRunDTO customPipelineRunDTO) {
        return registerTask(customPipelineRunDTO, tektonClient);
    }

    public DataResult<String> registerTask(CustomPipelineRunDTO customPipelineRunDTO, TektonClient tektonClient) {
        String taskYaml = customPipelineRunDTO.getTaskYaml();
        try {
            if (taskYaml == null || taskYaml.trim().isEmpty()) {
                return DataResultBuild.fail("Task YAML不能为空");
            }

            InputStream yamlStream = new ByteArrayInputStream(
                    taskYaml.getBytes(StandardCharsets.UTF_8)
            );
            Task task = tektonClient.v1beta1().tasks().load(yamlStream).item();

            //validateTaskFields(task);
            if(hasWorkSpaceConfig(customPipelineRunDTO)){
                //设置workSpace
                JSONArray workSpaceJsonArray=getWorkSpaceParam(customPipelineRunDTO);
                task =setTaskWorkspace(workSpaceJsonArray,task);
            }
            String namespace = task.getMetadata().getNamespace();
            if (namespace == null || namespace.trim().isEmpty()) {
                namespace = K8sNameSpaceConstant.CUSTOM_SCRIPT_PIPELINES.getName();
            }

            tektonClient.v1beta1().tasks().inNamespace(namespace).createOrReplace(task);
            return DataResultBuild.success("Task已成功发布到集群");

        } catch (IllegalArgumentException e) {
            return DataResultBuild.fail(e.getMessage());
        } catch (Exception e) {
            return DataResultBuild.fail(e.getMessage());
        }
    }


    private JSONArray getWorkSpaceParam(CustomPipelineRunDTO customPipelineRunDTO){
        JSONArray jsonArray =null;
        Map<String,Object> customParams=customPipelineRunDTO.getCustomParams();
        if(customParams!=null && customParams.containsKey("taskworkspace")){
            Object workspaceObj =customParams.get("taskworkspace");
            if (workspaceObj instanceof JSONArray) {
                jsonArray= (JSONArray) workspaceObj;
            }  else if (workspaceObj instanceof String) {
                jsonArray= JSON.parseArray((String) workspaceObj);
            }else if (workspaceObj instanceof List) {
                jsonArray= (JSONArray) JSON.toJSON(workspaceObj);
            }
        }
        return jsonArray;
    }


    //是否存在workspace配置
    private boolean hasWorkSpaceConfig(CustomPipelineRunDTO customPipelineRunDTO){
        Map<String,Object> customParams=customPipelineRunDTO.getCustomParams();
        if(customParams!=null && customParams.containsKey("taskworkspace")){
            return true;
        }
        return false;
    }
    //设置taskworkspace
    private Task setTaskWorkspace(JSONArray workSpaceJsonArray,Task task){
        if(workSpaceJsonArray !=null && workSpaceJsonArray.size()>0){
            TaskSpec taskSpec= task.getSpec();
            List<WorkspaceDeclaration> workspaces = new ArrayList<>();
            for(int i=0;i<workSpaceJsonArray.size();i++){
                JSONObject jsonObject = workSpaceJsonArray.getJSONObject(i);
                if(jsonObject.containsKey("name") && jsonObject.containsKey("mountPath")){
                    WorkspaceDeclaration workspaceDeclaration = new WorkspaceDeclaration();
                    workspaceDeclaration.setName(jsonObject.getString("name"));
                    workspaceDeclaration.setMountPath(jsonObject.getString("mountPath"));
                    workspaces.add(workspaceDeclaration);
                }
            }
            taskSpec.setWorkspaces(workspaces);
            task.setSpec(taskSpec);
        }
        return task;
    }
    @Override
    public DataResult<PipelineDetailsDTO> queryCustomJobDetails(CancelBuildDto cancelBuildDto) {
        return queryCustomJobDetails(cancelBuildDto.getRunId(),cancelBuildDto.getTaskId());
    }

    private List<WorkspacePipelineTaskBinding>  getPipelineTaskWorkspaces(JSONArray workSpaceParamArray) {
        List<WorkspacePipelineTaskBinding> workspaces = new ArrayList<>();
        if(workSpaceParamArray ==null){
            return workspaces;
        }
        for(int i=0;i<workSpaceParamArray.size();i++){
            JSONObject jsonObject = workSpaceParamArray.getJSONObject(i);
            if(jsonObject.containsKey("name")){
                String name = jsonObject.getString("name");
                WorkspacePipelineTaskBinding dockerConfig = new WorkspacePipelineTaskBinding();
                dockerConfig.setWorkspace(name);
                dockerConfig.setName(name);
                workspaces.add(dockerConfig);
            }
        }
        return workspaces;
    }
    private List<PipelineWorkspaceDeclaration> getPipelineWorkspaces(JSONArray workSpaceParamArray) {
        List<PipelineWorkspaceDeclaration> pipelineWorkspaces = new ArrayList<>();
        if(workSpaceParamArray ==null){
            return pipelineWorkspaces;
        }
        for(int i=0;i<workSpaceParamArray.size();i++){
             JSONObject jsonObject = workSpaceParamArray.getJSONObject(i);
             if(jsonObject.containsKey("name")){
                 PipelineWorkspaceDeclaration pipelineWorkspaceDeclaration = new PipelineWorkspaceDeclaration();
                 pipelineWorkspaceDeclaration.setName(jsonObject.getString("name"));
                 pipelineWorkspaces.add(pipelineWorkspaceDeclaration);
             }
        }
        return pipelineWorkspaces;
    }
    private List<WorkspaceBinding> getPipelineRunWorkspaces(JSONArray workSpaceParamArray) {
        List<WorkspaceBinding> list=new ArrayList<>();
        if(workSpaceParamArray ==null){
            return list;
        }
        for(int i=0;i<workSpaceParamArray.size();i++){
            JSONObject jsonObject = workSpaceParamArray.getJSONObject(i);
            if(jsonObject.containsKey("name") && jsonObject.containsKey("type")){
                String type= jsonObject.getString("type");
                String name=jsonObject.getString("name");
                WorkspaceBinding config=new WorkspaceBinding();
                if(type.equals("secret")){
                    config.setName(name);
                    SecretVolumeSource dockerVolumeSource=new SecretVolumeSource();
                    dockerVolumeSource.setSecretName(name);
                    config.setSecret(dockerVolumeSource);
                    list.add(config);
                }else if (type.equals("claim")){
                    config.setName(name);
                    PersistentVolumeClaimVolumeSource volumeSource = new PersistentVolumeClaimVolumeSource();
                    volumeSource.setClaimName(name);
                    config.setPersistentVolumeClaim(volumeSource);
                    list.add(config);
                }
            }
        }
        return  list;
    }
    public DataResult<PipelineDetailsDTO> queryCustomJobDetails(String runId, String taskId) {
        CustomTaskRecord record = customTaskRecordDao.findByOptions(runId, taskId);
        if (record == null) {
            return DataResultBuild.fail("查询不到构建流水线任务信息!");
        } else {
            PipelineDetailsDTO dto = new PipelineDetailsDTO();
            BuildResult buildResult = record.getBuildResult();
            if(buildResult!=null){
                dto.setResult(record.getBuildResult().getState());
            }
            dto.setRunId(record.getRunId());
            dto.setTaskId(record.getTaskId());
            //dto.setLogUrl(record.getBuildResult().getLogUrl());
            //dto.setCommonParams(create(record));
            return DataResultBuild.success(dto);
        }
    }

    public Template getPipelineTemplate() {
        Template template = new Template();
        Map<String, String> nodeSelector = Maps.newHashMap();
        nodeSelector.put("use", "build");
        template.setNodeSelector(nodeSelector);
        return template;
    }


    /**
     * 验证Task对象的关键字段是否完整
     */
    private void validateTaskFields(Task task) {
        // 验证元数据是否存在
        if (task.getMetadata() == null) {
            throw new IllegalArgumentException("YAML缺少metadata字段");
        }
        // 验证任务名称是否存在
        if (task.getMetadata().getName() == null || task.getMetadata().getName().trim().isEmpty()) {
            throw new IllegalArgumentException("metadata.name不能为空（任务名称必填）");
        }
        // 验证spec是否存在（至少需要空spec，否则部署无意义）
        if (task.getSpec() == null) {
            throw new IllegalArgumentException("YAML缺少spec字段（任务配置必填）");
        }
        // 可选：验证steps是否存在（根据业务需求决定是否强制）
        if (task.getSpec().getSteps() == null || task.getSpec().getSteps().isEmpty()) {
            throw new IllegalArgumentException("spec.steps不能为空（至少需要一个步骤）");
        }
    }

    //合并参数
    private Map<String, Object> mergeParams(CustomPipelineRunDTO customPipelineRunDTO) {
        Map<String, Object> customParams = customPipelineRunDTO.getCustomParams();
        Map<String, Object> yamlCommonParams = customPipelineRunDTO.getYamlCommonParams();
        Map<String, Object> mergedMap = new HashMap<>(yamlCommonParams);
        if (customParams != null) {
            mergedMap.putAll(customParams);
        }
        return mergedMap;
    }

    /**
     * 获取pipeline任务参数，并且给参数赋值，过滤掉task中不存在的参数
     *
     * @param customPipelineRunDTO
     * @param taskParamNames
     * @return
     */
    private List<Param> getRunParamList(CustomPipelineRunDTO customPipelineRunDTO, List<String> taskParamNames) {
        Map<String, Object> mergedMap = mergeParams(customPipelineRunDTO);
        List<Param> list = new ArrayList<>();
        if (taskParamNames == null) {
            return list;
        }
        for (String taskParamName : taskParamNames) {
            if (taskParamName.equals("buildNum")) {
                Object value = mergedMap.get(taskParamName);
                String buildNum = value != null ? value.toString() : "";
                if (StringUtils.isEmpty(buildNum)) {
                    LocalDateTime localDateTime = LocalDateTime.now();
                    buildNum = DateUtil.formatDateTime(localDateTime, DateUtil.DATETIMEPATTERN);;
                }
                list.add(new Param("buildNum", new ArrayOrString(buildNum)));
            } else if (taskParamName.equals("updateArtifactsUrl")) {
                list.add(new Param("updateArtifactsUrl", new ArrayOrString(updateArtifactsUrl)));
            } else if (taskParamName.equals("updateProcessUrl")) {
                list.add(new Param("updateProcessUrl", new ArrayOrString(updateProcessUrl)));
            } else if (taskParamName.equals("codeSourceUrl")) {
                String codeSourceUrl = getCodeSourceUrl(customPipelineRunDTO);
                list.add(new Param("codeSourceUrl", new ArrayOrString(codeSourceUrl)));
            } else {
                Object value = mergedMap.get(taskParamName);
                String valueStr = value != null ? value.toString() : "";
                list.add(new Param(taskParamName, new ArrayOrString(valueStr)));
            }
        }
        return list;
    }

    private String getCodeSourceUrl(CustomPipelineRunDTO customPipelineRunDTO){
        PipelineInfo pipelineInfo = customPipelineRunDTO.getPipelineInfo();
        String appName="";
        String productCode= "P000398";
        if(pipelineInfo!=null){
            appName = pipelineInfo.getAppName();
            productCode = StringUtils.isNotEmpty(pipelineInfo.getProductCode())?pipelineInfo.getProductCode():productCode;
        }

        String branchName="";
        if(customPipelineRunDTO.getDepositoryInfos()!=null){
            branchName = customPipelineRunDTO.getDepositoryInfos().get(0).getBranchName();
        }

        String result = new StringBuilder().append(codeSourceUrlPre).append(productCode).append("/").append(appName).append("/").append(branchName).append("/resource.zip").toString();
        return result;
    }

    private List<ParamSpec> getParamSpec(CustomPipelineRunDTO customPipelineRunDTO) {
        Map<String, Object> mergedMap = mergeParams(customPipelineRunDTO);
        List<ParamSpec> list = new ArrayList<>();
        mergedMap.forEach((key, value) -> {
            ArrayOrString arrayOrString = new ArrayOrString("null");
            ParamSpec paramSpec = new ParamSpec(arrayOrString, null, key, null, null);
            list.add(paramSpec);
        });
        return list;
    }


    //设置pipeline task
    private List<PipelineTask> setPipelineTasks(CustomPipelineRunDTO customPipelineRunDTO, String taskName, List<String> taskParamNames) {
        List<PipelineTask> list = new ArrayList<>();
        PipelineTask task = new PipelineTask();
        task.setName(taskName);
        if(hasWorkSpaceConfig(customPipelineRunDTO)){
            JSONArray workSpaceParamArray=getWorkSpaceParam(customPipelineRunDTO);
            task.setWorkspaces(getPipelineTaskWorkspaces(workSpaceParamArray));
        }

        TaskRef taskRef = new TaskRef();
        taskRef.setName(taskName);
        task.setTaskRef(taskRef);
        task.setParams(getRunParamList(customPipelineRunDTO, taskParamNames));
        list.add(task);
        return list;
    }


    //设置finally task
    List<PipelineTask> setFinallyTask(CustomPipelineRunDTO customPipelineRunDTO) {
        List<PipelineTask> list = new ArrayList<>();
        String taskName = TektonPipelineName.custom_build_finally_task.getName();
        List<Param> finallyParams =new ArrayList<Param>();
        PipelineTask task = new PipelineTask();
        task.setName(taskName);
        finallyParams =getFinallyParams(customPipelineRunDTO);
        task.setParams(finallyParams);
        TaskRef taskRef = new TaskRef();
        taskRef.setName(taskName);
        task.setTaskRef(taskRef);
        list.add(task);
        return list;
    }

    private List<Param> getFinallyParams(CustomPipelineRunDTO customPipelineRunDTO) {
        List<Param> finallyParams = new ArrayList<>();
        String codeSourceUrl=getCodeSourceUrl(customPipelineRunDTO);
        String runId = customPipelineRunDTO.getRunId();
        String taskId = customPipelineRunDTO.getTaskId();
        Param runIdParam = new Param("runId", new ArrayOrString(runId));
        finallyParams.add(runIdParam);
        Param taskIdParam = new Param("taskId", new ArrayOrString(taskId));
        finallyParams.add(taskIdParam);
        Param status = new Param("aggregateTasksStatus", new ArrayOrString("$(tasks.status)"));
        finallyParams.add(status);
        Param updateResultUrlParam = new Param("updateResultUrl", new ArrayOrString(updateResultUrl));
        finallyParams.add(updateResultUrlParam);
        Param codeSourceUrlParam = new Param("codeSourceUrl", new ArrayOrString(codeSourceUrl));
        finallyParams.add(codeSourceUrlParam);
        Param currentDayLogUrlParam = new Param("currentDayLogUrl", new ArrayOrString(""));
        finallyParams.add(currentDayLogUrlParam);
        return finallyParams;
    }

}
