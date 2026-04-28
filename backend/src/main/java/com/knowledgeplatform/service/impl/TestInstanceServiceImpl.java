package com.knowledgeplatform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.knowledgeplatform.entity.Answer;
import com.knowledgeplatform.entity.Test;
import com.knowledgeplatform.entity.TestInstance;
import com.knowledgeplatform.exception.BusinessException;
import com.knowledgeplatform.mapper.TestInstanceMapper;
import com.knowledgeplatform.service.AnswerService;
import com.knowledgeplatform.service.TestInstanceService;
import com.knowledgeplatform.service.TestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class TestInstanceServiceImpl extends ServiceImpl<TestInstanceMapper, TestInstance> implements TestInstanceService {

    @Autowired
    private TestService testService;

    @Autowired
    private AnswerService answerService;

    @Override
    @Transactional
    public TestInstance createTestInstance(TestInstance testInstance) {
        Assert.notNull(testInstance, "测试实例不能为空");
        Assert.notNull(testInstance.getTestId(), "测试ID不能为空");

        if (!testService.canStartTest(testInstance.getTestId())) {
            throw new BusinessException("测试不可用或已结束");
        }

        if (testInstance.getStartTime() == null) {
            testInstance.setStartTime(LocalDateTime.now());
        }
        if (testInstance.getStatus() == null) {
            testInstance.setStatus(TestInstance.InstanceStatus.IN_PROGRESS);
        }
        if (testInstance.getCurrentQuestion() == null) {
            testInstance.setCurrentQuestion(1);
        }
        if (testInstance.getTimeSpent() == null) {
            testInstance.setTimeSpent(0);
        }

        Test test = testService.getTestById(testInstance.getTestId());
        if (test != null) {
            testInstance.setTotalQuestions(test.getQuestionCount());
        }

        if (save(testInstance)) {
            return testInstance;
        }
        throw new BusinessException("创建测试实例失败");
    }

    @Override
    @Transactional
    public TestInstance createTestInstance(Long testId, String userId, String userName, String userEmail, String ipAddress, String userAgent) {
        Assert.notNull(testId, "测试ID不能为空");
        Assert.hasText(userId, "用户ID不能为空");
        Assert.hasText(ipAddress, "IP地址不能为空");

        if (!testService.canStartTest(testId)) {
            throw new BusinessException("测试不可用或已结束");
        }

        TestInstance existingInstance = getActiveTestInstance(testId, userId);
        if (existingInstance != null) {
            throw new BusinessException("您已有进行中的测试实例");
        }

        Test test = testService.getTestById(testId);
        if (test == null) {
            throw new BusinessException("测试不存在");
        }

        TestInstance testInstance = new TestInstance();
        testInstance.setTestId(testId);
        testInstance.setUserId(userId);
        testInstance.setUserName(userName);
        testInstance.setUserEmail(userEmail);
        testInstance.setStartTime(LocalDateTime.now());
        testInstance.setStatus(TestInstance.InstanceStatus.IN_PROGRESS);
        testInstance.setCurrentQuestion(1);
        testInstance.setTotalQuestions(test.getQuestionCount());
        testInstance.setTimeSpent(0);
        testInstance.setIpAddress(ipAddress);
        testInstance.setUserAgent(userAgent);

        if (save(testInstance)) {
            return testInstance;
        }
        throw new BusinessException("创建测试实例失败");
    }

    @Override
    public TestInstance updateTestInstance(TestInstance testInstance) {
        Assert.notNull(testInstance, "测试实例不能为空");
        Assert.notNull(testInstance.getId(), "测试实例ID不能为空");
        if (updateById(testInstance)) {
            return getById(testInstance.getId());
        }
        return null;
    }

    @Override
    public boolean deleteTestInstance(Long id) {
        Assert.notNull(id, "测试实例ID不能为空");
        return removeById(id);
    }

    @Override
    public IPage<TestInstance> getTestInstances(Page<TestInstance> pageRequest, Long testId, String userId, TestInstance.InstanceStatus status) {
        QueryWrapper<TestInstance> queryWrapper = new QueryWrapper<>();
        if (testId != null) {
            queryWrapper.eq("test_id", testId);
        }
        if (userId != null && !userId.isBlank()) {
            queryWrapper.eq("user_id", userId);
        }
        if (status != null) {
            queryWrapper.eq("status", status);
        }
        queryWrapper.orderByDesc("created_at");
        return page(pageRequest, queryWrapper);
    }

    @Override
    public TestInstance completeTestInstance(Long id) {
        Assert.notNull(id, "测试实例ID不能为空");
        TestInstance testInstance = getById(id);
        if (testInstance == null) {
            throw new BusinessException("测试实例不存在");
        }
        if (testInstance.getStatus() != TestInstance.InstanceStatus.IN_PROGRESS) {
            throw new BusinessException("测试实例不在进行中状态");
        }
        testInstance.setStatus(TestInstance.InstanceStatus.COMPLETED);
        testInstance.setEndTime(LocalDateTime.now());
        if (updateById(testInstance)) {
            return testInstance;
        }
        throw new BusinessException("完成测试实例失败");
    }

    @Override
    public TestInstance extendTestTime(Long id, int minutes) {
        Assert.notNull(id, "测试实例ID不能为空");
        TestInstance testInstance = getById(id);
        if (testInstance == null) {
            return null;
        }
        LocalDateTime endTime = testInstance.getEndTime();
        testInstance.setEndTime((endTime == null ? LocalDateTime.now() : endTime).plusMinutes(minutes));
        if (updateById(testInstance)) {
            return testInstance;
        }
        return null;
    }

    @Override
    public List<TestInstance> getTestInstancesByUserId(String userId) {
        Assert.hasText(userId, "用户ID不能为空");
        return baseMapper.selectByUserId(userId);
    }

    @Override
    public List<TestInstance> getTestInstancesByTestId(Long testId) {
        Assert.notNull(testId, "测试ID不能为空");
        return baseMapper.selectByTestId(testId);
    }

    @Override
    public List<TestInstance> getTestInstancesByPublishLinkId(Long publishLinkId) {
        Assert.notNull(publishLinkId, "发布链接ID不能为空");
        return list(new QueryWrapper<TestInstance>()
                .eq("publish_link_id", publishLinkId)
                .orderByDesc("created_at"));
    }

    @Override
    public TestInstance toggleTestInstanceStatus(Long id) {
        Assert.notNull(id, "测试实例ID不能为空");
        TestInstance testInstance = getById(id);
        if (testInstance == null) {
            return null;
        }
        if (testInstance.getStatus() == TestInstance.InstanceStatus.IN_PROGRESS) {
            testInstance.setStatus(TestInstance.InstanceStatus.EXPIRED);
        } else if (testInstance.getStatus() == TestInstance.InstanceStatus.EXPIRED) {
            testInstance.setStatus(TestInstance.InstanceStatus.IN_PROGRESS);
        } else {
            throw new BusinessException("当前状态不支持切换");
        }
        if (updateById(testInstance)) {
            return testInstance;
        }
        return null;
    }

    @Override
    public String generateTestInstance(Long testId) {
        Assert.notNull(testId, "测试ID不能为空");
        Test test = testService.getTestById(testId);
        if (test == null) {
            throw new BusinessException("测试不存在");
        }
        if (test.getStatus() != Test.TestStatus.PUBLISHED) {
            throw new BusinessException("测试未启用");
        }
        String instanceCode;
        do {
            instanceCode = generateUniqueCode();
        } while (getTestInstanceByCode(instanceCode) != null);

        TestInstance testInstance = new TestInstance();
        testInstance.setTestId(testId);
        testInstance.setInstanceCode(instanceCode);
        testInstance.setStatus(TestInstance.InstanceStatus.ACTIVE);
        testInstance.setCreatedAt(LocalDateTime.now());
        if (save(testInstance)) {
            return instanceCode;
        }
        throw new BusinessException("生成测试实例失败");
    }

    @Override
    public TestInstance getTestInstanceByCode(String code) {
        Assert.hasText(code, "实例代码不能为空");
        QueryWrapper<TestInstance> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("instance_code", code);
        return getOne(queryWrapper);
    }

    @Override
    public boolean markInstanceAsUsed(String code) {
        Assert.hasText(code, "实例代码不能为空");
        TestInstance testInstance = getTestInstanceByCode(code);
        if (testInstance == null) {
            return false;
        }
        if (testInstance.getStatus() != TestInstance.InstanceStatus.ACTIVE) {
            throw new BusinessException("测试实例已被使用或已过期");
        }
        testInstance.setStatus(TestInstance.InstanceStatus.USED);
        testInstance.setUsedAt(LocalDateTime.now());
        return updateById(testInstance);
    }

    @Override
    public TestInstance getTestInstanceById(Long id) {
        Assert.notNull(id, "测试实例ID不能为空");
        return getById(id);
    }

    @Override
    public List<TestInstance> getUserTestInstances(String userId) {
        return getTestInstancesByUserId(userId);
    }

    @Override
    public boolean updateTestInstanceStatus(Long id, TestInstance.InstanceStatus status) {
        Assert.notNull(id, "测试实例ID不能为空");
        Assert.notNull(status, "状态不能为空");
        TestInstance testInstance = getById(id);
        if (testInstance == null) {
            throw new BusinessException("测试实例不存在");
        }
        testInstance.setStatus(status);
        if (status == TestInstance.InstanceStatus.COMPLETED) {
            testInstance.setEndTime(LocalDateTime.now());
        }
        return updateById(testInstance);
    }

    @Override
    public boolean isTestInstanceExpired(TestInstance testInstance) {
        Assert.notNull(testInstance, "测试实例不能为空");
        Test test = testService.getTestById(testInstance.getTestId());
        if (test == null || testInstance.getStartTime() == null) {
            return true;
        }
        Duration duration = Duration.between(testInstance.getStartTime(), LocalDateTime.now());
        return duration.toMinutes() > test.getDuration();
    }

    @Override
    public List<Answer> getTestInstanceAnswers(Long testInstanceId) {
        return answerService.getAnswersByTestInstance(testInstanceId);
    }

    @Override
    public Double calculateProgress(Long testInstanceId) {
        TestInstance testInstance = getById(testInstanceId);
        if (testInstance == null || testInstance.getTotalQuestions() == null || testInstance.getTotalQuestions() == 0) {
            return 0.0;
        }
        Integer answeredCount = answerService.getAnsweredQuestionCount(testInstanceId);
        return (double) answeredCount / testInstance.getTotalQuestions() * 100;
    }

    @Override
    public Integer getCurrentQuestionNumber(Long testInstanceId) {
        TestInstance testInstance = getById(testInstanceId);
        return testInstance != null ? testInstance.getCurrentQuestion() : 1;
    }

    @Override
    public boolean updateTimeSpent(Long testInstanceId, Integer timeSpent) {
        TestInstance testInstance = getById(testInstanceId);
        if (testInstance == null) {
            return false;
        }
        testInstance.setTimeSpent(timeSpent);
        return updateById(testInstance);
    }

    @Override
    public boolean canContinueTest(Long testInstanceId) {
        TestInstance testInstance = getById(testInstanceId);
        if (testInstance == null) {
            return false;
        }
        if (testInstance.getStatus() != TestInstance.InstanceStatus.IN_PROGRESS) {
            return false;
        }
        return !isTestInstanceExpired(testInstance);
    }

    private String generateUniqueCode() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase();
    }

    private TestInstance getActiveTestInstance(Long testId, String userId) {
        QueryWrapper<TestInstance> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("test_id", testId)
                .eq("user_id", userId)
                .eq("status", TestInstance.InstanceStatus.IN_PROGRESS);
        return getOne(queryWrapper);
    }
}
