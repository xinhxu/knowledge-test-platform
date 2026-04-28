package com.knowledgeplatform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.knowledgeplatform.entity.Result;
import com.knowledgeplatform.entity.Test;
import com.knowledgeplatform.entity.TestInstance;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.apache.ibatis.annotations.Insert;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 测试结果表Mapper接口
 * </p>
 *
 * @author knowledgeplatform
 * @since 2026-04-21
 */
public interface ResultMapper extends BaseMapper<Result> {

    /**
     * 根据用户ID查询测试结果列表
     *
     * @param userId 用户ID
     * @return 测试结果列表
     */
    @Select("SELECT * FROM results WHERE user_id = #{userId} ORDER BY completed_at DESC")
    List<Result> selectByUserId(@Param("userId") String userId);

    /**
     * 根据测试ID查询测试结果列表
     *
     * @param testId 测试ID
     * @return 测试结果列表
     */
    @Select("SELECT * FROM results WHERE test_id = #{testId} ORDER BY completed_at DESC")
    List<Result> selectByTestId(@Param("testId") Long testId);

    /**
     * 根据测试实例ID查询测试结果
     *
     * @param testInstanceId 测试实例ID
     * @return 测试结果
     */
    @Select("SELECT * FROM results WHERE test_instance_id = #{testInstanceId}")
    Result selectByTestInstanceId(@Param("testInstanceId") Long testInstanceId);

    /**
     * 查询测试结果及其关联信息
     *
     * @param resultId 结果ID
     * @return 测试结果对象，包含关联信息
     */
    @Select("SELECT r.*, t.name as test_name, t.description as test_description, t.type as test_type, " +
            "ti.user_name, ti.user_email, ti.start_time, ti.end_time, ti.time_spent as instance_time_spent " +
            "FROM results r " +
            "INNER JOIN tests t ON r.test_id = t.id " +
            "INNER JOIN test_instances ti ON r.test_instance_id = ti.id " +
            "WHERE r.id = #{resultId}")
    Result selectResultWithDetails(@Param("resultId") Long resultId);

    /**
     * 根据MBTI类型查询测试结果
     *
     * @param mbtiType MBTI类型
     * @return 测试结果列表
     */
    @Select("SELECT * FROM results WHERE mbti_type = #{mbtiType} ORDER BY completed_at DESC")
    List<Result> selectByMbtiType(@Param("mbtiType") String mbtiType);

    /**
     * 根据分数范围查询测试结果
     *
     * @param testId 测试ID
     * @param minScore 最低分数
     * @param maxScore 最高分数
     * @return 测试结果列表
     */
    @Select("SELECT * FROM results WHERE test_id = #{testId} AND total_score >= #{minScore} AND total_score <= #{maxScore} ORDER BY total_score DESC")
    List<Result> selectByScoreRange(@Param("testId") Long testId, @Param("minScore") Integer minScore, @Param("maxScore") Integer maxScore);

    /**
     * 查询测试的统计信息
     *
     * @param testId 测试ID
     * @return 统计信息
     */
    @Select("SELECT " +
            "COUNT(*) as total_results, " +
            "AVG(total_score) as avg_score, " +
            "MIN(total_score) as min_score, " +
            "MAX(total_score) as max_score, " +
            "AVG(percentage) as avg_percentage, " +
            "COUNT(CASE WHEN total_score >= t.pass_score THEN 1 END) as pass_count, " +
            "COUNT(CASE WHEN total_score < t.pass_score THEN 1 END) as fail_count " +
            "FROM results r " +
            "INNER JOIN tests t ON r.test_id = t.id " +
            "WHERE r.test_id = #{testId}")
    Map<String, Object> selectTestResultStatistics(@Param("testId") Long testId);

    /**
     * 查询MBTI类型分布
     *
     * @param testId 测试ID
     * @return MBTI类型分布统计
     */
    @Select("SELECT mbti_type, COUNT(*) as count, AVG(total_score) as avg_score FROM results WHERE test_id = #{testId} AND mbti_type IS NOT NULL GROUP BY mbti_type ORDER BY count DESC")
    List<Map<String, Object>> selectMbtiDistribution(@Param("testId") Long testId);

    /**
     * 更新测试结果的报告URL
     *
     * @param resultId 结果ID
     * @param reportUrl 报告URL
     * @return 影响行数
     */
    @Update("UPDATE results SET report_url = #{reportUrl}, updated_at = NOW() WHERE id = #{resultId}")
    int updateReportUrl(@Param("resultId") Long resultId, @Param("reportUrl") String reportUrl);

    /**
     * 生成分享码
     *
     * @param resultId 结果ID
     * @param shareCode 分享码
     * @return 影响行数
     */
    @Update("UPDATE results SET share_code = #{shareCode}, updated_at = NOW() WHERE id = #{resultId}")
    int generateShareCode(@Param("resultId") Long resultId, @Param("shareCode") String shareCode);

    /**
     * 根据分享码查询测试结果
     *
     * @param shareCode 分享码
     * @return 测试结果
     */
    @Select("SELECT r.*, t.name as test_name, t.description as test_description FROM results r INNER JOIN tests t ON r.test_id = t.id WHERE r.share_code = #{shareCode}")
    Result selectByShareCode(@Param("shareCode") String shareCode);

    /**
     * 批量更新结果状态
     *
     * @param resultIds 结果ID列表
     * @param status 状态
     * @return 影响行数
     */
    @Update("<script>" +
            "UPDATE results SET status = #{status}, updated_at = NOW() WHERE id IN " +
            "<foreach item='item' index='index' collection='resultIds' open='(' separator=',' close=')'>" +
            "#{item}" +
            "</foreach>" +
            "</script>")
    int batchUpdateResultStatus(@Param("resultIds") List<Long> resultIds, @Param("status") String status);

    /**
     * 查询最近完成的测试结果
     *
     * @param hours 小时数
     * @return 测试结果列表
     */
    @Select("SELECT r.*, t.name as test_name FROM results r INNER JOIN tests t ON r.test_id = t.id WHERE r.completed_at >= DATE_SUB(NOW(), INTERVAL #{hours} HOUR) ORDER BY r.completed_at DESC")
    List<Result> selectRecentResults(@Param("hours") Integer hours);

    /**
     * 计算用户测试历史
     *
     * @param userId 用户ID
     * @return 测试历史统计
     */
    @Select("SELECT " +
            "COUNT(*) as total_tests, " +
            "COUNT(DISTINCT test_id) as unique_tests, " +
            "AVG(total_score) as avg_score, " +
            "MAX(total_score) as best_score, " +
            "COUNT(CASE WHEN mbti_type IS NOT NULL THEN 1 END) as mbti_tests, " +
            "GROUP_CONCAT(DISTINCT mbti_type) as mbti_types " +
            "FROM results WHERE user_id = #{userId}")
    Map<String, Object> selectUserTestHistory(@Param("userId") String userId);
}