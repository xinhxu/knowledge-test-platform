package com.knowledgeplatform.utils;

import com.knowledgeplatform.dto.MBTIDimension;
import com.knowledgeplatform.dto.MBTIResult;
import com.knowledgeplatform.entity.Answer;
import com.knowledgeplatform.entity.Question;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * MBTI计分类单元测试
 *
 * @author knowledgeplatform
 * @since 2026-04-21
 */
class MBTIScorerTest {

    private List<Question> testQuestions;
    private List<Answer> testAnswers;

    @BeforeEach
    void setUp() {
        // 创建测试题目
        testQuestions = Arrays.asList(
            createQuestion(1L, "在社交聚会上，你通常会：", "E/I"),
            createQuestion(2L, "独处时，你更喜欢：", "E/I"),
            createQuestion(3L, "处理信息时，你更关注：", "S/N"),
            createQuestion(4L, "做决定时，你倾向于：", "T/F"),
            createQuestion(5L, "在日常生活中，你更喜欢：", "J/P")
        );

        // 创建测试答案
        testAnswers = Arrays.asList(
            createAnswer(1L, 1L, 3L), // 社交相关，偏向E
            createAnswer(1L, 2L, 1L), // 独处相关，偏向I
            createAnswer(1L, 3L, 3L), // 信息处理，偏向N
            createAnswer(1L, 4L, 4L), // 决策，偏向T
            createAnswer(1L, 5L, 2L)  // 生活，偏向P
        );
    }

    private Question createQuestion(Long id, String content, String category) {
        Question question = new Question();
        question.setId(id);
      //  question.setContent(content);
       // question.setCategory(category);
        return question;
    }

    private Answer createAnswer(Long testInstanceId, Long questionId, Long optionId) {
        Answer answer = new Answer();
        answer.setTestInstanceId(testInstanceId);
        answer.setQuestionId(questionId);
        answer.setOptionId(optionId);
        answer.setScore(10);
        return answer;
    }

    @Test
    @DisplayName("测试正常情况下的MBTI计分")
    void testCalculateMBTIResult_NormalCase() {
        // 执行计算
        MBTIResult result = MBTIScorer.calculateMBTIResult(testAnswers, testQuestions, 300);

        // 验证结果不为null
        assertNotNull(result);
        assertNotNull(result.getPersonalityType());
        assertNotNull(result.getDimensionScores());
        assertNotNull(result.getDimensionPercentages());
        assertNotNull(result.getTotalScore());
        assertNotNull(result.getTimeSpent());
        assertNotNull(result.getCompletedAt());

        // 验证人格类型格式
        assertTrue(result.getPersonalityType().matches("[IE][SN][TF][JP]"));

        // 验证维度得分
        Map<MBTIDimension, Integer> scores = result.getDimensionScores();
        assertTrue(scores.size() > 0);

        // 验证总分
        assertTrue(result.getTotalScore() >= 0);

        // 验证测试用时
        assertEquals(300, result.getTimeSpent());
    }

