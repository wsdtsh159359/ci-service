#!/bin/sh
set -xe
uploadPath=$1
buildType=$2
packageType=$3
buildNum=$4
jfrogKey=$5
cloudName=$6
sourceJfrogKey=$7
includeUnittest=$8
unittestPackageType=$9
artifactsPath=$uploadPath
if [  "${buildType}" == "build" ]; then
    #if [  -d "datamodel/" ] ||  [  -d "unittest/datamodel" ]; then
    if [ "${packageType}" = "all" ] || [ "${packageType}" = "datamodel" ] || ( [ "${includeUnittest}" = "true" ] && ( [ "${unittestPackageType}" = "all" ] || [ "${unittestPackageType}" = "datamodel" ] )); then
       mkdir -p zip/dm
       mv  zip/*-1.x.zip zip/dm
       echo "开始上传元数据zip包"
       /usr/local/jfrog rt u "zip/dm/*.zip" "cosmic-build-artifacts/${artifactsPath}/${buildNum}/datamodel/" --server-id=$jfrogKey
       rm -rf  zip/*demo.zip
    fi
    if [  -d "code" ]; then
        mkdir -p zip/app
        # 删除*-unit-test.zip包
        # rm -rf zip/*-unit-test.zip||true
        # 修改三方包名称
        mv zip/bos-qing-trdlibs.zip zip/trd-qing.zip||true
        mv zip/*.zip zip/app/
        echo "开始上传业务代码zip包"
        # 上传java代码zip包
        /usr/local/jfrog rt u "zip/app/*.zip" "cosmic-build-artifacts/${artifactsPath}/${buildNum}/java/" --server-id=$jfrogKey
    fi
    echo "开始上传buildInfo.yaml"
    echo "lastest_build_num: ${buildNum}">buildInfo.yaml
    /usr/local/jfrog rt u  "buildInfo.yaml" "cosmic-build-artifacts/${artifactsPath}/" --server-id=$jfrogKey
else
    echo "review构建不上传zip包"
fi
if [  -d "unittest/code" ]; then
       if [  "${includeUnittest}" == "true" ]; then
          echo "开始上传单元测试源码包"
          /usr/local/jfrog rt u "./test-resource.zip" "cosmic-sonarscan-resource/${artifactsPath}/" --server-id=$sourceJfrogKey||true
       else
          echo "未指定输出单元测试包，无需上传"
       fi
fi
if [  -d "code/" ]; then
      echo "开始上传业务代码源码包"
      /usr/local/jfrog rt u "./resource.zip" "cosmic-sonarscan-resource/${artifactsPath}/" --server-id=$sourceJfrogKey||true
fi