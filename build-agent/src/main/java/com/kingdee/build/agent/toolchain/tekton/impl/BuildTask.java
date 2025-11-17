package com.kingdee.build.agent.toolchain.tekton.impl;



import io.fabric8.kubernetes.api.model.ObjectMeta;
import io.fabric8.tekton.client.TektonClient;
import io.fabric8.tekton.pipeline.v1beta1.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 构建Task
 */
@Component
public class BuildTask  {

    /**
     * tekton yaml文件路径
     */
    @Value(value = "${tekton.yamlFile.path}")
    private String yamlFilePath;





//    public Task createSingleContainer(TektonClient tkn, CustomTaskRunDTO customTaskDTO) {
//        Task task = new Task();
//        task.setApiVersion("tekton.dev/v1beta1");
//        task.setKind("Task");
//        ObjectMeta meta = new ObjectMeta();
//        meta.setName("test");
//        task.setMetadata(meta);
//        TaskSpec spec = new TaskSpec();
//        spec.setParams(getParams(customTaskDTO.getParams()));
//        return null;
//    }

    private void outPutConfigTxYaml(Task task) throws IOException {
//        File file=new File(yamlFilePath+task.getMetadata().getName()+".yaml");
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
//        representer.addClassTag(Task.class, Tag.MAP);
//
//        Yaml yaml = new Yaml(representer, options);
//        yaml.dump(task, writer);
    }

//    public void main(String[] args) throws IOException{
//        KubernetesClient client=new DefaultKubernetesClient();
//        TektonClient tkn = client.adapt(TektonClient.class);
//        Task task=new Task();
//        task.setApiVersion("tekton.dev/v1beta1");
//        task.setKind("Task");
//        ObjectMeta meta=new ObjectMeta();
//        meta.setName("fi-calx");
//        task.setMetadata(meta);
//        TaskSpec spec=new TaskSpec();
//        spec.setParams(getParams());
//        spec.setResources(getTaskResources());
//        spec.setSteps(getSteps());
//        task.setSpec(spec);
//        outPutConfigTxYaml(task);
//        Task taskExsit=tkn.v1beta1().tasks().inNamespace("default").withName("fi-calx").get();
//        System.out.println("当前Task存在,开始更新");
//        tkn.v1beta1()
//                .tasks()
//                .inNamespace("default")
//                .load(new File("D:\\tekton\\task.yaml"))
//                .createOrReplace(task);
//
//    }

    private List<Step> getSteps(){
        List<Step> steps=new ArrayList<>();

        return steps;
    }

    private  List<ParamSpec> getParams(Map<String,String> params) {
        List<ParamSpec> list = new ArrayList<>();
        params.forEach((key,value)->{
            list.add(new ParamSpec(null,key,value,null));
        });
        return list;
    }

    private static TaskResources getTaskResources() {
        TaskResources resources = new TaskResources();
        List<TaskResource> inputs = new ArrayList<>();
        TaskResource resource = new TaskResource();
        resource.setName("repo");
        resource.setType("git");
        inputs.add(resource);
        resources.setInputs(inputs);
        return resources;
    }


