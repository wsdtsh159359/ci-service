package com.kingdee.build.agent.toolchain.tekton;

import com.kingdee.build.agent.util.FileUtils;
import io.fabric8.tekton.pipeline.v1beta1.Step;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
*@author 高伟
*@data  2022/2/14 10:54
*@description Step
**/
public class CosmicBuildStep {




    public List<Step> createSingleStep(String name, String image) throws Exception{
        List<Step> steps=new ArrayList<>();
        Step s1=new Step();
        s1.setName(name);
        s1.setImage(image);
        s1.setWorkingDir("$(params.pathToContext)");
        Resource resource = new ClassPathResource("shell/cosmicBizBuild.sh");
        File sourceFile = resource.getFile();
        String path=sourceFile.getPath();
        String shell=FileUtils.readFile(path);
        System.out.println(shell);
        String script="#!/usr/bin/env bash\n" +
                "             set -xe\n" +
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


    public static void main(String[] args) throws Exception{
        Resource resource = new ClassPathResource("shell/cosmicBizBuild.sh");
        File sourceFile = resource.getFile();
        String path=sourceFile.getPath();
        String shell=FileUtils.readFile(path);
        System.out.println(shell);
    }
}
