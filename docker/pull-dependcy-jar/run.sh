#!/bin/sh
set -xe

appName=$1
dlType=$2
dependcyFeatureName=$3
jfrogKey=$4
productType=$5
# 读取package.json文件，下载应用依赖
if [ ! -f "code/package.json" ]; then
     echo "当前应用构建不需要下载依赖jar"
else
     mkdir -p repository
     spec=`python2 /tmp/createSpec.py /workspace/$appName/code/package.json "$dlType" "$dependcyFeatureName" "/workspace/$appName/repository" $productType`
     /usr/local/jfrog rt dl  --threads=10  --server-id=$jfrogKey --spec="./downSpec.json" --flat=true
fi