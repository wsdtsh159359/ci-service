package com.kingdee.build.server.vo;


import lombok.Data;

@Data
public class RecordSummaryVO {

    private String appName;

    private Integer totalNum;

    private Integer max;

    private Integer min;

    private Integer avg;
}
