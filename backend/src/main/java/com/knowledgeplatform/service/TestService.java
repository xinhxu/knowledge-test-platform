package com.knowledgeplatform.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.knowledgeplatform.entity.Test;
import com.knowledgeplatform.entity.Question;

import java.util.List;

/**
 * <p>
 * 测试表服务接口
 * </p>
 *
 * @author knowledgeplatform
 * @since 2026-04-21
 */
public interface TestService extends IService<Test> {

    /**
     * 创建测试
     * @param test 测试对象
     * @return 创建的测试对象
     */
    Test createTest(Test test);

    /**
     * 更新测试
     * @param test 测试对象
     * @return 更新的测试对象
     */
    Test updateTest(Test test);

    /**
     * 删除测试
     * @param id 测试ID
     * @return 是否删除成功
     */
    boolean deleteTest(Long id);

    /**
     * 根据ID获取测试详情
     * @param id 测试ID
     * @return 测试对象
     */
    Test getTestById(Long id);

    /**
     * 获取测试列表（分页）
     * @param page 页码
     * @param size 每页大小
     * @param type 测试类型
     * @param status 测试状态
     * @return 测试列表
     */
    List<Test> getTestList(Integer page, Integer size, Test.TestType type, Test.TestStatus status);

    /**
     * 分页查询测试
     * @param pageRequest 分页请求
     * @param name 测试名称
     * @param type 测试类型
     * @param status 测试状态
     * @return 分页结果
     */
    IPage<Test> getTests(Page<Test> pageRequest, String name, Test.TestType type, Test.TestStatus status);

    /**
     * 发布测试
     * @param id 测试ID
     * @return 发布的测试对象
     */
    Test publishTest(Long id);

    /**
     * 归档测试
     * @param id 测试ID
     * @return 归档的测试对象
     */
    Test archiveTest(Long id);

    /**
     * 获取测试的题目列表
     * @param testId 测试ID
     * @return 题目列表
     */
    List<Question> getTestQuestions(Long testId);

    /**
     * 验证测试是否可以开始
     * @param testId 测试ID
     * @return 是否可以开始
     */
    boolean canStartTest(Long testId);

    /**
     * 获取可用的MBTI测试列表
     * @return MBTI测试列表
     */
    List<Test> getAvailableMBTITests();

    /**
     * 批量查询测试
     * @param ids 测试ID列表
     * @return 测试列表
     */
    List<Test> getTestsByIds(List<Long> ids);

    /**
     * 获取所有已发布的测试
     * @return 已发布的测试列表
     */
    List<Test> getPublishedTests();
}