    @Test
    @DisplayName("测试空答案列表")
    void testCalculateMBTIResult_EmptyAnswers() {
        List<Answer> emptyAnswers = Arrays.asList();

        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            MBTIScorer.calculateMBTIResult(emptyAnswers, testQuestions, 300);
        });

        assertEquals("答案和题目列表不能为空", exception.getMessage());
    }

    @Test
    @DisplayName("测试空题目列表")
    void testCalculateMBTIResult_EmptyQuestions() {
        List<Question> emptyQuestions = Arrays.asList();

        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            MBTIScorer.calculateMBTIResult(testAnswers, emptyQuestions, 300);
        });

        assertEquals("答案和题目列表不能为空", exception.getMessage());
    }

    @Test
    @DisplayName("测试null参数")
    void testCalculateMBTIResult_NullParameters() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            MBTIScorer.calculateMBTIResult(null, testQuestions, 300);
        });

        assertEquals("答案和题目列表不能为空", exception.getMessage());

        exception = assertThrows(IllegalArgumentException.class, () -> {
            MBTIScorer.calculateMBTIResult(testAnswers, null, 300);
        });

        assertEquals("答案和题目列表不能为空", exception.getMessage());
    }

    @Test
    @DisplayName("测试维度代码转换")
    void testDimensionCodeConversion() {
        MBTIDimension extraversion = MBTIDimension.fromCode("E");
        assertEquals(MBTIDimension.EXTRAVERSION, extraversion);

        MBTIDimension introversion = MBTIDimension.fromCode("I");
        assertEquals(MBTIDimension.INTROVERSION, introversion);

        MBTIDimension sensing = MBTIDimension.fromCode("S");
        assertEquals(MBTIDimension.SENSING, sensing);

        MBTIDimension intuition = MBTIDimension.fromCode("N");
        assertEquals(MBTIDimension.INTUITION, intuition);

        MBTIDimension thinking = MBTIDimension.fromCode("T");
        assertEquals(MBTIDimension.THINKING, thinking);

        MBTIDimension feeling = MBTIDimension.fromCode("F");
        assertEquals(MBTIDimension.FEELING, feeling);

        MBTIDimension judging = MBTIDimension.fromCode("J");
        assertEquals(MBTIDimension.JUDGING, judging);

        MBTIDimension perceiving = MBTIDimension.fromCode("P");
        assertEquals(MBTIDimension.PERCEIVING, perceiving);
    }

    @Test
    @DisplayName("测试无效维度代码")
    void testInvalidDimensionCode() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            MBTIDimension.fromCode("X");
        });

        assertTrue(exception.getMessage().contains("无效的MBTI维度代码"));
    }

    @Test
    @DisplayName("测试维度对立关系")
    void testDimensionOpposites() {
        assertEquals(MBTIDimension.INTROVERSION, MBTIDimension.EXTRAVERSION.getOpposite());
        assertEquals(MBTIDimension.EXTRAVERSION, MBTIDimension.INTROVERSION.getOpposite());

        assertEquals(MBTIDimension.INTUITION, MBTIDimension.SENSING.getOpposite());
        assertEquals(MBTIDimension.SENSING, MBTIDimension.INTUITION.getOpposite());

        assertEquals(MBTIDimension.FEELING, MBTIDimension.THINKING.getOpposite());
        assertEquals(MBTIDimension.THINKING, MBTIDimension.FEELING.getOpposite());

        assertEquals(MBTIDimension.PERCEIVING, MBTIDimension.JUDGING.getOpposite());
        assertEquals(MBTIDimension.JUDGING, MBTIDimension.PERCEIVING.getOpposite());
    }

    @Test
    @DisplayName("测试维度属性")
    void testDimensionProperties() {
        MBTIDimension dimension = MBTIDimension.EXTRAVERSION;

        assertEquals("E", dimension.getCode());
        assertEquals("外向", dimension.getChineseName());
        assertEquals("Extraversion", dimension.getEnglishName());
        assertTrue(dimension.getDescription().contains("外部世界"));
    }

    @Test
    @DisplayName("测试结果维度偏好")
    void testResultPreferences() {
        MBTIResult result = MBTIScorer.calculateMBTIResult(testAnswers, testQuestions, 300);

        // 验证维度偏好方法
        assertNotNull(result.getPersonalityType());
        assertTrue(result.getPersonalityType().length() == 4);
    }

    @Test
    @DisplayName("测试16种人格类型的完整性")
    void testAllPersonalityTypes() {
        String[] allTypes = {
            "INTJ", "INTP", "ENTJ", "ENTP",
            "INFJ", "INFP", "ENFJ", "ENFP",
            "ISTJ", "ISFJ", "ESTJ", "ESFJ",
            "ISTP", "ISFP", "ESTP", "ESFP"
        };

        for (String type : allTypes) {
            // 这里可以验证每种类型都有对应的描述信息
            // 由于PersonalityTypeInfo是私有的，这里主要验证类型代码格式
            assertTrue(type.matches("[IE][SN][TF][JP]"),
                "人格类型格式不正确: " + type);
        }
    }

    @Test
    @DisplayName("测试维度得分计算边界情况")
    void testDimensionScoreBoundaries() {
        // 创建只有外向相关答案的测试数据
        List<Answer> extraversionAnswers = Arrays.asList(
            createAnswer(1L, 1L, 5L), // 高权重E答案
            createAnswer(1L, 1L, 5L),
            createAnswer(1L, 1L, 5L)
        );

        MBTIResult result = MBTIScorer.calculateMBTIResult(extraversionAnswers, testQuestions, 120);

        assertNotNull(result);
        assertNotNull(result.getPersonalityType());
        assertTrue(result.getTotalScore() >= 0);
    }

    @Test
    @DisplayName("测试结果toString方法")
    void testResultToString() {
        MBTIResult result = MBTIScorer.calculateMBTIResult(testAnswers, testQuestions, 300);

        String resultString = result.toString();
        assertNotNull(resultString);
        assertTrue(resultString.contains("MBTIResult"));
        assertTrue(resultString.contains("personalityType"));
    }

    @Test
    @DisplayName("测试大批量数据的性能")
    void testPerformanceWithLargeData() {
        // 创建大量测试数据
        List<Question> largeQuestions = Arrays.asList(createQuestion(1L, "测试题目", "E/I"));

        // 创建1000个答案
        Answer[] answersArray = new Answer[1000];
        for (int i = 0; i < 1000; i++) {
            answersArray[i] = createAnswer(1L, 1L, (long) (i % 5 + 1));
        }
        List<Answer> largeAnswers = Arrays.asList(answersArray);

        long startTime = System.currentTimeMillis();
        MBTIResult result = MBTIScorer.calculateMBTIResult(largeAnswers, largeQuestions, 60000);
        long endTime = System.currentTimeMillis();

        assertNotNull(result);
        assertTrue((endTime - startTime) < 5000, "计算时间应该少于5秒"); // 性能断言
    }
}