package com.knowledgeplatform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.knowledgeplatform.entity.Question;
import com.knowledgeplatform.entity.Option;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * <p>
 * 题目表Mapper接口
 * </p>
 *
 * @author knowledgeplatform
 * @since 2026-04-21
 */
public interface QuestionMapper extends BaseMapper<Question> {

    /**
     * 根据测试ID查询题目列表
     *
     * @param testId 测试ID
     * @return 题目列表
     */
    @Select("SELECT * FROM questions WHERE test_id = #{testId} AND status = 'ACTIVE' ORDER BY sort_order ASC")
    List<Question> selectByTestId(@Param("testId") Long testId);

    /**
     * 根据测试ID和维度查询题目
     *
     * @param testId 测试ID
     * @param dimension 维度
     * @return 题目列表
     */
    @Select("SELECT * FROM questions WHERE test_id = #{testId} AND dimension = #{dimension} AND status = 'ACTIVE' ORDER BY sort_order ASC")
    List<Question> selectByTestIdAndDimension(@Param("testId") Long testId, @Param("dimension") String dimension);

    /**
     * 查询题目及其所有选项
     *
     * @param questionId 题目ID
     * @return 题目对象，包含选项列表
     */
    @Select("SELECT q.*, o.id as option_id, o.option_text, o.option_value, o.score, o.dimension as option_dimension, o.sort_order " +
            "FROM questions q " +
            "LEFT JOIN options o ON q.id = o.question_id " +
            "WHERE q.id = #{questionId} " +
            "ORDER BY o.sort_order ASC")
    Question selectQuestionWithOptions(@Param("questionId") Long questionId);

    /**
     * 根据测试ID查询题目及其选项
     *
     * @param testId 测试ID
     * @return 题目列表，每个题目包含选项
     */
    @Select("<script>" +
            "SELECT DISTINCT q.*, o.id as option_id, o.option_text, o.option_value, o.score, o.dimension as option_dimension, o.sort_order " +
            "FROM questions q " +
            "LEFT JOIN options o ON q.id = o.question_id " +
            "WHERE q.test_id = #{testId} AND q.status = 'ACTIVE' " +
            "ORDER BY q.sort_order ASC, o.sort_order ASC" +
            "</script>")
    List<Question> selectQuestionsWithOptionsByTestId(@Param("testId") Long testId);

    /**
     * 查询题目的正确答案（用于知识测试）
     *
     * @param questionId 题目ID
     * @return 正确选项ID列表
     */
    @Select("SELECT o.id FROM options o " +
            "INNER JOIN questions q ON o.question_id = q.id " +
            "WHERE q.id = #{questionId} AND o.score > 0 AND q.dimension IS NULL")
    List<Long> selectCorrectOptions(@Param("questionId") Long questionId);

    /**
     * 根据题目类型查询题目
     *
     * @param testId 测试ID
     * @param questionType 题目类型
     * @return 题目列表
     */
    @Select("SELECT * FROM questions WHERE test_id = #{testId} AND question_type = #{questionType} AND status = 'ACTIVE' ORDER BY sort_order ASC")
    List<Question> selectByTestIdAndType(@Param("testId") Long testId, @Param("questionType") Question.QuestionType questionType);

    /**
     * 批量更新题目状态
     *
     * @param questionIds 题目ID列表
     * @param status 新状态
     * @return 影响行数
     */
    @Update("<script>" +
            "UPDATE questions SET status = #{status}, updated_at = NOW() WHERE id IN " +
            "<foreach item='item' index='index' collection='questionIds' open='(' separator=',' close=')'>" +
            "#{item}" +
            "</foreach>" +
            "</script>")
    int batchUpdateQuestionStatus(@Param("questionIds") List<Long> questionIds, @Param("status") Question.QuestionType status);

    /**
     * 根据排序序号范围查询题目
     *
     * @param testId 测试ID
     * @param startOrder 起始序号
     * @param endOrder 结束序号
     * @return 题目列表
     */
    @Select("SELECT * FROM questions WHERE test_id = #{testId} AND sort_order >= #{startOrder} AND sort_order <= #{endOrder} AND status = 'ACTIVE' ORDER BY sort_order ASC")
    List<Question> selectBySortOrderRange(@Param("testId") Long testId, @Param("startOrder") Integer startOrder, @Param("endOrder") Integer endOrder);
}