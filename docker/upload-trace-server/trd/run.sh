#!/bin/sh

buildType=$1
cloudName=$2
appName=$3
packageType=$4
sql_build_version=$5
branchName=$6
buildNum=$7
scmUrl=$8
commitId=`cat ../commitId.txt`
artifactoryUrl=$9
triggerName=${10}
buildTime=${11}
imageTag=${12}
jfrogKey=${13}
buildImageVersion=${14}
dlType=${15}
dependcyFeatureName=${16}
productNum=${17}
isTest=${18}
if [  "$buildType" == "build" ]; then
    jarDirPath="null"
    jarZipExsit="false"
    appMD5="null"
    if [  -d "code/" ]; then
         jarDirPath="code/build/$cloudName-$appName/jar/"
         jarZipExsit="true"
         if [  -f "zip/app/$cloudName-$appName.zip" ]; then
            appMD5=$(md5sum zip/app/$cloudName-$appName.zip)
            appMD5="${appMD5%% *}"
         fi
    fi
    dmZipExsit="false"
    dmMD5="null"
    if [  "$packageType" == "all" ] ||  [  "$packageType" == "datamodel" ] ;then
        if [  -d "datamodel/" ]; then
             datamodelPath="code/build/$cloudName-$appName/jar/"
             dmZipExsit="true"
             if [  -f "zip/dm/$cloudName-$appName-dm-$sql_build_version.zip" ]; then
                dmMD5=$(md5sum zip/dm/$cloudName-$appName-dm-$sql_build_version.zip)
                dmMD5="${dmMD5%% *}"
             fi

        fi
    fi
    if [  "$isTest" == "true" ]; then
       python3 /tmp/reportToTraceServerTest.py $jarDirPath $jarZipExsit $dmZipExsit $cloudName $appName $branchName $buildNum $scmUrl $commitId $artifactoryUrl $triggerName $buildTime  $imageTag $sql_build_version $appMD5 $dmMD5 $jfrogKey $buildImageVersion $dlType $dependcyFeatureName $productNum
    else
       python3 /tmp/reportToTraceServerProd.py $jarDirPath $jarZipExsit $dmZipExsit $cloudName $appName $branchName $buildNum $scmUrl $commitId $artifactoryUrl $triggerName $buildTime  $imageTag $sql_build_version $appMD5 $dmMD5 $jfrogKey $buildImageVersion $dlType $dependcyFeatureName $productNum
    fi
else
       echo "review构建不上传追溯系统"
fi