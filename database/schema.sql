-- ==================================================
-- 知识付费答题平台数据库Schema
-- 创建时间: 2026-04-21
-- 数据库引擎: InnoDB
-- 字符集: utf8mb4
-- ==================================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS knowledge_test_platform
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

-- 使用数据库
USE knowledge_test_platform;

-- ==================================================
-- 1. 测试表(tests)
-- 存储测试的基本信息
-- ==================================================
CREATE TABLE tests (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    name VARCHAR(100) NOT NULL COMMENT '测试名称',
    description TEXT COMMENT '测试描述',
    type ENUM('MBTI', 'PERSONALITY', 'CAREER', 'KNOWLEDGE') NOT NULL COMMENT '测试类型',
    status ENUM('DRAFT', 'PUBLISHED', 'ARCHIVED') DEFAULT 'DRAFT' COMMENT '测试状态',
    price DECIMAL(10,2) DEFAULT 0.00 COMMENT '测试价格',
    duration INT DEFAULT 30 COMMENT '测试时长(分钟)',
    question_count INT DEFAULT 0 COMMENT '题目数量',
    pass_score INT DEFAULT 60 COMMENT '及格分数',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    created_by VARCHAR(50) DEFAULT 'system' COMMENT '创建人',
    updated_by VARCHAR(50) DEFAULT 'system' COMMENT '更新人',
    PRIMARY KEY (id),
    KEY idx_type (type),
    KEY idx_status (status),
    KEY idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='测试表';

-- ==================================================
-- 2. 题目表(questions)
-- 存储测试题目信息
-- ==================================================
CREATE TABLE questions (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    test_id BIGINT NOT NULL COMMENT '测试ID',
    question_text TEXT NOT NULL COMMENT '题目内容',
    question_type ENUM('SINGLE_CHOICE', 'MULTIPLE_CHOICE', 'TEXT', 'SCALE') DEFAULT 'SINGLE_CHOICE' COMMENT '题目类型',
    dimension VARCHAR(20) DEFAULT NULL COMMENT 'MBTI维度(E/I, S/N, T/F, J/P)',
    direction TINYINT DEFAULT 1 COMMENT '方向(1:正向, -1:反向)',
    sort_order INT DEFAULT 0 COMMENT '排序序号',
    is_required BOOLEAN DEFAULT TRUE COMMENT '是否必答',
    status ENUM('ACTIVE', 'INACTIVE') DEFAULT 'ACTIVE' COMMENT '状态',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_test_id (test_id),
    KEY idx_dimension (dimension),
    KEY idx_sort_order (sort_order),
    CONSTRAINT fk_questions_test_id FOREIGN KEY (test_id) REFERENCES tests (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='题目表';

-- ==================================================
-- 3. 选项表(options)
-- 存储题目的选项信息
-- ==================================================
CREATE TABLE options (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    question_id BIGINT NOT NULL COMMENT '题目ID',
    option_text VARCHAR(500) NOT NULL COMMENT '选项内容',
    option_value VARCHAR(50) NOT NULL COMMENT '选项值',
    score INT DEFAULT 0 COMMENT '得分',
    dimension VARCHAR(20) DEFAULT NULL COMMENT 'MBTI维度',
    sort_order INT DEFAULT 0 COMMENT '排序序号',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_question_id (question_id),
    KEY idx_option_value (option_value),
    CONSTRAINT fk_options_question_id FOREIGN KEY (question_id) REFERENCES questions (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='选项表';

-- ==================================================
-- 4. 测试发布链接表(test_publish_links)
-- 存储管理员创建的测试发布链接
-- ==================================================
CREATE TABLE test_publish_links (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    test_id BIGINT NOT NULL COMMENT '测试ID',
    link_code VARCHAR(32) NOT NULL COMMENT '发布链接码',
    status ENUM('ACTIVE', 'OPENED', 'CLOSED') NOT NULL DEFAULT 'ACTIVE' COMMENT '链接状态',
    allow_retest BOOLEAN NOT NULL DEFAULT TRUE COMMENT '是否允许重新测试',
    open_count INT NOT NULL DEFAULT 0 COMMENT '打开次数',
    completed_count INT NOT NULL DEFAULT 0 COMMENT '完成次数',
    opened_at DATETIME DEFAULT NULL COMMENT '首次打开时间',
    last_opened_at DATETIME DEFAULT NULL COMMENT '最近打开时间',
    last_completed_at DATETIME DEFAULT NULL COMMENT '最近完成时间',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_link_code (link_code),
    KEY idx_test_id (test_id),
    KEY idx_status (status),
    CONSTRAINT fk_publish_links_test_id FOREIGN KEY (test_id) REFERENCES tests (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='测试发布链接表';

-- ==================================================
-- 5. 测试实例表(test_instances)
-- 存储用户参与的测试实例
-- ==================================================
CREATE TABLE test_instances (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    test_id BIGINT NOT NULL COMMENT '测试ID',
    publish_link_id BIGINT DEFAULT NULL COMMENT '发布链接ID',
    user_id VARCHAR(100) DEFAULT NULL COMMENT '用户ID',
    user_name VARCHAR(100) DEFAULT NULL COMMENT '用户姓名',
    user_email VARCHAR(100) DEFAULT NULL COMMENT '用户邮箱',
    instance_code VARCHAR(32) DEFAULT NULL COMMENT '实例代码（用于一次性链接）',
    start_time DATETIME DEFAULT NULL COMMENT '开始时间',
    end_time DATETIME DEFAULT NULL COMMENT '结束时间',
    status ENUM('ACTIVE', 'USED', 'IN_PROGRESS', 'COMPLETED', 'EXPIRED') DEFAULT 'ACTIVE' COMMENT '状态',
    used_at DATETIME DEFAULT NULL COMMENT '使用时间',
    current_question INT DEFAULT 1 COMMENT '当前题目序号',
    total_questions INT DEFAULT 0 COMMENT '总题目数',
    time_spent INT DEFAULT 0 COMMENT '已用时间(秒)',
    ip_address VARCHAR(45) DEFAULT NULL COMMENT 'IP地址',
    user_agent TEXT DEFAULT NULL COMMENT '用户代理',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_instance_code (instance_code),
    KEY idx_test_id (test_id),
    KEY idx_publish_link_id (publish_link_id),
    KEY idx_user_id (user_id),
    KEY idx_status (status),
    KEY idx_start_time (start_time),
    CONSTRAINT fk_test_instances_test_id FOREIGN KEY (test_id) REFERENCES tests (id) ON DELETE CASCADE,
    CONSTRAINT fk_test_instances_publish_link_id FOREIGN KEY (publish_link_id) REFERENCES test_publish_links (id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='测试实例表';

-- ==================================================
-- 6. 答题记录表(answers)
-- 存储用户的答题记录
-- ==================================================
CREATE TABLE answers (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    test_instance_id BIGINT NOT NULL COMMENT '测试实例ID',
    question_id BIGINT NOT NULL COMMENT '题目ID',
    option_id BIGINT DEFAULT NULL COMMENT '选项ID',
    answer_text TEXT DEFAULT NULL COMMENT '答案内容',
    score INT DEFAULT 0 COMMENT '得分',
    time_spent INT DEFAULT 0 COMMENT '答题用时(秒)',
    is_correct BOOLEAN DEFAULT NULL COMMENT '是否正确',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_test_instance_id (test_instance_id),
    KEY idx_question_id (question_id),
    KEY idx_option_id (option_id),
    UNIQUE KEY uk_test_instance_question (test_instance_id, question_id),
    CONSTRAINT fk_answers_test_instance_id FOREIGN KEY (test_instance_id) REFERENCES test_instances (id) ON DELETE CASCADE,
    CONSTRAINT fk_answers_question_id FOREIGN KEY (question_id) REFERENCES questions (id) ON DELETE CASCADE,
    CONSTRAINT fk_answers_option_id FOREIGN KEY (option_id) REFERENCES options (id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='答题记录表';

-- ==================================================
-- 7. 测试结果表(results)
-- 存储测试结果
-- ==================================================
CREATE TABLE results (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    test_instance_id BIGINT NOT NULL COMMENT '测试实例ID',
    test_id BIGINT NOT NULL COMMENT '测试ID',
    user_id VARCHAR(100) NOT NULL COMMENT '用户ID',
    total_score INT DEFAULT 0 COMMENT '总分',
    max_score INT DEFAULT 0 COMMENT '满分',
    percentage DECIMAL(5,2) DEFAULT 0.00 COMMENT '百分比',
    mbti_type VARCHAR(4) DEFAULT NULL COMMENT 'MBTI类型',
    mbti_scores JSON DEFAULT NULL COMMENT 'MBTI各维度得分',
    personality_description TEXT DEFAULT NULL COMMENT '性格描述',
    career_suggestions TEXT DEFAULT NULL COMMENT '职业建议',
    strengths TEXT DEFAULT NULL COMMENT '优势',
    weaknesses TEXT DEFAULT NULL COMMENT '劣势',
    recommendations TEXT DEFAULT NULL COMMENT '建议',
    completed_at DATETIME NOT NULL COMMENT '完成时间',
    report_url VARCHAR(500) DEFAULT NULL COMMENT '报告URL',
    share_code VARCHAR(50) DEFAULT NULL COMMENT '分享码',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_test_instance_id (test_instance_id),
    KEY idx_user_id (user_id),
    KEY idx_mbti_type (mbti_type),
    KEY idx_completed_at (completed_at),
    UNIQUE KEY uk_test_instance_id (test_instance_id),
    CONSTRAINT fk_results_test_instance_id FOREIGN KEY (test_instance_id) REFERENCES test_instances (id) ON DELETE CASCADE,
    CONSTRAINT fk_results_test_id FOREIGN KEY (test_id) REFERENCES tests (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='测试结果表';

-- ==================================================
-- 创建索引
-- ==================================================

-- 为常用查询创建复合索引
CREATE INDEX idx_test_instances_user_status ON test_instances(user_id, status);
CREATE INDEX idx_answers_question_score ON answers(question_id, score);
CREATE INDEX idx_results_user_completed ON results(user_id, completed_at);
CREATE INDEX idx_results_mbti_completed ON results(mbti_type, completed_at);

-- ==================================================
-- 存储过程：计算测试结果
-- ==================================================
DELIMITER //

CREATE PROCEDURE CalculateTestResult(IN p_test_instance_id BIGINT)
BEGIN
    DECLARE v_total_score INT DEFAULT 0;
    DECLARE v_max_score INT DEFAULT 0;
    DECLARE v_percentage DECIMAL(5,2) DEFAULT 0.00;
    DECLARE v_mbti_scores JSON DEFAULT NULL;

    -- 计算总分和满分
    SELECT SUM(score), SUM(CASE WHEN score > 0 THEN score ELSE 0 END)
    INTO v_total_score, v_max_score
    FROM answers
    WHERE test_instance_id = p_test_instance_id;

    -- 计算百分比
    IF v_max_score > 0 THEN
        SET v_percentage = (v_total_score / v_max_score) * 100;
    END IF;

    -- TODO: 计算MBTI各维度得分
    -- 这里需要根据具体业务逻辑实现MBTI计分算法

    -- 更新结果表
    INSERT INTO results (
        test_instance_id,
        test_id,
        user_id,
        total_score,
        max_score,
        percentage,
        completed_at
    )
    SELECT
        p_test_instance_id,
        ti.test_id,
        ti.user_id,
        v_total_score,
        v_max_score,
        v_percentage,
        NOW()
    FROM test_instances ti
    WHERE ti.id = p_test_instance_id
    ON DUPLICATE KEY UPDATE
        total_score = v_total_score,
        max_score = v_max_score,
        percentage = v_percentage,
        updated_at = NOW();

END //

DELIMITER ;

-- ==================================================
-- 触发器：更新测试题目数量
-- ==================================================
DELIMITER //

CREATE TRIGGER update_test_question_count_insert
    AFTER INSERT ON questions
    FOR EACH ROW
BEGIN
    UPDATE tests
    SET question_count = question_count + 1
    WHERE id = NEW.test_id;
END //

CREATE TRIGGER update_test_question_count_delete
    AFTER DELETE ON questions
    FOR EACH ROW
BEGIN
    UPDATE tests
    SET question_count = question_count - 1
    WHERE id = OLD.test_id;
END //

DELIMITER ;

-- ==================================================
-- 视图：测试统计视图
-- ==================================================

CREATE VIEW test_statistics AS
SELECT
    t.id as test_id,
    t.name as test_name,
    t.type as test_type,
    t.question_count,
    COUNT(DISTINCT ti.id) as total_instances,
    COUNT(DISTINCT ti.user_id) as unique_users,
    AVG(r.percentage) as avg_score,
    COUNT(r.id) as completed_tests
FROM tests t
LEFT JOIN test_instances ti ON t.id = ti.test_id
LEFT JOIN results r ON ti.id = r.test_instance_id
WHERE t.status = 'PUBLISHED'
GROUP BY t.id, t.name, t.type, t.question_count;

-- ==================================================
-- 结束
-- ==================================================

SELECT '数据库schema创建完成' as message;