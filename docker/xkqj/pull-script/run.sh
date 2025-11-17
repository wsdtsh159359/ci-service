#!/usr/bin/env ash
set -xe
ls -a
wordkdir=$1
scriptUrl=$2
scriptBranch=$3
mkdir - p $wordkdir/script
cd $wordkdir/script&&git clone $scriptUrl -b $scriptBranch
scriptCommitId=`cd ./tekton&&git rev-parse HEAD`
echo "脚本commitId:${scriptCommitId}"
echo "${scriptCommitId}">$wordkdir/scriptCommitId.txt