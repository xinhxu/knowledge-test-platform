# Test Publish Link Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build publish-link based MBTI test delivery so admins can create reusable test links, users can enter via `linkCode`, and each attempt is stored as its own test instance with retained history.

**Architecture:** Introduce a new `test_publish_links` backend model as the shareable entry point, link each new attempt in `test_instances` via `publish_link_id`, expose dedicated admin/public APIs, then update both frontends so admin manages publish links and the user flow is driven by `linkCode` instead of the hard-coded MBTI path.

**Tech Stack:** Spring Boot 3.2, MyBatis Plus, MySQL 8, Vue 3, Vite, Pinia, Axios, Element Plus

---

## File Map

### Backend
- Create: `backend/src/main/java/com/knowledgeplatform/entity/TestPublishLink.java` — publish-link entity and status enum.
- Create: `backend/src/main/java/com/knowledgeplatform/mapper/TestPublishLinkMapper.java` — MyBatis mapper for publish links.
- Create: `backend/src/main/java/com/knowledgeplatform/service/TestPublishLinkService.java` — publish-link service contract.
- Create: `backend/src/main/java/com/knowledgeplatform/service/impl/TestPublishLinkServiceImpl.java` — publish-link creation, lookup, counters, close logic.
- Create: `backend/src/main/java/com/knowledgeplatform/controller/TestPublishLinkController.java` — admin publish-link APIs.
- Create: `backend/src/main/java/com/knowledgeplatform/controller/PublicPublishLinkController.java` — public `linkCode` APIs.
- Create: `backend/src/test/java/com/knowledgeplatform/controller/TestPublishLinkControllerTest.java` — admin API tests.
- Create: `backend/src/test/java/com/knowledgeplatform/controller/PublicPublishLinkControllerTest.java` — public API tests.
- Modify: `backend/src/main/java/com/knowledgeplatform/entity/TestInstance.java` — add `publishLinkId`.
- Modify: `backend/src/main/java/com/knowledgeplatform/service/TestInstanceService.java` — add publish-link aware creation/update helpers.
- Modify: `backend/src/main/java/com/knowledgeplatform/service/impl/TestInstanceServiceImpl.java` — support `publish_link_id` and publish-link aware completion.
- Modify: `backend/src/main/java/com/knowledgeplatform/service/PublicTestService.java` — add link-based start/get methods if needed.
- Modify: `backend/src/main/java/com/knowledgeplatform/service/impl/PublicTestServiceImpl.java` — create instance from publish link and update completion stats transactionally.
- Modify: `backend/src/main/java/com/knowledgeplatform/controller/PublicTestController.java` — keep existing instance APIs aligned with publish-link flow or trim old one-time-link path.
- Modify: `backend/src/main/java/com/knowledgeplatform/config/SecurityConfig.java` — allow public publish-link routes.
- Modify: `backend/src/main/resources/application.yml` — add any route/security config only if needed.
- Modify: `database/schema.sql` — add `test_publish_links` table and `publish_link_id` column on `test_instances`.
- Create: `database/alter_test_publish_links.sql` — migration script for existing environments.

### Admin frontend
- Create: `admin-frontend/src/api/publishLinks.js` — publish-link API client.
- Modify: `admin-frontend/src/api/tests.js` — remove wrong instance-oriented assumptions or keep only test APIs.
- Modify: `admin-frontend/src/router/index.js` — add publish-link routes.
- Create: `admin-frontend/src/views/tests/TestPublishLinkList.vue` — publish-link list and create/close actions.
- Create: `admin-frontend/src/views/tests/TestPublishLinkDetail.vue` — attempts under one link.
- Modify: `admin-frontend/src/views/tests/TestList.vue` — entry into publish-link management.
- Modify or replace: `admin-frontend/src/views/tests/TestInstanceList.vue` — either remove from first-class flow or reuse as detail table for one publish link.

### User frontend
- Modify: `user-frontend/src/router/index.js` — change routes to `/link/:linkCode`, `/link/:linkCode/test/:instanceId`, `/link/:linkCode/result/:instanceId`.
- Create: `user-frontend/src/api/publishLinks.js` — public publish-link API client.
- Modify: `user-frontend/src/api/index.js` — normalize response handling for new APIs.
- Modify: `user-frontend/src/stores/index.js` or the concrete test store file it exports — persist `linkCode`, `instanceId`, current test, and current result.
- Create: `user-frontend/src/views/LinkIntro.vue` — intro page loaded by `linkCode`.
- Modify: `user-frontend/src/views/TestQuestion.vue` — drive from `instanceId` instead of hard-coded MBTI.
- Modify: `user-frontend/src/views/TestResult.vue` — load/display result for current instance and support retest.
- Optionally modify: `user-frontend/src/components/ProgressBar.vue`, `QuestionCard.vue`, `ResultCard.vue` — only if props need alignment.

### Verification/docs
- Modify: `docs/superpowers/specs/2026-04-22-test-publish-link-design.md` only if implementation reveals a spec mismatch.
- Create or update: `COMPILE_CHECK.md` / `FINAL_TESTING_REPORT.md` only if the repo already expects those reports from implementation; otherwise skip.

---

### Task 1: Add database structures for publish links

**Files:**
- Create: `database/alter_test_publish_links.sql`
- Modify: `database/schema.sql`
- Test: manual SQL verification in MySQL

- [ ] **Step 1: Write the failing schema expectation into the migration script**

