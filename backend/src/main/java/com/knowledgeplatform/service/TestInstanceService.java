package com.knowledgeplatform.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.knowledgeplatform.entity.TestInstance;
import com.knowledgeplatform.entity.Answer;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 测试实例表服务接口
 * </p>
 *
 * @author knowledgeplatform
 * @since 2026-04-21
 */
public interface TestInstanceService extends IService<TestInstance> {

    /**
     * 创建测试实例
     * @param testId 测试ID
     * @param userId 用户ID
     * @param userName 用户姓名
     * @param userEmail 用户邮箱
     * @param ipAddress IP地址
     * @param userAgent 用户代理
     * @return 创建的测试实例
     */
    TestInstance createTestInstance(Long testId, String userId, String userName, String userEmail, String ipAddress, String userAgent);

    /**
     * 创建测试实例（通过TestInstance对象）
     * @param testInstance 测试实例对象
     * @return 创建的测试实例
     */
    TestInstance createTestInstance(TestInstance testInstance);

    /**
     * 更新测试实例
     * @param testInstance 测试实例对象
     * @return 更新的测试实例
     */
    TestInstance updateTestInstance(TestInstance testInstance);

    /**
     * 删除测试实例
     * @param id 测试实例ID
     * @return 是否删除成功
     */
    boolean deleteTestInstance(Long id);

    /**
     * 分页查询测试实例
     * @param pageRequest 分页请求
     * @param testId 测试ID
     * @param userId 用户ID
     * @param status 状态
     * @return 分页结果
     */
    IPage<TestInstance> getTestInstances(Page<TestInstance> pageRequest, Long testId, String userId, TestInstance.InstanceStatus status);

    /**
     * 完成测试实例
     * @param id 测试实例ID
     * @return 完成的测试实例
     */
    TestInstance completeTestInstance(Long id);

    /**
     * 延长测试时间
     * @param id 测试实例ID
     * @param minutes 延长时间（分钟）
     * @return 更新的测试实例
     */
    TestInstance extendTestTime(Long id, int minutes);

    /**
     * 获取用户的测试实例
     * @param userId 用户ID
     * @return 测试实例列表
     */
    List<TestInstance> getTestInstancesByUserId(String userId);

    /**
     * 获取测试的所有实例
     * @param testId 测试ID
     * @return 测试实例列表
     */
    List<TestInstance> getTestInstancesByTestId(Long testId);

    /**
     * 获取发布链接下的所有测试实例
     * @param publishLinkId 发布链接ID
     * @return 测试实例列表
     */
    List<TestInstance> getTestInstancesByPublishLinkId(Long publishLinkId);

    /**
     * 切换测试实例状态
     * @param id 测试实例ID
     * @return 更新的测试实例
     */
    TestInstance toggleTestInstanceStatus(Long id);

    /**
     * 生成测试实例链接
     * @param testId 测试ID
     * @return 生成的实例代码
     */
    String generateTestInstance(Long testId);

    /**
     * 根据实例代码获取测试实例
     * @param code 实例代码
     * @return 测试实例
     */
    TestInstance getTestInstanceByCode(String code);

    /**
     * 标记实例为已使用
     * @param code 实例代码
     * @return 是否成功
     */
    boolean markInstanceAsUsed(String code);

    /**
     * 获取测试实例详情
     * @param id 测试实例ID
     * @return 测试实例对象
     */
    TestInstance getTestInstanceById(Long id);

    /**
     * 获取用户的测试实例列表
     * @param userId 用户ID
     * @return 测试实例列表
     */
    List<TestInstance> getUserTestInstances(String userId);

    /**
     * 更新测试实例状态
     * @param id 测试实例ID
     * @param status 新状态
     * @return 是否更新成功
     */
    boolean updateTestInstanceStatus(Long id, TestInstance.InstanceStatus status);


    /**
     * 检查测试实例是否过期
     * @param testInstance 测试实例
     * @return 是否过期
     */
    boolean isTestInstanceExpired(TestInstance testInstance);

    /**
     * 获取测试实例的答题记录
     * @param testInstanceId 测试实例ID
     * @return 答题记录列表
     */
    List<Answer> getTestInstanceAnswers(Long testInstanceId);

    /**
     * 计算测试实例的答题进度
     * @param testInstanceId 测试实例ID
     * @return 进度百分比
     */
    Double calculateProgress(Long testInstanceId);

    /**
     * 获取当前题目序号
     * @param testInstanceId 测试实例ID
     * @return 当前题目序号
     */
    Integer getCurrentQuestionNumber(Long testInstanceId);

    /**
     * 更新答题时间
     * @param testInstanceId 测试实例ID
     * @param timeSpent 已用时间（秒）
     * @return 是否更新成功
     */
    boolean updateTimeSpent(Long testInstanceId, Integer timeSpent);

    /**
     * 验证测试实例是否可以继续答题
     * @param testInstanceId 测试实例ID
     * @return 是否可以继续
     */
    boolean canContinueTest(Long testInstanceId);
}