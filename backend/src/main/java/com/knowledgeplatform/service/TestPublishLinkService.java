package com.knowledgeplatform.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.knowledgeplatform.entity.TestPublishLink;

import java.util.List;

public interface TestPublishLinkService extends IService<TestPublishLink> {

    TestPublishLink createPublishLink(Long testId);

    List<TestPublishLink> getPublishLinksByTestId(Long testId);

    TestPublishLink getByLinkCode(String linkCode);

    TestPublishLink markOpened(String linkCode);

    void markCompleted(Long publishLinkId);

    TestPublishLink closeLink(Long linkId);
}
