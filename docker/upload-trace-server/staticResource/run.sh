#!/bin/sh

cloudName=$1
appName=$2
branchName=$3
buildNum=$4
scmUrl=$5
commitId=`cat ../commitId.txt`
artifactoryUrl=$6
triggerName=$7
buildTime=`date '+%Y%m%d%H%M%S'`
productNum=$8
appMD5=$9
isTest=${10}
if [  "$isTest" == "true" ]; then
   python3 /tmp/reportToTraceServerTest.py $cloudName $appName $branchName $buildNum $scmUrl $commitId $artifactoryUrl $triggerName $buildTime   $appMD5   $productNum
else
   python3 /tmp/reportToTraceServerProd.py $cloudName $appName $branchName $buildNum $scmUrl $commitId $artifactoryUrl $triggerName $buildTime   $appMD5   $productNum
fi