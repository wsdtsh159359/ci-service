#!/bin/bash
set -e
# 代码模块名称
module_name=$1
# 当前文件路径
current_dir=$2
# 打包类型：all/app/dm
appType=$3
echo "当前打包类型${appType}"
# 分支名
branch=$6

# 三方包存放地址
trdlib=/home/jenkins/trd

# 镜像版本
build_image=$8
# 构建号
build_num=$9
#commitId
commitId=${10}

cloud_name=${11}
app_name=${12}
scm_url=${13}
user_name=${14}
mvn_env=${16}


# 循环创建不存在的文件目录
function do_loop_mkdir(){
for i in $* ;
do
    if [[ ! -d $i ]]; then
        mkdir -p $i
    fi
done
}



## 创建应用包
function create_apppackage()
{
    apppkg_tool=$1
    jar_path=$2
    datamodel_path=$3
    outputdir=$4
    modulename=$5
    trdlib=$6
    apptype=$7
    cloud_name=$8
    app_name=$9
    build_num=${10}
    branch=${11}
    commitid=${12}
    app_buildnumber=${13}
    echo "apppkg_tool:${apppkg_tool}"
    echo "jar_path:${jar_path}"
    echo "datamodel_path:${datamodel_path}"
    echo "outputdir:${outputdir}"
    echo "modulename:${modulename}"
    echo "trdlib:${trdlib}"
    echo "apptype:${apptype}"
    echo "cloud_name:${cloud_name}"
    echo "app_name:${app_name}"
    echo "build_num:${build_num}"
    echo "branch:${branch}"
    echo "commitid:${commitid}"
    echo "app_buildnumber:${app_buildnumber}"
    lib_path=".:${apppkg_tool}:${trdlib}/*"
    echo "[$(date "+%Y-%m-%d %H:%M:%S")] ### start archive [(${lib_path}) (${jar_path}) (${datamodel_path}) (${outputdir})] ###"
    if [ ! -f ${apppkg_tool} ]; then
        echo "[$(date "+%Y-%m-%d %H:%M:%S")] ### [(${apppkg_tool})] not exist ###"
        exit 1
    fi

    RETURN=0
    case "${apptype}" in
        all)
            if [ ! -d ${jar_path} ]; then
                echo "[$(date "+%Y-%m-%d %H:%M:%S")] ### [(${jar_path})] not exist ###"
            fi
            if [ ! -d ${datamodel_path} ]; then
                echo "[$(date "+%Y-%m-%d %H:%M:%S")] ### [(${datamodel_path})] not exist ###"
                exit 1
            fi
            ;;
        app)
            if [ ! -d ${jar_path} ]; then
                echo "[$(date "+%Y-%m-%d %H:%M:%S")] ### [(${jar_path})] not exist ###"
                exit 1
            fi
            ;;
        datamodel)
            if [ ! -d ${datamodel_path} ]; then
                echo "[$(date "+%Y-%m-%d %H:%M:%S")] ### [(${datamodel_path})] not exist ###"
                exit 1
            fi
            ;;
        *)
            if [ "x${apptype}" != "x" ]; then
                echo "Usage: checktype {all|app|datamodel}"
                exit 1
            else
                if [ ! -d ${jar_path} ]; then
                    echo "[$(date "+%Y-%m-%d %H:%M:%S")] ### [(${jar_path})] not exist ###"
                    exit 1
                fi
                if [ ! -d ${datamodel_path} ]; then
                    echo "[$(date "+%Y-%m-%d %H:%M:%S")] ### [(${datamodel_path})] not exist ###"
                    exit 1
                fi
            fi
    esac

    if [ ! -d ${outputdir} ]; then
        echo "[$(date "+%Y-%m-%d %H:%M:%S")] ### [(${outputdir})] not exist ###"
        exit 1
    fi
    if [ ! -d ${trdlib} ]; then
        echo "[$(date "+%Y-%m-%d %H:%M:%S")] ### [(${trdlib})] not exist ###"
        exit 1
    fi

    apppkg_name="${modulename}.zip"
    datamodelpkg_name="${modulename}-dm.zip"
    echo "[$(date "+%Y-%m-%d %H:%M:%S")] ### [java -cp ${lib_path} kd.bos.upgrade.AppPackage \"${jar_path}\" \"${datamodel_path}\" \"${outputdir}\" \"${modulename}\" ${app_buildnumber}] ###"
    if [ ! -z ${app_buildnumber} ]; then

        datamodelpkg_name="${modulename}-dm-${app_buildnumber}.zip"
        java -cp ${lib_path} kd.bos.upgrade.AppPackage "${jar_path}" "${datamodel_path}" "${outputdir}" "${modulename}" "${cloud_name}" "${app_name}" "${build_num}" "${branch}" "${commitId}" "${app_buildnumber}"

    else
        java -cp ${lib_path} kd.bos.upgrade.AppPackage "${jar_path}" "${datamodel_path}" "${outputdir}" "${modulename}" "${cloud_name}" "${app_name}" "${build_num}" "${branch}" "${commitId}"
    fi
    RETURN=0
    case "${apptype}" in
        all)
            if [ ! -f "${outputdir}/${modulename}.zip" ]; then
                echo "[$(date "+%Y-%m-%d %H:%M:%S")] ### Failed to compress file. [${outputdir}/${apppkg_name}] not exist###"
                RETURN=1
            fi
            if [ ! -f "${outputdir}/${datamodelpkg_name}" ]; then
                echo "[$(date "+%Y-%m-%d %H:%M:%S")] ### Failed to compress file. [${outputdir}/${datamodelpkg_name}] not exist###"
                RETURN=1
            fi
            ;;
        app)
            if [ ! -f "${outputdir}/${apppkg_name}" ]; then
                echo "[$(date "+%Y-%m-%d %H:%M:%S")] ### Failed to compress file. [${outputdir}/${apppkg_name}] not exist###"
                RETURN=1
            fi
            ;;
        datamodel)
            if [ ! -f "${outputdir}/${datamodelpkg_name}" ]; then
                echo "[$(date "+%Y-%m-%d %H:%M:%S")] ### Failed to compress file. [${outputdir}/${datamodelpkg_name}] not exist###"
                RETURN=1
            fi
            ;;
        *)
            if [ "x${apptype}" != "x" ]; then
                echo "Usage: checktype {all|app|datamodel}"
                RETURN=1
            else
                if [ ! -f "${outputdir}/${apppkg_name}" ]; then
                    echo "[$(date "+%Y-%m-%d %H:%M:%S")] ### Failed to compress file. [${outputdir}/${apppkg_name}] not exist###"
                    RETURN=1
                fi
                if [ ! -f "${outputdir}/${datamodelpkg_name}" ]; then
                    echo "[$(date "+%Y-%m-%d %H:%M:%S")] ### Failed to compress file. [${outputdir}/${datamodelpkg_name}] not exist###"
                    RETURN=1
                fi
            fi
    esac

    # if [ ! -f "${outputdir}/${apppkg_name}" ]; then
        # echo "[$(date "+%Y-%m-%d %H:%M:%S")] ### Failed to compress file. [${outputdir}/${apppkg_name}] not exist###" | tee -a ${logfile}
        # exit 1
    # fi
    # if [ ! -f "${outputdir}/${datamodelpkg_name}" ]; then
        # echo "[$(date "+%Y-%m-%d %H:%M:%S")] ### Failed to compress file. [${outputdir}/${datamodelpkg_name}] not exist###" | tee -a ${logfile}
        # exit 1
    # fi
    if [ "${RETURN}" -ne 0 ]; then
        echo "[$(date "+%Y-%m-%d %H:%M:%S")] ### archive error, ${RETURN} ###"
        exit ${RETURN}
    fi

    echo "[$(date "+%Y-%m-%d %H:%M:%S")] ### archive completed [${lib_path}) (${jar_path}) (${datamodel_path}) (${outputdir})] ###"
}




