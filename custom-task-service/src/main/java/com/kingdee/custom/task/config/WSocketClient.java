package com.kingdee.custom.task.config;


import com.kingdee.custom.task.util.DateUtil;
import lombok.extern.slf4j.Slf4j;
import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;

import java.net.URI;
import java.net.URISyntaxException;

@Slf4j
public class WSocketClient extends WebSocketClient {




    public WSocketClient(String url) throws URISyntaxException {
        super(new URI(url));
    }

    @Override
    public void onOpen(ServerHandshake serverHandshake) {
        log.info(" ws 服务正常打开！！");
        if(serverHandshake!=null){
            log.info("获取http状态:"+serverHandshake.getHttpStatus());
        }else{
            log.info("获取不到websocket握手信息");
        }
    }

    @Override
    public void onMessage(String s) {
        log.info(" ws 接收服务器推送的消息！！" + s);
    }

    @Override
    public void onClose(int i, String s, boolean b) {
        log.info(" ws 客户端正常关闭！！");
    }

    @Override
    public void onError(Exception e) {
        log.error(" ws 客户端连接出现错误！！");
    }

}
