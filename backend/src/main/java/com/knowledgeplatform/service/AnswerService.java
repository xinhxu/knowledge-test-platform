package com.knowledgeplatform.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.knowledgeplatform.entity.Answer;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 答题记录表服务接口
 * </p>
 *
 * @author knowledgeplatform
 * @since 2026-04-21
 */
public interface AnswerService extends IService<Answer> {

    /**
     * 提交答案
     * @param testInstanceId 测试实例ID
     * @param questionId 题目ID
     * @param optionId 选项ID
     * @param answerText 答案文本
     * @param timeSpent 用时（秒）
     * @return 是否提交成功
     */
    boolean submitAnswer(Long testInstanceId, Long questionId, Long optionId, String answerText, Integer timeSpent);

    /**
     * 保存答案
     * @param answer 答案对象
     * @return 保存的答案
     */
    Answer saveAnswer(Answer answer);

    /**
     * 批量提交答案
     * @param answers 答案列表
     * @return 是否提交成功
     */
    boolean batchSubmitAnswers(List<Answer> answers);

    /**
     * 批量保存答案
     * @param answers 答案列表
     * @return 保存的答案列表
     */
    List<Answer> saveAnswersBatch(List<Answer> answers);

    /**
     * 获取测试实例的答题记录
     * @param testInstanceId 测试实例ID
     * @return 答题记录列表
     */
    List<Answer> getAnswersByTestInstance(Long testInstanceId);

    /**
     * 获取测试实例的答题记录（通过实例ID）
     * @param instanceId 测试实例ID
     * @return 答题记录列表
     */
    List<Answer> getAnswersByInstanceId(Long instanceId);

    /**
     * 获取用户的答题记录
     * @param userId 用户ID
     * @param testId 测试ID
     * @return 答题记录列表
     */
    List<Answer> getUserAnswers(String userId, Long testId);

    /**
     * 计算答题得分
     * @param testInstanceId 测试实例ID
     * @return 总得分
     */
    Integer calculateScore(Long testInstanceId);

    /**
     * 计算MBTI维度得分
     * @param testInstanceId 测试实例ID
     * @return 各维度得分Map
     */
    Map<String, Integer> calculateMBTIScores(Long testInstanceId);

    /**
     * 检查题目是否已答
     * @param testInstanceId 测试实例ID
     * @param questionId 题目ID
     * @return 是否已答
     */
    boolean isQuestionAnswered(Long testInstanceId, Long questionId);

    /**
     * 获取已答题目数量
     * @param testInstanceId 测试实例ID
     * @return 已答题目数量
     */
    Integer getAnsweredQuestionCount(Long testInstanceId);

    /**
     * 删除答题记录
     * @param testInstanceId 测试实例ID
     * @param questionId 题目ID
     * @return 是否删除成功
     */
    boolean deleteAnswer(Long testInstanceId, Long questionId);

    /**
     * 更新答案得分
     * @param answerId 答案ID
     * @param score 得分
     * @return 是否更新成功
     */
    boolean updateAnswerScore(Long answerId, Integer score);

    /**
     * 获取答题统计信息
     * @param testInstanceId 测试实例ID
     * @return 统计信息Map
     */
    Map<String, Object> getAnswerStatistics(Long testInstanceId);
}