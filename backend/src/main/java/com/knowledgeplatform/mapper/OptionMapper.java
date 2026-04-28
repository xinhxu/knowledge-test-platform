package com.knowledgeplatform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.knowledgeplatform.entity.Option;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * <p>
 * 选项表Mapper接口
 * </p>
 *
 * @author knowledgeplatform
 * @since 2026-04-21
 */
public interface OptionMapper extends BaseMapper<Option> {

    /**
     * 根据题目ID查询选项列表
     *
     * @param questionId 题目ID
     * @return 选项列表
     */
    @Select("SELECT * FROM options WHERE question_id = #{questionId} ORDER BY sort_order ASC")
    List<Option> selectByQuestionId(@Param("questionId") Long questionId);

    /**
     * 根据题目ID列表批量查询选项
     *
     * @param questionIds 题目ID列表
     * @return 选项列表
     */
    @Select("<script>" +
            "SELECT * FROM options WHERE question_id IN " +
            "<foreach item='item' index='index' collection='questionIds' open='(' separator=',' close=')'>" +
            "#{item}" +
            "</foreach>" +
            " ORDER BY sort_order ASC" +
            "</script>")
    List<Option> selectByQuestionIds(@Param("questionIds") List<Long> questionIds);

    /**
     * 根据维度查询选项
     *
     * @param questionId 题目ID
     * @param dimension 维度
     * @return 选项列表
     */
    @Select("SELECT * FROM options WHERE question_id = #{questionId} AND dimension = #{dimension} ORDER BY sort_order ASC")
    List<Option> selectByQuestionIdAndDimension(@Param("questionId") Long questionId, @Param("dimension") String dimension);

    /**
     * 查询得分最高的选项
     *
     * @param questionId 题目ID
     * @return 选项对象
     */
    @Select("SELECT * FROM options WHERE question_id = #{questionId} ORDER BY score DESC, sort_order ASC LIMIT 1")
    Option selectHighestScoreOption(@Param("questionId") Long questionId);

    /**
     * 根据选项值查询选项
     *
     * @param questionId 题目ID
     * @param optionValue 选项值
     * @return 选项对象
     */
    @Select("SELECT * FROM options WHERE question_id = #{questionId} AND option_value = #{optionValue}")
    Option selectByQuestionIdAndValue(@Param("questionId") Long questionId, @Param("optionValue") String optionValue);

    /**
     * 查询MBTI选项分布
     *
     * @param questionId 题目ID
     * @return 各维度选项统计
     */
    @Select("SELECT dimension, COUNT(*) as count, SUM(score) as total_score FROM options WHERE question_id = #{questionId} AND dimension IS NOT NULL GROUP BY dimension")
    List<java.util.Map<String, Object>> selectMbtiOptionDistribution(@Param("questionId") Long questionId);

    /**
     * 批量更新选项排序
     *
     * @param optionSorts 选项ID和排序序号的映射
     * @return 影响行数
     */
    @Update("<script>" +
            "<foreach collection='optionSorts' index='optionId' item='sortOrder' separator=';'>" +
            "UPDATE options SET sort_order = #{sortOrder} WHERE id = #{optionId}" +
            "</foreach>" +
            "</script>")
    int batchUpdateSortOrder(@Param("optionSorts") java.util.Map<Long, Integer> optionSorts);

    /**
     * 根据得分范围查询选项
     *
     * @param questionId 题目ID
     * @param minScore 最小得分
     * @param maxScore 最大得分
     * @return 选项列表
     */
    @Select("SELECT * FROM options WHERE question_id = #{questionId} AND score >= #{minScore} AND score <= #{maxScore} ORDER BY score DESC, sort_order ASC")
    List<Option> selectByScoreRange(@Param("questionId") Long questionId, @Param("minScore") Integer minScore, @Param("maxScore") Integer maxScore);

    /**
     * 删除题目下的所有选项
     *
     * @param questionId 题目ID
     * @return 影响行数
     */
    @Update("DELETE FROM options WHERE question_id = #{questionId}")
    int deleteByQuestionId(@Param("questionId") Long questionId);
}