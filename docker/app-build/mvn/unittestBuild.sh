#!/bin/bash
set -e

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
    app_buildnumber=$8

    echo "方法接收到的appType:${apptype}"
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
    echo "[$(date "+%Y-%m-%d %H:%M:%S")] ### [java -cp ${lib_path} kd.bos.upgrade.UnittestAppPackage \"${jar_path}\" \"${datamodel_path}\" \"${outputdir}\" \"${modulename}\" ${app_buildnumber}] ###"
    if [ ! -z ${app_buildnumber} ]; then
        datamodelpkg_name="${modulename}-dm-${app_buildnumber}.zip"
        java -cp ${lib_path} kd.bos.upgrade.UnittestAppPackage "${jar_path}" "${datamodel_path}" "${outputdir}" "${modulename}" "${app_buildnumber}"
    else
        java -cp ${lib_path} kd.bos.upgrade.UnittestAppPackage "${jar_path}" "${datamodel_path}" "${outputdir}" "${modulename}"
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


# 循环创建不存在的文件目录
function do_loop_mkdir(){
    for i in $* ;
    do
    if [[ ! -d $i ]]; then
        mkdir -p $i
    fi
    done
}

##逻辑开始的地方

# 代码模块名称
module_name=$1
# 测试用例构建的modulename
test_module_name=$2
# 当前文件路径
current_dir=$3
# 是否需要打包
need_package=$4
# 单元测试代码包名称
unittestCodeName=$5

mvn_env=${11}
branch=$12
echo "当前构建环境变量:${mvn_env}"

# 第三方包路径
trdlib=/home/jenkins/trd



build="${current_dir}/unittest/code/build"

jar_path="${build}/${test_module_name}/jar"

do_loop_mkdir "${jar_path}"



# build时间戳
build_date_stamp=$(date "+%Y%m%d%H%M%S")
# 执行编译命令
compileParam="install"
if [[ $branch == task* ]] || [[ $branch == origin/task* ]] || [[ $branch == cherry-pick* ]] || [[ $branch == origin/cherry-pick* ]]; then
    compileParam="package"
fi
cd "${current_dir}/unittest/code/"&&mvn clean $compileParam -P$mvn_env -DskipTests
# 需要执行的所有pom文件
pom_files=($(find ${current_dir}/unittest/code/ -type f -name "pom.xml" | awk BEGIN{RS=EOF}'{gsub(/\n/," ");print}'))
for pom_file in ${pom_files[*]};
do
# 追加空字符串到gadle编译文件末尾
    jar_name=$(basename $(dirname ${pom_file}))
    exclude="code"
    if [ "$jar_name" != "$exclude" ];then
        if [ -d "$current_dir/unittest/code/$jar_name/target" ]; then
              echo "当前存在编译jar包"
              cd $current_dir/unittest/code/$jar_name/target
              rm -rf *sources.jar
              cp -rf *.jar $jar_path
        else
              echo "当前工程不存在编译jar"
        fi
    fi
done

echo "查看单元测试编译jar:"
ls -l $jar_path


echo "当前是否需要打包"
echo "$need_package"
outputdir="${current_dir}/zip"
do_loop_mkdir "${outputdir}"
# 判断是否需要打包
if [[ "${need_package}" == "true" ]]; then
   # datamodel_path="${current_dir}/datamodel/devops/1.5/devops_demo"
   # 工具包路径
   apppkg_tool=$6
   echo "工具包路径:${apppkg_tool}"
   # 元数据路径
   datamodel_path=$7
   echo "元数据路径:${datamodel_path}"
   # sql.version
   buildappnumber=$8
   echo "构建编号:${buildappnumber}"
   #cloudname
   cloudname=$9
   echo "云名称:${cloudname}"
   #appType
   appType=${10}
   if [ -d "${datamodel_path}" ]; then
        datamodel_version="$datamodel_path/1.5"
        for file in `ls $datamodel_version`
        do
            echo "当前元数据标识云:${file}"
            if [ -d "${datamodel_version}/$file" ]; then
                echo "当前文件："
                echo $datamodel_version/$file
                for f in `ls $datamodel_version/$file`
                do
                    if [ -d "${datamodel_version}/$file/$f" ];then
                          do_loop_mkdir "$datamodel_version/$file/$f/metadata"
                          do_loop_mkdir "$datamodel_version/$file/$f/dbschema"
                          do_loop_mkdir "$datamodel_version/$file/$f/preinsdata/xml"
                    fi
                done
            fi
        done
   fi
   create_apppackage "${apppkg_tool}" "${build}" "${datamodel_path}" "${outputdir}" "${test_module_name}" "${trdlib}"  "${appType}" "${buildappnumber}"
else
   echo "当前只打包jar包"
   cd $jar_path&&mkdir -p $test_module_name&&mv *.jar $test_module_name
   zip -r "${test_module_name}.zip" $test_module_name
   mv *.zip  $outputdir/
fi
