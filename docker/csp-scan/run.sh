#!/bin/sh
set -e
commitId=`cat commitId.txt`
email=`cat email.txt`
branch=$1
cloudName=$2
appName=$3
buildImageVersion=$4
jfrogKey=$5
buildNum=$6
dlType=$7
dependcyFeatureName=$8
productNum=$9
isStartCspScan=${10}
isTestEnv=${11}
if [  "${isStartCspScan}" == "true" ] ;then
      if [  "${isTestEnv}" == "true" ] ;then
         python3 /tmp/cspScanTest.py $cloudName-$appName "true" $buildImageVersion $commitId $jfrogKey $buildNum $dlType $dependcyFeatureName $branch $productNum $email
      else
         python3 /tmp/cspScan.py $cloudName-$appName "true" $buildImageVersion $commitId $jfrogKey $buildNum $dlType $dependcyFeatureName $branch $productNum $email
      fi
else
      echo "非基线/稳态发布分支不开启fortify及dependcy check扫描！"
fi