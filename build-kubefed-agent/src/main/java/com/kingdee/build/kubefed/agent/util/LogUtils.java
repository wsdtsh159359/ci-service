package com.kingdee.build.kubefed.agent.util;

import com.google.common.io.LineReader;
import com.kingdee.build.kubefed.agent.config.WSocketClient;
import org.java_websocket.enums.ReadyState;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.logging.Level;
import java.util.logging.Logger;

public class LogUtils {

    public static void logStream(InputStream in, Logger logger, boolean error) throws IOException {
        LineReader reader = new LineReader(new InputStreamReader(in, StandardCharsets.UTF_8));
        while (true) {
            String line = reader.readLine();
            if (line == null) {
                break;
            }
            if (error) {
                logger.log(Level.WARNING, line);
            } else {
                logger.info(line);
            }
        }
    }

    public static void main(String[] args) throws Exception{
        String runId="1";
        String taskId="12";
        String wsUrl="ws://172.17.201.20:30026/log-service/api/v1/logStreamIn?runId="+runId+"&&taskId="+taskId;
        WSocketClient client = new WSocketClient(wsUrl);
        client.connect();
        while (!client.getReadyState().equals(ReadyState.OPEN)) {
            System.out.println("还没有打开");
        }
        System.out.println("建立websocket连接");
        client.send("Hello Tekton12!\n");
        client.close();
    }
}
