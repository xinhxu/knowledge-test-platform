package com.knowledgeplatform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.knowledgeplatform.entity.Test;
import com.knowledgeplatform.entity.TestPublishLink;
import com.knowledgeplatform.exception.BusinessException;
import com.knowledgeplatform.mapper.TestPublishLinkMapper;
import com.knowledgeplatform.service.TestPublishLinkService;
import com.knowledgeplatform.service.TestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class TestPublishLinkServiceImpl extends ServiceImpl<TestPublishLinkMapper, TestPublishLink>
        implements TestPublishLinkService {

    @Autowired
    private TestService testService;

    @Override
    public TestPublishLink createPublishLink(Long testId) {
        Test test = testService.getTestById(testId);
        if (test == null) {
            throw new BusinessException("测试不存在");
        }
        if (test.getStatus() != Test.TestStatus.PUBLISHED) {
            try {
                test = testService.publishTest(testId);
            } catch (RuntimeException e) {
                throw new BusinessException(e.getMessage());
            }
            if (test == null || test.getStatus() != Test.TestStatus.PUBLISHED) {
                throw new BusinessException("测试发布失败");
            }
        }

        TestPublishLink link = new TestPublishLink();
        link.setTestId(testId);
        link.setLinkCode(UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase());
        link.setCreatedAt(LocalDateTime.now());
        link.setUpdatedAt(LocalDateTime.now());
        if (!save(link)) {
            throw new BusinessException("创建发布链接失败");
        }
        return link;
    }

    @Override
    public List<TestPublishLink> getPublishLinksByTestId(Long testId) {
        return list(new QueryWrapper<TestPublishLink>().eq("test_id", testId).orderByDesc("created_at"));
    }

    @Override
    public TestPublishLink getByLinkCode(String linkCode) {
        return getOne(new QueryWrapper<TestPublishLink>().eq("link_code", linkCode));
    }

    @Override
    public TestPublishLink markOpened(String linkCode) {
        TestPublishLink link = getByLinkCode(linkCode);
        if (link == null || link.getStatus() == TestPublishLink.PublishLinkStatus.CLOSED) {
            throw new BusinessException("链接无效或已关闭");
        }
        LocalDateTime now = LocalDateTime.now();
        if (link.getStatus() == null || link.getStatus() == TestPublishLink.PublishLinkStatus.ACTIVE) {
            link.setStatus(TestPublishLink.PublishLinkStatus.OPENED);
            if (link.getOpenedAt() == null) {
                link.setOpenedAt(now);
            }
        }
        link.setLastOpenedAt(now);
        link.setOpenCount((link.getOpenCount() == null ? 0 : link.getOpenCount()) + 1);
        updateById(link);
        return link;
    }

    @Override
    public void markCompleted(Long publishLinkId) {
        if (publishLinkId == null) {
            return;
        }
        TestPublishLink link = getById(publishLinkId);
        if (link == null) {
            return;
        }
        link.setCompletedCount(link.getCompletedCount() + 1);
        link.setLastCompletedAt(LocalDateTime.now());
        updateById(link);
    }

    @Override
    public TestPublishLink closeLink(Long linkId) {
        TestPublishLink link = getById(linkId);
        if (link == null) {
            throw new BusinessException("发布链接不存在");
        }
        link.setStatus(TestPublishLink.PublishLinkStatus.CLOSED);
        updateById(link);
        return link;
    }
}
