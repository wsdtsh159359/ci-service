#!/usr/bin/env bash
set -e
# 接收参数
# 流水线触发人
triggerName=$1
# java代码打包类型
packageType=$2
# 云名称
cloudName=$3
# 应用名称
appName=$4
# 分支名称
branch=$5
# sql脚本的版本
sql_build_version=$6
# 构建编号
buildNum=$7
# 源码仓库地址
scmUrl=$8
# mvn编译环境变量
mvnEnv=$9
# 是否包含单元测试
includeUnittest=${10}
# 单元测试打包类型
unittestpackageType=${11}
# 是否包含demo数据打包
includeDemo=${12}
# 特性feature名称,例如:devfi/patchfi....
featureName=${13}
#if [ ! -z "${14}" ]; then
#   jdkVersion=${14}
#   export JAVA_HOME=/usr/local/$jdkVersion
#   export PATH=$JAVA_HOME/bin:/usr/local/sbin:/usr/local/bin:/usr/sbin:/usr/bin:/sbin:/bin:$MAVEN_HOME/bin
#fi
echo "当前java版本"
java -version
#echo $JAVA_HOME
#mvn -v
# 业务逻辑处理
accurate_jvmArgsParam=`cat ../accurate_jvmArgs.txt`
export accurate_jvmArgs=$accurate_jvmArgsParam
echo "accurate_jvmArgs:"$accurate_jvmArgs
commitId=`cat ../commitId.txt`
chmod +x /tmp/build.sh
formatDate=`git log --pretty=format:"%ad" -n1 --date=format:'%Y-%m-%d %H:%M:%S'`
commitDate=`date -d "${formatDate}" +%s`
email=`git log --pretty=format:"%ce" -n1`
triggerName=$triggerName
authorName=`git log --pretty=format:"%an" -n1`
#tee $(results.commitDate.path)
#echo -n "$commitDate" > $(results.commitDate.path)
#echo -n "$email" > $(results.email.path)
#echo -n "$authorName" > $(results.authorName.path)
needJar="true"
needDm="false"
dataModelPath=""
# 根据打包类型选择生成的zip包
if [  "$packageType" == "all" ];then
   needDm="true"
   needJar="true"
   dataModelPath="/workspace/$appName/datamodel/$cloudName"
elif [  "$packageType" == "datamodel" ];then
   needDm="true"
   needJar="false"
   dataModelPath="/workspace/$appName/datamodel/$cloudName"
else
   echo "只打包java代码"
fi
echo "**************************"
echo "【开始业务代码、元数据编译】"
/tmp/build.sh $cloudName-$appName /workspace/$appName $packageType /tmp/bos-upgrade-1.0.jar "${dataModelPath}" $branch $sql_build_version 172.17.54.12:1180/devops/build:20230317 $buildNum $commitId $cloudName $appName $scmUrl $triggerName true $mvnEnv
if [  -d "code" ];then
   cd code&&zip -rq resource.zip *&&mv resource.zip ../
   cd ..
fi
if [  -d "configuration" ]; then
   echo "打包configuration配置文件"
   mkdir -p zip/config||true
   echo GenerateNum=$buildNum >> ./configuration/package.properties
   echo CommitId=$commitId>> ./configuration/package.properties
   echo AppName=$appName >> ./configuration/package.properties
   echo ZipId=$cloudName-$appName-config.$branch.$buildNum >> ./configuration/package.properties
   echo CloudName=$cloudName >> ./configuration/package.properties
   echo BranchName=$branch >> ./configuration/package.properties
   echo ProjectName=$cloudName-$appName >> ./configuration/package.properties
   echo ZipName=$cloudName-$appName-config.zip >> ./configuration/package.properties
   current_time_ge=`date '+%Y-%m-%d %H-%M-%S'`
   echo GenerateTime=$current_time_ge >> ./configuration/package.properties
   cd configuration
   zip -rq $cloudName-$appName-config.zip *&&mv $cloudName-$appName-config.zip ../zip/config/
   cd ..
