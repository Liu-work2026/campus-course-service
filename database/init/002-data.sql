INSERT IGNORE INTO sys_user (username, password_hash, role, status) VALUES
('student', 'TFhG8ASpzhv/LkuAb0za4w==:vJmt8/MU381kurUFY1P/Yd3PgwWzUrcVt+oyv3tzskE=', 'STUDENT', 1),
('admin', 'MRj5AMYLOyC4Y9YqXwviBw==:n8oW2vTF0R/PAMSxO1v3XEs7yuxxTZ1DgXv274FKMOM=', 'ADMIN', 1);

INSERT IGNORE INTO course_category (name, sort_order) VALUES
('计算机与软件', 10),
('数学与统计', 20),
('外语与通识', 30);

INSERT INTO course (category_id, name, summary, description, teacher_name, capacity, status)
SELECT category_id, name, summary, description, teacher_name, capacity, status
FROM (
    SELECT 1 AS category_id, '数据结构' AS name, '线性表、树、图及基础算法' AS summary,
           '面向软件工程专业的核心课程，覆盖常用数据结构与算法。' AS description,
           '张老师' AS teacher_name, 80 AS capacity, 1 AS status
    UNION ALL
    SELECT 1, '数据库原理', '关系模型、SQL、事务与索引',
           '学习关系数据库设计、SQL 查询、事务和索引优化。', '李老师', 70, 1
    UNION ALL
    SELECT 1, '计算机网络', '网络分层、TCP/IP 与 HTTP',
           '介绍计算机网络分层模型和常见协议。', '王老师', 75, 1
    UNION ALL
    SELECT 1, '操作系统', '进程、内存、文件系统与并发',
           '介绍操作系统核心机制与并发编程基础。', '陈老师', 65, 1
    UNION ALL
    SELECT 1, '机器学习基础', '监督学习、模型训练与评估基础',
           '介绍常见机器学习模型和基础评估方法。', '赵老师', 60, 1
    UNION ALL
    SELECT 2, '概率论与数理统计', '概率分布、估计与假设检验',
           '面向数据分析与算法学习的基础数学课程。', '周老师', 90, 1
    UNION ALL
    SELECT 3, '大学英语', '大学英语综合能力训练',
           '训练英语阅读、写作和沟通能力。', '孙老师', 100, 1
    UNION ALL
    SELECT 3, '人工智能导论', '人工智能基础概念与典型应用',
           '介绍人工智能的发展、基本概念和典型应用。', '钱老师', 120, 1
) seed
WHERE NOT EXISTS (
    SELECT 1 FROM course c WHERE c.name = seed.name
);
