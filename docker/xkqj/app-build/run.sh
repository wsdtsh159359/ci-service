#!/usr/bin/env bash
set -xe
workdir=$1
triggerName=$2
packageType=$3
cloudName=$4
appName=$5
branch=$6
sql_build_version=$7
buildImageVersion=$8
buildNum=$9
scmUrl=${10}
includeUnittest=${11}
includeDemo=${12}
webappScope=${13}
cd $workdir
commitId=`cat ../commitId.txt`
if [  -d "repository/biz" ]; then
   mkdir -p /home/jenkins/biz
   cp -rf repository/biz/*.jar /home/jenkins/biz/||true
fi
if [  -d "repository/bos" ]; then
   mkdir -p /home/jenkins/bos
   cp -rf repository/bos/*.jar /home/jenkins/bos/||true
fi
if [  -d "repository/trd" ]; then
   mkdir -p /home/jenkins/trd
   cp -rf repository/trd/*.jar /home/jenkins/trd/||true
fi
if [  -d "repository/unittest" ]; then
   mkdir -p /home/jenkins/build-unittest/biz
   cp -rf repository/unittest/*.jar /home/jenkins/build-unittest/biz||true
fi
chmod +x /tmp/appBuild.sh
formatDate=`git log --pretty=format:"%ad" -n1 --date=format:'%Y-%m-%d %H:%M:%S'`
commitDate=`date -d "${formatDate}" +%s`
email=`git log --pretty=format:"%ce" -n1`
authorName=`git log --pretty=format:"%an" -n1`
# 根据打包类型选择生成的zip包
if [  "${packageType}" == "all" ];then
   needDm="true"
   needJar="true"
elif [  "${packageType}" == "datamodel" ];then
   needDm="true"
else
   needJar="true"
   needDm="false"
fi
/tmp/appBuild.sh $cloudName-$appName /workspace/$appName $needDm /tmp/bos-upgrade-1.0.jar /workspace/$appName/datamodel/$cloudName $branch  $sql_build_version 172.17.54.12:1180/devops/build:$buildImageVersion $buildNum $commitId $cloudName $appName $.scmUrl $triggerName
if [  -d "code" ]; then
   cd code&&zip -rq resource.zip *&&mv resource.zip ../
   cd ..
fi
if [  -d "unittest/code/" ]; then
       echo "  ******************"
       echo "【开始单元测试代码编译打包】"
       if [  "${includeUnittest}" == "true" ];then
            if [  -d "repository/unittest" ]; then
                       mkdir -p /home/jenkins/build-unittest/biz
                       cp -rf repository/unittest/*.jar /home/jenkins/build-unittest/biz/
            fi
            chmod a+x /tmp/unittestBuild.sh
            testModuleName=biz-$cloudName-$appName-unittest
            /tmp/unittestBuild.sh $cloudName-$appName $testModuleName /workspace/$appName true /tmp/bos-upgrade-1.0.jar /workspace/$appName/unittest/datamodel $sql_build_version $cloudName
            cd unittest&&zip -rq test-resource.zip *&&mv test-resource.zip ../
            cd ..
       fi
else
   echo "当前应用没有单元测试代码需要构建"
fi
chmod a+x /tmp/unittestBuild.sh
if [  -d "unittest/demo" ]; then
        if [  "${includeDemo}" == "true" ];then
              testModuleName=biz-$cloudName-$appName-demo
              /tmp/unittestBuild.sh $cloudName-$appName $testModuleName /workspace/$appName true /tmp/bos-upgrade-1.0.jar /workspace/$appName/unittest/demo $sql_build_version $cloudName
        fi
fi
if [ "${webappScope}" != "false" ];then
        web_module_name="${cloudName}-${appName}-web"
        chmod +x /tmp/webBuild.sh
        /tmp/webBuild.sh $cloudName-$appName $web_module_name /workspace/$appName /workspace/$appName/datamodel/$cloudName $webappScope $sql_build_version /tmp/bos-upgrade-1.0.jar
fi