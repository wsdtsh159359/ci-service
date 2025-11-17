package com.kingdee.sonar.agent.service;

import com.kingdee.sonar.agent.dto.StartParamsDTO;

public interface CosmicSonarScannerService {


     /**
      * 执行全量扫描
      * @param startParamsDTO
      */
     String execFullScan(StartParamsDTO startParamsDTO);

     /**
      * 执行分支差异扫描
      * @param startParamsDTO
      * @return String
      */
     String execBranchDiffScan(StartParamsDTO startParamsDTO);


     void cleanCosmicCompleteJob();

     void cleanStarryCompleteJob();
}
