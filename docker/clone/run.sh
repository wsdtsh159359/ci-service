#!/usr/bin/env ash
echo "172.17.201.39  gitlab.kingdee.com">>/etc/hosts
git config --global --unset http.proxy
set -eu -o pipefail
CHECKOUT_DIR=$1
scmUrl=$2
branch=$3
/ko-app/git-init \
      -url "${scmUrl}" \
      -revision "${branch}" \
      -path "${CHECKOUT_DIR}" \
      -sslVerify="false"
commitId=`cd $CHECKOUT_DIR&&git rev-parse HEAD`
echo "当前代码commitId:${commitId}"
email=`cd $CHECKOUT_DIR&&git log --pretty=format:"%ce" -n1`
echo "当前提交人邮箱:${email}"
echo "${commitId}">$CHECKOUT_DIR/../commitId.txt
echo "${email}">$CHECKOUT_DIR/../email.txt