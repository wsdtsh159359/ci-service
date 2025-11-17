package com.kingdee.build.server.util.httputil;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.NameValuePair;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.*;
import org.apache.http.client.utils.URLEncodedUtils;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.util.EntityUtils;
import org.springframework.util.StopWatch;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URI;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @Author: chris_min
 * @Date: 2021/9/17 18:21
 */
@Slf4j
public class HttpClientUtil {
    /**
     * post请求 json参数
     *
     * @param url
     * @param params
     * @param headers
     * @return
     * @throws IOException
     */
    public static String doPost(String url, String params, Map<String, String> headers) throws IOException {
        HttpPost httpPost = new HttpPost(url);
        httpPost.addHeader("Content-Type", "application/json");
        httpPost.setEntity(new StringEntity(params, StandardCharsets.UTF_8));
        httpPost.setConfig(HttpPoolManager.requestConfig);

        addHeader(httpPost, headers);
        return execute(httpPost);
    }

    /**
     * post请求 json参数
     *
     * @param url
     * @param params
     * @param headers
     * @return
     * @throws IOException
     */
    public static byte[] doPostToBytes(String url, String params, Map<String, String> headers) throws IOException {
        HttpPost httpPost = new HttpPost(url);
        httpPost.addHeader("Content-Type", "application/json");
        httpPost.setEntity(new StringEntity(params, Charset.forName("UTF-8")));
        httpPost.setConfig(HttpPoolManager.requestConfig);

        addHeader(httpPost, headers);
        return executeToBytes(httpPost);
    }

    /**
     * post k-v参数
     *
     * @param url
     * @param params
     * @param headers
     * @return
     * @throws IOException
     */
    public static String doPost(String url, Map<String, String> params, Map<String, String> headers)
            throws IOException {
        HttpPost httpPost = new HttpPost(url);
        httpPost.setConfig(HttpPoolManager.requestConfig);
        if (params != null) {
            httpPost.setEntity(getUrlEncodedFormEntity(params));
        }
        addHeader(httpPost, headers);
        return execute(httpPost);
    }

    /**
     * patch json参数
     *
     * @param url
     * @param params
     * @param headers
     * @return
     * @throws IOException
     */
    public static String doPatch(String url, String params, Map<String, String> headers) throws IOException {
        HttpPatch httpPatch = new HttpPatch(url);
        httpPatch.setConfig(HttpPoolManager.requestConfig);
        httpPatch.setEntity(new StringEntity(params));
        addHeader(httpPatch, headers);
        return execute(httpPatch);
    }

    /**
     * patch k-v参数
     *
     * @param url
     * @param params
     * @param headers
     * @return
     * @throws IOException
     */
    public static String doPatch(String url, Map<String, String> params, Map<String, String> headers)
            throws IOException {
        HttpPatch httpPatch = new HttpPatch(url);
        httpPatch.setConfig(HttpPoolManager.requestConfig);
        if (params != null && !params.isEmpty()) {
            httpPatch.setEntity(getUrlEncodedFormEntity(params));
        }
        addHeader(httpPatch, headers);
        return execute(httpPatch);
    }

    /**
     * PUT JSON参数
     *
     * @param url
     * @param params
     * @param headers
     * @return
     * @throws IOException
     */
    public static String doPut(String url, String params, Map<String, String> headers) throws IOException {
        HttpPut httpPut = new HttpPut(url);
        httpPut.setConfig(HttpPoolManager.requestConfig);
        httpPut.addHeader("Content-Type", "application/json");
        httpPut.setEntity(new StringEntity(params, Charset.forName("UTF-8")));

        addHeader(httpPut, headers);
        return execute(httpPut);
    }

    /**
     * put k-v参数
     *
     * @param url
     * @param params
     * @param headers
     * @return
     * @throws IOException
     */
    public static String doPut(String url, Map<String, String> params, Map<String, String> headers) throws IOException {
        HttpPut httpPut = new HttpPut(url);
        httpPut.setConfig(HttpPoolManager.requestConfig);
        if (params != null) {
            httpPut.setEntity(getUrlEncodedFormEntity(params));
        }
        addHeader(httpPut, headers);
        return execute(httpPut);
    }

    /**
     * Delete json 参数
     *
     * @param url
     * @param params
     * @param headers
     * @return
     * @throws IOException
     */
    public static String doDelete(String url, String params, Map<String, String> headers) throws IOException {
        HttpDeleteWithEntity httpDelete = new HttpDeleteWithEntity(url);
        httpDelete.setConfig(HttpPoolManager.requestConfig);
        httpDelete.setEntity(new StringEntity(params));
        addHeader(httpDelete, headers);
        return execute(httpDelete);
    }

    /**
     * options json参数
     *
     * @param url
     * @param params
     * @param headers
     * @return
     * @throws IOException
     */
    public static String doOptions(String url, String params, Map<String, String> headers) throws IOException {
        HttpOptionsWithEntity httpOptions = new HttpOptionsWithEntity(url);
        httpOptions.setConfig(HttpPoolManager.requestConfig);
        addHeader(httpOptions, headers);
        httpOptions.setEntity(new StringEntity(params));
        return execute(httpOptions);
    }

    /**
     * head请求
     *
     * @param url
     * @param headers
     * @return
     * @throws IOException
     */
    public static String doHeader(String url, Map<String, String> headers) throws IOException {
        HttpHead httpHead = new HttpHead(url);
        httpHead.setConfig(HttpPoolManager.requestConfig);
        addHeader(httpHead, headers);
        return execute(httpHead);

    }

