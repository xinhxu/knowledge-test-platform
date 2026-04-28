package com.knowledgeplatform.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.knowledgeplatform.entity.Result;
import com.knowledgeplatform.service.ResultService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 测试结果控制器
 * </p>
 *
 * @author knowledgeplatform
 * @since 2026-04-21
 */
@RestController
@RequestMapping("/api/v1/results")
@Tag(name = "Test Results", description = "测试结果相关API")
public class ResultController {

    @Autowired
    private ResultService resultService;

    @Operation(summary = "获取结果详情", description = "根据结果ID获取测试结果详细信息")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "成功获取测试结果",
                    content = {@Content(mediaType = "application/json",
                    schema = @Schema(implementation = Result.class))}),
        @ApiResponse(responseCode = "404", description = "结果不存在",
                    content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<Result> getResultById(
            @Parameter(description = "结果ID", required = true)
            @PathVariable Long id) {
        Result result = resultService.getResultById(id);
        if (result != null) {
            return ResponseEntity.ok(result);
        }
        return ResponseEntity.notFound().build();
    }

    @Operation(summary = "获取测试实例结果", description = "根据测试实例ID获取测试结果")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "成功获取测试结果",
                    content = {@Content(mediaType = "application/json",
                    schema = @Schema(implementation = Result.class))}),
        @ApiResponse(responseCode = "404", description = "结果不存在",
                    content = @Content)
    })
    @GetMapping("/instance/{instanceId}")
    public ResponseEntity<Result> getResultByInstanceId(
            @Parameter(description = "测试实例ID", required = true)
            @PathVariable Long instanceId) {
        Result result = resultService.getResultByInstanceId(instanceId);
        if (result != null) {
            return ResponseEntity.ok(result);
        }
        return ResponseEntity.notFound().build();
    }

    @Operation(summary = "获取用户测试结果列表", description = "获取指定用户的所有测试结果")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "成功获取用户测试结果列表",
                    content = {@Content(mediaType = "application/json",
                    schema = @Schema(implementation = List.class))})
    })
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Result>> getUserResults(
            @Parameter(description = "用户ID", required = true)
            @PathVariable String userId) {
        List<Result> results = resultService.getResultsByUserId(userId);
        return ResponseEntity.ok(results);
    }

    @Operation(summary = "获取测试的所有结果", description = "获取指定测试的所有结果")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "成功获取测试结果列表",
                    content = {@Content(mediaType = "application/json",
                    schema = @Schema(implementation = List.class))})
    })
    @GetMapping("/test/{testId}")
    public ResponseEntity<List<Result>> getResultsByTestId(
            @Parameter(description = "测试ID", required = true)
            @PathVariable Long testId) {
        List<Result> results = resultService.getResultsByTestId(testId);
        return ResponseEntity.ok(results);
    }

    @Operation(summary = "分页查询测试结果", description = "分页查询测试结果列表")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "成功获取测试结果列表",
                    content = {@Content(mediaType = "application/json",
                    schema = @Schema(implementation = IPage.class))})
    })
    @GetMapping
    public ResponseEntity<IPage<Result>> getResults(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "用户ID") @RequestParam(required = false) String userId,
            @Parameter(description = "测试ID") @RequestParam(required = false) Long testId,
            @Parameter(description = "最小分数") @RequestParam(required = false) Integer minScore,
            @Parameter(description = "最大分数") @RequestParam(required = false) Integer maxScore) {

        Page<Result> pageRequest = new Page<>(page, size);
        IPage<Result> results = resultService.getResults(pageRequest, userId, testId, minScore, maxScore);
        return ResponseEntity.ok(results);
    }

    @Operation(summary = "获取测试结果统计", description = "获取指定测试的结果统计信息")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "成功获取测试结果统计",
                    content = {@Content(mediaType = "application/json",
                    schema = @Schema(implementation = Map.class))}),
        @ApiResponse(responseCode = "404", description = "测试不存在",
                    content = @Content)
    })
    @GetMapping("/test/{testId}/statistics")
    public ResponseEntity<Map<String, Object>> getTestStatistics(
            @Parameter(description = "测试ID", required = true)
            @PathVariable Long testId) {
        Map<String, Object> statistics = resultService.getTestStatistics(testId);
        if (statistics != null) {
            return ResponseEntity.ok(statistics);
        }
        return ResponseEntity.notFound().build();
    }

    @Operation(summary = "获取MBTI分布统计", description = "获取指定测试的MBTI类型分布统计")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "成功获取MBTI分布统计",
                    content = {@Content(mediaType = "application/json",
                    schema = @Schema(implementation = Map.class))})
    })
    @GetMapping("/test/{testId}/mbti-distribution")
    public ResponseEntity<Map<String, Long>> getMbtiDistribution(
            @Parameter(description = "测试ID", required = true)
            @PathVariable Long testId) {
        Map<String, Long> distribution = resultService.getMbtiDistribution(testId);
        return ResponseEntity.ok(distribution);
    }

    @Operation(summary = "获取分数分布统计", description = "获取指定测试的分数分布统计")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "成功获取分数分布统计",
                    content = {@Content(mediaType = "application/json",
                    schema = @Schema(implementation = Map.class))})
    })
    @GetMapping("/test/{testId}/score-distribution")
    public ResponseEntity<Map<String, Object>> getScoreDistribution(
            @Parameter(description = "测试ID", required = true)
            @PathVariable Long testId) {
        Map<String, Object> distribution = resultService.getScoreDistribution(testId);
        return ResponseEntity.ok(distribution);
    }

    @Operation(summary = "分享结果", description = "通过分享码获取测试结果")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "成功获取分享的测试结果",
                    content = {@Content(mediaType = "application/json",
                    schema = @Schema(implementation = Result.class))}),
        @ApiResponse(responseCode = "404", description = "分享码无效或结果不存在",
                    content = @Content)
    })
    @GetMapping("/share/{shareCode}")
    public ResponseEntity<Result> getSharedResult(
            @Parameter(description = "分享码", required = true)
            @PathVariable String shareCode) {
        Result result = resultService.getResultByShareCode(shareCode);
        if (result != null) {
            return ResponseEntity.ok(result);
        }
        return ResponseEntity.notFound().build();
    }

    @Operation(summary = "生成报告", description = "为测试结果生成详细报告")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "成功生成报告",
                    content = {@Content(mediaType = "application/json",
                    schema = @Schema(implementation = Map.class))}),
        @ApiResponse(responseCode = "404", description = "结果不存在",
                    content = @Content)
    })
    @PostMapping("/{id}/generate-report")
    public ResponseEntity<Map<String, Object>> generateReport(
            @Parameter(description = "结果ID", required = true)
            @PathVariable Long id) {
        Map<String, Object> report = resultService.generateReport(id);
        if (report != null) {
            return ResponseEntity.ok(report);
        }
        return ResponseEntity.notFound().build();
    }

    @Operation(summary = "导出结果", description = "导出测试结果为指定格式")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "成功导出结果"),
        @ApiResponse(responseCode = "404", description = "结果不存在",
                    content = @Content)
    })
    @GetMapping("/{id}/export")
    public ResponseEntity<String> exportResult(
            @Parameter(description = "结果ID", required = true)
            @PathVariable Long id,
            @Parameter(description = "导出格式") @RequestParam(defaultValue = "JSON") String format) {
        String exportedData = resultService.exportResult(id, format);
        if (exportedData != null) {
            return ResponseEntity.ok(exportedData);
        }
        return ResponseEntity.notFound().build();
    }

    @Operation(summary = "批量获取结果", description = "根据ID列表批量获取测试结果")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "成功获取测试结果列表",
                    content = {@Content(mediaType = "application/json",
                    schema = @Schema(implementation = List.class))})
    })
    @PostMapping("/batch")
    public ResponseEntity<List<Result>> getResultsByIds(
            @Parameter(description = "结果ID列表", required = true)
            @RequestBody List<Long> ids) {
        List<Result> results = resultService.getResultsByIds(ids);
        return ResponseEntity.ok(results);
    }

    @Operation(summary = "获取排行榜", description = "获取指定测试的得分排行榜")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "成功获取排行榜",
                    content = {@Content(mediaType = "application/json",
                    schema = @Schema(implementation = List.class))})
    })
    @GetMapping("/test/{testId}/leaderboard")
    public ResponseEntity<List<Map<String, Object>>> getLeaderboard(
            @Parameter(description = "测试ID", required = true)
            @PathVariable Long testId,
            @Parameter(description = "排行榜数量") @RequestParam(defaultValue = "10") int limit) {
        List<Map<String, Object>> leaderboard = resultService.getLeaderboard(testId, limit);
        return ResponseEntity.ok(leaderboard);
    }
}