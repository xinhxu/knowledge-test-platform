package com.knowledgeplatform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.knowledgeplatform.entity.Test;
import com.knowledgeplatform.entity.Question;
import com.knowledgeplatform.mapper.TestMapper;
import com.knowledgeplatform.service.QuestionService;
import com.knowledgeplatform.service.TestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 测试表服务实现类
 * </p>
 *
 * @author knowledgeplatform
 * @since 2026-04-21
 */
@Service
@Transactional
public class TestServiceImpl extends ServiceImpl<TestMapper, Test> implements TestService {

    @Autowired
    private QuestionService questionService;

    @Override
    public Test createTest(Test test) {
        Assert.notNull(test, "测试对象不能为空");
        Assert.hasText(test.getName(), "测试名称不能为空");
        Assert.notNull(test.getType(), "测试类型不能为空");

        try {
            test.setCreatedAt(LocalDateTime.now());
            test.setUpdatedAt(LocalDateTime.now());
            if (save(test)) {
                return test;
            } else {
                throw new RuntimeException("创建测试失败");
            }
        } catch (Exception e) {
            throw new RuntimeException("创建测试失败: " + e.getMessage(), e);
        }
    }

    @Override
    public Test updateTest(Test test) {
        Assert.notNull(test, "测试对象不能为空");
        Assert.notNull(test.getId(), "测试ID不能为空");

        try {
            test.setUpdatedAt(LocalDateTime.now());
            if (updateById(test)) {
                return getById(test.getId());
            }
            return null;
        } catch (Exception e) {
            throw new RuntimeException("更新测试失败: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean deleteTest(Long id) {
        Assert.notNull(id, "测试ID不能为空");

        try {
            return removeById(id);
        } catch (Exception e) {
            throw new RuntimeException("删除测试失败: " + e.getMessage(), e);
        }
    }

    @Override
    public Test getTestById(Long id) {
        Assert.notNull(id, "测试ID不能为空");
        return getById(id);
    }

    @Override
    public List<Test> getTestList(Integer page, Integer size, Test.TestType type, Test.TestStatus status) {
        QueryWrapper<Test> queryWrapper = new QueryWrapper<>();

        if (type != null) {
            queryWrapper.eq("type", type);
        }

        if (status != null) {
            queryWrapper.eq("status", status);
        }

        queryWrapper.orderByDesc("created_at");

        if (page != null && size != null) {
            queryWrapper.last("LIMIT " + (page - 1) * size + ", " + size);
        }

        return list(queryWrapper);
    }

    @Override
    public Test publishTest(Long id) {
        Assert.notNull(id, "测试ID不能为空");

        Test test = getById(id);
        if (test == null) {
            throw new RuntimeException("测试不存在");
        }

        List<Question> questions = questionService.getQuestionsByTestId(id);
        if (questions == null || questions.isEmpty()) {
            throw new RuntimeException("测试没有题目，无法发布");
        }

        test.setStatus(Test.TestStatus.PUBLISHED);
        test.setUpdatedAt(LocalDateTime.now());
        if (updateById(test)) {
            return test;
        }
        return null;
    }

    @Override
    public Test archiveTest(Long id) {
        Assert.notNull(id, "测试ID不能为空");
        Test test = getById(id);
        if (test == null) {
            return null;
        }
        test.setStatus(Test.TestStatus.ARCHIVED);
        test.setUpdatedAt(LocalDateTime.now());
        if (updateById(test)) {
            return test;
        }
        return null;
    }

    @Override
    public IPage<Test> getTests(Page<Test> pageRequest, String name, Test.TestType type, Test.TestStatus status) {
        QueryWrapper<Test> queryWrapper = new QueryWrapper<>();
        if (name != null && !name.isBlank()) {
            queryWrapper.like("name", name);
        }
        if (type != null) {
            queryWrapper.eq("type", type);
        }
        if (status != null) {
            queryWrapper.eq("status", status);
        }
        queryWrapper.orderByDesc("created_at");
        return page(pageRequest, queryWrapper);
    }

    @Override
    public List<Question> getTestQuestions(Long testId) {
        Assert.notNull(testId, "测试ID不能为空");
        return questionService.getQuestionsByTestId(testId);
    }

    @Override
    public boolean canStartTest(Long testId) {
        Assert.notNull(testId, "测试ID不能为空");

        Test test = getById(testId);
        if (test == null) {
            return false;
        }

        return test.getStatus() == Test.TestStatus.PUBLISHED;
    }

    @Override
    public List<Test> getAvailableMBTITests() {
        QueryWrapper<Test> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("type", Test.TestType.MBTI)
                   .eq("status", Test.TestStatus.PUBLISHED)
                   .orderByDesc("created_at");
        return list(queryWrapper);
    }

    @Override
    public List<Test> getTestsByIds(List<Long> ids) {
        Assert.notEmpty(ids, "测试ID列表不能为空");
        return listByIds(ids);
    }

    @Override
    public List<Test> getPublishedTests() {
        QueryWrapper<Test> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", Test.TestStatus.PUBLISHED)
                   .orderByDesc("created_at");
        return list(queryWrapper);
    }
}