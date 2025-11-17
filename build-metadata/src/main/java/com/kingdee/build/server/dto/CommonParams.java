package com.kingdee.build.server.dto;


import lombok.Data;

import java.util.List;

/**
 * @author 高伟
 * @data 2022/4/25 15:41
 * @description
 **/
@Data
public class CommonParams {


    private String appName;
    private SourceInfo sourceInfo;
    private List<CallBackDepositoryInfos> depositoryInfos;
    private List<BuildArtifacts> artifactList;
}
