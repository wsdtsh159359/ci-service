package com.kingdee.build.server.util.httputil;

import org.apache.http.HttpEntityEnclosingRequest;
import org.apache.http.HttpHost;
import org.apache.http.HttpRequest;
import org.apache.http.NoHttpResponseException;
import org.apache.http.client.HttpRequestRetryHandler;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.protocol.HttpClientContext;
import org.apache.http.conn.ConnectTimeoutException;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.impl.conn.DefaultProxyRoutePlanner;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.apache.http.protocol.HttpContext;

import javax.net.ssl.SSLException;
import javax.net.ssl.SSLHandshakeException;
import java.io.IOException;
import java.io.InterruptedIOException;
import java.net.UnknownHostException;

/**
 * @Author: chris_min
 * @Date: 2021/9/17 18:23
 */
public class HttpPoolManager {
    // 连接池大小
    public static final int MAX_POOL_SIZE = 200;
    // 连接超时时间
    public static final int MAX_TIMEOUT = 600000;
    // 从连接池获取连接实例的超时
    public static final int REQUEST_TIMEOUT = 600000;
    public static volatile boolean isClosed = false;
    public static RequestConfig requestConfig;

    private static HttpClientBuilder httpClientBuilder;

    private static PoolingHttpClientConnectionManager poolConnManager;


    static {
        poolConnManager = new PoolingHttpClientConnectionManager();
        poolConnManager.setMaxTotal(MAX_POOL_SIZE);
        poolConnManager.setDefaultMaxPerRoute(MAX_POOL_SIZE);

        RequestConfig.Builder configBuilder = RequestConfig.custom();

        configBuilder.setConnectTimeout(MAX_TIMEOUT);
        // 设置读取超时
        configBuilder.setSocketTimeout(MAX_TIMEOUT);

        configBuilder.setConnectionRequestTimeout(REQUEST_TIMEOUT);

        requestConfig = configBuilder.build();

        httpClientBuilder = HttpClients.custom().setConnectionManager(poolConnManager)
                .setDefaultRequestConfig(requestConfig);

//        new IdleConnectionEvictor(poolConnManager);
    }

    public static HttpClientBuilder getHttpClientBuilder() {
        return httpClientBuilder;
    }

    public static CloseableHttpClient getHttpClient() {
        CloseableHttpClient client = httpClientBuilder.build();
        if (client == null) {
            client = HttpClients.createDefault();
        }
        return client;
    }

    /**
     * 获取重试CloseableHttpClient
     *
     * @param retryTimes
     * @return
     */
    public static CloseableHttpClient getHttpClient(final int retryTimes) {
        HttpRequestRetryHandler retryHandler = retry(retryTimes, isClosed);
        CloseableHttpClient client = httpClientBuilder.setRetryHandler(retryHandler).build();
        if (client == null) {
            client = HttpClients.createDefault();
        }
        return client;
    }

    /**
     * 获取代理CloseableHttpClient
     *
     * @param hostOrIP
     * @param port
     * @return
     */
    public static CloseableHttpClient getHttpClient(String hostOrIP, int port) {
        DefaultProxyRoutePlanner routePlanner = routePlanner(hostOrIP, port);
        CloseableHttpClient client = httpClientBuilder.setRoutePlanner(routePlanner).build();
        if (client == null) {
            client = HttpClients.createDefault();
        }
        return client;
    }

    /**
     * 重试（如果请求是幂等的，就再次尝试）
     *
     * @param tryTimes               重试次数
     * @param retryWhenInterruptedIO 连接拒绝时，是否重试
     * @return 返回当前对象
     */
    public static HttpRequestRetryHandler retry(final int tryTimes, final boolean retryWhenInterruptedIO) {
        // 请求重试处理
        HttpRequestRetryHandler httpRequestRetryHandler = new HttpRequestRetryHandler() {
            @Override
            public boolean retryRequest(IOException exception, int executionCount, HttpContext context) {
                if (executionCount >= tryTimes) {// 如果已经重试了n次，就放弃
                    return false;
                }
                if (exception instanceof NoHttpResponseException) {// 如果服务器丢掉了连接，那么就重试
                    return true;
                }
                if (exception instanceof SSLHandshakeException) {// 不要重试SSL握手异常
                    return false;
                }
                if (exception instanceof InterruptedIOException) {// 超时
                    //return false;
                    return retryWhenInterruptedIO;
                }
                if (exception instanceof UnknownHostException) {// 目标服务器不可达
                    return true;
                }
                if (exception instanceof ConnectTimeoutException) {// 连接被拒绝
                    return false;
                }
                if (exception instanceof SSLException) {// SSL握手异常
                    return false;
                }

                HttpClientContext clientContext = HttpClientContext.adapt(context);
                HttpRequest request = clientContext.getRequest();
                // 如果请求是幂等的，就再次尝试
                if (!(request instanceof HttpEntityEnclosingRequest)) {
                    return true;
                }
                return false;
            }
        };
        return httpRequestRetryHandler;
    }

    /**
     * 设置代理
     *
     * @param hostOrIP 代理host或者ip
     * @param port     代理端口
     * @return 返回当前对象
     */
    public static DefaultProxyRoutePlanner routePlanner(String hostOrIP, int port) {
        // 依次是代理地址，代理端口号，协议类型
        HttpHost proxy = new HttpHost(hostOrIP, port, "http");
        return new DefaultProxyRoutePlanner(proxy);
    }

    /**
     * 关闭连接池资源和监控线程
     */
    public synchronized static void closePool() {
        if (!isClosed) {
            isClosed = true;
            poolConnManager.close();
        }
    }
}