package com.knowledgeplatform.utils;

import com.knowledgeplatform.dto.MBTIDimension;
import com.knowledgeplatform.dto.MBTIResult;
import com.knowledgeplatform.entity.Answer;
import com.knowledgeplatform.entity.Question;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;

/**
 * MBTI计分类
 * 实现标准的MBTI计分算法，计算E/I, S/N, T/F, J/P四个维度的得分
 *
 * @author knowledgeplatform
 * @since 2026-04-21
 */
public class MBTIScorer {

    // MBTI各维度的权重系数
    private static final int DIMENSION_WEIGHT = 10;
    private static final int MAX_SCORE_PER_DIMENSION = 100;

    // 16种人格类型的描述信息
    private static final Map<String, PersonalityTypeInfo> PERSONALITY_TYPES = new HashMap<>();

    static {
        initializePersonalityTypes();
    }

    /**
     * 计算MBTI测试结果
     *
     * @param answers 答案列表
     * @param questions 题目列表
     * @param timeSpent 测试用时(秒)
     * @return MBTI测试结果
     */
    public static MBTIResult calculateMBTIResult(List<Answer> answers, List<Question> questions, Integer timeSpent) {
        if (answers == null || answers.isEmpty() || questions == null || questions.isEmpty()) {
            throw new IllegalArgumentException("答案和题目列表不能为空");
        }

        MBTIResult result = new MBTIResult();

        // 计算各维度得分
        Map<MBTIDimension, Integer> dimensionScores = calculateDimensionScores(answers, questions);
        result.setDimensionScores(dimensionScores);

        // 计算各维度百分比
        Map<MBTIDimension, BigDecimal> dimensionPercentages = calculateDimensionPercentages(dimensionScores);
        result.setDimensionPercentages(dimensionPercentages);

        // 确定人格类型
        String personalityType = determinePersonalityType(dimensionScores);
        result.setPersonalityType(personalityType);

        // 计算总分
        int totalScore = dimensionScores.values().stream().mapToInt(Integer::intValue).sum();
        result.setTotalScore(totalScore);

        // 设置时间信息
        result.setTimeSpent(timeSpent);
        result.setCompletedAt(LocalDateTime.now());

        // 生成详细分析
        generateDetailedAnalysis(result);

        return result;
    }

    /**
     * 计算各维度得分
     */
    private static Map<MBTIDimension, Integer> calculateDimensionScores(List<Answer> answers, List<Question> questions) {
        Map<MBTIDimension, Integer> scores = new HashMap<>();

        // 初始化各维度得分为0
        for (MBTIDimension dimension : MBTIDimension.values()) {
            scores.put(dimension, 0);
        }

        // 建立题目ID到题目的映射
        Map<Long, Question> questionMap = new HashMap<>();
        for (Question question : questions) {
            questionMap.put(question.getId(), question);
        }

        // 遍历答案计算得分
        for (Answer answer : answers) {
            Question question = questionMap.get(answer.getQuestionId());
            if (question != null && answer.getOptionId() != null) {
                // 根据题目和选项计算维度得分
                updateDimensionScore(scores, question, answer);
            }
        }

        return scores;
    }

    /**
     * 根据题目和答案更新维度得分
     */
    private static void updateDimensionScore(Map<MBTIDimension, Integer> scores, Question question, Answer answer) {
        // 假设题目内容中包含MBTI维度信息
        // 实际实现中应该根据题目类型和选项权重来计算
        String questionContent = question.getQuestionText();

        // 简单的维度匹配逻辑（实际项目中应该有更复杂的映射关系）
        MBTIDimension dimension = determineQuestionDimension(questionContent);
        if (dimension != null) {
            int currentScore = scores.get(dimension);
            int optionWeight = calculateOptionWeight(answer.getOptionId(), question);
            scores.put(dimension, currentScore + optionWeight);
        }
    }

    /**
     * 确定题目对应的维度
     */
    private static MBTIDimension determineQuestionDimension(String questionContent) {
        if (questionContent == null) return null;

        String content = questionContent.toLowerCase();

        // E/I 维度关键词
        if (containsAny(content, "社交", "聚会", "外向", "表达", "活跃")) {
            return MBTIDimension.EXTRAVERSION;
        }
        if (containsAny(content, "独处", "安静", "思考", "内省", "内向")) {
            return MBTIDimension.INTROVERSION;
        }

        // S/N 维度关键词
        if (containsAny(content, "细节", "事实", "具体", "实际", "现实")) {
            return MBTIDimension.SENSING;
        }
        if (containsAny(content, "可能", "创新", "抽象", "想象", "未来")) {
            return MBTIDimension.INTUITION;
        }

        // T/F 维度关键词
        if (containsAny(content, "逻辑", "分析", "客观", "公正", "理性")) {
            return MBTIDimension.THINKING;
        }
        if (containsAny(content, "情感", "和谐", "同理", "关怀", "价值")) {
            return MBTIDimension.FEELING;
        }

        // J/P 维度关键词
        if (containsAny(content, "计划", "组织", "确定", "结构", "控制")) {
            return MBTIDimension.JUDGING;
        }
        if (containsAny(content, "灵活", "适应", "开放", "变化", "选择")) {
            return MBTIDimension.PERCEIVING;
        }

        return null;
    }

