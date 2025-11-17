package com.kingdee.custom.task.config;

import com.kingdee.custom.task.util.StrUtils;

import java.io.*;
import java.net.URISyntaxException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.stream.Stream;

public class WebTermOutputStream extends OutputStream {

    private final WSocketClient client;

    public WebTermOutputStream(WSocketClient client) {
        this.client = client;
    }


    public void write(int b) throws IOException {

    }

    @Override
    public void write(byte b[], int off, int len) throws IOException {
        if (b == null || b.length == 0 || len == 0 || ((off < 0) || (off > b.length) || (len < 0) ||
                ((off + len) > b.length) || ((off + len) < 0))) {
            return;
        }
        String response = new String(b, off, len, StandardCharsets.UTF_8);
        sendBuildLog(response);
    }

    private void sendBuildLog(String log){
        try {
            if(this.client.isOpen()){
                BufferedReader br = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(log.getBytes(Charset.forName("utf8"))), Charset.forName("utf8")));
                String line;
                StringBuffer strbuf=new StringBuffer();
                while ( (line = br.readLine()) != null ) {
                    if(!line.trim().equals("")){
                        boolean include= Stream.of(
                                        "Failed to compress file",
                                        "archive error",
                                        "error: cannot find symbol",
                                        "FAILED",
                                        "errors",
                                        "ERROR",
                                        "RuntimeException",
                                        "InvalidPathException",
                                        "RuntimeError"
                                )
                                .anyMatch(line::contains);
                        if(include){
                            line = StrUtils.getLogErrorHead() + line;
                        }else {
                            line = StrUtils.getLogHead() + line;
                        }
                        strbuf.append(line+"\r\n");
                    }
                }
                //System.out.println(strbuf.toString());
                client.send(strbuf.toString());
            }
        }catch (Exception e){
            e.printStackTrace();
        }

    }

}
