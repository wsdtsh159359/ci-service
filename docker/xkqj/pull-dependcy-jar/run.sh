#!/bin/sh
set -e
workdir=$1
dlType=$2
dependcyFeatureName=$3
jfrogKey=$4
# 读取package.json文件，下载应用依赖
if [ ! -f "${workdir}/code/package.json" ]; then
     echo "当前应用构建不需要下载依赖jar"
else
     mkdir -p $workdir/repository
     spec=`python2 /tmp/getDownLoadSpec.py $workdir/code/package.json "${dlType}" "${dependcyFeatureName}" "${workdir}/repository"`
     /usr/local/jfrog rt dl  --server-id=${jfrogKey} --spec="${workdir}/downSpec.json"
fi