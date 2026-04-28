package com.knowledgeplatform.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.knowledgeplatform.entity.Question;
import com.knowledgeplatform.entity.Option;

import java.util.List;

/**
 * <p>
 * 题目表服务接口
 * </p>
 *
 * @author knowledgeplatform
 * @since 2026-04-21
 */
public interface QuestionService extends IService<Question> {

    /**
     * 创建题目
     * @param question 题目对象
     * @return 是否创建成功
     */
    boolean createQuestion(Question question);

    /**
     * 更新题目
     * @param question 题目对象
     * @return 是否更新成功
     */
    boolean updateQuestion(Question question);

    /**
     * 删除题目
     * @param id 题目ID
     * @return 是否删除成功
     */
    boolean deleteQuestion(Long id);

    /**
     * 根据ID获取题目详情
     * @param id 题目ID
     * @return 题目对象
     */
    Question getQuestionById(Long id);

    /**
     * 获取测试的题目列表
     * @param testId 测试ID
     * @return 题目列表
     */
    List<Question> getQuestionsByTestId(Long testId);

    /**
     * 获取MBTI题目列表
     * @param testId 测试ID
     * @return MBTI题目列表
     */
    List<Question> getMBTIQuestions(Long testId);

    /**
     * 根据维度获取题目
     * @param testId 测试ID
     * @param dimension MBTI维度
     * @return 题目列表
     */
    List<Question> getQuestionsByDimension(Long testId, String dimension);

    /**
     * 获取题目的选项列表
     * @param questionId 题目ID
     * @return 选项列表
     */
    List<Option> getQuestionOptions(Long questionId);

    /**
     * 验证答案
     * @param questionId 题目ID
     * @param optionId 选项ID
     * @return 是否正确
     */
    boolean validateAnswer(Long questionId, Long optionId);

    /**
     * 获取下一个题目
     * @param testId 测试ID
     * @param currentQuestionId 当前题目ID
     * @return 下一个题目
     */
    Question getNextQuestion(Long testId, Long currentQuestionId);

    /**
     * 获取题目序号
     * @param testId 测试ID
     * @param questionId 题目ID
     * @return 序号
     */
    Integer getQuestionOrder(Long testId, Long questionId);

    /**
     * 批量创建题目
     * @param questions 题目列表
     * @return 是否创建成功
     */
    boolean batchCreateQuestions(List<Question> questions);

    /**
     * 获取测试的题目统计信息
     * @param testId 测试ID
     * @return 统计信息Map
     */
    java.util.Map<String, Object> getQuestionStatistics(Long testId);
}