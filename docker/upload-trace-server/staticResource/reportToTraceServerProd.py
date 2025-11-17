# -*- coding: UTF-8 -*-
from __future__ import unicode_literals
import os
import json
import re

import sys
import requests
import time
from requests.adapters import HTTPAdapter
from requests.packages.urllib3.util import Retry


class AppZip:
    appZipId = " "
    appZipName = ""
    projectName = ""
    cloudName = ""
    appName = ""
    generateTime = ""
    generateNum = ""
    branchName = ""
    scmUrl = ""
    commitId = ""
    artifactoryUrl = ""
    uploadTime = ""
    triggerName = ""
    appMD5 = ""
    productNum = ""

    def __init__(self, appZipId, appZipName, projectName, cloudName, appName, generateTime, generateNum, branchName,
                 scmUrl, commitId, artifactoryUrl, uploadTime, triggerName, appMD5,productNum):
        self.appZipId = appZipId
        self.appZipName = appZipName
        self.projectName = projectName
        self.cloudName = cloudName
        self.appName = appName
        self.generateTime = generateTime
        self.generateNum = generateNum
        self.branchName = branchName
        self.scmUrl = scmUrl
        self.commitId = commitId
        self.artifactoryUrl = artifactoryUrl
        self.uploadTime = uploadTime
        self.triggerName = triggerName
        self.appMD5 = appMD5
        self.productNum = productNum




class BuildArtInfo:
    appZipList = []
    def __init__(self, appZipList):
        self.appZipList = appZipList


def get_buildInfo_jsonStr(cloudName, appName, branchName, buildNum, scmUrl,
                          commitId, artifactoryUrl, triggerName, buildTime, uploadTime,
                          appMD5, productNum):
    """
    @:param cloudName 云名称
    @:param appName 应用名称
    @:param branchName 分支名称
    @:param buildNum 构建编号
    @:param scmUrl 仓库地址
    @:param commitId 代码提交ID
    @:param artifactoryUrl 制品地址
    @:param triggerName 触发人名称
    @:param buildTime 构建时间
    @:param uploadTime 上传时间
    @:param appMD5 应用制品MDS
    获取构建信息Json字符串
    :return:
    """
    module_name = "{cloudName}-{appName}".format(cloudName=cloudName, appName=appName)
    appZipList = []
    appZipId = "{mdoule_name}.{branchName}.{buildNum}".format(mdoule_name=module_name, branchName=branchName,
                                                              buildNum=buildNum)
    appZipName = "{mdoule_name}.zip".format(mdoule_name=module_name)
    projectName = "{mdoule_name}".format(mdoule_name=module_name)
    appZip = AppZip(appZipId, appZipName, projectName, cloudName, appName, buildTime, buildNum, branchName, scmUrl,
                    commitId, artifactoryUrl, uploadTime, triggerName, appMD5, productNum)
    appZipList.append(appZip)
    buildArtInfo = BuildArtInfo(appZipList)
    sonStr = json.dumps(buildArtInfo, default=lambda obj: obj.__dict__, sort_keys=True, indent=4, ensure_ascii=False)
    return sonStr


def time_to_str(time_sjc):
    """
    时间戳转格式化时间年-月-日 时-分-秒
    :param time_sjc:
    :return:
    """
    data_sj = time.localtime(int(time_sjc) + 8 * 60 * 60)
    time_str = time.strftime("%Y-%m-%d %H:%M:%S", data_sj)
    return time_str






comment_re = re.compile(
    '(^)?[^\S\n]*/(?:\*(.*?)\*/[^\S\n]*|/[^\n]*)($)?',
    re.DOTALL | re.MULTILINE
)



def get_app_token():
    """
     获取appToken
    :return:
    """
    body = {
                "appId": "trace",
                "appSecuret": "Untitled-1.avi123456",
                "tenantid": "devops",
                "accountId": "1543805405760606521",
                "language": "zh_CN"
           }
    url= "https://devops.kingdee.com:8000/api/getAppToken.do"
    s = requests.Session()
    s.mount('https://', HTTPAdapter(max_retries=Retry(total=3, allowed_methods=frozenset(['GET', 'POST']))))  # 设置 post()方法进行重访问
    s.mount('https://', HTTPAdapter(max_retries=Retry(total=3, allowed_methods=frozenset(['GET', 'POST']))))  # 设置 post()方法进行重访问
    response = requests.post(url=url, json=body)
    return response.json()['data']['app_token']


def get_access_token():
    app_token=get_app_token()
    json = {
            "user":"13848905872",
            "apptoken":app_token,
            "tenantid":"devops",
            "accountId":"1543805405760606521"
           }
    s = requests.Session()
    s.mount('https://', HTTPAdapter(max_retries=Retry(total=3, allowed_methods=frozenset(['GET', 'POST']))))  # 设置 post()方法进行重访问
    s.mount('https://', HTTPAdapter(max_retries=Retry(total=3, allowed_methods=frozenset(['GET', 'POST']))))  # 设置 post()方法进行重访问
    url = "https://devops.kingdee.com:8000/api/login.do"
    response = requests.post(url=url, json=json)
    return response.json()['data']['access_token']


def upload_trace_server(url, headers, jsonStr):
    """
    上传追溯服务
    :param url: 请求接口地址
    :param headers 自定义请求头
    :param data: 请求体json内容
    :return:
    """
    print("上报开始时间")
    print(time.strftime('%Y-%m-%d %H:%M:%S', time.localtime(time.time())))
    s = requests.Session()
    s.mount('https://',
            HTTPAdapter(max_retries=Retry(total=3, allowed_methods=frozenset(['GET', 'POST']))))  # 设置 post()方法进行重访问
    s.mount('https://',
            HTTPAdapter(max_retries=Retry(total=3, allowed_methods=frozenset(['GET', 'POST']))))  # 设置 post()方法进行重访问
    response = requests.post(url=url, headers=headers, json=jsonStr)
    print("上报结束时间")
    print(time.strftime('%Y-%m-%d %H:%M:%S', time.localtime(time.time())))
    return response.json()


if __name__ == '__main__':
    cloudName = sys.argv[1]
    appName = sys.argv[2]
    branchName = sys.argv[3]
    buildNum = sys.argv[4]
    scmUrl = sys.argv[5]
    commitId = sys.argv[6]
    artifactoryUrl = sys.argv[7]
    triggerName = sys.argv[8]
    buildTime = sys.argv[9]
    uploadTime = int(round(time.time() * 1000))
    appMD5 = sys.argv[10]
    productNum = sys.argv[11]
    jsonStr = get_buildInfo_jsonStr(cloudName, appName, branchName, buildNum,
                                    scmUrl, commitId, artifactoryUrl, triggerName, buildTime, uploadTime,
                                    appMD5, productNum)
    jsonLoad = json.loads(jsonStr)
    print("上报数据:")
    print(jsonLoad)
    try:
        access_token = get_access_token()
        headers = {'accesstoken': access_token}
        url = "https://devops.kingdee.com:8000/kapi/app/trace/uploadBuildArtInfo"
        print(upload_trace_server(url, headers, jsonLoad))
    except requests.exceptions.RequestException as e:
        print('********************************************************************************')
        raise RuntimeError("连接Devops接口失败，已重试3次，超时时间超过15秒，本次请求上报追溯服务失败！！请点击重试按钮，重新构建")
        print('*******************************************************************************')