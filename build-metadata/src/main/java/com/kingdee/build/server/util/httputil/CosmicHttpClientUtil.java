package com.kingdee.build.server.util.httputil;



import com.kingdee.build.server.dto.AppTokenRequest;
import com.kingdee.build.server.util.DateUtil;
import com.kingdee.build.server.util.ShaUtil;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * @author ：各帅帅
 * @version 1.0$
 * @date ：Created in 2022/3/4 10:24
 * @description 苍穹访问http工具类
 * @modified By：
 */
public class CosmicHttpClientUtil {

    /**
     * 摘要模式的post
     * @param url url
     * @param appTokenRequest 配置管理的苍穹信息
     * @param body 请求体
     * @return 返回体
     * @throws Exception 可能出现的io异常
     */

    public static String summaryPost(String url, AppTokenRequest appTokenRequest, String body) throws Exception{
        HashMap<String, String> head = new HashMap<>(7);
        String timeStamp = DateUtil.formatDateTime(DateUtil.getDateTimeOfTimestamp(System.currentTimeMillis()), "yyyy-MM-dd HH:mm:ss");
        String uuid = UUID.randomUUID().toString();
        //获取UUID并转化为String对象
        uuid = uuid.replace("-", "");
        head.put("signatureNonce",uuid);
        head.put("appId",appTokenRequest.getAppId());
        head.put("timestamp", timeStamp);
        head.put("user",appTokenRequest.getUser());
        head.put("usertype","Mobile");
        head.put("accountId",appTokenRequest.getAccountId());
        head.put("signature", ShaUtil.hmacSha256StrByKey(body+timeStamp+uuid,appTokenRequest.getAppKey()));
        return HttpClientUtil.doPost(url, body, head);
    }

    public static String summaryGet(String url, AppTokenRequest appTokenRequest, Map<String,String> params)throws Exception{
        HashMap<String, String> head = new HashMap<>(7);
        String timeStamp = DateUtil.formatDateTime(DateUtil.getDateTimeOfTimestamp(System.currentTimeMillis()), "yyyy-MM-dd HH:mm:ss");
        String uuid = UUID.randomUUID().toString();
        //获取UUID并转化为String对象
        uuid = uuid.replace("-", "");
        head.put("signatureNonce",uuid);
        head.put("appId",appTokenRequest.getAppId());
        head.put("timestamp", timeStamp);
        head.put("user",appTokenRequest.getUser());
        head.put("usertype","Mobile");
        head.put("accountId",appTokenRequest.getAccountId());
        head.put("signature", ShaUtil.hmacSha256StrByKey(timeStamp+uuid,appTokenRequest.getAppKey()));
        return HttpClientUtil.doGet(url,params,head);
    }

    public static void main(String[] args) throws Exception{
        String url="https://feature.kingdee.com:1026/devcicd/kapi/app/pipe/callbackTask";
        String body="{\"runId\":\"20220411169834\",\"taskId\":\"2\",\"pid\":\"1\",\"commonParams\":\"{\\\"sourceInfo\\\":{\\\"image\\\":\\\"172.17.54.12:1180/devops/build:4.0.017\\\",\\\"buildNum\\\":\\\"1650945164573\\\",\\\"unittestSourceUrl\\\":\\\"http://172.17.201.20:31098/artifactory/webapp/#/artifacts/browse/tree/General/cosmic-sonarscan-resource/patch/fi/calx/test-resource.zip\\\",\\\"codeSourceUrl\\\":\\\"http://172.17.201.20:31098/artifactory/webapp/#/artifacts/browse/tree/General/cosmic-sonarscan-resource/patch/fi/calx/resource.zip\\\",\\\"branch\\\":\\\"patch\\\",\\\"version\\\":\\\"fi-calx.patch.1650945164573\\\",\\\"commitId\\\":\\\"acc1966491acf0d5275243251728464da1c6d25c\\\"},\\\"buildArtifacts\\\":[{\\\"name\\\":\\\"biz-fi-calx-demo-dm-1.x.zip\\\",\\\"url\\\":\\\"http://172.17.201.20:31083/artifactory/webapp/#/artifacts/browse/tree/General/cosmic-build-artifacts/patch/fi/calx/1650938423778/datamodel/biz-fi-calx-demo-dm-1.x.zip\\\",\\\"type\\\":\\\"dm\\\",\\\"size\\\":2.71},{\\\"name\\\":\\\"biz-fi-calx-unittest-dm-1.x.zip\\\",\\\"url\\\":\\\"http://172.17.201.20:31083/artifactory/webapp/#/artifacts/browse/tree/General/cosmic-build-artifacts/patch/fi/calx/1650938423778/datamodel/biz-fi-calx-unittest-dm-1.x.zip\\\",\\\"type\\\":\\\"dm\\\",\\\"size\\\":3.07},{\\\"name\\\":\\\"fi-calx-dm-1.x.zip\\\",\\\"url\\\":\\\"http://172.17.201.20:31083/artifactory/webapp/#/artifacts/browse/tree/General/cosmic-build-artifacts/patch/fi/calx/1650938423778/datamodel/fi-calx-dm-1.x.zip\\\",\\\"type\\\":\\\"dm\\\",\\\"size\\\":61.99},{\\\"name\\\":\\\"biz-fi-calx-unittest.zip\\\",\\\"url\\\":\\\"http://172.17.201.20:31083/artifactory/webapp/#/artifacts/browse/tree/General/cosmic-build-artifacts/patch/fi/calx/1650938423778/java/biz-fi-calx-unittest.zip\\\",\\\"type\\\":\\\"jar\\\",\\\"size\\\":778.0},{\\\"name\\\":\\\"fi-calx.zip\\\",\\\"url\\\":\\\"http://172.17.201.20:31083/artifactory/webapp/#/artifacts/browse/tree/General/cosmic-build-artifacts/patch/fi/calx/1650938423778/java/fi-calx.zip\\\",\\\"type\\\":\\\"jar\\\",\\\"size\\\":565.35}]}\",\"state\":\"3\"}";
        AppTokenRequest appTokenRequest=new AppTokenRequest();
        appTokenRequest.setAppId("csp");
        appTokenRequest.setUser("17299999999");
        appTokenRequest.setAccountId("202006031406211933");
        appTokenRequest.setAppKey("wMelbYkK8P4SgUhSaYg1Nw==");
        CosmicHttpClientUtil.summaryPost(url,appTokenRequest,body);
    }
}
