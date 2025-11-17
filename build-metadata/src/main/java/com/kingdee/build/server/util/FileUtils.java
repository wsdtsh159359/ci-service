package com.kingdee.build.server.util;

import org.springframework.core.io.ClassPathResource;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;


/**
*@author 高伟
*@data  2022/2/14 15:36
*@description  文件操作工具类
**/
public class FileUtils {

    /**
     * 读取文件内容
     *
     * @param path 文件地址
     * @return String类型
     */
    public static String readFile(String path) {
        StringBuffer stringBuffer = new StringBuffer();
        ClassPathResource classPathResource = new ClassPathResource(path);
        try {
            InputStream stream = classPathResource.getInputStream();
            BufferedReader br = new BufferedReader(new InputStreamReader(stream, "UTF-8"));
            String line;
            while ((line = br.readLine()) != null) {
                stringBuffer.append(line);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return String.valueOf(stringBuffer);
    }

}