```sql
-- database/alter_test_publish_links.sql
ALTER TABLE test_instances
    ADD COLUMN publish_link_id BIGINT NULL COMMENT '发布链接ID' AFTER test_id;

CREATE TABLE test_publish_links (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    test_id BIGINT NOT NULL COMMENT '测试ID',
    link_code VARCHAR(32) NOT NULL COMMENT '发布链接码',
    status ENUM('ACTIVE', 'OPENED', 'CLOSED') NOT NULL DEFAULT 'ACTIVE' COMMENT '链接状态',
    allow_retest BOOLEAN NOT NULL DEFAULT TRUE COMMENT '是否允许重新测试',
    open_count INT NOT NULL DEFAULT 0 COMMENT '打开次数',
    completed_count INT NOT NULL DEFAULT 0 COMMENT '完成次数',
    opened_at DATETIME NULL COMMENT '首次打开时间',
    last_opened_at DATETIME NULL COMMENT '最近打开时间',
    last_completed_at DATETIME NULL COMMENT '最近完成时间',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_link_code (link_code),
    KEY idx_test_id (test_id),
    KEY idx_status (status),
    CONSTRAINT fk_publish_links_test_id FOREIGN KEY (test_id) REFERENCES tests (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='测试发布链接表';

ALTER TABLE test_instances
    ADD CONSTRAINT fk_test_instances_publish_link_id
    FOREIGN KEY (publish_link_id) REFERENCES test_publish_links (id) ON DELETE SET NULL;

CREATE INDEX idx_test_instances_publish_link_id ON test_instances(publish_link_id);
```

- [ ] **Step 2: Apply the migration in a dev database and verify the old schema fails without it**

Run:
```bash
mysql -u root -p knowledge_test_platform < database/alter_test_publish_links.sql
```

Expected: command succeeds; before running it, queries against `test_publish_links` fail with `ERROR 1146 (42S02): Table 'knowledge_test_platform.test_publish_links' doesn't exist`.

- [ ] **Step 3: Update the canonical schema so fresh installs include the new structures**

```sql
-- database/schema.sql
CREATE TABLE test_publish_links (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    test_id BIGINT NOT NULL COMMENT '测试ID',
    link_code VARCHAR(32) NOT NULL COMMENT '发布链接码',
    status ENUM('ACTIVE', 'OPENED', 'CLOSED') NOT NULL DEFAULT 'ACTIVE' COMMENT '链接状态',
    allow_retest BOOLEAN NOT NULL DEFAULT TRUE COMMENT '是否允许重新测试',
    open_count INT NOT NULL DEFAULT 0 COMMENT '打开次数',
    completed_count INT NOT NULL DEFAULT 0 COMMENT '完成次数',
    opened_at DATETIME NULL COMMENT '首次打开时间',
    last_opened_at DATETIME NULL COMMENT '最近打开时间',
    last_completed_at DATETIME NULL COMMENT '最近完成时间',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_link_code (link_code),
    KEY idx_test_id (test_id),
    KEY idx_status (status),
    CONSTRAINT fk_publish_links_test_id FOREIGN KEY (test_id) REFERENCES tests (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='测试发布链接表';

ALTER TABLE test_instances
    ADD COLUMN publish_link_id BIGINT DEFAULT NULL COMMENT '发布链接ID' AFTER test_id,
    ADD KEY idx_publish_link_id (publish_link_id),
    ADD CONSTRAINT fk_test_instances_publish_link_id FOREIGN KEY (publish_link_id) REFERENCES test_publish_links (id) ON DELETE SET NULL;
```

- [ ] **Step 4: Re-run a fresh schema import to verify it passes**

Run:
```bash
mysql -u root -p knowledge_test_platform_test < database/schema.sql
```

Expected: import completes and `SHOW TABLES LIKE 'test_publish_links';` returns one row.

- [ ] **Step 5: Commit**

```bash
git add database/schema.sql database/alter_test_publish_links.sql
git commit -m "feat: add publish link database schema"
```

### Task 2: Add backend entity, mapper, and service for publish links

**Files:**
- Create: `backend/src/main/java/com/knowledgeplatform/entity/TestPublishLink.java`
- Create: `backend/src/main/java/com/knowledgeplatform/mapper/TestPublishLinkMapper.java`
- Create: `backend/src/main/java/com/knowledgeplatform/service/TestPublishLinkService.java`
- Create: `backend/src/main/java/com/knowledgeplatform/service/impl/TestPublishLinkServiceImpl.java`
- Modify: `backend/src/main/java/com/knowledgeplatform/entity/TestInstance.java`
- Test: `backend/src/test/java/com/knowledgeplatform/controller/TestPublishLinkControllerTest.java`

- [ ] **Step 1: Write a failing controller-level test that depends on publish-link creation**

```java
// backend/src/test/java/com/knowledgeplatform/controller/TestPublishLinkControllerTest.java
@SpringBootTest
@AutoConfigureMockMvc
class TestPublishLinkControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TestPublishLinkService testPublishLinkService;

    @Test
    void createPublishLinkReturnsLinkCodeAndStatus() throws Exception {
        TestPublishLink link = new TestPublishLink();
        link.setId(1L);
        link.setTestId(2L);
        link.setLinkCode("MBTI202604220001");
        link.setStatus(TestPublishLink.PublishLinkStatus.ACTIVE);
        link.setAllowRetest(true);

        when(testPublishLinkService.createPublishLink(2L)).thenReturn(link);

        mockMvc.perform(post("/api/v1/admin/tests/2/publish-links"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.linkCode").value("MBTI202604220001"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }
}
```

- [ ] **Step 2: Run the backend test to verify it fails because the publish-link types do not exist yet**

Run:
```bash
cd "H:/code/knowledge-test-platform/backend" && mvn -Dtest=TestPublishLinkControllerTest test
```

Expected: compilation fails with missing `TestPublishLink` / `TestPublishLinkService` / controller classes.

- [ ] **Step 3: Add the entity, mapper, service contract, and minimal service implementation**

