package com.knowledgeplatform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.knowledgeplatform.entity.Answer;
import com.knowledgeplatform.entity.Question;
import com.knowledgeplatform.entity.Option;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Update;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 答题记录表Mapper接口
 * </p>
 *
 * @author knowledgeplatform
 * @since 2026-04-21
 */
public interface AnswerMapper extends BaseMapper<Answer> {

    /**
     * 根据测试实例ID查询答题记录
     *
     * @param testInstanceId 测试实例ID
     * @return 答题记录列表
     */
    @Select("SELECT * FROM answers WHERE test_instance_id = #{testInstanceId} ORDER BY created_at ASC")
    List<Answer> selectByTestInstanceId(@Param("testInstanceId") Long testInstanceId);

    /**
     * 根据测试实例ID和题目ID查询答题记录
     *
     * @param testInstanceId 测试实例ID
     * @param questionId 题目ID
     * @return 答题记录
     */
    @Select("SELECT * FROM answers WHERE test_instance_id = #{testInstanceId} AND question_id = #{questionId}")
    Answer selectByInstanceIdAndQuestionId(@Param("testInstanceId") Long testInstanceId, @Param("questionId") Long questionId);

    /**
     * 查询答题记录及其关联的题目和选项信息
     *
     * @param testInstanceId 测试实例ID
     * @return 答题记录列表，包含题目和选项信息
     */
    @Select("SELECT a.*, q.question_text, q.question_type, q.dimension as question_dimension, q.direction, " +
            "o.option_text, o.option_value, o.score as option_score, o.dimension as option_dimension " +
            "FROM answers a " +
            "LEFT JOIN questions q ON a.question_id = q.id " +
            "LEFT JOIN options o ON a.option_id = o.id " +
            "WHERE a.test_instance_id = #{testInstanceId} " +
            "ORDER BY a.created_at ASC")
    List<Answer> selectAnswersWithDetails(@Param("testInstanceId") Long testInstanceId);

    /**
     * 统计测试实例的答题情况
     *
     * @param testInstanceId 测试实例ID
     * @return 答题统计信息
     */
    @Select("SELECT " +
            "COUNT(*) as total_answers, " +
            "COUNT(CASE WHEN is_correct = true THEN 1 END) as correct_count, " +
            "COUNT(CASE WHEN is_correct = false THEN 1 END) as incorrect_count, " +
            "SUM(score) as total_score, " +
            "AVG(score) as avg_score, " +
            "SUM(time_spent) as total_time_spent, " +
            "AVG(time_spent) as avg_time_spent " +
            "FROM answers WHERE test_instance_id = #{testInstanceId}")
    Map<String, Object> selectAnswerStatistics(@Param("testInstanceId") Long testInstanceId);

    /**
     * 计算MBTI维度得分
     *
     * @param testInstanceId 测试实例ID
     * @param dimension MBTI维度
     * @return 维度得分
     */
    @Select("SELECT COALESCE(SUM(o.score * q.direction), 0) as dimension_score " +
            "FROM answers a " +
            "INNER JOIN options o ON a.option_id = o.id " +
            "INNER JOIN questions q ON a.question_id = q.id " +
            "WHERE a.test_instance_id = #{testInstanceId} AND o.dimension = #{dimension}")
    Integer calculateMbtiDimensionScore(@Param("testInstanceId") Long testInstanceId, @Param("dimension") String dimension);

    /**
     * 获取所有MBTI维度得分
     *
     * @param testInstanceId 测试实例ID
     * @return 各维度得分映射
     */
    @Select("SELECT o.dimension, COALESCE(SUM(o.score * q.direction), 0) as score " +
            "FROM answers a " +
            "INNER JOIN options o ON a.option_id = o.id " +
            "INNER JOIN questions q ON a.question_id = q.id " +
            "WHERE a.test_instance_id = #{testInstanceId} AND o.dimension IS NOT NULL " +
            "GROUP BY o.dimension")
    List<Map<String, Object>> selectAllMbtiScores(@Param("testInstanceId") Long testInstanceId);

    /**
     * 批量保存答题记录
     *
     * @param answers 答题记录列表
     * @return 影响行数
     */
    @Insert("<script>" +
            "INSERT INTO answers (test_instance_id, question_id, option_id, answer_text, score, time_spent, is_correct, created_at) VALUES " +
            "<foreach collection='answers' item='answer' separator=','>" +
            "(#{answer.testInstanceId}, #{answer.questionId}, #{answer.optionId}, #{answer.answerText}, #{answer.score}, #{answer.timeSpent}, #{answer.isCorrect}, NOW())" +
            "</foreach>" +
            "</script>")
    int batchInsertAnswers(@Param("answers") List<Answer> answers);

    /**
     * 更新答题记录的正确性
     *
     * @param answerId 答题记录ID
     * @param isCorrect 是否正确
     * @return 影响行数
     */
    @Update("UPDATE answers SET is_correct = #{isCorrect}, updated_at = NOW() WHERE id = #{answerId}")
    int updateAnswerCorrectness(@Param("answerId") Long answerId, @Param("isCorrect") Boolean isCorrect);

    /**
     * 根据题目ID列表查询答题记录
     *
     * @param testInstanceId 测试实例ID
     * @param questionIds 题目ID列表
     * @return 答题记录列表
     */
    @Select("<script>" +
            "SELECT * FROM answers WHERE test_instance_id = #{testInstanceId} AND question_id IN " +
            "<foreach item='item' index='index' collection='questionIds' open='(' separator=',' close=')'>" +
            "#{item}" +
            "</foreach>" +
            " ORDER BY created_at ASC" +
            "</script>")
    List<Answer> selectByQuestionIds(@Param("testInstanceId") Long testInstanceId, @Param("questionIds") List<Long> questionIds);

    /**
     * 检查是否有重复答题
     *
     * @param testInstanceId 测试实例ID
     * @param questionId 题目ID
     * @return 是否存在记录
     */
    @Select("SELECT COUNT(*) FROM answers WHERE test_instance_id = #{testInstanceId} AND question_id = #{questionId}")
    int checkDuplicateAnswer(@Param("testInstanceId") Long testInstanceId, @Param("questionId") Long questionId);

    /**
     * 获取答题用时统计
     *
     * @param testInstanceId 测试实例ID
     * @return 用时统计信息
     */
    @Select("SELECT " +
            "question_id, " +
            "time_spent, " +
            "RANK() OVER (ORDER BY time_spent DESC) as time_rank " +
            "FROM answers WHERE test_instance_id = #{testInstanceId} ORDER BY question_id")
    List<Map<String, Object>> selectTimeStatistics(@Param("testInstanceId") Long testInstanceId);
}