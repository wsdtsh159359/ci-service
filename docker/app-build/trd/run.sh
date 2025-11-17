#!/usr/bin/env bash
set -e
# mvn编译环境变量
currentPath=$1
mvnEnv=$2
cloudName=$3
appName=$4
echo "查看当前代码目录结构"
ls -a
# 业务逻辑处理
commitId=`cat ../commitId.txt`
chmod +x /tmp/bosTrdBuild.sh
formatDate=`git log --pretty=format:"%ad" -n1 --date=format:'%Y-%m-%d %H:%M:%S'`
commitDate=`date -d "${formatDate}" +%s`
email=`git log --pretty=format:"%ce" -n1`
triggerName=$triggerName
authorName=`git log --pretty=format:"%an" -n1`
echo "**************************"
echo "【开始三方包编译】"
/tmp/bosTrdBuild.sh $currentPath $mvnEnv $cloudName $appName