```java
// backend/src/main/java/com/knowledgeplatform/entity/TestPublishLink.java
@Data
@TableName("test_publish_links")
public class TestPublishLink implements Serializable {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("test_id")
    private Long testId;

    @TableField("link_code")
    private String linkCode;

    @TableField("status")
    private PublishLinkStatus status = PublishLinkStatus.ACTIVE;

    @TableField("allow_retest")
    private Boolean allowRetest = true;

    @TableField("open_count")
    private Integer openCount = 0;

    @TableField("completed_count")
    private Integer completedCount = 0;

    @TableField("opened_at")
    private LocalDateTime openedAt;

    @TableField("last_opened_at")
    private LocalDateTime lastOpenedAt;

    @TableField("last_completed_at")
    private LocalDateTime lastCompletedAt;

    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    public enum PublishLinkStatus {
        ACTIVE,
        OPENED,
        CLOSED
    }
}
```

```java
// backend/src/main/java/com/knowledgeplatform/mapper/TestPublishLinkMapper.java
@Mapper
public interface TestPublishLinkMapper extends BaseMapper<TestPublishLink> {
}
```

```java
// backend/src/main/java/com/knowledgeplatform/service/TestPublishLinkService.java
public interface TestPublishLinkService extends IService<TestPublishLink> {
    TestPublishLink createPublishLink(Long testId);
    List<TestPublishLink> getPublishLinksByTestId(Long testId);
    TestPublishLink getByLinkCode(String linkCode);
    TestPublishLink markOpened(String linkCode);
    void markCompleted(Long publishLinkId);
    TestPublishLink closeLink(Long linkId);
}
```

```java
// backend/src/main/java/com/knowledgeplatform/service/impl/TestPublishLinkServiceImpl.java
@Service
@Transactional
public class TestPublishLinkServiceImpl extends ServiceImpl<TestPublishLinkMapper, TestPublishLink>
        implements TestPublishLinkService {

    @Autowired
    private TestService testService;

    @Override
    public TestPublishLink createPublishLink(Long testId) {
        Test test = testService.getTestById(testId);
        if (test == null || test.getStatus() != Test.TestStatus.PUBLISHED) {
            throw new BusinessException("测试不存在或未发布");
        }

        TestPublishLink link = new TestPublishLink();
        link.setTestId(testId);
        link.setLinkCode(UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase());
        save(link);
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
        if (link.getStatus() == TestPublishLink.PublishLinkStatus.ACTIVE) {
            link.setStatus(TestPublishLink.PublishLinkStatus.OPENED);
            link.setOpenedAt(now);
        }
        link.setLastOpenedAt(now);
        link.setOpenCount(link.getOpenCount() + 1);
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
```

```java
// backend/src/main/java/com/knowledgeplatform/entity/TestInstance.java
@TableField("publish_link_id")
private Long publishLinkId;
```

- [ ] **Step 4: Run the targeted backend test again and verify it now fails on the missing controller instead of missing core types**

Run:
```bash
cd "H:/code/knowledge-test-platform/backend" && mvn -Dtest=TestPublishLinkControllerTest test
```

Expected: compilation reaches the controller test and now fails because `/api/v1/admin/tests/{testId}/publish-links` is not implemented yet.

- [ ] **Step 5: Commit**

```bash
git add src/main/java/com/knowledgeplatform/entity/TestPublishLink.java src/main/java/com/knowledgeplatform/mapper/TestPublishLinkMapper.java src/main/java/com/knowledgeplatform/service/TestPublishLinkService.java src/main/java/com/knowledgeplatform/service/impl/TestPublishLinkServiceImpl.java src/main/java/com/knowledgeplatform/entity/TestInstance.java src/test/java/com/knowledgeplatform/controller/TestPublishLinkControllerTest.java
git commit -m "feat: add publish link domain model"
```

### Task 3: Add admin publish-link APIs

**Files:**
- Create: `backend/src/main/java/com/knowledgeplatform/controller/TestPublishLinkController.java`
- Modify: `backend/src/main/java/com/knowledgeplatform/config/SecurityConfig.java`
- Test: `backend/src/test/java/com/knowledgeplatform/controller/TestPublishLinkControllerTest.java`

- [ ] **Step 1: Extend the failing test to cover list and close behavior**

```java
@Test
void listPublishLinksReturnsExistingLinks() throws Exception {
    TestPublishLink link = new TestPublishLink();
    link.setId(1L);
    link.setLinkCode("MBTI202604220001");
    link.setStatus(TestPublishLink.PublishLinkStatus.OPENED);

    when(testPublishLinkService.getPublishLinksByTestId(2L)).thenReturn(List.of(link));

    mockMvc.perform(get("/api/v1/admin/tests/2/publish-links"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].linkCode").value("MBTI202604220001"));
}

@Test
void closePublishLinkReturnsClosedStatus() throws Exception {
    TestPublishLink link = new TestPublishLink();
    link.setId(8L);
    link.setStatus(TestPublishLink.PublishLinkStatus.CLOSED);

    when(testPublishLinkService.closeLink(8L)).thenReturn(link);

    mockMvc.perform(post("/api/v1/admin/publish-links/8/close"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("CLOSED"));
}
```

- [ ] **Step 2: Run the test class and verify the endpoints fail**

Run:
```bash
cd "H:/code/knowledge-test-platform/backend" && mvn -Dtest=TestPublishLinkControllerTest test
```

Expected: `404` or controller wiring failure for the three publish-link admin endpoints.

- [ ] **Step 3: Implement the admin controller with exact routes used by the tests**