fi
if [  -f "datamodel/hotswap.json" ];then
   echo "**************************"
   echo "【开始热部署打包】"
   cd zip
   rm -rf $cloudName-$appName
   unzip $cloudName-$appName-dm-$sql_build_version.zip
   rm -rf $cloudName-$appName-dm-$sql_build_version.zip
   mkdir -p hotswap
   python /tmp/hotswap.py ../datamodel/hotswap.json ../code/build/$cloudName-$appName/jar/ ./hotswap/
   cp -rf ../datamodel/hotswap.json .
   zip -r $cloudName-$appName-dm-$sql_build_version.zip datamodel hotswap hotswap.json
   cd ..
   echo "【热部署打包结束 "
else
   echo "没有热部署文件！"
fi
if [  -f "code/proguard.pro" ];then
    echo "**************************"
    echo "【开始代码混淆】"
    jarPath=code/build/$cloudName-$appName/jar
    proguardPath=/tmp/proguard
    mkdir -p $proguardPath&& chmod 777 $proguardPath
    jarfile=`find $jarPath -name '*.jar'`
    for file in $jarfile
    do
        count=$(zipinfo $jarPath/$file|grep .class|wc -l)
        if [  "${count}" == "0" ];then
            cp $file $proguardPath
        else
            # 拷贝混淆txt文件
            proguardDict = "proguard-dict-o.txt"
            cp -f /tmp/proguard/bin/${proguardDict} $jarPath/
            # 执行代码混淆
            proguardJarPath=/tmp/proguard/lib
            java -jar $proguardJarPath/proguard.jar code/proguard.pro -libraryjars $proguardJarPath -injars $jarPath/$file -outjars $proguardPath/$file -obfuscationdictionary $proguardDict
            jar -i $proguardPath/$file
        fi
    done
    # 解压zip包，然后删除掉
    unzip -q zip/$cloudName-$appName.zip
    rm -rf zip/$cloudName-$appName.zip
    # 删除原有jar包
    rm -rf zip/$cloudName-$appName/$cloudName-$appName/*.jar
    # 移动混淆后的jar包过来
    mv $proguardPath/*.jar zip/$cloudName-$appName/$cloudName-$appName/
    # 压缩为混淆后的zip包
    cd zip/$cloudName-$appName/&&zip -rq $cloudName-$appName.zip $cloudName-$appName/*&&mv $cloudName-$appName.zip ../
    cd ../..
    echo "【代码混淆结束】"
else
    echo "没有代码混淆文件！"
fi
chmod a+x /tmp/unittestBuild.sh
if [  -d "unittest/code/" ];then
       echo "**************************"
       echo "【开始单元测试代码、元数据编译】"
       if [  "$includeUnittest" == "true" ];then
            testModuleName=$cloudName-$appName-unittest
            needUnittestPackageAll="true"
            echo "单元测试构建类型:${unittestpackageType}"
            if [  "$unittestpackageType" == "app" ];then
                needUnittestPackageAll="false"
            fi
            /tmp/unittestBuild.sh ${testModuleName} ${testModuleName}  /workspace/$appName $needUnittestPackageAll "null" /tmp/bos-upgrade-1.0.jar /workspace/$appName/unittest/datamodel $sql_build_version $cloudName $unittestpackageType $mvnEnv $branch
            if [  "$branch" == "release" ];then
               symbol="baseline_smoke-$cloudName-$appName"
            else
               symbol="${featureName}-$cloudName-$appName"
            fi
            echo '{"commitId":"$commitId","branchName":"${branch}","buildNum":"${buildNum}","symbol":"${symbol}"}'>unittest/buildInfo.json
            cd unittest&&zip -rq test-resource.zip *&&mv test-resource.zip ../
            cd ..
       fi
else
   echo "当前应用没有单元测试代码需要构建"
fi
if [  -d "unittest/demo" ];then
        echo "**************************"
        echo "【开始预置数据打包】"
        if [  "${includeDemo}" == "true" ];then
              echo "【开始预置数据打包】"
              testModuleName=$cloudName-$appName-demo
              /tmp/unittestBuild.sh ${testModuleName} ${testModuleName}  /workspace/$appName "true" "null" /tmp/bos-upgrade-1.0.jar /workspace/$appName/unittest/demo $sql_build_version $cloudName "datamodel" $mvnEnv $branch
        fi
fi