# 开始执行编译
echo ${current_dir}
if [ -d "${current_dir}/code" ]; then
set -e
echo "           "
echo "开始code编译:"
echo "************************************"
echo "因编译日志太长，会影响大家查看，所以:"
echo "目前使用编译指令mvn -q会屏蔽编译日志细节，只会输出错误日志，不是卡主了，请大家耐心等待下即可！"
#echo "当前mvn编译-P参数:${mvn_env}"
echo "************************************"
echo "           "
build="${current_dir}/code/build"
do_loop_mkdir "${build}"
# 构建出的jar包路径
jar_path="${build}/${module_name}/jar"
do_loop_mkdir "${jar_path}"
# 构建出的单元测试包路径
unittest_jar_path="${build}/${module_name}/unittest_jar"
do_loop_mkdir "${unittest_jar_path}"
# 构建出来的resource包路径
resource_path="${build}/resource"
do_loop_mkdir "${resource_path}"

appType="app"

# build时间戳
build_date_stamp=$(date '+%Y-%m-%d %H:%M:%S')
# 发版分支
if [[ "$branch" = "release" ]]; then
    cosmic_release="baselineV7.0"
else
    cosmic_release="dev"
fi
compileParam="deploy"
if [[ $branch == task* ]] || [[ $branch == origin/task* ]] || [[ $branch == cherry-pick* ]] || [[ $branch == origin/cherry-pick* ]]; then
    compileParam="package"
    echo "合并请求触发源分支构建时,cherry-pick、task分支的mvn编译-P参数使用目标分支"