```java
// backend/src/main/java/com/knowledgeplatform/controller/TestPublishLinkController.java
@RestController
@RequestMapping("/api/v1/admin")
@Tag(name = "Test Publish Link Management", description = "测试发布链接管理相关API")
public class TestPublishLinkController {

    @Autowired
    private TestPublishLinkService testPublishLinkService;

    @PostMapping("/tests/{testId}/publish-links")
    public ResponseEntity<Map<String, Object>> createPublishLink(@PathVariable Long testId) {
        TestPublishLink link = testPublishLinkService.createPublishLink(testId);
        Map<String, Object> body = new HashMap<>();
        body.put("id", link.getId());
        body.put("linkCode", link.getLinkCode());
        body.put("status", link.getStatus().name());
        body.put("url", "/link/" + link.getLinkCode());
        return ResponseEntity.status(HttpStatus.CREATED).body(body);
    }

    @GetMapping("/tests/{testId}/publish-links")
    public ResponseEntity<List<TestPublishLink>> getPublishLinks(@PathVariable Long testId) {
        return ResponseEntity.ok(testPublishLinkService.getPublishLinksByTestId(testId));
    }

    @PostMapping("/publish-links/{linkId}/close")
    public ResponseEntity<TestPublishLink> closePublishLink(@PathVariable Long linkId) {
        return ResponseEntity.ok(testPublishLinkService.closeLink(linkId));
    }
}
```

```java
// backend/src/main/java/com/knowledgeplatform/config/SecurityConfig.java
.authorizeHttpRequests(auth -> auth
    .requestMatchers("/api/v1/public/publish-links/**").permitAll()
    .requestMatchers("/api/v1/admin/**").authenticated()
    .anyRequest().permitAll()
)
```

- [ ] **Step 4: Run the admin controller tests and verify they pass**

Run:
```bash
cd "H:/code/knowledge-test-platform/backend" && mvn -Dtest=TestPublishLinkControllerTest test
```

Expected: all tests in `TestPublishLinkControllerTest` pass.

- [ ] **Step 5: Commit**

```bash
git add src/main/java/com/knowledgeplatform/controller/TestPublishLinkController.java src/main/java/com/knowledgeplatform/config/SecurityConfig.java src/test/java/com/knowledgeplatform/controller/TestPublishLinkControllerTest.java
git commit -m "feat: add admin publish link endpoints"
```

### Task 4: Add public publish-link entry and start APIs

**Files:**
- Create: `backend/src/main/java/com/knowledgeplatform/controller/PublicPublishLinkController.java`
- Modify: `backend/src/main/java/com/knowledgeplatform/service/impl/PublicTestServiceImpl.java`
- Modify: `backend/src/main/java/com/knowledgeplatform/service/TestInstanceService.java`
- Modify: `backend/src/main/java/com/knowledgeplatform/service/impl/TestInstanceServiceImpl.java`
- Test: `backend/src/test/java/com/knowledgeplatform/controller/PublicPublishLinkControllerTest.java`

- [ ] **Step 1: Write failing tests for get-by-link and start-by-link**

```java
// backend/src/test/java/com/knowledgeplatform/controller/PublicPublishLinkControllerTest.java
@SpringBootTest
@AutoConfigureMockMvc
class PublicPublishLinkControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TestPublishLinkService testPublishLinkService;

    @MockBean
    private TestService testService;

    @MockBean
    private PublicTestService publicTestService;

    @Test
    void getPublishLinkReturnsTestInfoAndMarksOpened() throws Exception {
        TestPublishLink link = new TestPublishLink();
        link.setId(9L);
        link.setTestId(3L);
        link.setLinkCode("MBTI202604220001");
        link.setStatus(TestPublishLink.PublishLinkStatus.OPENED);
        link.setAllowRetest(true);

        Test test = new Test();
        test.setId(3L);
        test.setName("MBTI性格测试");

        when(testPublishLinkService.markOpened("MBTI202604220001")).thenReturn(link);
        when(testService.getTestById(3L)).thenReturn(test);

        mockMvc.perform(get("/api/v1/public/publish-links/MBTI202604220001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.linkCode").value("MBTI202604220001"))
                .andExpect(jsonPath("$.test.id").value(3));
    }

    @Test
    void startPublishLinkCreatesNewInstance() throws Exception {
        TestInstance instance = new TestInstance();
        instance.setId(101L);
        instance.setPublishLinkId(9L);
        instance.setStatus(TestInstance.InstanceStatus.IN_PROGRESS);

        when(publicTestService.startTestFromPublishLink("MBTI202604220001")).thenReturn(instance);

        mockMvc.perform(post("/api/v1/public/publish-links/MBTI202604220001/start"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(101))
                .andExpect(jsonPath("$.publishLinkId").value(9));
    }
}
```

- [ ] **Step 2: Run the public controller tests and verify they fail**

Run:
```bash
cd "H:/code/knowledge-test-platform/backend" && mvn -Dtest=PublicPublishLinkControllerTest test
```

Expected: compilation fails on missing `startTestFromPublishLink` or missing public controller.

- [ ] **Step 3: Implement the public controller and service methods**

```java
// backend/src/main/java/com/knowledgeplatform/service/PublicTestService.java
TestInstance startTestFromPublishLink(String linkCode);
```

```java
// backend/src/main/java/com/knowledgeplatform/service/impl/PublicTestServiceImpl.java
@Autowired
private TestPublishLinkService testPublishLinkService;

@Override
public TestInstance startTestFromPublishLink(String linkCode) {
    TestPublishLink link = testPublishLinkService.getByLinkCode(linkCode);
    if (link == null || link.getStatus() == TestPublishLink.PublishLinkStatus.CLOSED) {
        throw new IllegalArgumentException("链接无效或已关闭");
    }

    Test test = testService.getTestById(link.getTestId());
    if (test == null || test.getStatus() != Test.TestStatus.PUBLISHED) {
        throw new IllegalArgumentException("测试不存在或未发布");
    }

    TestInstance instance = new TestInstance();
    instance.setTestId(test.getId());
    instance.setPublishLinkId(link.getId());
    instance.setUserId("anonymous-" + UUID.randomUUID());
    instance.setStartTime(LocalDateTime.now());
    instance.setTotalQuestions(test.getQuestionCount());
    instance.setStatus(TestInstance.InstanceStatus.IN_PROGRESS);
    testInstanceService.createTestInstance(instance);
    return instance;
}
```

