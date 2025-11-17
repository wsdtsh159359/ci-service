package com.kingdee.custom.task.dto;


import lombok.Data;

import java.util.List;

/**
 * @autho
 * @data 2025/08/11 15:41
 * @description
 **/
@Data
public class CommonParams {


    private String appName;
    private SourceInfo sourceInfo;
    private List<CallBackDepositoryInfos> depositoryInfos;
    private List<BuildArtifacts> artifactList;
}
