package com.knowledgeplatform.service;

import com.knowledgeplatform.entity.Answer;
import com.knowledgeplatform.entity.Test;
import com.knowledgeplatform.entity.TestInstance;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 公共测试服务接口
 * </p>
 *
 * @author knowledgeplatform
 * @since 2026-04-21
 */
public interface PublicTestService {

    /**
     * 获取用户可参与的测试信息
     * @param testId 测试ID
     * @return 测试信息（包含题目）
     */
    Test getTestForUser(Long testId);

    /**
     * 开始测试
     * @param testId 测试ID
     * @param testInstance 测试实例信息
     * @return 创建的测试实例
     */
    TestInstance startTest(Long testId, TestInstance testInstance);

    /**
     * 通过发布链接开始测试
     * @param linkCode 发布链接码
     * @return 创建的测试实例
     */
    TestInstance startTestFromPublishLink(String linkCode);

    /**
     * 提交答案
     * @param answer 答案对象
     * @return 保存的答案
     */
    Answer submitAnswer(Answer answer);

    /**
     * 批量提交答案
     * @param instanceId 测试实例ID
     * @param answers 答案列表
     * @return 保存的答案列表
     */
    List<Answer> submitAnswersBatch(Long instanceId, List<Answer> answers);

    /**
     * 获取测试进度
     * @param instanceId 测试实例ID
     * @return 进度信息
     */
    Map<String, Object> getTestProgress(Long instanceId);

    /**
     * 获取下一题
     * @param instanceId 测试实例ID
     * @return 下一题信息
     */
    Map<String, Object> getNextQuestion(Long instanceId);

    /**
     * 完成测试
     * @param instanceId 测试实例ID
     * @return 已完成的测试实例
     */
    TestInstance completeTest(Long instanceId);

    /**
     * 保存草稿
     * @param instanceId 测试实例ID
     * @param answers 答案列表
     * @return 更新的测试实例
     */
    TestInstance saveDraft(Long instanceId, List<Answer> answers);
}