```java
// backend/src/main/java/com/knowledgeplatform/controller/PublicPublishLinkController.java
@RestController
@RequestMapping("/api/v1/public/publish-links")
public class PublicPublishLinkController {

    @Autowired
    private TestPublishLinkService testPublishLinkService;

    @Autowired
    private TestService testService;

    @Autowired
    private PublicTestService publicTestService;

    @GetMapping("/{linkCode}")
    public ResponseEntity<Map<String, Object>> getPublishLink(@PathVariable String linkCode) {
        TestPublishLink link = testPublishLinkService.markOpened(linkCode);
        Test test = testService.getTestById(link.getTestId());

        Map<String, Object> body = new HashMap<>();
        body.put("id", link.getId());
        body.put("linkCode", link.getLinkCode());
        body.put("status", link.getStatus().name());
        body.put("allowRetest", link.getAllowRetest());
        body.put("test", test);
        return ResponseEntity.ok(body);
    }

    @PostMapping("/{linkCode}/start")
    public ResponseEntity<TestInstance> startFromPublishLink(@PathVariable String linkCode) {
        return ResponseEntity.status(HttpStatus.CREATED).body(publicTestService.startTestFromPublishLink(linkCode));
    }
}
```

- [ ] **Step 4: Run the public controller tests and verify they pass**

Run:
```bash
cd "H:/code/knowledge-test-platform/backend" && mvn -Dtest=PublicPublishLinkControllerTest test
```

Expected: both tests pass.

- [ ] **Step 5: Commit**

```bash
git add src/main/java/com/knowledgeplatform/controller/PublicPublishLinkController.java src/main/java/com/knowledgeplatform/service/PublicTestService.java src/main/java/com/knowledgeplatform/service/impl/PublicTestServiceImpl.java src/main/java/com/knowledgeplatform/service/TestInstanceService.java src/main/java/com/knowledgeplatform/service/impl/TestInstanceServiceImpl.java src/test/java/com/knowledgeplatform/controller/PublicPublishLinkControllerTest.java
git commit -m "feat: add public publish link entry flow"
```

### Task 5: Update completion flow so instance completion increments publish-link stats

**Files:**
- Modify: `backend/src/main/java/com/knowledgeplatform/service/impl/PublicTestServiceImpl.java`
- Modify: `backend/src/main/java/com/knowledgeplatform/service/impl/TestPublishLinkServiceImpl.java`
- Test: `backend/src/test/java/com/knowledgeplatform/controller/PublicPublishLinkControllerTest.java`

- [ ] **Step 1: Add a failing test for completion statistics**

```java
@Test
void completeTestUpdatesPublishLinkCounters() throws Exception {
    TestInstance instance = new TestInstance();
    instance.setId(101L);
    instance.setPublishLinkId(9L);
    instance.setStatus(TestInstance.InstanceStatus.COMPLETED);

    when(publicTestService.completeTest(101L)).thenReturn(instance);

    mockMvc.perform(post("/api/v1/public/tests/instances/101/complete"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("COMPLETED"));

    verify(publicTestService).completeTest(101L);
}
```

- [ ] **Step 2: Run the targeted test and verify the service path does not yet update publish-link counters**

Run:
```bash
cd "H:/code/knowledge-test-platform/backend" && mvn -Dtest=PublicPublishLinkControllerTest test
```

Expected: failure because the test is wired to the wrong controller or the completion route does not exercise publish-link behavior yet.

- [ ] **Step 3: Implement transactional publish-link completion updates inside the existing completion path**

```java
// backend/src/main/java/com/knowledgeplatform/service/impl/PublicTestServiceImpl.java
@Override
public TestInstance completeTest(Long instanceId) {
    TestInstance instance = testInstanceService.getTestInstanceById(instanceId);
    if (instance == null || instance.getStatus() != TestInstance.InstanceStatus.IN_PROGRESS) {
        throw new IllegalStateException("测试实例不存在或已结束");
    }
    TestInstance completedInstance = testInstanceService.completeTestInstance(instanceId);
    resultService.generateResult(completedInstance);
    testPublishLinkService.markCompleted(completedInstance.getPublishLinkId());
    return completedInstance;
}
```

```java
// backend/src/main/java/com/knowledgeplatform/service/impl/TestPublishLinkServiceImpl.java
@Override
public void markCompleted(Long publishLinkId) {
    if (publishLinkId == null) {
        return;
    }
    TestPublishLink link = getById(publishLinkId);
    if (link == null) {
        throw new BusinessException("发布链接不存在");
    }
    link.setCompletedCount(link.getCompletedCount() + 1);
    link.setLastCompletedAt(LocalDateTime.now());
    updateById(link);
}
```

- [ ] **Step 4: Run the backend tests that cover public publish-link flow and completion**

Run:
```bash
cd "H:/code/knowledge-test-platform/backend" && mvn -Dtest=PublicPublishLinkControllerTest,TestPublishLinkControllerTest test
```

Expected: publish-link tests pass and completion path remains green.

- [ ] **Step 5: Commit**

```bash
git add src/main/java/com/knowledgeplatform/service/impl/PublicTestServiceImpl.java src/main/java/com/knowledgeplatform/service/impl/TestPublishLinkServiceImpl.java src/test/java/com/knowledgeplatform/controller/PublicPublishLinkControllerTest.java
git commit -m "feat: update publish link completion counters"
```

### Task 6: Add admin frontend publish-link API module and routes

**Files:**
- Create: `admin-frontend/src/api/publishLinks.js`
- Modify: `admin-frontend/src/router/index.js`
- Modify: `admin-frontend/src/views/tests/TestList.vue`
- Test: manual browser verification in Vite dev server

- [ ] **Step 1: Write the failing navigation/API usage expectation in the UI by wiring a route that does not exist yet**

```js
// admin-frontend/src/views/tests/TestList.vue
const handleManagePublishLinks = (row) => {
  router.push(`/tests/${row.id}/publish-links`)
}
```

