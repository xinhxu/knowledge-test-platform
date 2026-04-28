package com.knowledgeplatform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.knowledgeplatform.entity.Answer;
import com.knowledgeplatform.exception.BusinessException;
import com.knowledgeplatform.mapper.AnswerMapper;
import com.knowledgeplatform.service.AnswerService;
import com.knowledgeplatform.service.QuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class AnswerServiceImpl extends ServiceImpl<AnswerMapper, Answer> implements AnswerService {

    @Autowired
    private QuestionService questionService;

    @Override
    @Transactional
    public boolean submitAnswer(Long testInstanceId, Long questionId, Long optionId, String answerText, Integer timeSpent) {
        Assert.notNull(testInstanceId, "测试实例ID不能为空");
        Assert.notNull(questionId, "题目ID不能为空");

        if (isQuestionAnswered(testInstanceId, questionId)) {
            throw new BusinessException("题目已答，无法重复提交");
        }

        Answer answer = new Answer();
        answer.setTestInstanceId(testInstanceId);
        answer.setQuestionId(questionId);
        answer.setOptionId(optionId);
        answer.setAnswerText(answerText);
        answer.setTimeSpent(timeSpent != null ? timeSpent : 0);
        answer.setCreatedAt(LocalDateTime.now());

        if (optionId != null) {
            boolean isCorrect = questionService.validateAnswer(questionId, optionId);
            answer.setIsCorrect(isCorrect);
            answer.setScore(isCorrect ? 1 : 0);
        } else {
            answer.setIsCorrect(false);
            answer.setScore(0);
        }

        return save(answer);
    }

    @Override
    public Answer saveAnswer(Answer answer) {
        Assert.notNull(answer, "答案不能为空");
        if (answer.getCreatedAt() == null) {
            answer.setCreatedAt(LocalDateTime.now());
        }
        if (answer.getOptionId() != null) {
            boolean isCorrect = questionService.validateAnswer(answer.getQuestionId(), answer.getOptionId());
            answer.setIsCorrect(isCorrect);
            answer.setScore(isCorrect ? 1 : 0);
        }
        if (save(answer)) {
            return answer;
        }
        throw new BusinessException("保存答案失败");
    }

    @Override
    @Transactional
    public boolean batchSubmitAnswers(List<Answer> answers) {
        Assert.notEmpty(answers, "答案列表不能为空");
        for (Answer answer : answers) {
            if (answer.getCreatedAt() == null) {
                answer.setCreatedAt(LocalDateTime.now());
            }
            if (answer.getOptionId() != null) {
                boolean isCorrect = questionService.validateAnswer(answer.getQuestionId(), answer.getOptionId());
                answer.setIsCorrect(isCorrect);
                answer.setScore(isCorrect ? 1 : 0);
            }
        }
        return saveBatch(answers);
    }

    @Override
    @Transactional
    public List<Answer> saveAnswersBatch(List<Answer> answers) {
        if (!batchSubmitAnswers(answers)) {
            throw new BusinessException("批量保存答案失败");
        }
        return answers;
    }

    @Override
    public List<Answer> getAnswersByTestInstance(Long testInstanceId) {
        Assert.notNull(testInstanceId, "测试实例ID不能为空");
        return baseMapper.selectByTestInstanceId(testInstanceId);
    }

    @Override
    public List<Answer> getAnswersByInstanceId(Long instanceId) {
        return getAnswersByTestInstance(instanceId);
    }

    @Override
    public List<Answer> getUserAnswers(String userId, Long testId) {
        Assert.hasText(userId, "用户ID不能为空");
        Assert.notNull(testId, "测试ID不能为空");
        QueryWrapper<Answer> queryWrapper = new QueryWrapper<>();
        queryWrapper.inSql("test_instance_id", "SELECT id FROM test_instances WHERE user_id = '" + userId + "' AND test_id = " + testId)
                .orderByAsc("created_at");
        return list(queryWrapper);
    }

    @Override
    public Integer calculateScore(Long testInstanceId) {
        return getAnswersByTestInstance(testInstanceId).stream().mapToInt(a -> a.getScore() == null ? 0 : a.getScore()).sum();
    }

    @Override
    public Map<String, Integer> calculateMBTIScores(Long testInstanceId) {
        Assert.notNull(testInstanceId, "测试实例ID不能为空");
        Map<String, Integer> scores = new HashMap<>();
        scores.put("E", 0);
        scores.put("I", 0);
        scores.put("S", 0);
        scores.put("N", 0);
        scores.put("T", 0);
        scores.put("F", 0);
        scores.put("J", 0);
        scores.put("P", 0);
        List<Map<String, Object>> rows = baseMapper.selectAllMbtiScores(testInstanceId);
        for (Map<String, Object> row : rows) {
            Object dim = row.get("dimension");
            Object score = row.get("score");
            if (dim != null && score != null) {
                scores.put(dim.toString(), ((Number) score).intValue());
            }
        }
        return scores;
    }

    @Override
    public boolean isQuestionAnswered(Long testInstanceId, Long questionId) {
        return baseMapper.checkDuplicateAnswer(testInstanceId, questionId) > 0;
    }

    @Override
    public Integer getAnsweredQuestionCount(Long testInstanceId) {
        QueryWrapper<Answer> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("test_instance_id", testInstanceId);
        return (int) count(queryWrapper);
    }

    @Override
    public boolean deleteAnswer(Long testInstanceId, Long questionId) {
        QueryWrapper<Answer> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("test_instance_id", testInstanceId).eq("question_id", questionId);
        return remove(queryWrapper);
    }

    @Override
    public boolean updateAnswerScore(Long answerId, Integer score) {
        Answer answer = getById(answerId);
        if (answer == null) {
            throw new BusinessException("答案不存在");
        }
        answer.setScore(score);
        return updateById(answer);
    }

    @Override
    public Map<String, Object> getAnswerStatistics(Long testInstanceId) {
        Map<String, Object> statistics = new HashMap<>();
        List<Answer> answers = getAnswersByTestInstance(testInstanceId);
        statistics.put("totalAnswers", answers.size());
        long correctCount = answers.stream().filter(a -> Boolean.TRUE.equals(a.getIsCorrect())).count();
        statistics.put("correctCount", correctCount);
        statistics.put("incorrectCount", answers.size() - correctCount);
        statistics.put("totalScore", calculateScore(testInstanceId));
        statistics.put("totalTime", answers.stream().mapToInt(a -> a.getTimeSpent() == null ? 0 : a.getTimeSpent()).sum());
        return statistics;
    }
}
