#!/bin/sh
set -xe
buildType=$1
cloudName=$2
appName=$3
dependcyFeatureName=$4
jfrogKey=$5
productType=$6
if [  "${buildType}" == "build" ]; then
  if [  -d "code/" ]; then
     echo "查看要上传的jar目录:"
     ls -a ./code/build/$cloudName-$appName/jar/
     /usr/local/jfrog rt u  "code/build/$cloudName-$appName/jar/*.jar" "cosmic-build-dependencies/$dependcyFeatureName/share/$productType-build/$productType-dev-env/mservice/lib/$productType/" --server-id=$jfrogKey
     echo "【上传应用jar依赖完成】"
  fi
  if [  -d "unittest/code/build/" ]; then
        /usr/local/jfrog rt u "unittest/code/build/$productType-$cloudName-$appName-unittest/jar/*.jar" "cosmic-build-dependencies/$dependcyFeatureName/share/$productType-build/$productType-unittest-env/mservice/lib/$productType/" --server-id=$jfrogKey
  else
     echo "没有发现单元测试编译包"
  fi
else
   echo "review构建不上传依赖jar"
fi