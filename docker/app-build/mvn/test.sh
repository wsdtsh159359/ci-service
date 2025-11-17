#!/usr/bin/env bash
        set -e
        commitId=`cat ../commitId.txt`
        chmod +x ../script/tekton/cosmic/bos/build.sh
        formatDate=`git log --pretty=format:"%ad" -n1 --date=format:'%Y-%m-%d %H:%M:%S'`
        commitDate=`date -d "${formatDate}" +%s`
        email=`git log --pretty=format:"%ce" -n1`
        triggerName=$(params.triggerName)
        authorName=`git log --pretty=format:"%an" -n1`
        tee $(results.commitDate.path)
        echo -n "$commitDate" > $(results.commitDate.path)
        echo -n "$email" > $(results.email.path)
        echo -n "$authorName" > $(results.authorName.path)
        needJar="true"
        needDm="false"
        dataModelPath=""
        # 根据打包类型选择生成的zip包
        if [  "$(params.packageType)" == "all" ];then
           needDm="true"
           needJar="true"
           dataModelPath="/workspace/$(params.appName)/datamodel/$(params.cloudName)"
        elif [  "$(params.packageType)" == "datamodel" ];then
           needDm="true"
           needJar="false"
           dataModelPath="/workspace/$(params.appName)/datamodel/$(params.cloudName)"
        else
           echo "只打包java代码"
        fi
        echo "**************************"
        echo "【开始业务代码、元数据编译】"
        ../script/tekton/cosmic/bos/build.sh $(params.cloudName)-$(params.appName) /workspace/$(params.appName) $(params.packageType) /workspace/script/tekton/cosmic/bos-upgrade-1.0.jar $dataModelPath $(params.branch) $(params.sql_build_version) 172.17.54.12:1180/devops/build:20230317 $(params.buildNum) $commitId $(params.cloudName) $(params.appName) $(params.scmUrl) $triggerName true $(params.mvnEnv)
        if [  -d "code" ];then
           cd code&&zip -rq resource.zip *&&mv resource.zip ../
           cd ..
        fi
        echo "**************************"
        echo "【开始单元测试代码、元数据编译】"
        chmod a+x ../script/tekton/cosmic/bos/unittestBuild.sh
        if [  -d "unittest/code/" ];then
               if [  "$(params.includeUnittest)" == "true" ];then
                    testModuleName=$(params.cloudName)-$(params.appName)-unittest
                    needUnittestPackageAll="false"
                    if [  "$(params.unittestpackageType)" == "all" ];then
                        needUnittestPackageAll="true"
                    fi
                    ../script/tekton/cosmic/bos/unittestBuild.sh $(params.cloudName)-$(params.appName) $testModuleName /workspace/$(params.appName) $needUnittestPackageAll /workspace/script/tekton/cosmic/bos-upgrade-1.0.jar /workspace/$(params.appName)/unittest/datamodel $(params.sql_build_version) $(params.cloudName) $(params.unittestpackageType) $(params.mvnEnv)
                    if [  "$(params.branch)" == "release" ];then
                       symbol="baseline_smoke-$(params.cloudName)-$(params.appName)"
                    else
                       symbol="${featureName}-$(params.cloudName)-$(params.appName)"
                    fi
                    echo '{"commitId":"$commitId","branchName":"$(params.branch)","buildNum":"$(params.buildNum)","symbol":"${symbol}"}'>unittest/buildInfo.json
                    cd unittest&&zip -rq test-resource.zip *&&mv test-resource.zip ../
                    cd ..
               fi
        else
           echo "当前应用没有单元测试代码需要构建"
        fi
        echo "**************************"
        echo "【开始预置数据打包】"
        if [  -d "unittest/demo" ];then
                if [  "$(params.includeDemo)" == "true" ];then
                      echo "【开始单元测试代码、元数据编译】"
                      testModuleName=$(params.cloudName)-$(params.appName)-demo
                      ../script/tekton/cosmic/bos/unittestBuild.sh $(params.cloudName)-$(params.appName) $testModuleName /workspace/$(params.appName) true /workspace/script/tekton/cosmic/bos-upgrade-1.0.jar /workspace/$(params.appName)/unittest/demo $(params.sql_build_version) $(params.cloudName) $(params.unittestpackageType) $(params.mvnEnv)
                fi
        fi