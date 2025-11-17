#!/bin/sh
set -e
buildType=$1
runId=$2
taskId=$3
buildNum=$4
appName=$5
artifactoryUrl=$6
updateArtifactsUrl=$7
if [  "${buildType}" == "build" ]; then
    python3 /tmp/updateBuildArtifactsInfo.py "${runId}" "${taskId}" $buildNum "/workspace/${appName}/zip" "${artifactoryUrl}" "${updateArtifactsUrl}"
else
    echo "review构建不上传制品信息"
fi