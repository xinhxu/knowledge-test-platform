package com.knowledgeplatform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.knowledgeplatform.entity.Result;
import com.knowledgeplatform.entity.Test;
import com.knowledgeplatform.entity.TestInstance;
import com.knowledgeplatform.exception.BusinessException;
import com.knowledgeplatform.mapper.ResultMapper;
import com.knowledgeplatform.service.AnswerService;
import com.knowledgeplatform.service.ResultService;
import com.knowledgeplatform.service.TestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional
public class ResultServiceImpl extends ServiceImpl<ResultMapper, Result> implements ResultService {

    @Autowired
    private TestService testService;

    @Autowired
    private AnswerService answerService;

    private final SecureRandom random = new SecureRandom();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public Result generateResult(TestInstance testInstance) {
        Assert.notNull(testInstance, "测试实例不能为空");
        Test test = testService.getTestById(testInstance.getTestId());
        if (test == null) {
            throw new BusinessException("测试不存在");
        }

        Result result = new Result();
        result.setTestInstanceId(testInstance.getId());
        result.setTestId(testInstance.getTestId());
        result.setUserId(testInstance.getUserId());
        Integer totalScore = answerService.calculateScore(testInstance.getId());
        result.setTotalScore(totalScore);
        result.setMaxScore(test.getQuestionCount() == null ? 0 : test.getQuestionCount());

        if (result.getMaxScore() > 0) {
            BigDecimal percentage = BigDecimal.valueOf(totalScore)
                    .divide(BigDecimal.valueOf(result.getMaxScore()), 2, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
            result.setPercentage(percentage);
        }

        if (test.getType() == Test.TestType.MBTI) {
            String mbtiType = calculateMBTIType(testInstance.getId());
            result.setMbtiType(mbtiType);
            result.setMbtiScores(toJson(calculateMBTIDimensionScores(testInstance.getId())));
            Map<String, String> description = getMBTITypeDescription(mbtiType);
            result.setPersonalityDescription(description.get("description"));
            result.setCareerSuggestions(description.get("careerSuggestions"));
            result.setStrengths(description.get("strengths"));
            result.setWeaknesses(description.get("weaknesses"));
            result.setRecommendations(description.get("recommendations"));
        }

        LocalDateTime now = LocalDateTime.now();
        result.setCompletedAt(now);
        result.setCreatedAt(now);
        result.setUpdatedAt(now);
        if (save(result)) {
            String shareCode = generateShareCode(result.getId());
            result.setShareCode(shareCode);
            updateById(result);
            return result;
        }
        throw new BusinessException("保存结果失败");
    }

    @Override
    public String calculateMBTIType(Long testInstanceId) {
        Map<String, Integer> mbtiScores = answerService.calculateMBTIScores(testInstanceId);
        StringBuilder mbtiType = new StringBuilder();
        mbtiType.append(mbtiScores.getOrDefault("E", 0) >= mbtiScores.getOrDefault("I", 0) ? "E" : "I");
        mbtiType.append(mbtiScores.getOrDefault("S", 0) >= mbtiScores.getOrDefault("N", 0) ? "S" : "N");
        mbtiType.append(mbtiScores.getOrDefault("T", 0) >= mbtiScores.getOrDefault("F", 0) ? "T" : "F");
        mbtiType.append(mbtiScores.getOrDefault("J", 0) >= mbtiScores.getOrDefault("P", 0) ? "J" : "P");
        return mbtiType.toString();
    }

    @Override
    public Result getResultById(Long id) {
        return getById(id);
    }

    @Override
    public List<Result> getUserResults(String userId) {
        return baseMapper.selectByUserId(userId);
    }

    @Override
    public Result getResultByTestInstance(Long testInstanceId) {
        return baseMapper.selectByTestInstanceId(testInstanceId);
    }

    @Override
    public String generateShareCode(Long resultId) {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder code = new StringBuilder("MB");
        for (int i = 0; i < 6; i++) {
            code.append(chars.charAt(random.nextInt(chars.length())));
        }
        String shareCode = code.toString();
        if (resultId != null && resultId > 0) {
            baseMapper.generateShareCode(resultId, shareCode);
        }
        return shareCode;
    }

    @Override
    public Result getResultByShareCode(String shareCode) {
        return baseMapper.selectByShareCode(shareCode);
    }

    @Override
    public Map<String, Integer> calculateMBTIDimensionScores(Long testInstanceId) {
        return answerService.calculateMBTIScores(testInstanceId);
    }

    private String toJson(Map<String, Integer> scores) {
        try {
            return objectMapper.writeValueAsString(scores);
        } catch (JsonProcessingException e) {
            throw new BusinessException("序列化MBTI分数失败");
        }
    }

    @Override
    public Map<String, String> getMBTITypeDescription(String mbtiType) {
        Map<String, String> description = new HashMap<>();
        switch (mbtiType) {
            case "INTJ" -> {
                description.put("description", "建筑师 - 具有强大的想象力和战略性的愿景");
                description.put("careerSuggestions", "科学家、工程师、系统分析师、管理顾问");
                description.put("strengths", "有远见、逻辑性强、独立、果断");
                description.put("weaknesses", "过于批判、不善于处理情感、可能显得傲慢");
                description.put("recommendations", "学会更加开放和灵活，培养情感智慧");
            }
            case "ENFP" -> {
                description.put("description", "竞选者 - 富有热情、有创造力的人际交往者");
                description.put("careerSuggestions", "销售、市场营销、咨询、培训、公共关系");
                description.put("strengths", "热情、有创造力、善于沟通、适应性强");
                description.put("weaknesses", "容易分心、情绪化、过于理想化");
                description.put("recommendations", "学会专注和坚持，建立更系统的思维方式");
            }
            default -> {
                description.put("description", "这是一个独特的MBTI类型");
                description.put("careerSuggestions", "根据个人兴趣和能力选择职业");
                description.put("strengths", "具有独特的优势组合");
                description.put("weaknesses", "需要进一步发展某些方面");
                description.put("recommendations", "持续学习和发展自己的优势");
            }
        }
        return description;
    }

    @Override
    public boolean updateShareInfo(Long resultId, String reportUrl) {
        return baseMapper.updateReportUrl(resultId, reportUrl) > 0;
    }

    @Override
    public Map<String, Object> getResultStatistics(Long testId) {
        return getTestStatistics(testId);
    }

    @Override
    public String exportResultReport(Long resultId) {
        Result result = getById(resultId);
        if (result == null) {
            throw new BusinessException("结果不存在");
        }
        StringBuilder report = new StringBuilder();
        report.append("测试结果报告\n");
        report.append("==================\n\n");
        report.append("测试ID: ").append(result.getTestId()).append("\n");
        report.append("用户ID: ").append(result.getUserId()).append("\n");
        report.append("总分: ").append(result.getTotalScore()).append("/").append(result.getMaxScore()).append("\n");
        report.append("百分比: ").append(result.getPercentage()).append("%\n");
        if (result.getMbtiType() != null) {
            report.append("MBTI类型: ").append(result.getMbtiType()).append("\n");
            report.append("性格描述: ").append(result.getPersonalityDescription()).append("\n");
        }
        return report.toString();
    }

    @Override
    public boolean validateShareCode(String shareCode) {
        return getResultByShareCode(shareCode) != null;
    }

    @Override
    public Result getResultByInstanceId(Long instanceId) {
        return getResultByTestInstance(instanceId);
    }

    @Override
    public List<Result> getResultsByUserId(String userId) {
        return getUserResults(userId);
    }

    @Override
    public List<Result> getResultsByTestId(Long testId) {
        return baseMapper.selectByTestId(testId);
    }

    @Override
    public IPage<Result> getResults(Page<Result> pageRequest, String userId, Long testId, Integer minScore, Integer maxScore) {
        QueryWrapper<Result> queryWrapper = new QueryWrapper<>();
        if (userId != null && !userId.isBlank()) {
            queryWrapper.eq("user_id", userId);
        }
        if (testId != null) {
            queryWrapper.eq("test_id", testId);
        }
        if (minScore != null) {
            queryWrapper.ge("total_score", minScore);
        }
        if (maxScore != null) {
            queryWrapper.le("total_score", maxScore);
        }
        queryWrapper.orderByDesc("completed_at");
        return page(pageRequest, queryWrapper);
    }

    @Override
    public Map<String, Object> getTestStatistics(Long testId) {
        Map<String, Object> statistics = new HashMap<>();
        Map<String, Object> mapperStats = baseMapper.selectTestResultStatistics(testId);
        if (mapperStats != null) {
            statistics.putAll(mapperStats);
        }
        statistics.put("mbtiDistribution", getMbtiDistribution(testId));
        return statistics;
    }

    @Override
    public Map<String, Long> getMbtiDistribution(Long testId) {
        List<Map<String, Object>> rows = baseMapper.selectMbtiDistribution(testId);
        return rows.stream().collect(Collectors.toMap(r -> String.valueOf(r.get("mbti_type")), r -> ((Number) r.get("count")).longValue()));
    }

    @Override
    public Map<String, Object> getScoreDistribution(Long testId) {
        Map<String, Object> distribution = new HashMap<>();
        List<Result> results = getResultsByTestId(testId);
        distribution.put("count", results.size());
        distribution.put("scores", results.stream().map(Result::getTotalScore).toList());
        return distribution;
    }

    @Override
    public Map<String, Object> generateReport(Long id) {
        Result result = getResultById(id);
        if (result == null) {
            return null;
        }
        Map<String, Object> report = new HashMap<>();
        report.put("result", result);
        report.put("content", exportResultReport(id));
        return report;
    }

    @Override
    public String exportResult(Long id, String format) {
        return exportResultReport(id);
    }

    @Override
    public List<Result> getResultsByIds(List<Long> ids) {
        return listByIds(ids);
    }

    @Override
    public List<Map<String, Object>> getLeaderboard(Long testId, int limit) {
        return getResultsByTestId(testId).stream()
                .sorted((a, b) -> Integer.compare(b.getTotalScore(), a.getTotalScore()))
                .limit(limit)
                .map(r -> {
                    Map<String, Object> row = new HashMap<>();
                    row.put("userId", r.getUserId());
                    row.put("score", r.getTotalScore());
                    row.put("mbtiType", r.getMbtiType());
                    return row;
                })
                .toList();
    }
}