fi
cd "${current_dir}/code/"
if [[ $branch == ptc_* ]]; then
  echo "ptc分支构建，编译-P参数为:-P$mvn_env -Dptcname=$branch"
  mvn $compileParam -q -P$mvn_env -Dptcname=$branch -Dbranch=$branch  -Dbuild_num=$build_num -DcommitId=$commitId -Dcloud_name=$cloud_name -Dapp_name=$app_name   -Dcosmic-release=$cosmic_release -Dbuild_date_stamp="${build_date_stamp}"
else
  echo "当前mvn编译-P参数:${mvn_env}"
  mvn $compileParam -q -P$mvn_env -Dbranch=$branch  -Dbuild_num=$build_num -DcommitId=$commitId -Dcloud_name=$cloud_name -Dapp_name=$app_name   -Dcosmic-release=$cosmic_release -Dbuild_date_stamp="${build_date_stamp}"
fi

do_loop_mkdir "${current_dir}/proguard/lib"
if [  -f "${current_dir}/code/proguard.pro" ];then
   mvn dependency:copy-dependencies -q -P$mvn_env -DoutputDirectory=${current_dir}/proguard/lib
fi
# 需要执行的所有pom文件
#pom_files=($(find ${current_dir}/code/ -type f -name "pom.xml" | awk BEGIN{RS=EOF}'{gsub(/\n/," ");print}'))
pom_files=`cat pom.xml | grep module | sed 's/^.*<module>//g' | sed 's/<\/module>.*$//g'`
echo "$pom_files"
for module in ${pom_files[*]};
do
  pom_file=`echo $module | sed 's/[[:space:]]//g'`
  if [[ "$pom_file"x == "<modules>"x ]] || [[ "$pom_file"x == "</modules>"x ]];then
     echo "当前字符串为非编译工程名称"
  else
     if [ -d "${current_dir}/code/$pom_file/target" ]; then
        cd ${current_dir}/code/$pom_file/target
        cp -rf *sources.jar $resource_path||true
        rm -rf *sources.jar||true
        mv *unit-test.jar $unittest_jar_path||true
        cp -rf *.jar $jar_path
     else
        echo "查看当前工程编译情况:"
        echo "ERROR:当前工程不存在编译jar,编译异常！请仔细检查pom文件后，请联系CIE周钦俊清空本地缓存maven仓库，再重新发起构建流水线。"
        exit 1
     fi
  fi
done
fi

echo "查看生成的jar包:"
cd $jar_path&&ls -a
echo "查看生成的单元测试包"
cd $unittest_jar_path&&ls -a
echo "查看生成的源码包:"
cd $resource_path&&ls -a

# datamodel_path="${current_dir}/datamodel/devops/1.5/devops_demo"
# 工具包路径
apppkg_tool=$4
# 元数据路径
datamodel_path=$5
if [ -d "${datamodel_path}" ]; then

datamodel_version="$datamodel_path/1.5/main"
for file in `ls $datamodel_version`
do
do_loop_mkdir "$datamodel_version/$file/metadata"
do_loop_mkdir "$datamodel_version/$file/dbschema"
do_loop_mkdir "$datamodel_version/$file/preinsdata/xml"
done
fi

# sql.version
buildappnumber=$7

outputdir="${current_dir}/zip"
do_loop_mkdir "${outputdir}"
need_package=${15}
if [[ "${need_package}" == "true" ]]; then
    create_apppackage "${apppkg_tool}" "${build}" "${datamodel_path}" "${outputdir}" "${module_name}" "${trdlib}"  "${appType}" "${cloud_name}" "${app_name}" "${build_num}" "${branch}" "${commitId}" "${buildappnumber}"
fi
# 判断是否存在单元测试jar包，如果有，则生成单独的zip包
if [ "`ls -A $unittest_jar_path`" = "" ]; then
  echo "*************************************"
  echo "$unittest_jar_path is indeed empty"

else
  echo "#####################################"
  echo "$unittest_jar_path is not empty"
  cd $unittest_jar_path&&mkdir -p ${module_name}-unit-test&&mv *.jar ${module_name}-unit-test
  zip -q -r ${module_name}-unit-test.zip ${module_name}-unit-test
  mv ${module_name}-unit-test.zip $outputdir/
fi