    /**
     * get请求
     *
     * @param url
     * @param params
     * @param headers
     * @return
     * @throws IOException
     */
    public static String doGet(String url, Map<String, String> params, Map<String, String> headers) throws IOException {
        // 参数
        StringBuilder paramsBuilder = new StringBuilder();

        if (params != null) {
            List<BasicNameValuePair> pl = new ArrayList<>(4);
            for (Map.Entry<String, String> e : params.entrySet()) {
                pl.add(new BasicNameValuePair(e.getKey(), e.getValue()));
            }
            if (url.contains("?")) {
                url = url + "&" + URLEncodedUtils.format(pl, "UTF-8");
            } else {
                url = url + "?" + URLEncodedUtils.format(pl, "UTF-8");
            }
        }
        paramsBuilder.append(url);
        HttpGet httpGet = new HttpGet(paramsBuilder.toString());
        httpGet.setConfig(HttpPoolManager.requestConfig);
        addHeader(httpGet, headers);
        return execute(httpGet);
    }

    /**
     * 执行请求并返回string值
     *
     * @param httpUriRequest
     * @return
     * @throws IOException
     */
    private static String execute(HttpUriRequest httpUriRequest) throws IOException {
        CloseableHttpClient httpClient = HttpPoolManager.getHttpClient();
        CloseableHttpResponse response = null;
        String result = null;
        try {
            response = httpClient.execute(httpUriRequest);
            result = EntityUtils.toString(response.getEntity(), "utf-8");
            log.info("请求: {}, 返回参数result为:{},", httpUriRequest.getURI().toString(), result);
        } finally {
            if (response != null) {
                try {
                    // 会自动释放连接
                    EntityUtils.consume(response.getEntity());
                } catch (IOException e) {
                    log.error("http consume connection fail");
                }
            }else{
                log.info("当前请求返回结果为空");
            }
        }
        return result;
    }

    /**
     * 执行请求并返回byte[]
     *
     * @param httpUriRequest
     * @return
     * @throws IOException
     */
    private static byte[] executeToBytes(HttpUriRequest httpUriRequest) throws IOException {
        CloseableHttpClient httpClient = HttpPoolManager.getHttpClient();
        CloseableHttpResponse response = null;
        byte[] bytes;
        try {
            StopWatch stopWatch = new StopWatch("接口耗时");
            stopWatch.start("接口");
            response = httpClient.execute(httpUriRequest);
            stopWatch.stop();
            if (response.getEntity().getContentType().getValue().contains("application/json")) {
                String result = EntityUtils.toString(response.getEntity(), "utf-8");
                log.info("请求: {}, 返回参数result为:{},耗时{}", httpUriRequest.getURI().toString(), result, stopWatch.prettyPrint());
                throw new RuntimeException(result);
            } else {
                bytes = EntityUtils.toByteArray(response.getEntity());
                log.info("请求: {},耗时{}", httpUriRequest.getURI().toString(), stopWatch.prettyPrint());
            }
        } finally {
            if (response != null) {
                try {
                    // 会自动释放连接
                    EntityUtils.consume(response.getEntity());
                } catch (IOException e) {
                    log.error("http consume connection fail");
                }
            }
        }
        return bytes;
    }

    /**
     * 添加请求头部
     *
     * @param httpUriRequest
     * @param headers
     */
    private static void addHeader(HttpUriRequest httpUriRequest, Map<String, String> headers) {
        if (httpUriRequest != null) {
            if (headers != null) {
                for (Map.Entry<String, String> he : headers.entrySet()) {
                    // 有则更新
                    httpUriRequest.setHeader(he.getKey(), he.getValue());
                }
            }
        }
    }

    /**
     * 获取 UrlEncodedFormEntity 参数实体
     *
     * @param params
     * @return
     * @throws UnsupportedEncodingException
     */
    private static UrlEncodedFormEntity getUrlEncodedFormEntity(Map<String, String> params)
            throws UnsupportedEncodingException {
        if (params != null) {
            List<NameValuePair> list = new ArrayList<NameValuePair>(params.size());
            for (Map.Entry<String, String> e : params.entrySet()) {
                list.add(new BasicNameValuePair(e.getKey(), e.getValue()));
            }
            return new UrlEncodedFormEntity(list, StandardCharsets.UTF_8);
        }
        return null;
    }

    public static String getRespMessage(String result) {
        String message = null;
        JSONObject json = JSON.parseObject(result);
        if (json.getInteger("status") != 200) {
            message = json.getString("message");
        }
        return message;
    }

    /**
     * 解决httpclient 的DELETE默认不支持setEntity
     */
    static class HttpDeleteWithEntity extends HttpEntityEnclosingRequestBase {
        public static final String METHOD_NAME = "DELETE";

        public HttpDeleteWithEntity(final String uri) {
            super();
            setURI(URI.create(uri));
        }

        public HttpDeleteWithEntity(final URI uri) {
            super();
            setURI(uri);
        }

        public HttpDeleteWithEntity() {
            super();
        }

        @Override
        public String getMethod() {
            return METHOD_NAME;
        }
    }

    /**
     * 解决httpclient 的OPTIONS默认不支持setEntity
     */
    static class HttpOptionsWithEntity extends HttpEntityEnclosingRequestBase {
        public static final String METHOD_NAME = "OPTIONS";

        public HttpOptionsWithEntity() {
            super();
        }

        public HttpOptionsWithEntity(final String uri) {
            super();
            setURI(URI.create(uri));
        }

        public HttpOptionsWithEntity(final URI uri) {
            super();
            setURI(uri);
        }

        @Override
        public String getMethod() {
            return METHOD_NAME;
        }
    }
}
