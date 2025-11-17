#!/bin/sh
set -e
runId=$1
taskId=$2
buildNum=$3
buildImageVersion=$4
scriptUrl=$5
scriptBranch=$6
invokeType=$7
updateProcessUrl=$8
workspace=$9
commitId=`cat $workspace/longcommitId.txt`
python3 /tmp/updateBuildProcessInfo.py $runId $taskId "2" $buildNum $buildImageVersion  $scriptUrl $scriptBranch $commitId "null" $invokeType $updateProcessUrl