package com.knowledgeplatform.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.knowledgeplatform.entity.TestInstance;
import com.knowledgeplatform.service.TestInstanceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 测试实例管理控制器
 * </p>
 *
 * @author knowledgeplatform
 * @since 2026-04-21
 */
@RestController
@RequestMapping("/api/v1/admin/test-instances")
@Tag(name = "Test Instance Management", description = "测试实例管理相关API")
public class TestInstanceController {

    @Autowired
    private TestInstanceService testInstanceService;

    @Operation(summary = "生成测试链接", description = "为指定测试生成一次性使用链接")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "测试链接生成成功",
                    content = {@Content(mediaType = "application/json",
                    schema = @Schema(implementation = Map.class))}),
        @ApiResponse(responseCode = "400", description = "请求参数错误",
                    content = @Content),
        @ApiResponse(responseCode = "404", description = "测试不存在",
                    content = @Content)
    })
    @PostMapping("/generate-link/{testId}")
    public ResponseEntity<Map<String, String>> generateTestLink(
            @Parameter(description = "测试ID", required = true)
            @PathVariable Long testId) {
        try {
            String instanceCode = testInstanceService.generateTestInstance(testId);
            Map<String, String> response = new HashMap<>();
            response.put("instanceCode", instanceCode);
            response.put("testUrl", "/test/" + instanceCode);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @Operation(summary = "创建测试实例", description = "为指定测试创建新的测试实例")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "测试实例创建成功",
                    content = {@Content(mediaType = "application/json",
                    schema = @Schema(implementation = TestInstance.class))}),
        @ApiResponse(responseCode = "400", description = "请求参数错误",
                    content = @Content),
        @ApiResponse(responseCode = "404", description = "测试不存在",
                    content = @Content)
    })
    @PostMapping
    public ResponseEntity<TestInstance> createTestInstance(
            @Parameter(description = "测试实例对象", required = true)
            @Valid @RequestBody TestInstance testInstance) {
        try {
            TestInstance createdInstance = testInstanceService.createTestInstance(testInstance);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdInstance);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @Operation(summary = "获取测试实例详情", description = "根据测试实例ID获取详细信息")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "成功获取测试实例信息",
                    content = {@Content(mediaType = "application/json",
                    schema = @Schema(implementation = TestInstance.class))}),
        @ApiResponse(responseCode = "404", description = "测试实例不存在",
                    content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<TestInstance> getTestInstanceById(
            @Parameter(description = "测试实例ID", required = true)
            @PathVariable Long id) {
        TestInstance testInstance = testInstanceService.getTestInstanceById(id);
        if (testInstance != null) {
            return ResponseEntity.ok(testInstance);
        }
        return ResponseEntity.notFound().build();
    }

    @Operation(summary = "更新测试实例", description = "更新测试实例信息")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "测试实例更新成功",
                    content = {@Content(mediaType = "application/json",
                    schema = @Schema(implementation = TestInstance.class))}),
        @ApiResponse(responseCode = "400", description = "请求参数错误",
                    content = @Content),
        @ApiResponse(responseCode = "404", description = "测试实例不存在",
                    content = @Content)
    })
    @PutMapping("/{id}")
    public ResponseEntity<TestInstance> updateTestInstance(
            @Parameter(description = "测试实例ID", required = true)
            @PathVariable Long id,
            @Parameter(description = "测试实例对象", required = true)
            @Valid @RequestBody TestInstance testInstance) {
        try {
            testInstance.setId(id);
            TestInstance updatedInstance = testInstanceService.updateTestInstance(testInstance);
            if (updatedInstance != null) {
                return ResponseEntity.ok(updatedInstance);
            }
            return ResponseEntity.notFound().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @Operation(summary = "删除测试实例", description = "删除指定测试实例")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "测试实例删除成功"),
        @ApiResponse(responseCode = "404", description = "测试实例不存在")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTestInstance(
            @Parameter(description = "测试实例ID", required = true)
            @PathVariable Long id) {
        boolean deleted = testInstanceService.deleteTestInstance(id);
        if (deleted) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    @Operation(summary = "分页查询测试实例", description = "分页查询测试实例列表")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "成功获取测试实例列表",
                    content = {@Content(mediaType = "application/json",
                    schema = @Schema(implementation = IPage.class))})
    })
    @GetMapping
    public ResponseEntity<IPage<TestInstance>> getTestInstances(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "测试ID") @RequestParam(required = false) Long testId,
            @Parameter(description = "用户ID") @RequestParam(required = false) String userId,
            @Parameter(description = "状态") @RequestParam(required = false) TestInstance.InstanceStatus status) {

        Page<TestInstance> pageRequest = new Page<>(page, size);
        IPage<TestInstance> instances = testInstanceService.getTestInstances(pageRequest, testId, userId, status);
        return ResponseEntity.ok(instances);
    }

    @Operation(summary = "完成测试实例", description = "标记测试实例为已完成状态")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "测试实例完成成功",
                    content = {@Content(mediaType = "application/json",
                    schema = @Schema(implementation = TestInstance.class))}),
        @ApiResponse(responseCode = "404", description = "测试实例不存在",
                    content = @Content),
        @ApiResponse(responseCode = "400", description = "测试实例状态错误",
                    content = @Content)
    })
    @PostMapping("/{id}/complete")
    public ResponseEntity<TestInstance> completeTestInstance(
            @Parameter(description = "测试实例ID", required = true)
            @PathVariable Long id) {
        try {
            TestInstance completedInstance = testInstanceService.completeTestInstance(id);
            if (completedInstance != null) {
                return ResponseEntity.ok(completedInstance);
            }
            return ResponseEntity.notFound().build();
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @Operation(summary = "延长测试时间", description = "延长测试实例的结束时间")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "测试时间延长成功",
                    content = {@Content(mediaType = "application/json",
                    schema = @Schema(implementation = TestInstance.class))}),
        @ApiResponse(responseCode = "404", description = "测试实例不存在",
                    content = @Content)
    })
    @PostMapping("/{id}/extend")
    public ResponseEntity<TestInstance> extendTestTime(
            @Parameter(description = "测试实例ID", required = true)
            @PathVariable Long id,
            @Parameter(description = "延长时间(分钟)", required = true)
            @RequestParam int minutes) {
        try {
            TestInstance extendedInstance = testInstanceService.extendTestTime(id, minutes);
            if (extendedInstance != null) {
                return ResponseEntity.ok(extendedInstance);
            }
            return ResponseEntity.notFound().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @Operation(summary = "获取用户测试历史", description = "获取指定用户的所有测试实例")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "成功获取用户测试历史",
                    content = {@Content(mediaType = "application/json",
                    schema = @Schema(implementation = List.class))})
    })
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<TestInstance>> getUserTestInstances(
            @Parameter(description = "用户ID", required = true)
            @PathVariable String userId) {
        List<TestInstance> instances = testInstanceService.getTestInstancesByUserId(userId);
        return ResponseEntity.ok(instances);
    }

    @Operation(summary = "获取测试的所有实例", description = "获取指定测试的所有实例")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "成功获取测试实例列表",
                    content = {@Content(mediaType = "application/json",
                    schema = @Schema(implementation = List.class))})
    })
    @GetMapping("/test/{testId}")
    public ResponseEntity<List<TestInstance>> getTestInstancesByTestId(
            @Parameter(description = "测试ID", required = true)
            @PathVariable Long testId) {
        List<TestInstance> instances = testInstanceService.getTestInstancesByTestId(testId);
        return ResponseEntity.ok(instances);
    }

    @Operation(summary = "暂停/恢复测试实例", description = "暂停或恢复测试实例")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "测试实例状态更新成功",
                    content = {@Content(mediaType = "application/json",
                    schema = @Schema(implementation = TestInstance.class))}),
        @ApiResponse(responseCode = "404", description = "测试实例不存在",
                    content = @Content)
    })
    @PostMapping("/{id}/toggle-status")
    public ResponseEntity<TestInstance> toggleTestInstanceStatus(
            @Parameter(description = "测试实例ID", required = true)
            @PathVariable Long id) {
        try {
            TestInstance updatedInstance = testInstanceService.toggleTestInstanceStatus(id);
            if (updatedInstance != null) {
                return ResponseEntity.ok(updatedInstance);
            }
            return ResponseEntity.notFound().build();
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().build();
        }
    }
}