package com.knowledgeplatform.controller;

import com.knowledgeplatform.entity.Answer;
import com.knowledgeplatform.entity.Test;
import com.knowledgeplatform.entity.TestInstance;
import com.knowledgeplatform.service.AnswerService;
import com.knowledgeplatform.service.PublicTestService;
import com.knowledgeplatform.service.TestInstanceService;
import com.knowledgeplatform.service.TestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 用户答题控制器
 * </p>
 *
 * @author knowledgeplatform
 * @since 2026-04-21
 */
@RestController
@RequestMapping("/api/v1/public/tests")
@Tag(name = "Public Test", description = "用户答题相关API")
public class PublicTestController {

    @Autowired
    private TestService testService;

    @Autowired
    private TestInstanceService testInstanceService;

    @Autowired
    private AnswerService answerService;

    @Autowired
    private PublicTestService publicTestService;

    @Operation(summary = "通过实例代码获取测试", description = "用户通过一次性链接访问测试")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "成功获取测试信息",
                    content = {@Content(mediaType = "application/json",
                    schema = @Schema(implementation = Test.class))}),
        @ApiResponse(responseCode = "404", description = "测试不存在或链接无效",
                    content = @Content),
        @ApiResponse(responseCode = "400", description = "链接已被使用或已过期",
                    content = @Content)
    })
    @GetMapping("/instance/{instanceCode}")
    public ResponseEntity<Test> getTestByInstanceCode(
            @Parameter(description = "实例代码", required = true)
            @PathVariable String instanceCode) {
        try {
            // 检查实例是否存在且可用
            TestInstance testInstance = testInstanceService.getTestInstanceByCode(instanceCode);
            if (testInstance == null) {
                return ResponseEntity.notFound().build();
            }

            if (testInstance.getStatus() != TestInstance.InstanceStatus.ACTIVE) {
                return ResponseEntity.badRequest().build();
            }

            // 获取测试信息
            Test test = testService.getTestById(testInstance.getTestId());
            if (test == null || test.getStatus() != Test.TestStatus.PUBLISHED) {
                return ResponseEntity.notFound().build();
            }

            // 标记实例为已使用
            testInstanceService.markInstanceAsUsed(instanceCode);

            return ResponseEntity.ok(test);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @Operation(summary = "获取可参与的测试列表", description = "获取所有已发布且可参与的测试")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "成功获取测试列表",
                    content = {@Content(mediaType = "application/json",
                    schema = @Schema(implementation = List.class))})
    })
    @GetMapping
    public ResponseEntity<List<Test>> getAvailableTests() {
        List<Test> tests = testService.getPublishedTests();
        return ResponseEntity.ok(tests);
    }

    @Operation(summary = "获取测试详情", description = "获取测试的详细信息和题目")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "成功获取测试详情",
                    content = {@Content(mediaType = "application/json",
                    schema = @Schema(implementation = Test.class))}),
        @ApiResponse(responseCode = "404", description = "测试不存在或未发布",
                    content = @Content)
    })
    @GetMapping("/{testId}")
    public ResponseEntity<Test> getTestDetail(
            @Parameter(description = "测试ID", required = true)
            @PathVariable Long testId) {
        Test test = publicTestService.getTestForUser(testId);
        if (test != null) {
            return ResponseEntity.ok(test);
        }
        return ResponseEntity.notFound().build();
    }

    @Operation(summary = "开始测试", description = "用户开始参与测试")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "测试实例创建成功",
                    content = {@Content(mediaType = "application/json",
                    schema = @Schema(implementation = TestInstance.class))}),
        @ApiResponse(responseCode = "400", description = "请求参数错误",
                    content = @Content),
        @ApiResponse(responseCode = "404", description = "测试不存在",
                    content = @Content)
    })
    @PostMapping("/{testId}/start")
    public ResponseEntity<TestInstance> startTest(
            @Parameter(description = "测试ID", required = true)
            @PathVariable Long testId,
            @Parameter(description = "用户信息", required = true)
            @Valid @RequestBody UserInfoRequest userInfo) {
        try {
            TestInstance testInstance = publicTestService.startTest(testId, userInfo.toTestInstance());
            return ResponseEntity.status(HttpStatus.CREATED).body(testInstance);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @Operation(summary = "提交答案", description = "提交用户对某题的答案")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "答案提交成功",
                    content = {@Content(mediaType = "application/json",
                    schema = @Schema(implementation = Answer.class))}),
        @ApiResponse(responseCode = "400", description = "请求参数错误或测试已结束",
                    content = @Content),
        @ApiResponse(responseCode = "404", description = "测试实例或题目不存在",
                    content = @Content)
    })
    @PostMapping("/instances/{instanceId}/answers")
    public ResponseEntity<Answer> submitAnswer(
            @Parameter(description = "测试实例ID", required = true)
            @PathVariable Long instanceId,
            @Parameter(description = "答案对象", required = true)
            @RequestBody Answer answer) {
        try {
            answer.setTestInstanceId(instanceId);
            Answer submittedAnswer = publicTestService.submitAnswer(answer);
            if (submittedAnswer != null) {
                return ResponseEntity.ok(submittedAnswer);
            }
            return ResponseEntity.notFound().build();
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @Operation(summary = "批量提交答案", description = "批量提交多个答案")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "答案批量提交成功",
                    content = {@Content(mediaType = "application/json",
                    schema = @Schema(implementation = List.class))}),
        @ApiResponse(responseCode = "400", description = "请求参数错误或测试已结束",
                    content = @Content)
    })
    @PostMapping("/instances/{instanceId}/answers/batch")
    public ResponseEntity<List<Answer>> submitAnswersBatch(
            @Parameter(description = "测试实例ID", required = true)
            @PathVariable Long instanceId,
            @Parameter(description = "答案列表", required = true)
            @RequestBody List<Answer> answers) {
        try {
            List<Answer> submittedAnswers = publicTestService.submitAnswersBatch(instanceId, answers);
            return ResponseEntity.ok(submittedAnswers);
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @Operation(summary = "获取测试进度", description = "获取用户在测试中的进度信息")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "成功获取测试进度",
                    content = {@Content(mediaType = "application/json",
                    schema = @Schema(implementation = Map.class))}),
        @ApiResponse(responseCode = "404", description = "测试实例不存在",
                    content = @Content)
    })
    @GetMapping("/instances/{instanceId}/progress")
    public ResponseEntity<Map<String, Object>> getTestProgress(
            @Parameter(description = "测试实例ID", required = true)
            @PathVariable Long instanceId) {
        Map<String, Object> progress = publicTestService.getTestProgress(instanceId);
        if (progress != null) {
            return ResponseEntity.ok(progress);
        }
        return ResponseEntity.notFound().build();
    }

    @Operation(summary = "获取测试答案", description = "获取测试实例的已提交答案")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "成功获取答案列表",
                    content = {@Content(mediaType = "application/json",
                    schema = @Schema(implementation = List.class))})
    })
    @GetMapping("/instances/{instanceId}/answers")
    public ResponseEntity<List<Answer>> getAnswers(
            @Parameter(description = "测试实例ID", required = true)
            @PathVariable Long instanceId) {
        return ResponseEntity.ok(answerService.getAnswersByInstanceId(instanceId));
    }

    @Operation(summary = "获取下一题", description = "获取测试的下一道题目")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "成功获取下一题",
                    content = {@Content(mediaType = "application/json",
                    schema = @Schema(implementation = Map.class))}),
        @ApiResponse(responseCode = "404", description = "测试实例不存在或已完成",
                    content = @Content)
    })
    @GetMapping("/instances/{instanceId}/next-question")
    public ResponseEntity<Map<String, Object>> getNextQuestion(
            @Parameter(description = "测试实例ID", required = true)
            @PathVariable Long instanceId) {
        Map<String, Object> nextQuestion = publicTestService.getNextQuestion(instanceId);
        if (nextQuestion != null) {
            return ResponseEntity.ok(nextQuestion);
        }
        return ResponseEntity.notFound().build();
    }

    @Operation(summary = "完成测试", description = "完成测试并提交所有答案")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "测试完成成功",
                    content = {@Content(mediaType = "application/json",
                    schema = @Schema(implementation = TestInstance.class))}),
        @ApiResponse(responseCode = "400", description = "请求参数错误或测试已完成",
                    content = @Content),
        @ApiResponse(responseCode = "404", description = "测试实例不存在",
                    content = @Content)
    })
    @PostMapping("/instances/{instanceId}/complete")
    public ResponseEntity<TestInstance> completeTest(
            @Parameter(description = "测试实例ID", required = true)
            @PathVariable Long instanceId) {
        try {
            TestInstance completedInstance = publicTestService.completeTest(instanceId);
            if (completedInstance != null) {
                return ResponseEntity.ok(completedInstance);
            }
            return ResponseEntity.notFound().build();
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @Operation(summary = "保存草稿", description = "保存用户的答题进度为草稿")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "草稿保存成功",
                    content = {@Content(mediaType = "application/json",
                    schema = @Schema(implementation = TestInstance.class))}),
        @ApiResponse(responseCode = "400", description = "请求参数错误",
                    content = @Content),
        @ApiResponse(responseCode = "404", description = "测试实例不存在",
                    content = @Content)
    })
    @PostMapping("/instances/{instanceId}/save-draft")
    public ResponseEntity<TestInstance> saveDraft(
            @Parameter(description = "测试实例ID", required = true)
            @PathVariable Long instanceId,
            @Parameter(description = "答案列表", required = true)
            @RequestBody List<Answer> answers) {
        try {
            TestInstance updatedInstance = publicTestService.saveDraft(instanceId, answers);
            if (updatedInstance != null) {
                return ResponseEntity.ok(updatedInstance);
            }
            return ResponseEntity.notFound().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @Operation(summary = "获取下一题", description = "获取测试的下一道题目")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "成功获取下一题",
                    content = {@Content(mediaType = "application/json",
                    schema = @Schema(implementation = Map.class))}),
        @ApiResponse(responseCode = "404", description = "测试实例不存在或已完成",
                    content = @Content)
    })
    @GetMapping("/instances/{instanceId}/next-question")
    public ResponseEntity<Map<String, Object>> getNextQuestion(
            @Parameter(description = "测试实例ID", required = true)
            @PathVariable Long instanceId) {
        Map<String, Object> nextQuestion = publicTestService.getNextQuestion(instanceId);
        if (nextQuestion != null) {
            return ResponseEntity.ok(nextQuestion);
        }
        return ResponseEntity.notFound().build();
    }

    @Operation(summary = "完成测试", description = "完成测试并提交所有答案")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "测试完成成功",
                    content = {@Content(mediaType = "application/json",
                    schema = @Schema(implementation = TestInstance.class))}),
        @ApiResponse(responseCode = "400", description = "请求参数错误或测试已完成",
                    content = @Content),
        @ApiResponse(responseCode = "404", description = "测试实例不存在",
                    content = @Content)
    })
    @PostMapping("/instances/{instanceId}/complete")
    public ResponseEntity<TestInstance> completeTest(
            @Parameter(description = "测试实例ID", required = true)
            @PathVariable Long instanceId) {
        try {
            TestInstance completedInstance = publicTestService.completeTest(instanceId);
            if (completedInstance != null) {
                return ResponseEntity.ok(completedInstance);
            }
            return ResponseEntity.notFound().build();
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 用户信息请求DTO
     */
    public static class UserInfoRequest {
        @NotBlank(message = "用户ID不能为空")
        @Size(max = 100, message = "用户ID长度不能超过100个字符")
        private String userId;

        @Size(max = 100, message = "用户姓名长度不能超过100个字符")
        private String userName;

        @Email(message = "邮箱格式不正确")
        @Size(max = 100, message = "用户邮箱长度不能超过100个字符")
        private String userEmail;

        @Size(max = 45, message = "IP地址长度不能超过45个字符")
        private String ipAddress;

        private String userAgent;

        // Getters and Setters
        public String getUserId() { return userId; }
        public void setUserId(String userId) { this.userId = userId; }

        public String getUserName() { return userName; }
        public void setUserName(String userName) { this.userName = userName; }

        public String getUserEmail() { return userEmail; }
        public void setUserEmail(String userEmail) { this.userEmail = userEmail; }

        public String getIpAddress() { return ipAddress; }
        public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }

        public String getUserAgent() { return userAgent; }
        public void setUserAgent(String userAgent) { this.userAgent = userAgent; }

        public TestInstance toTestInstance() {
            TestInstance instance = new TestInstance();
            instance.setUserId(this.userId);
            instance.setUserName(this.userName);
            instance.setUserEmail(this.userEmail);
            instance.setIpAddress(this.ipAddress);
            instance.setUserAgent(this.userAgent);
            instance.setStartTime(LocalDateTime.now());
            return instance;
        }
    }
}