    private static List<Step> getCosmicSteps() {
        List<Step> steps = new ArrayList<>();
        Step s1 = new Step();
        s1.setName("app-build");
        s1.setImage("172.17.54.12:1180/kingdee/build:4.0.012-jfrog");
        s1.setWorkingDir("$(params.pathToContext)");
        String script = "#!/usr/bin/env bash\n" +
                "             set -xe\n" +
                "             sleep 120s\n" +
                "             echo \"Begin build\"\n" +
                "             echo \"current dir:\"\n" +
                "             echo $(pwd)\n" +
                "             trdlib=/home/jenkins/trd\n" +
                "             boslib=/home/jenkins/bos\n" +
                "             bizlib=/home/jenkins/biz\n" +
                "             function do_loop_mkdir(){\n" +
                "             for i in $* ;\n" +
                "             do  \n" +
                "                 if [[ ! -d $i ]]; then\n" +
                "                     mkdir -p $i\n" +
                "                 fi\n" +
                "             done  \n" +
                "             }\n" +
                "             function update_parrent_gradle_config(){\n" +
                "                 local_code_path=$1\n" +
                "                 find ${local_code_path} -name \"config.gradle\" -type f |xargs sed -i 's#^[ \\t]*trd[ \\t]*:.*[ \\t]*$#    trd:'\\'$trdlib\\'',#g'\n" +
                "                 find ${local_code_path} -name \"config.gradle\" -type f |xargs sed -i 's#^[ \\t]*boscorelib[ \\t]*:.*[ \\t]*$#    boscorelib:'\\'$boslib\\'',#g'\n" +
                "                 find ${local_code_path} -name \"config.gradle\" -type f |xargs sed -i 's#^[ \\t]*bos[ \\t]*:.*[ \\t]*$#    bos:'\\'$boslib\\'',#g'\n" +
                "                 find ${local_code_path} -name \"config.gradle\" -type f |xargs sed -i 's#^[ \\t]*outputdir[ \\t]*:.*[ \\t]*$#    outputdir:'\\'$jar_path\\''#g'\n" +
                "                 find ${local_code_path} -name \"config.gradle\" -type f |xargs sed -i 's#^[ \\t]*currentapp[ \\t]*:.*[ \\t]*$#    currentapp:'\\'$jar_path\\'',#g'\n" +
                "                 find ${local_code_path} -name \"config.gradle\" -type f |xargs sed -i 's#^[ \\t]*qing_trd[ \\t]*:.*[ \\t]*$#    qing_trd:'\\'$trdlib\\'',#g'\n" +
                "                 find ${local_code_path} -name \"config.gradle\" -type f |xargs sed -i 's#^[ \\t]*biz[ \\t]*:.*[ \\t]*$#    biz:'\\'$bizlib\\'',#g'\n" +
                "             }\n" +
                "             function update_child_gradle_config(){\n" +
                "                 local_code_path=$1\n" +
                "                 find ${local_code_path} -name \"build.gradle\"  -type f |xargs sed -i 's#^[ \\t]*def[ \\t]*trd[ \\t]*=.*[ \\t]*$#    def trd='\\'$trdlib\\''#g'\n" +
                "                 find ${local_code_path} -name \"build.gradle\"  -type f |xargs sed -i 's#^[ \\t]*def[ \\t]*boscorelib[ \\t]*=.*[ \\t]*$#    def boscorelib='\\'$boslib\\''#g'\n" +
                "                 find ${local_code_path} -name \"build.gradle\"  -type f |xargs sed -i 's#^[ \\t]*def[ \\t]*bos[ \\t]*=.*[ \\t]*$#    def bos='\\'$boslib\\''#g'\n" +
                "                 find ${local_code_path} -name \"build.gradle\"  -type f |xargs sed -i 's#^[ \\t]*def[ \\t]*outputdir[ \\t]*=.*[ \\t]*$#    def outputdir='\\'$jar_path\\''#g'\n" +
                "                 find ${local_code_path} -name \"build.gradle\"  -type f |xargs sed -i 's#^[ \\t]*def[ \\t]*currentapp[ \\t]*=.*[ \\t]*$#    def currentapp='\\'$jar_path\\''#g'\n" +
                "                 find ${local_code_path} -name \"build.gradle\"  -type f |xargs sed -i 's#^[ \\t]*def[ \\t]*qing_trd[ \\t]*=.*[ \\t]*$#    def qing_trd='\\'$trdlib\\''#g'\n" +
                "                 find ${local_code_path} -name \"build.gradle\"  -type f |xargs sed -i 's#^[ \\t]*def[ \\t]*biz[ \\t]*=.*[ \\t]*$#    def biz='\\'$bizlib\\''#g'\n" +
                "             }\n" +
                "             if [ -d \"$(params.pathToContext)/code\" ]; then\n" +
                "                 set -e\n" +
                "                 echo \"code编译\"\n" +
                "                 echo $(pwd)\n" +
                "                 build=\"/workspace/repo/code/build\"\n" +
                "                 do_loop_mkdir \"${build}\"\n" +
                "                 module_name=fi-calx\n" +
                "                 jar_path=\"${build}/${module_name}/jar\"\n" +
                "                 do_loop_mkdir \"${jar_path}\"\n" +
                "                 resource_path=\"${build}/resource\"\n" +
                "                 do_loop_mkdir \"${resource_path}\"\n" +
                "                 appType=\"app\"\n" +
                "                 update_parrent_gradle_config \"./code\"\n" +
                "                 update_child_gradle_config \"./code\"\n" +
                "                 cd  /workspace/repo/code/fi-calx-mservice&&cat build.gradle\n" +
                "                 chmod a+x /usr/local/bin/gradle\n" +
                "                 cd /workspace/repo/code/${module_name}-all\n" +
                "                 /usr/local/bin/gradle  --no-daemon buildAndDeployToLocalLib1\n" +
                "                 cd $jar_path\n" +
                "                 mv  *sources.jar $resource_path&&ls -a\n" +
                "                 dest_repo=tekton-test/fi/calx/\n" +
                "                 /usr/local/jfrog rt u \"${jar_path}/*.jar\"  ${dest_repo} --server-id=fi --flat=true   --quiet\n" +
                "             fi";
        s1.setScript(script);
        steps.add(s1);
        return steps;
    }


}
