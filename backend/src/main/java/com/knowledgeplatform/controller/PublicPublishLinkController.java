package com.knowledgeplatform.controller;

import com.knowledgeplatform.entity.Result;
import com.knowledgeplatform.entity.Test;
import com.knowledgeplatform.entity.TestInstance;
import com.knowledgeplatform.entity.TestPublishLink;
import com.knowledgeplatform.service.PublicTestService;
import com.knowledgeplatform.service.ResultService;
import com.knowledgeplatform.service.TestInstanceService;
import com.knowledgeplatform.service.TestPublishLinkService;
import com.knowledgeplatform.service.TestService;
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
import java.util.Map;

@RestController
@RequestMapping("/api/v1/public/publish-links")
@Tag(name = "Public Publish Link", description = "公开发布链接相关API")
public class PublicPublishLinkController {

    @Autowired
    private TestPublishLinkService testPublishLinkService;

    @Autowired
    private TestService testService;

    @Autowired
    private PublicTestService publicTestService;

    @Autowired
    private TestInstanceService testInstanceService;

    @Autowired
    private ResultService resultService;

    @GetMapping("/{linkCode}")
    public ResponseEntity<Map<String, Object>> getPublishLink(@PathVariable String linkCode) {
        TestPublishLink link = testPublishLinkService.markOpened(linkCode);
        Test test = testService.getTestById(link.getTestId());
        test.setQuestions(testService.getTestQuestions(link.getTestId()));
        TestInstance latestInstance = testInstanceService.getTestInstancesByPublishLinkId(link.getId()).stream()
                .findFirst()
                .orElse(null);
        Result latestResult = latestInstance == null ? null : resultService.getResultByInstanceId(latestInstance.getId());

        Map<String, Object> body = new HashMap<>();
        body.put("id", link.getId());
        body.put("linkCode", link.getLinkCode());
        body.put("status", link.getStatus().name());
        body.put("allowRetest", link.getAllowRetest());
        body.put("test", test);
        body.put("latestInstance", latestInstance);
        body.put("latestResult", latestResult);
        return ResponseEntity.ok(body);
    }

    @PostMapping("/{linkCode}/start")
    public ResponseEntity<TestInstance> startFromPublishLink(@PathVariable String linkCode) {
        return ResponseEntity.status(HttpStatus.CREATED).body(publicTestService.startTestFromPublishLink(linkCode));
    }
}
