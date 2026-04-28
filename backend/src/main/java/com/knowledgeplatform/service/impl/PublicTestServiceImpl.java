package com.knowledgeplatform.service.impl;

import com.knowledgeplatform.entity.Answer;
import com.knowledgeplatform.entity.Question;
import com.knowledgeplatform.entity.Test;
import com.knowledgeplatform.entity.TestInstance;
import com.knowledgeplatform.entity.TestPublishLink;
import com.knowledgeplatform.service.AnswerService;
import com.knowledgeplatform.service.PublicTestService;
import com.knowledgeplatform.service.QuestionService;
import com.knowledgeplatform.service.ResultService;
import com.knowledgeplatform.service.TestInstanceService;
import com.knowledgeplatform.service.TestPublishLinkService;
import com.knowledgeplatform.service.TestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@Transactional
public class PublicTestServiceImpl implements PublicTestService {

    @Autowired
    private TestService testService;

    @Autowired
    private TestInstanceService testInstanceService;

    @Autowired
    private AnswerService answerService;

    @Autowired
    private QuestionService questionService;

    @Autowired
    private ResultService resultService;

    @Autowired
    private TestPublishLinkService testPublishLinkService;

    @Override
    public Test getTestForUser(Long testId) {
        Test test = testService.getTestById(testId);
        if (test == null || test.getStatus() != Test.TestStatus.PUBLISHED) {
            return null;
        }
        test.setQuestions(questionService.getQuestionsByTestId(testId));
        return test;
    }

    @Override
    public TestInstance startTest(Long testId, TestInstance testInstance) {
        Test test = testService.getTestById(testId);
        if (test == null || test.getStatus() != Test.TestStatus.PUBLISHED) {
            throw new IllegalArgumentException("测试不存在或未发布");
        }
        testInstance.setTestId(testId);
        testInstance.setStartTime(LocalDateTime.now());
        testInstance.setTotalQuestions(test.getQuestionCount());
        testInstance.setStatus(TestInstance.InstanceStatus.IN_PROGRESS);
        return testInstanceService.createTestInstance(testInstance);
    }

    @Override
    public TestInstance startTestFromPublishLink(String linkCode) {
        TestPublishLink link = testPublishLinkService.getByLinkCode(linkCode);
        if (link == null || link.getStatus() == TestPublishLink.PublishLinkStatus.CLOSED) {
            throw new IllegalArgumentException("链接无效或已关闭");
        }

        Test test = testService.getTestById(link.getTestId());
        if (test == null || test.getStatus() != Test.TestStatus.PUBLISHED) {
            throw new IllegalArgumentException("测试不存在或未发布");
        }

        TestInstance instance = new TestInstance();
        instance.setTestId(test.getId());
        instance.setPublishLinkId(link.getId());
        instance.setUserId("anonymous-" + UUID.randomUUID());
        instance.setStartTime(LocalDateTime.now());
        instance.setTotalQuestions(test.getQuestionCount());
        instance.setStatus(TestInstance.InstanceStatus.IN_PROGRESS);
        return testInstanceService.createTestInstance(instance);
    }

    @Override
    public Answer submitAnswer(Answer answer) {
        TestInstance instance = testInstanceService.getTestInstanceById(answer.getTestInstanceId());
        if (instance == null || instance.getStatus() != TestInstance.InstanceStatus.IN_PROGRESS) {
            throw new IllegalStateException("测试实例不存在或已结束");
        }
        Answer savedAnswer = answerService.saveAnswer(answer);
        Integer answeredCount = answerService.getAnsweredQuestionCount(answer.getTestInstanceId());
        instance.setCurrentQuestion(answeredCount + 1);
        testInstanceService.updateTestInstance(instance);
        return savedAnswer;
    }

    @Override
    public List<Answer> submitAnswersBatch(Long instanceId, List<Answer> answers) {
        TestInstance instance = testInstanceService.getTestInstanceById(instanceId);
        if (instance == null || instance.getStatus() != TestInstance.InstanceStatus.IN_PROGRESS) {
            throw new IllegalStateException("测试实例不存在或已结束");
        }
        for (Answer answer : answers) {
            answer.setTestInstanceId(instanceId);
            answerService.deleteAnswer(instanceId, answer.getQuestionId());
        }
        return answerService.saveAnswersBatch(answers);
    }

    @Override
    public Map<String, Object> getTestProgress(Long instanceId) {
        TestInstance instance = testInstanceService.getTestInstanceById(instanceId);
        if (instance == null) {
            return null;
        }
        Map<String, Object> progress = new HashMap<>();
        progress.put("instanceId", instanceId);
        progress.put("currentQuestion", instance.getCurrentQuestion());
        progress.put("totalQuestions", instance.getTotalQuestions());
        progress.put("timeSpent", instance.getTimeSpent());
        progress.put("status", instance.getStatus());
        progress.put("startTime", instance.getStartTime());
        progress.put("endTime", instance.getEndTime());
        List<Answer> answers = answerService.getAnswersByInstanceId(instanceId);
        progress.put("answeredQuestions", answers.size());
        progress.put("completionPercentage", instance.getTotalQuestions() > 0 ? Math.round((double) answers.size() * 10000.0 / instance.getTotalQuestions()) / 100.0 : 0.0);
        return progress;
    }

    @Override
    public Map<String, Object> getNextQuestion(Long instanceId) {
        TestInstance instance = testInstanceService.getTestInstanceById(instanceId);
        if (instance == null || instance.getStatus() != TestInstance.InstanceStatus.IN_PROGRESS) {
            return null;
        }
        List<Question> questions = questionService.getQuestionsByTestId(instance.getTestId());
        int index = Math.max(0, (instance.getCurrentQuestion() == null ? 1 : instance.getCurrentQuestion()) - 1);
        if (index >= questions.size()) {
            return null;
        }
        Question nextQuestion = questions.get(index);
        Map<String, Object> questionInfo = new HashMap<>();
        questionInfo.put("questionNumber", instance.getCurrentQuestion());
        questionInfo.put("question", nextQuestion);
        questionInfo.put("hasNext", instance.getCurrentQuestion() < instance.getTotalQuestions());
        return questionInfo;
    }

    @Override
    public TestInstance completeTest(Long instanceId) {
        TestInstance instance = testInstanceService.getTestInstanceById(instanceId);
        if (instance == null || instance.getStatus() != TestInstance.InstanceStatus.IN_PROGRESS) {
            throw new IllegalStateException("测试实例不存在或已结束");
        }
        TestInstance completedInstance = testInstanceService.completeTestInstance(instanceId);
        resultService.generateResult(completedInstance);
        testPublishLinkService.markCompleted(completedInstance.getPublishLinkId());
        return completedInstance;
    }

    @Override
    public TestInstance saveDraft(Long instanceId, List<Answer> answers) {
        TestInstance instance = testInstanceService.getTestInstanceById(instanceId);
        if (instance == null) {
            throw new IllegalArgumentException("测试实例不存在");
        }
        for (Answer answer : answers) {
            answer.setTestInstanceId(instanceId);
            answerService.saveAnswer(answer);
        }
        return testInstanceService.updateTestInstance(instance);
    }
}
