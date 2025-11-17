package com.kingdee.build.server.dto;


import lombok.Data;

@Data
public class SourceInfo {

    private String image;
    private String buildNum;
    private String unittestSourceUrl;
    private String codeSourceUrl;
    private String branch;
    private String version;
//    private String commitId;
}
