package com.knowledgeplatform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.knowledgeplatform.entity.Option;
import com.knowledgeplatform.entity.Question;
import com.knowledgeplatform.exception.BusinessException;
import com.knowledgeplatform.mapper.OptionMapper;
import com.knowledgeplatform.mapper.QuestionMapper;
import com.knowledgeplatform.service.QuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional
public class QuestionServiceImpl extends ServiceImpl<QuestionMapper, Question> implements QuestionService {

    @Autowired
    private QuestionMapper questionMapper;

    @Autowired
    private OptionMapper optionMapper;

    @Override
    public boolean createQuestion(Question question) {
        Assert.notNull(question, "题目对象不能为空");
        Assert.notNull(question.getTestId(), "测试ID不能为空");
        Assert.hasText(question.getQuestionText(), "题目内容不能为空");
        question.setCreatedAt(LocalDateTime.now());
        question.setUpdatedAt(LocalDateTime.now());
        return save(question);
    }

    @Override
    public boolean updateQuestion(Question question) {
        Assert.notNull(question, "题目对象不能为空");
        Assert.notNull(question.getId(), "题目ID不能为空");
        question.setUpdatedAt(LocalDateTime.now());
        return updateById(question);
    }

    @Override
    public boolean deleteQuestion(Long id) {
        Assert.notNull(id, "题目ID不能为空");
        return removeById(id);
    }

    @Override
    public Question getQuestionById(Long id) {
        return getById(id);
    }

    @Override
    public List<Question> getQuestionsByTestId(Long testId) {
        List<Question> questions = questionMapper.selectByTestId(testId);
        if (questions.isEmpty()) {
            return questions;
        }

        List<Long> questionIds = questions.stream()
                .map(Question::getId)
                .toList();
        Map<Long, List<Option>> optionsByQuestionId = optionMapper.selectByQuestionIds(questionIds).stream()
                .collect(Collectors.groupingBy(Option::getQuestionId));

        questions.forEach(question -> question.setOptions(optionsByQuestionId.getOrDefault(question.getId(), List.of())));
        return questions;
    }

    @Override
    public List<Question> getMBTIQuestions(Long testId) {
        QueryWrapper<Question> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("test_id", testId)
                .isNotNull("dimension")
                .ne("dimension", "")
                .eq("status", Question.QuestionStatus.ACTIVE)
                .orderByAsc("sort_order");
        return list(queryWrapper);
    }

    @Override
    public List<Question> getQuestionsByDimension(Long testId, String dimension) {
        return questionMapper.selectByTestIdAndDimension(testId, dimension);
    }

    @Override
    public List<Option> getQuestionOptions(Long questionId) {
        Question question = questionMapper.selectQuestionWithOptions(questionId);
        return question == null ? List.of() : question.getOptions();
    }

    @Override
    public boolean validateAnswer(Long questionId, Long optionId) {
        Question question = getById(questionId);
        if (question == null) {
            return false;
        }
        if (question.getDimension() != null && !question.getDimension().isBlank()) {
            return true;
        }
        return questionMapper.selectCorrectOptions(questionId).contains(optionId);
    }

    @Override
    public Question getNextQuestion(Long testId, Long currentQuestionId) {
        List<Question> questions = getQuestionsByTestId(testId);
        for (int i = 0; i < questions.size(); i++) {
            if (questions.get(i).getId().equals(currentQuestionId) && i + 1 < questions.size()) {
                return questions.get(i + 1);
            }
        }
        return null;
    }

    @Override
    public Integer getQuestionOrder(Long testId, Long questionId) {
        List<Question> questions = getQuestionsByTestId(testId);
        for (int i = 0; i < questions.size(); i++) {
            if (questions.get(i).getId().equals(questionId)) {
                return i + 1;
            }
        }
        return null;
    }

    @Override
    public boolean batchCreateQuestions(List<Question> questions) {
        Assert.notEmpty(questions, "题目列表不能为空");
        for (Question question : questions) {
            question.setCreatedAt(LocalDateTime.now());
            question.setUpdatedAt(LocalDateTime.now());
        }
        return saveBatch(questions);
    }

    @Override
    public Map<String, Object> getQuestionStatistics(Long testId) {
        List<Question> questions = getQuestionsByTestId(testId);
        Map<String, Object> statistics = new HashMap<>();
        statistics.put("totalQuestions", questions.size());
        statistics.put("singleChoiceCount", questions.stream().filter(q -> q.getQuestionType() == Question.QuestionType.SINGLE_CHOICE).count());
        statistics.put("multipleChoiceCount", questions.stream().filter(q -> q.getQuestionType() == Question.QuestionType.MULTIPLE_CHOICE).count());
        statistics.put("textCount", questions.stream().filter(q -> q.getQuestionType() == Question.QuestionType.TEXT).count());
        statistics.put("scaleCount", questions.stream().filter(q -> q.getQuestionType() == Question.QuestionType.SCALE).count());
        statistics.put("dimensionCount", questions.stream()
                .filter(q -> q.getDimension() != null && !q.getDimension().isBlank())
                .collect(Collectors.groupingBy(Question::getDimension, Collectors.counting())));
        return statistics;
    }
}