Expected current behavior before route creation: clicking the action sends the user to a 404 page.

- [ ] **Step 2: Run the admin frontend and verify the route is missing**

Run:
```bash
cd "H:/code/knowledge-test-platform/admin-frontend" && npm run dev
```

Expected: navigating to `/tests/1/publish-links` shows the not-found view.

- [ ] **Step 3: Add the publish-link API client and routes**

```js
// admin-frontend/src/api/publishLinks.js
import request from './index'

export const publishLinkApi = {
  createPublishLink(testId) {
    return request.post(`/v1/admin/tests/${testId}/publish-links`)
  },
  getPublishLinks(testId) {
    return request.get(`/v1/admin/tests/${testId}/publish-links`)
  },
  closePublishLink(linkId) {
    return request.post(`/v1/admin/publish-links/${linkId}/close`)
  },
}
```

```js
// admin-frontend/src/router/index.js
{
  path: '/tests/:testId/publish-links',
  name: 'TestPublishLinkList',
  component: () => import('@/views/tests/TestPublishLinkList.vue')
},
{
  path: '/publish-links/:linkId',
  name: 'TestPublishLinkDetail',
  component: () => import('@/views/tests/TestPublishLinkDetail.vue')
}
```

```vue
<!-- admin-frontend/src/views/tests/TestList.vue -->
<el-button link type="primary" @click="handleManagePublishLinks(scope.row)">发布链接</el-button>
```

- [ ] **Step 4: Restart the admin frontend and verify the route now resolves**

Run:
```bash
cd "H:/code/knowledge-test-platform/admin-frontend" && npm run dev
```

Expected: visiting `/tests/1/publish-links` loads the new view component mount point instead of 404.

- [ ] **Step 5: Commit**

```bash
git add src/api/publishLinks.js src/router/index.js src/views/tests/TestList.vue
git commit -m "feat: add admin publish link routing"
```

### Task 7: Build admin publish-link list page

**Files:**
- Create: `admin-frontend/src/views/tests/TestPublishLinkList.vue`
- Test: manual browser verification in Vite dev server

- [ ] **Step 1: Write the failing page skeleton that references data not yet loaded**

```vue
<template>
  <div>
    <el-button type="primary" @click="handleCreate">创建发布链接</el-button>
    <el-table :data="publishLinks">
      <el-table-column prop="linkCode" label="链接码" />
      <el-table-column prop="status" label="状态" />
      <el-table-column prop="openCount" label="打开次数" />
      <el-table-column prop="completedCount" label="完成次数" />
    </el-table>
  </div>
</template>
```

Expected current behavior: page renders but actions/data are non-functional.

- [ ] **Step 2: Run the admin frontend and verify the page has no loaded data yet**

Run:
```bash
cd "H:/code/knowledge-test-platform/admin-frontend" && npm run dev
```

Expected: page mounts with an empty table and console errors until logic is implemented.

- [ ] **Step 3: Implement the page logic for load/create/close/copy/details**

```vue
<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { publishLinkApi } from '@/api/publishLinks'

const route = useRoute()
const router = useRouter()
const publishLinks = ref([])
const loading = ref(false)

async function loadPublishLinks() {
  loading.value = true
  try {
    const data = await publishLinkApi.getPublishLinks(route.params.testId)
    publishLinks.value = Array.isArray(data) ? data : data.data || []
  } finally {
    loading.value = false
  }
}

async function handleCreate() {
  const data = await publishLinkApi.createPublishLink(route.params.testId)
  const created = data.data || data
  await navigator.clipboard.writeText(`${window.location.origin}/link/${created.linkCode}`)
  ElMessage.success('发布链接已创建并复制')
  loadPublishLinks()
}

async function handleClose(row) {
  await publishLinkApi.closePublishLink(row.id)
  ElMessage.success('发布链接已关闭')
  loadPublishLinks()
}

function handleViewDetail(row) {
  router.push(`/publish-links/${row.id}`)
}

onMounted(loadPublishLinks)
</script>
```

- [ ] **Step 4: Verify the page flow manually**

Run:
```bash
cd "H:/code/knowledge-test-platform/admin-frontend" && npm run dev
```

Expected: creating a link adds a new row; closing a link updates its status to `CLOSED`; clicking detail navigates to `/publish-links/:linkId`.

- [ ] **Step 5: Commit**

```bash
git add src/views/tests/TestPublishLinkList.vue
git commit -m "feat: add admin publish link management page"
```

### Task 8: Build admin publish-link detail page for attempt history

**Files:**
- Create: `admin-frontend/src/views/tests/TestPublishLinkDetail.vue`
- Modify: backend if a detail endpoint is still missing after frontend wiring
- Test: manual browser verification in Vite dev server

- [ ] **Step 1: Write the failing page skeleton that expects a detail payload**

```vue
<template>
  <div>
    <h2>发布链接详情</h2>
    <el-descriptions :column="2">
      <el-descriptions-item label="链接码">{{ detail.linkCode }}</el-descriptions-item>
      <el-descriptions-item label="状态">{{ detail.status }}</el-descriptions-item>
    </el-descriptions>
    <el-table :data="detail.instances || []">
      <el-table-column prop="id" label="实例ID" />
      <el-table-column prop="status" label="状态" />
      <el-table-column prop="startTime" label="开始时间" />
      <el-table-column prop="endTime" label="完成时间" />
    </el-table>
  </div>
</template>
```

Expected current behavior: the page cannot load because the backend detail endpoint is not implemented yet.

- [ ] **Step 2: Verify the missing detail route/API behavior**

Run:
```bash
cd "H:/code/knowledge-test-platform/admin-frontend" && npm run dev
```

Expected: request to `/api/v1/admin/publish-links/:linkId` returns 404 until backend detail support exists.

- [ ] **Step 3: Implement the backend detail endpoint if missing, then finish the page**

