#!/usr/bin/env bash
set -e
# 接收参数
# 流水线触发人
triggerName=$1
# java代码打包类型
packageType=$2
# 云名称
cloudName=$3
# 应用名称
appName=$4
# 分支名称
branch=$5
# sql脚本的版本
sql_build_version=$6
# 构建编号
buildNum=$7
# 源码仓库地址
scmUrl=$8
# mvn编译环境变量
mvnEnv=$9
# 是否包含单元测试
includeUnittest=${10}
# 单元测试打包类型
unittestpackageType=${11}
# 是否包含demo数据打包
includeDemo=${12}
# 特性feature名称,例如:devfi/patchfi....
featureName=${13}


# 业务逻辑处理
commitId=`cat ../commitId.txt`
chmod +x /tmp/build.sh
formatDate=`git log --pretty=format:"%ad" -n1 --date=format:'%Y-%m-%d %H:%M:%S'`
commitDate=`date -d "${formatDate}" +%s`
email=`git log --pretty=format:"%ce" -n1`
triggerName=$triggerName
authorName=`git log --pretty=format:"%an" -n1`
#tee $(results.commitDate.path)
#echo -n "$commitDate" > $(results.commitDate.path)
#echo -n "$email" > $(results.email.path)
#echo -n "$authorName" > $(results.authorName.path)
needJar="true"
needDm="false"
dataModelPath=""
# 根据打包类型选择生成的zip包
if [  "$packageType" == "all" ];then
   needDm="true"
   needJar="true"
   dataModelPath="/workspace/$appName/datamodel/$cloudName"
elif [  "$packageType" == "datamodel" ];then
   needDm="true"
   needJar="false"
   dataModelPath="/workspace/$appName/datamodel/$cloudName"
else
   echo "只打包java代码"
fi
echo "**************************"
echo "【开始业务代码、元数据编译】"
/tmp/build.sh $cloudName-$appName /workspace/$appName $packageType /tmp/bos-upgrade-1.0.jar "${dataModelPath}" $branch $sql_build_version 172.17.54.12:1180/devops/build:20230317 $buildNum $commitId $cloudName $appName $scmUrl $triggerName true $mvnEnv

