package com.knowledgeplatform.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.knowledgeplatform.entity.Result;
import com.knowledgeplatform.entity.TestInstance;

import java.util.List;
import java.util.Map;

public interface ResultService extends IService<Result> {

    Result generateResult(TestInstance testInstance);

    String calculateMBTIType(Long testInstanceId);

    Result getResultById(Long id);

    List<Result> getUserResults(String userId);

    Result getResultByTestInstance(Long testInstanceId);

    String generateShareCode(Long resultId);

    Result getResultByShareCode(String shareCode);

    Map<String, Integer> calculateMBTIDimensionScores(Long testInstanceId);

    Map<String, String> getMBTITypeDescription(String mbtiType);

    boolean updateShareInfo(Long resultId, String reportUrl);

    Map<String, Object> getResultStatistics(Long testId);

    String exportResultReport(Long resultId);

    boolean validateShareCode(String shareCode);

    Result getResultByInstanceId(Long instanceId);

    List<Result> getResultsByUserId(String userId);

    List<Result> getResultsByTestId(Long testId);

    IPage<Result> getResults(Page<Result> pageRequest, String userId, Long testId, Integer minScore, Integer maxScore);

    Map<String, Object> getTestStatistics(Long testId);

    Map<String, Long> getMbtiDistribution(Long testId);

    Map<String, Object> getScoreDistribution(Long testId);

    Map<String, Object> generateReport(Long id);

    String exportResult(Long id, String format);

    List<Result> getResultsByIds(List<Long> ids);

    List<Map<String, Object>> getLeaderboard(Long testId, int limit);
}