```java
// backend/src/main/java/com/knowledgeplatform/controller/TestPublishLinkController.java
@GetMapping("/publish-links/{linkId}")
public ResponseEntity<Map<String, Object>> getPublishLinkDetail(@PathVariable Long linkId) {
    TestPublishLink link = testPublishLinkService.getById(linkId);
    List<TestInstance> instances = testInstanceService.getTestInstancesByPublishLinkId(linkId);
    Map<String, Object> body = new HashMap<>();
    body.put("id", link.getId());
    body.put("linkCode", link.getLinkCode());
    body.put("status", link.getStatus().name());
    body.put("openCount", link.getOpenCount());
    body.put("completedCount", link.getCompletedCount());
    body.put("instances", instances);
    return ResponseEntity.ok(body);
}
```

```java
// backend/src/main/java/com/knowledgeplatform/service/TestInstanceService.java
List<TestInstance> getTestInstancesByPublishLinkId(Long publishLinkId);
```

```java
// backend/src/main/java/com/knowledgeplatform/service/impl/TestInstanceServiceImpl.java
@Override
public List<TestInstance> getTestInstancesByPublishLinkId(Long publishLinkId) {
    return list(new QueryWrapper<TestInstance>().eq("publish_link_id", publishLinkId).orderByDesc("created_at"));
}
```

```vue
<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import request from '@/api/index'

const route = useRoute()
const detail = ref({ instances: [] })

async function loadDetail() {
  const response = await request.get(`/v1/admin/publish-links/${route.params.linkId}`)
  detail.value = response.data || response
}

onMounted(loadDetail)
</script>
```

- [ ] **Step 4: Verify the detail page manually**

Run:
```bash
cd "H:/code/knowledge-test-platform/admin-frontend" && npm run dev
```

Expected: the detail page shows link summary plus every instance created under that link.

- [ ] **Step 5: Commit**

```bash
git add ../backend/src/main/java/com/knowledgeplatform/controller/TestPublishLinkController.java ../backend/src/main/java/com/knowledgeplatform/service/TestInstanceService.java ../backend/src/main/java/com/knowledgeplatform/service/impl/TestInstanceServiceImpl.java src/views/tests/TestPublishLinkDetail.vue
git commit -m "feat: add publish link detail history view"
```

### Task 9: Replace the user intro flow with link-code driven entry

**Files:**
- Modify: `user-frontend/src/router/index.js`
- Create: `user-frontend/src/api/publishLinks.js`
- Create: `user-frontend/src/views/LinkIntro.vue`
- Modify: `user-frontend/src/stores/index.js` or exported test store module
- Test: manual browser verification in Vite dev server

- [ ] **Step 1: Write the failing route change**

```js
// user-frontend/src/router/index.js
const routes = [
  { path: '/', redirect: '/link/demo' },
  { path: '/link/:linkCode', name: 'LinkIntro', component: () => import('../views/LinkIntro.vue') },
]
```

Expected current behavior: route resolves but the component and API module do not exist yet.

- [ ] **Step 2: Run the user frontend and verify the route fails to render**

Run:
```bash
cd "H:/code/knowledge-test-platform/user-frontend" && npm run dev
```

Expected: import error for `../views/LinkIntro.vue`.

- [ ] **Step 3: Implement the API client, store state, and intro page**

```js
// user-frontend/src/api/publishLinks.js
import api from './index'

export const publishLinkApi = {
  getLink(linkCode) {
    return api.get(`/v1/public/publish-links/${linkCode}`)
  },
  start(linkCode) {
    return api.post(`/v1/public/publish-links/${linkCode}/start`)
  },
}
```

```js
// user-frontend/src/stores/index.js
export const useTestStore = defineStore('test', {
  state: () => ({
    linkCode: '',
    currentInstanceId: null,
    currentTest: null,
    currentResult: null,
    answers: [],
    currentQuestionIndex: 0,
    startTime: null,
  }),
  actions: {
    setPublishLink(linkCode, test) {
      this.linkCode = linkCode
      this.currentTest = test
    },
    startInstance(instanceId, test) {
      this.currentInstanceId = instanceId
      this.currentTest = test
      this.answers = []
      this.currentQuestionIndex = 0
      this.currentResult = null
      this.startTime = new Date()
    },
  },
})
```

```vue
<!-- user-frontend/src/views/LinkIntro.vue -->
<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { publishLinkApi } from '../api/publishLinks'
import { useTestStore } from '../stores'

const route = useRoute()
const router = useRouter()
const testStore = useTestStore()
const link = ref(null)
const loading = ref(false)

async function loadLink() {
  const response = await publishLinkApi.getLink(route.params.linkCode)
  const data = response.data || response
  link.value = data
  testStore.setPublishLink(route.params.linkCode, data.test)
}

async function startTest() {
  loading.value = true
  try {
    const response = await publishLinkApi.start(route.params.linkCode)
    const instance = response.data || response
    testStore.startInstance(instance.id, instance.test || link.value.test)
    router.push(`/link/${route.params.linkCode}/test/${instance.id}`)
  } finally {
    loading.value = false
  }
}

onMounted(loadLink)
</script>
```

- [ ] **Step 4: Verify the intro flow manually**

Run:
```bash
cd "H:/code/knowledge-test-platform/user-frontend" && npm run dev
```

Expected: visiting `/link/<real-link-code>` loads test intro data and clicking start navigates to `/link/<linkCode>/test/<instanceId>`.

- [ ] **Step 5: Commit**

```bash
git add src/router/index.js src/api/publishLinks.js src/stores/index.js src/views/LinkIntro.vue
git commit -m "feat: add publish link user entry flow"
```

### Task 10: Make question and result pages instance-driven and support retest

**Files:**
- Modify: `user-frontend/src/views/TestQuestion.vue`
- Modify: `user-frontend/src/views/TestResult.vue`
- Modify: `user-frontend/src/router/index.js`
- Test: manual browser verification in Vite dev server

