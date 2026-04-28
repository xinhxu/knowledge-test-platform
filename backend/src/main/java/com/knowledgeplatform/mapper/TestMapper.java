package com.knowledgeplatform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.knowledgeplatform.entity.Test;
import com.knowledgeplatform.entity.Question;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * <p>
 * 测试表Mapper接口
 * </p>
 *
 * @author knowledgeplatform
 * @since 2026-04-21
 */
public interface TestMapper extends BaseMapper<Test> {

    /**
     * 根据状态查询测试列表
     *
     * @param status 测试状态
     * @return 测试列表
     */
    @Select("SELECT * FROM tests WHERE status = #{status} ORDER BY created_at DESC")
    List<Test> selectByStatus(@Param("status") Test.TestStatus status);

    /**
     * 根据类型查询测试列表
     *
     * @param type 测试类型
     * @return 测试列表
     */
    @Select("SELECT * FROM tests WHERE type = #{type} AND status = 'PUBLISHED' ORDER BY created_at DESC")
    List<Test> selectByType(@Param("type") Test.TestType type);

    /**
     * 查询测试及其所有题目
     *
     * @param testId 测试ID
     * @return 测试对象，包含题目列表
     */
    @Select("SELECT t.*, q.id as question_id, q.question_text, q.question_type, q.dimension, q.direction, q.sort_order, q.is_required, q.status as question_status " +
            "FROM tests t " +
            "LEFT JOIN questions q ON t.id = q.test_id " +
            "WHERE t.id = #{testId} AND q.status = 'ACTIVE' " +
            "ORDER BY q.sort_order ASC")
    Test selectTestWithQuestions(@Param("testId") Long testId);

    /**
     * 查询测试及其统计信息
     *
     * @param testId 测试ID
     * @return 测试对象，包含统计信息
     */
    @Select("SELECT t.*, COUNT(q.id) as question_count, AVG(r.total_score) as avg_score, COUNT(r.id) as total_participants " +
            "FROM tests t " +
            "LEFT JOIN questions q ON t.id = q.test_id AND q.status = 'ACTIVE' " +
            "LEFT JOIN results r ON t.id = r.test_id " +
            "WHERE t.id = #{testId} " +
            "GROUP BY t.id")
    Test selectTestWithStatistics(@Param("testId") Long testId);

    /**
     * 更新测试状态
     *
     * @param testId 测试ID
     * @param status 新状态
     * @return 影响行数
     */
    @Update("UPDATE tests SET status = #{status}, updated_at = NOW() WHERE id = #{testId}")
    int updateTestStatus(@Param("testId") Long testId, @Param("status") Test.TestStatus status);

    /**
     * 更新测试题目数量
     *
     * @param testId 测试ID
     * @return 影响行数
     */
    @Update("UPDATE tests t SET question_count = (SELECT COUNT(*) FROM questions q WHERE q.test_id = t.id AND q.status = 'ACTIVE') WHERE t.id = #{testId}")
    int updateQuestionCount(@Param("testId") Long testId);

    /**
     * 根据用户ID查询已参与的测试
     *
     * @param userId 用户ID
     * @return 测试列表
     */
    @Select("SELECT DISTINCT t.* FROM tests t " +
            "INNER JOIN test_instances ti ON t.id = ti.test_id " +
            "WHERE ti.user_id = #{userId} AND ti.status = 'COMPLETED' " +
            "ORDER BY ti.created_at DESC")
    List<Test> selectTestsByUser(@Param("userId") String userId);
}