package com.knowledgeplatform.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.knowledgeplatform.entity.Test;
import com.knowledgeplatform.entity.TestInstance;
import com.knowledgeplatform.service.TestService;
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

import java.util.List;

/**
 * <p>
 * 测试管理控制器
 * </p>
 *
 * @author knowledgeplatform
 * @since 2026-04-21
 */
@RestController
@RequestMapping("/api/v1/admin/tests")
@Tag(name = "Test Management", description = "测试管理相关API")
public class TestController {

    @Autowired
    private TestService testService;

    @Autowired
    private TestInstanceService testInstanceService;

    @Operation(summary = "创建新测试", description = "创建一个新的测试")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "测试创建成功",
                    content = {@Content(mediaType = "application/json",
                    schema = @Schema(implementation = Test.class))}),
        @ApiResponse(responseCode = "400", description = "请求参数错误",
                    content = @Content),
        @ApiResponse(responseCode = "409", description = "测试名称已存在",
                    content = @Content)

    })
    @PostMapping
    public ResponseEntity<Test> createTest(
            @Parameter(description = "测试对象", required = true)
            @Valid @RequestBody Test test) {
        try {
            Test createdTest = testService.createTest(test);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdTest);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @Operation(summary = "获取测试详情", description = "根据测试ID获取测试详细信息")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "成功获取测试信息",
                    content = {@Content(mediaType = "application/json",
                    schema = @Schema(implementation = Test.class))}),
        @ApiResponse(responseCode = "404", description = "测试不存在",
                    content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<Test> getTestById(
            @Parameter(description = "测试ID", required = true)
            @PathVariable Long id) {
        Test test = testService.getTestById(id);
        if (test != null) {
            return ResponseEntity.ok(test);
        }
        return ResponseEntity.notFound().build();
    }

    @Operation(summary = "更新测试", description = "更新测试信息")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "测试更新成功",
                    content = {@Content(mediaType = "application/json",
                    schema = @Schema(implementation = Test.class))}),
        @ApiResponse(responseCode = "400", description = "请求参数错误",
                    content = @Content),
        @ApiResponse(responseCode = "404", description = "测试不存在",
                    content = @Content)
    })
    @PutMapping("/{id}")
    public ResponseEntity<Test> updateTest(
            @Parameter(description = "测试ID", required = true)
            @PathVariable Long id,
            @Parameter(description = "测试对象", required = true)
            @Valid @RequestBody Test test) {
        try {
            test.setId(id);
            Test updatedTest = testService.updateTest(test);
            if (updatedTest != null) {
                return ResponseEntity.ok(updatedTest);
            }
            return ResponseEntity.notFound().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @Operation(summary = "删除测试", description = "删除指定测试")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "测试删除成功"),
        @ApiResponse(responseCode = "404", description = "测试不存在")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTest(
            @Parameter(description = "测试ID", required = true)
            @PathVariable Long id) {
        boolean deleted = testService.deleteTest(id);
        if (deleted) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    @Operation(summary = "分页查询测试", description = "分页查询测试列表")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "成功获取测试列表",
                    content = {@Content(mediaType = "application/json",
                    schema = @Schema(implementation = IPage.class))})
    })
    @GetMapping
    public ResponseEntity<IPage<Test>> getTests(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "测试名称") @RequestParam(required = false) String name,
            @Parameter(description = "测试类型") @RequestParam(required = false) Test.TestType type,
            @Parameter(description = "测试状态") @RequestParam(required = false) Test.TestStatus status) {

        Page<Test> pageRequest = new Page<>(page, size);
        IPage<Test> tests = testService.getTests(pageRequest, name, type, status);
        return ResponseEntity.ok(tests);
    }

    @Operation(summary = "发布测试", description = "将测试状态改为已发布")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "测试发布成功",
                    content = {@Content(mediaType = "application/json",
                    schema = @Schema(implementation = Test.class))}),
        @ApiResponse(responseCode = "404", description = "测试不存在",
                    content = @Content)
    })
    @PostMapping("/{id}/publish")
    public ResponseEntity<Test> publishTest(
            @Parameter(description = "测试ID", required = true)
            @PathVariable Long id) {
        try {
            Test publishedTest = testService.publishTest(id);
            if (publishedTest != null) {
                return ResponseEntity.ok(publishedTest);
            }
            return ResponseEntity.notFound().build();
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @Operation(summary = "归档测试", description = "将测试状态改为已归档")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "测试归档成功",
                    content = {@Content(mediaType = "application/json",
                    schema = @Schema(implementation = Test.class))}),
        @ApiResponse(responseCode = "404", description = "测试不存在",
                    content = @Content)
    })
    @PostMapping("/{id}/archive")
    public ResponseEntity<Test> archiveTest(
            @Parameter(description = "测试ID", required = true)
            @PathVariable Long id) {
        Test archivedTest = testService.archiveTest(id);
        if (archivedTest != null) {
            return ResponseEntity.ok(archivedTest);
        }
        return ResponseEntity.notFound().build();
    }

    @Operation(summary = "批量查询测试", description = "根据ID列表批量查询测试")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "成功获取测试列表",
                    content = {@Content(mediaType = "application/json",
                    schema = @Schema(implementation = List.class))})
    })
    @PostMapping("/batch")
    public ResponseEntity<List<Test>> getTestsByIds(
            @Parameter(description = "测试ID列表", required = true)
            @RequestBody List<Long> ids) {
        List<Test> tests = testService.getTestsByIds(ids);
        return ResponseEntity.ok(tests);
    }

    @Operation(summary = "获取所有已发布的测试", description = "获取所有状态为已发布的测试")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "成功获取已发布测试列表",
                    content = {@Content(mediaType = "application/json",
                    schema = @Schema(implementation = List.class))})
    })
    @GetMapping("/published")
    public ResponseEntity<List<Test>> getPublishedTests() {
        List<Test> tests = testService.getPublishedTests();
        return ResponseEntity.ok(tests);
    }

    // ==================== 测试实例相关API ====================

    @Operation(summary = "获取测试的实例列表（分页）", description = "获取指定测试的所有实例，支持分页查询")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "成功获取测试实例列表",
                    content = {@Content(mediaType = "application/json",
                    schema = @Schema(implementation = IPage.class))})
    })
    @GetMapping("/{testId}/instances")
    public ResponseEntity<IPage<TestInstance>> getTestInstances(
            @Parameter(description = "测试ID", required = true)
            @PathVariable Long testId,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "状态") @RequestParam(required = false) TestInstance.InstanceStatus status) {

        Page<TestInstance> pageRequest = new Page<>(page, size);
        IPage<TestInstance> instances = testInstanceService.getTestInstances(pageRequest, testId, null, status);
        return ResponseEntity.ok(instances);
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
    @PostMapping("/{testId}/instances")
    public ResponseEntity<TestInstance> createTestInstance(
            @Parameter(description = "测试ID", required = true)
            @PathVariable Long testId,
            @Parameter(description = "测试实例对象", required = true)
            @Valid @RequestBody TestInstance testInstance) {
        try {
            testInstance.setTestId(testId);
            TestInstance createdInstance = testInstanceService.createTestInstance(testInstance);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdInstance);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @Operation(summary = "删除测试实例", description = "删除指定测试实例")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "测试实例删除成功"),
        @ApiResponse(responseCode = "404", description = "测试实例不存在")
    })
    @DeleteMapping("/{testId}/instances/{instanceId}")
    public ResponseEntity<Void> deleteTestInstance(
            @Parameter(description = "测试ID", required = true)
            @PathVariable Long testId,
            @Parameter(description = "测试实例ID", required = true)
            @PathVariable Long instanceId) {
        boolean deleted = testInstanceService.deleteTestInstance(instanceId);
        if (deleted) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}