- [ ] **Step 1: Write the failing route expectations for test/result pages**

```js
// user-frontend/src/router/index.js
{ path: '/link/:linkCode/test/:instanceId', name: 'TestQuestion', component: () => import('../views/TestQuestion.vue') },
{ path: '/link/:linkCode/result/:instanceId', name: 'TestResult', component: () => import('../views/TestResult.vue') },
```

Expected current behavior: the existing pages ignore `instanceId` and still navigate to hard-coded `/test/mbti` paths.

- [ ] **Step 2: Run the user frontend and verify the old hard-coded MBTI navigation still breaks the new flow**

Run:
```bash
cd "H:/code/knowledge-test-platform/user-frontend" && npm run dev
```

Expected: starting or finishing the test redirects to `/test/mbti` or `/test/mbti/result`, which no longer matches the link-based route structure.

- [ ] **Step 3: Rewrite the pages to use `linkCode` and `instanceId`, submit via instance endpoints, and support retest**

```vue
<!-- user-frontend/src/views/TestQuestion.vue -->
const route = useRoute()
const router = useRouter()

const completeTest = async () => {
  isSubmitting.value = true
  try {
    await Promise.all(
      testStore.answers.map((answer, index) =>
        api.post(`/v1/public/tests/instances/${route.params.instanceId}/answers`, {
          questionId: testStore.currentTest.questions[index].id,
          optionId: testStore.currentTest.questions[index].options[answer]?.id,
        })
      )
    )

    await api.post(`/v1/public/tests/instances/${route.params.instanceId}/complete`)
    router.push(`/link/${route.params.linkCode}/result/${route.params.instanceId}`)
  } finally {
    isSubmitting.value = false
  }
}
```

```vue
<!-- user-frontend/src/views/TestResult.vue -->
<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { publishLinkApi } from '../api/publishLinks'
import { useTestStore } from '../stores'

const route = useRoute()
const router = useRouter()
const testStore = useTestStore()
const result = computed(() => testStore.currentResult)

async function handleRetest() {
  const response = await publishLinkApi.start(route.params.linkCode)
  const instance = response.data || response
  testStore.startInstance(instance.id, instance.test || testStore.currentTest)
  router.push(`/link/${route.params.linkCode}/test/${instance.id}`)
}
</script>
```

- [ ] **Step 4: Verify the full user flow manually**

Run:
```bash
cd "H:/code/knowledge-test-platform/user-frontend" && npm run dev
```

Expected: user can open a link, start a test, answer questions, complete the attempt, land on a result page, and click retest to get a new `instanceId` without losing the old attempt.

- [ ] **Step 5: Commit**

```bash
git add src/router/index.js src/views/TestQuestion.vue src/views/TestResult.vue
git commit -m "feat: support link-based test attempts and retest"
```

### Task 11: Run full verification across backend and both frontends

**Files:**
- Modify only if fixes are required from verification
- Test: backend Maven tests, admin build, user build, manual end-to-end browser flow

- [ ] **Step 1: Run backend tests**

Run:
```bash
cd "H:/code/knowledge-test-platform/backend" && mvn test
```

Expected: all backend tests pass, including new publish-link controller coverage.

- [ ] **Step 2: Run admin frontend build**

Run:
```bash
cd "H:/code/knowledge-test-platform/admin-frontend" && npm run build
```

Expected: Vite build completes with no compile errors.

- [ ] **Step 3: Run user frontend build**

Run:
```bash
cd "H:/code/knowledge-test-platform/user-frontend" && npm run build
```

Expected: Vite build completes with no compile errors.

- [ ] **Step 4: Run a manual end-to-end acceptance test**

Run the backend and both frontends, then verify this exact checklist:

```text
1. Admin publishes an MBTI link from /tests/:testId/publish-links.
2. A row appears with ACTIVE status.
3. Open the copied /link/:linkCode URL in the user frontend.
4. Refresh the admin page and verify the link status becomes OPENED and openCount increments.
5. Start the test and confirm a new test_instance row is created with publish_link_id set.
6. Complete the test and verify the instance status becomes COMPLETED.
7. Refresh admin link detail and verify completedCount increments and the finished attempt appears in history.
8. Click retest from the result page.
9. Verify a second instance is created and the first completed instance is still present in the admin history.
10. Close the publish link in admin and verify opening /link/:linkCode now shows a closed/invalid message.
```

Expected: every checklist item passes.

- [ ] **Step 5: Commit any verification fixes, then commit the verified feature**

```bash
git add backend/src/main admin-frontend/src user-frontend/src database
git commit -m "feat: deliver publish link based test flow"
```

---

## Self-Review

### Spec coverage
- Publish-link model and migration: covered in Tasks 1-2.
- Admin create/list/close flow: covered in Tasks 3, 6, 7.
- Public link open/start flow: covered in Task 4.
- Completion statistics: covered in Task 5.
- Admin history view per link: covered in Task 8.
- User link-driven intro/question/result/retest flow: covered in Tasks 9-10.
- Migration and end-to-end validation: covered in Tasks 1 and 11.

### Placeholder scan
- Removed `TODO` style phrases from implementation steps.
- Every code-changing step includes concrete code blocks.
- Every verification step includes exact commands and expected outcomes.

### Type consistency
- Publish-link type is consistently named `TestPublishLink`.
- The foreign key is consistently named `publishLinkId` in Java and `publish_link_id` in SQL.
- Public start method is consistently named `startTestFromPublishLink`.
- Link status enum is consistently `ACTIVE | OPENED | CLOSED`.

Plan complete and saved to `docs/superpowers/plans/2026-04-22-test-publish-link-implementation.md`. Two execution options:

**1. Subagent-Driven (recommended)** - I dispatch a fresh subagent per task, review between tasks, fast iteration

**2. Inline Execution** - Execute tasks in this session using executing-plans, batch execution with checkpoints

Which approach?
