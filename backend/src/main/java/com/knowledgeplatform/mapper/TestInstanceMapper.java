package com.knowledgeplatform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.knowledgeplatform.entity.TestInstance;
import com.knowledgeplatform.entity.Test;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 测试实例表Mapper接口
 * </p>
 *
 * @author knowledgeplatform
 * @since 2026-04-21
 */
public interface TestInstanceMapper extends BaseMapper<TestInstance> {

    /**
     * 根据用户ID查询测试实例列表
     *
     * @param userId 用户ID
     * @return 测试实例列表
     */
    @Select("SELECT * FROM test_instances WHERE user_id = #{userId} ORDER BY created_at DESC")
    List<TestInstance> selectByUserId(@Param("userId") String userId);

    /**
     * 根据测试ID查询测试实例列表
     *
     * @param testId 测试ID
     * @return 测试实例列表
     */
    @Select("SELECT * FROM test_instances WHERE test_id = #{testId} ORDER BY created_at DESC")
    List<TestInstance> selectByTestId(@Param("testId") Long testId);

    /**
     * 根据状态查询测试实例列表
     *
     * @param status 实例状态
     * @return 测试实例列表
     */
    @Select("SELECT * FROM test_instances WHERE status = #{status} ORDER BY created_at DESC")
    List<TestInstance> selectByStatus(@Param("status") TestInstance.InstanceStatus status);

    /**
     * 查询测试实例及其关联的测试信息
     *
     * @param instanceId 实例ID
     * @return 测试实例对象，包含测试信息
     */
    @Select("SELECT ti.*, t.name as test_name, t.description as test_description, t.type as test_type, t.duration as test_duration, t.pass_score as test_pass_score " +
            "FROM test_instances ti " +
            "INNER JOIN tests t ON ti.test_id = t.id " +
            "WHERE ti.id = #{instanceId}")
    TestInstance selectTestInstanceWithTest(@Param("instanceId") Long instanceId);

    /**
     * 查询进行中的测试实例（超时检查）
     *
     * @param currentTime 当前时间
     * @return 测试实例列表
     */
    @Select("SELECT ti.*, t.duration as test_duration " +
            "FROM test_instances ti " +
            "INNER JOIN tests t ON ti.test_id = t.id " +
            "WHERE ti.status = 'IN_PROGRESS' AND DATE_ADD(ti.start_time, INTERVAL t.duration MINUTE) < #{currentTime}")
    List<TestInstance> selectExpiredInstances(@Param("currentTime") LocalDateTime currentTime);

    /**
     * 更新实例状态为已完成
     *
     * @param instanceId 实例ID
     * @param endTime 结束时间
     * @return 影响行数
     */
    @Update("UPDATE test_instances SET status = 'COMPLETED', end_time = #{endTime}, updated_at = NOW() WHERE id = #{instanceId}")
    int updateInstanceToCompleted(@Param("instanceId") Long instanceId, @Param("endTime") LocalDateTime endTime);

    /**
     * 标记实例为已使用（防止重复提交）
     *
     * @param instanceId 实例ID
     * @return 影响行数
     */
    @Update("UPDATE test_instances SET status = 'COMPLETED', updated_at = NOW() WHERE id = #{instanceId} AND status = 'IN_PROGRESS'")
    int markInstanceAsUsed(@Param("instanceId") Long instanceId);

    /**
     * 更新当前题目序号
     *
     * @param instanceId 实例ID
     * @param currentQuestion 当前题目序号
     * @return 影响行数
     */
    @Update("UPDATE test_instances SET current_question = #{currentQuestion}, updated_at = NOW() WHERE id = #{instanceId}")
    int updateCurrentQuestion(@Param("instanceId") Long instanceId, @Param("currentQuestion") Integer currentQuestion);

    /**
     * 更新已用时间
     *
     * @param instanceId 实例ID
     * @param timeSpent 已用时间（秒）
     * @return 影响行数
     */
    @Update("UPDATE test_instances SET time_spent = #{timeSpent}, updated_at = NOW() WHERE id = #{instanceId}")
    int updateTimeSpent(@Param("instanceId") Long instanceId, @Param("timeSpent") Integer timeSpent);

    /**
     * 根据IP地址和时间范围查询实例数量（防刷限制）
     *
     * @param ipAddress IP地址
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 实例数量
     */
    @Select("SELECT COUNT(*) FROM test_instances WHERE ip_address = #{ipAddress} AND created_at BETWEEN #{startTime} AND #{endTime}")
    int countByIpAndTimeRange(@Param("ipAddress") String ipAddress, @Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    /**
     * 查询用户的最新测试实例
     *
     * @param userId 用户ID
     * @param testId 测试ID
     * @return 测试实例
     */
    @Select("SELECT * FROM test_instances WHERE user_id = #{userId} AND test_id = #{testId} ORDER BY created_at DESC LIMIT 1")
    TestInstance selectLatestByUserAndTest(@Param("userId") String userId, @Param("testId") Long testId);

    /**
     * 统计测试参与情况
     *
     * @param testId 测试ID
     * @return 统计信息
     */
    @Select("SELECT " +
            "COUNT(*) as total_instances, " +
            "COUNT(CASE WHEN status = 'COMPLETED' THEN 1 END) as completed_count, " +
            "COUNT(CASE WHEN status = 'IN_PROGRESS' THEN 1 END) as in_progress_count, " +
            "COUNT(CASE WHEN status = 'EXPIRED' THEN 1 END) as expired_count, " +
            "AVG(time_spent) as avg_time_spent " +
            "FROM test_instances WHERE test_id = #{testId}")
    java.util.Map<String, Object> selectTestStatistics(@Param("testId") Long testId);
}