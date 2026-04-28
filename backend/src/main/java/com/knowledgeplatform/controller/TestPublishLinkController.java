package com.knowledgeplatform.controller;

import com.knowledgeplatform.entity.TestInstance;
import com.knowledgeplatform.entity.TestPublishLink;
import com.knowledgeplatform.exception.BusinessException;
import com.knowledgeplatform.service.TestInstanceService;
import com.knowledgeplatform.service.TestPublishLinkService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin")
@Tag(name = "Test Publish Link Management", description = "测试发布链接管理相关API")
public class TestPublishLinkController {

    @Autowired
    private TestPublishLinkService testPublishLinkService;

    @Autowired
    private TestInstanceService testInstanceService;

    @PostMapping("/tests/{testId}/publish-links")
    public ResponseEntity<Map<String, Object>> createPublishLink(@PathVariable Long testId) {
        try {
            TestPublishLink link = testPublishLinkService.createPublishLink(testId);
            Map<String, Object> body = new HashMap<>();
            body.put("id", link.getId());
            body.put("linkCode", link.getLinkCode());
            body.put("status", link.getStatus().name());
            body.put("url", "/link/" + link.getLinkCode());
            return ResponseEntity.status(HttpStatus.CREATED).body(body);
        } catch (BusinessException e) {
            Map<String, Object> body = new HashMap<>();
            body.put("code", e.getCode());
            body.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(body);
        }
    }

    @GetMapping("/tests/{testId}/publish-links")
    public ResponseEntity<List<TestPublishLink>> getPublishLinks(@PathVariable Long testId) {
        return ResponseEntity.ok(testPublishLinkService.getPublishLinksByTestId(testId));
    }

    @GetMapping("/publish-links/{linkId}")
    public ResponseEntity<Map<String, Object>> getPublishLinkDetail(@PathVariable Long linkId) {
        TestPublishLink link = testPublishLinkService.getById(linkId);
        if (link == null) {
            return ResponseEntity.notFound().build();
        }
        List<TestInstance> instances = testInstanceService.getTestInstancesByPublishLinkId(linkId);

        Map<String, Object> body = new HashMap<>();
        body.put("id", link.getId());
        body.put("testId", link.getTestId());
        body.put("linkCode", link.getLinkCode());
        body.put("status", link.getStatus().name());
        body.put("allowRetest", link.getAllowRetest());
        body.put("openCount", link.getOpenCount());
        body.put("completedCount", link.getCompletedCount());
        body.put("openedAt", link.getOpenedAt());
        body.put("lastOpenedAt", link.getLastOpenedAt());
        body.put("lastCompletedAt", link.getLastCompletedAt());
        body.put("instances", instances);
        return ResponseEntity.ok(body);
    }

    @PostMapping("/publish-links/{linkId}/close")
    public ResponseEntity<?> closePublishLink(@PathVariable Long linkId) {
        try {
            return ResponseEntity.ok(testPublishLinkService.closeLink(linkId));
        } catch (BusinessException e) {
            Map<String, Object> body = new HashMap<>();
            body.put("code", e.getCode());
            body.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(body);
        }
    }
}