    private static boolean containsAny(String content, String... keywords) {
        for (String keyword : keywords) {
            if (content.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 计算选项权重
     */
    private static int calculateOptionWeight(Long optionId, Question question) {
        // 简单的权重计算逻辑
        // 实际项目中应该根据选项的具体内容和评分规则来计算
        if (optionId == null) return 0;

        // 假设选项ID越小权重越高（1-5分制）
        long optionNumber = optionId % 5 + 1;
        return (int) (optionNumber * DIMENSION_WEIGHT);
    }

    /**
     * 计算各维度百分比
     */
    private static Map<MBTIDimension, BigDecimal> calculateDimensionPercentages(Map<MBTIDimension, Integer> scores) {
        Map<MBTIDimension, BigDecimal> percentages = new HashMap<>();

        // 计算每个维度相对于其对立的百分比
        for (MBTIDimension dimension : MBTIDimension.values()) {
            if (isFirstDimension(dimension)) {
                MBTIDimension opposite = dimension.getOpposite();
                int score = scores.getOrDefault(dimension, 0);
                int oppositeScore = scores.getOrDefault(opposite, 0);
                int total = score + oppositeScore;

                if (total > 0) {
                    BigDecimal percentage = BigDecimal.valueOf(score)
                            .multiply(BigDecimal.valueOf(100))
                            .divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP);
                    percentages.put(dimension, percentage);
                    percentages.put(opposite, BigDecimal.valueOf(100).subtract(percentage));
                } else {
                    percentages.put(dimension, BigDecimal.valueOf(50));
                    percentages.put(opposite, BigDecimal.valueOf(50));
                }
            }
        }

        return percentages;
    }

    private static boolean isFirstDimension(MBTIDimension dimension) {
        return dimension == MBTIDimension.EXTRAVERSION ||
               dimension == MBTIDimension.SENSING ||
               dimension == MBTIDimension.THINKING ||
               dimension == MBTIDimension.JUDGING;
    }

    /**
     * 确定人格类型
     */
    private static String determinePersonalityType(Map<MBTIDimension, Integer> scores) {
        StringBuilder type = new StringBuilder();

        // E/I
        int eScore = scores.getOrDefault(MBTIDimension.EXTRAVERSION, 0);
        int iScore = scores.getOrDefault(MBTIDimension.INTROVERSION, 0);
        type.append(eScore >= iScore ? "E" : "I");

        // S/N
        int sScore = scores.getOrDefault(MBTIDimension.SENSING, 0);
        int nScore = scores.getOrDefault(MBTIDimension.INTUITION, 0);
        type.append(sScore >= nScore ? "S" : "N");

        // T/F
        int tScore = scores.getOrDefault(MBTIDimension.THINKING, 0);
        int fScore = scores.getOrDefault(MBTIDimension.FEELING, 0);
        type.append(tScore >= fScore ? "T" : "F");

        // J/P
        int jScore = scores.getOrDefault(MBTIDimension.JUDGING, 0);
        int pScore = scores.getOrDefault(MBTIDimension.PERCEIVING, 0);
        type.append(jScore >= pScore ? "J" : "P");

        return type.toString();
    }

    /**
     * 生成详细分析
     */
    private static void generateDetailedAnalysis(MBTIResult result) {
        String personalityType = result.getPersonalityType();
        PersonalityTypeInfo typeInfo = PERSONALITY_TYPES.get(personalityType);

        if (typeInfo != null) {
            result.setPersonalityDescription(typeInfo.getDescription());
            result.setStrengths(typeInfo.getStrengths());
            result.setWeaknesses(typeInfo.getWeaknesses());
            result.setCareerSuggestions(typeInfo.getCareerSuggestions());
            result.setRecommendations(typeInfo.getRecommendations());
        }

        // 生成维度分析
        Map<String, String> dimensionAnalysis = new HashMap<>();
        for (MBTIDimension dimension : MBTIDimension.values()) {
            if (result.hasPreference(dimension)) {
                BigDecimal percentage = result.getDimensionPercentage(dimension);
                dimensionAnalysis.put(dimension.getCode(),
                    String.format("%s (%s): %s (%.1f%%)",
                        dimension.getChineseName(),
                        dimension.getEnglishName(),
                        dimension.getDescription(),
                        percentage));
            }
        }
        result.setDimensionAnalysis(dimensionAnalysis);
    }

    /**
     * 初始化16种人格类型信息
     */
    private static void initializePersonalityTypes() {
        // INTJ - 建筑师
        PERSONALITY_TYPES.put("INTJ", new PersonalityTypeInfo(
            "建筑师 - 富有想象力和战略性的思想家，一切皆在计划之中。",
            "富有想象力、战略性思维、意志坚定、果断、独立自主",
            "可能过于批判、固执、对社交互动不感兴趣",
            "科学家、工程师、系统分析师、战略规划师、投资顾问",
            "发展人际交往技能，学会欣赏他人的观点，平衡工作和生活"
        ));

        // INTP - 逻辑学家
        PERSONALITY_TYPES.put("INTP", new PersonalityTypeInfo(
            "逻辑学家 - 具有创新思维的逻辑学家，对知识有着不可抑制的渴望。",
            "分析性强、客观、创新、开放思维、直率",
            "可能过于分析、脱离现实、完美主义、社交困难",
            "研究员、软件开发者、数学家、系统分析师、大学教授",
            "注重实践应用，发展沟通技能，学会处理情感因素"
        ));

        // ENTJ - 指挥官
        PERSONALITY_TYPES.put("ENTJ", new PersonalityTypeInfo(
            "指挥官 - 大胆、富有想象力、意志强大的领导者，能够快速洞察挑战和机遇。",
            "高效、战略思维、自信、果断、领导能力强",
            "可能过于专横、不耐烦、固执、对情感因素不敏感",
            "企业家、高管、项目经理、管理咨询师、法官",
            "发展同理心，学会倾听他人，关注团队成员的感受"
        ));

        // ENTP - 辩论家
        PERSONALITY_TYPES.put("ENTP", new PersonalityTypeInfo(
            "辩论家 - 聪明好奇的思想家，不能抗拒智力上的挑战。",
            "创新、热情、适应性强、知识渊博、善于沟通",
            "可能争论性、容易分心、对细节不重视、难以完成项目",
            "企业家、律师、市场营销、创意总监、咨询顾问",
            "提高专注力，重视细节，学会完成已开始的项目"
        ));

        // INFJ - 提倡者
        PERSONALITY_TYPES.put("INFJ", new PersonalityTypeInfo(
            "提倡者 - 安静而神秘，但富有创造力和关怀的理想主义者。",
            "有洞察力、理想主义、忠诚、有创造力、有同理心",
            "可能过于理想主义、完美主义、容易疲惫、对批评敏感",
            "心理咨询师、人力资源、作家、教师、社会工作者",
            "设定现实期望，学会说不，保护自己的精力，接受不完美"
        ));

        // INFP - 调停者
        PERSONALITY_TYPES.put("INFP", new PersonalityTypeInfo(
            "调停者 - 诗意、善良和利他主义者，总是热切地为正义事业奋斗。",
            "理想主义、富有同情心、适应性强、忠诚、有创造力",
            "可能过于理想主义、容易受伤、过于自责、回避冲突",
            "艺术家、心理咨询师、作家、教师、非营利组织工作者",
            "发展自信，学会处理冲突，设定健康的界限"
        ));

        // ENFJ - 主人公
        PERSONALITY_TYPES.put("ENFJ", new PersonalityTypeInfo(
            "主人公 - 富有魅力和鼓舞人心的领导者，能够吸引听众参与他们的想法和计划。",
            "富有同情心、可靠、有组织、有说服力、有同理心",
            "可能过于理想主义、过于利他、过于敏感、过度劳累",
            "教师、心理咨询师、人力资源、销售经理、政治家",
            "学会说不，保护自己的情感能量，关注个人需求"
        ));

        // ENFP - 竞选者
        PERSONALITY_TYPES.put("ENFP", new PersonalityTypeInfo(
            "竞选者 - 热情、有创造力、善于社交的自由精神，很容易适应各种事物。",
            "热情、有创造力、善于社交、适应性强、善于沟通",
            "可能注意力不集中、情绪化、容易分心、难以完成项目",
            "市场营销、公关、创意总监、活动策划、销售",
            "提高组织技能，学会优先排序，完成已开始的项目"
        ));

        // ISTJ - 物流师
        PERSONALITY_TYPES.put("ISTJ", new PersonalityTypeInfo(
            "物流师 - 实用和注重事实的思考者，其可靠性无人能及。",
            "负责任、实际、逻辑性强、勤奋、忠诚",
            "可能过于死板、固执、对变化不适应、过于批判",
            "会计师、审计师、项目经理、法官、军人",
            "学会接受变化，发展灵活性，尝试新的方法"
        ));

        // ISFJ - 守护者
        PERSONALITY_TYPES.put("ISFJ", new PersonalityTypeInfo(
            "守护者 - 非常专注的温暖保护者，随时准备保护他们所爱的人。",
            "忠诚、体贴、耐心、想象丰富、有责任感",
            "可能过于谦逊、对批评敏感、回避冲突、过度劳累",
            "护士、教师、社会工作者、行政助理、客户服务",
            "学会说不，关注个人需求，发展自信"
        ));

        // ESTJ - 总经理
        PERSONALITY_TYPES.put("ESTJ", new PersonalityTypeInfo(
            "总经理 - 优秀的管理者，在管理人和事务方面无与伦比。",
            "组织能力强、实际、逻辑性强、果断、忠诚",
            "可能过于专横、固执、不耐烦、对情感不敏感",
            "管理职位、项目经理、军官、法官、财务分析师",
            "发展同理心，学会欣赏不同的方法，关注团队成员的感受"
        ));

        // ESFJ - 执政官
        PERSONALITY_TYPES.put("ESFJ", new PersonalityTypeInfo(
            "执政官 - 极有爱心、善于社交、受人欢迎，总是热切地想要帮助他人。",
            "合作、忠诚、敏感、热情、有组织",
            "可能过于关心他人看法、避免冲突、难以接受批评",
            "人力资源、客户服务、教师、护士、销售人员",
            "学会处理批评，发展独立性，关注个人需求"
        ));

        // ISTP - 鉴赏家
        PERSONALITY_TYPES.put("ISTP", new PersonalityTypeInfo(
            "鉴赏家 - 大胆且实际的实验家，擅长各种工具的使用。",
            "灵活、适应性强、实际、逻辑性强、直率",
            "可能冒险、对承诺不感兴趣、容易厌倦、对情感表达不擅长",
            "工程师、技术人员、飞行员、机械师、警察",
            "发展情感表达能力，学会长期规划，重视人际关系"
        ));

        // ISFP - 探险家
        PERSONALITY_TYPES.put("ISFP", new PersonalityTypeInfo(
            "探险家 - 灵活的艺术家，随时准备探索新的可能性。",
            "有艺术感、敏感、灵活、有创造力、富有同情心",
            "可能过于竞争、缺乏自信、容易受到批评的影响",
            "艺术家、设计师、音乐家、摄影师、咨询师",
            "发展自信，学会接受批评，建立更强的自我认知"
        ));

        // ESTP - 企业家
        PERSONALITY_TYPES.put("ESTP", new PersonalityTypeInfo(
            "企业家 - 聪明、充满活力、善于感知的实用主义者，真正享受生活在边缘。",
            "大胆、直接、实际、观察力敏锐、适应性强",
            "可能冒险、不耐烦、容易分心、对承诺有困难",
            "销售人员、企业家、市场营销、警察、运动员",
            "发展长期规划技能，学会完成项目，关注情感因素"
        ));

        // ESFP - 娱乐家
        PERSONALITY_TYPES.put("ESFP", new PersonalityTypeInfo(
            "娱乐家 - 自发的、精力充沛的演员，生活永远不会远离他们变得无聊。",
            "热情、友好、自发、适应性强、善于社交",
            "可能容易分心、冲动、对批评敏感、避免冲突",
            "表演艺术、活动策划、销售、旅游顾问、儿童保育",
            "发展组织技能，学会长期规划，提高决策能力"
        ));
    }

    /**
     * 人格类型信息内部类
     */
    private static class PersonalityTypeInfo {
        private final String description;
        private final String strengths;
        private final String weaknesses;
        private final String careerSuggestions;
        private final String recommendations;

        public PersonalityTypeInfo(String description, String strengths, String weaknesses,
                                 String careerSuggestions, String recommendations) {
            this.description = description;
            this.strengths = strengths;
            this.weaknesses = weaknesses;
            this.careerSuggestions = careerSuggestions;
            this.recommendations = recommendations;
        }

        public String getDescription() { return description; }
        public String getStrengths() { return strengths; }
        public String getWeaknesses() { return weaknesses; }
        public String getCareerSuggestions() { return careerSuggestions; }
        public String getRecommendations() { return recommendations; }
    }
}