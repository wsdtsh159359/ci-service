#!/bin/bash
set -xe
echo "当前java版本"
java -version

# 当前文件路径
current_dir=$1
mvn_env=$2
cloudName=$3
appName=$4
# 循环创建不存在的文件目录
function do_loop_mkdir(){
for i in $* ;
do
    if [[ ! -d $i ]]; then
        mkdir -p $i
    fi
done
}

echo ${current_dir}
if [ -d "${current_dir}/code" ]; then
   build="${current_dir}/zip/"
   jarDirPath="${current_dir}/code/build/${cloudName}-${appName}/jar/"
   do_loop_mkdir "${build}"
   do_loop_mkdir "${jarDirPath}"
   cd "${current_dir}/code/"&&mvn -q clean install -P$mvn_env -DskipTests
   pom_files=`cat pom.xml | grep module | sed 's/^.*<module>//g' | sed 's/<\/module>.*$//g'`
   for module in ${pom_files[*]};
   do
      pom_file=`echo $module | sed 's/[[:space:]]//g'`
      if [[ "$pom_file"x == "<modules>"x ]] || [[ "$pom_file"x == "</modules>"x ]];then
         echo "当前文件非三方包模块"
      else
         if [ -d "${current_dir}/code/$pom_file/target" ]; then
            cd ${current_dir}/code/$pom_file/target
            unzip -d  $jarDirPath *.zip
            mv *.zip $build||true
         else
            echo "查看当前工程编译情况:"
            echo "ERROR:当前工程不存在不构建的三方包,编译异常！请仔细检查pom文件后，请联系CIE章振/周钦俊清空本地缓存maven仓库，再重新发起构建流水线。"
            exit 1
         fi
      fi
   done
else
   echo "当前工程没有code目录，请仔细检查gitlab源码仓库！"
fi
