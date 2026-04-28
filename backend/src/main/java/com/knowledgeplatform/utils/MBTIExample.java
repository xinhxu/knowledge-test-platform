package com.knowledgeplatform.utils;

import com.knowledgeplatform.dto.MBTIDimension;
import com.knowledgeplatform.dto.MBTIResult;
import com.knowledgeplatform.entity.Answer;
import com.knowledgeplatform.entity.Question;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * MBTI计分算法使用示例
 * 演示如何使用MBTIScorer类进行MBTI测试计分
 *
 * @author knowledgeplatform
 * @since 2026-04-21
 */
public class MBTIExample {

    public static void main(String[] args) {
        System.out.println("=== MBTI计分算法示例 ===");

        // 1. 创建示例题目
        List<Question> questions = createSampleQuestions();

        // 2. 创建示例答案
        List<Answer> answers = createSampleAnswers();

        // 3. 计算MBTI结果
        MBTIResult result = MBTIScorer.calculateMBTIResult(answers, questions, 420);

        // 4. 输出结果
        printMBTIResult(result);

        // 5. 展示维度信息
        demonstrateDimensionFeatures();
    }

    private static List<Question> createSampleQuestions() {
        return Arrays.asList(
            createQuestion(1L, "在社交聚会上，你通常会：", "主动与他人交谈，享受热闹的氛围"),
            createQuestion(2L, "独处时，你更喜欢：", "独自思考或进行创造性活动"),
            createQuestion(3L, "处理信息时，你更关注：", "具体的细节和事实"),
            createQuestion(4L, "做决定时，你倾向于：", "基于逻辑和分析"),
            createQuestion(5L, "在日常生活中，你更喜欢：", "有计划和组织的方式"),
            createQuestion(6L, "面对新环境时，你：", "快速适应并探索可能性"),
            createQuestion(7L, "工作中，你更看重：", "和谐的人际关系"),
            createQuestion(8L, "学习新知识时，你：", "喜欢理论概念和抽象思维")
        );
    }

    private static List<Answer> createSampleAnswers() {
        return Arrays.asList(
            createAnswer(1L, 1L, 4L), // 社交相关，高外向倾向
            createAnswer(1L, 2L, 2L), // 独处相关，内向倾向
            createAnswer(1L, 3L, 5L), // 信息处理，具体倾向
            createAnswer(1L, 4L, 3L), // 决策，逻辑倾向
            createAnswer(1L, 5L, 4L), // 生活，计划倾向
            createAnswer(1L, 6L, 5L), // 新环境，适应倾向
            createAnswer(1L, 7L, 1L), // 工作，关系倾向
            createAnswer(1L, 8L, 5L)  // 学习，抽象倾向
        );
    }

    private static Question createQuestion(Long id, String content, String description) {
        Question question = new Question();
        question.setId(id);
        question.setQuestionText(content + " " + description);
        question.setQuestionType(Question.QuestionType.SINGLE_CHOICE);
        question.setStatus(Question.QuestionStatus.ACTIVE);
        return question;
    }

    private static Answer createAnswer(Long testInstanceId, Long questionId, Long optionId) {
        Answer answer = new Answer();
        answer.setTestInstanceId(testInstanceId);
        answer.setQuestionId(questionId);
        answer.setOptionId(optionId);
        answer.setScore(10);
        return answer;
    }

    private static void printMBTIResult(MBTIResult result) {
        System.out.println("\n=== MBTI测试结果 ===");
        System.out.println("人格类型: " + result.getPersonalityType());
        System.out.println("总分: " + result.getTotalScore());
        System.out.println("测试用时: " + result.getTimeSpent() + "秒");
        System.out.println("完成时间: " + result.getCompletedAt());

        System.out.println("\n--- 维度得分 --- ");
        Map<MBTIDimension, Integer> scores = result.getDimensionScores();
        for (Map.Entry<MBTIDimension, Integer> entry : scores.entrySet()) {
            System.out.println(entry.getKey().getChineseName() + " (" + entry.getKey().getCode() + "): " + entry.getValue());
        }

        System.out.println("\n--- 维度百分比 --- ");
        Map<MBTIDimension, java.math.BigDecimal> percentages = result.getDimensionPercentages();
        for (Map.Entry<MBTIDimension, java.math.BigDecimal> entry : percentages.entrySet()) {
            if (entry.getKey().getCode().matches("[ES][TF][JP]")) { // 只显示E,S,T,J维度的百分比
                System.out.println(entry.getKey().getChineseName() + " (" + entry.getKey().getCode() + "): " + entry.getValue() + "%");
            }
        }

        System.out.println("\n--- 性格描述 --- ");
        System.out.println(result.getPersonalityDescription());

        System.out.println("\n--- 优势 --- ");
        System.out.println(result.getStrengths());

        System.out.println("\n--- 需要改进的地方 --- ");
        System.out.println(result.getWeaknesses());

        System.out.println("\n--- 职业建议 --- ");
        System.out.println(result.getCareerSuggestions());

        System.out.println("\n--- 发展建议 --- ");
        System.out.println(result.getRecommendations());
    }

    private static void demonstrateDimensionFeatures() {
        System.out.println("\n=== MBTI维度功能展示 ===");

        // 展示维度基本信息
        System.out.println("\n--- 维度基本信息 --- ");
        for (MBTIDimension dimension : MBTIDimension.values()) {
            if (dimension.getCode().matches("[ES][TF][JP]")) { // 只显示主要维度
                System.out.println(dimension.getCode() + " - " + dimension.getChineseName() + ": " + dimension.getDescription());
            }
        }

        // 展示对立维度关系
        System.out.println("\n--- 对立维度关系 --- ");
        MBTIDimension extraversion = MBTIDimension.EXTRAVERSION;
        MBTIDimension introversion = extraversion.getOpposite();
        System.out.println(extraversion.getChineseName() + " ↔ " + introversion.getChineseName());

        MBTIDimension thinking = MBTIDimension.THINKING;
        MBTIDimension feeling = thinking.getOpposite();
        System.out.println(thinking.getChineseName() + " ↔ " + feeling.getChineseName());

        // 展示维度代码转换
        System.out.println("\n--- 维度代码转换 --- ");
        try {
            MBTIDimension dimension = MBTIDimension.fromCode("N");
            System.out.println("代码'N'对应维度: " + dimension.getChineseName() + " (" + dimension.getEnglishName() + ")");
        } catch (IllegalArgumentException e) {
            System.out.println("无效的维度代码");
        }

        System.out.println("\n=== 示例结束 ===");
    }
}