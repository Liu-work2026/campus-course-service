# 项目日志

| 日期 | 阶段 | 完成内容 | 验证方式 | 实际结果 | 问题与处理 |
| --- | --- | --- | --- | --- | --- |
| 2026-11-26 | 初始化 | 创建 Spring Boot 3.5.16、MyBatis-Plus 3.5.18.1 项目骨架 | `mvnw.cmd test` | 成功，5 个测试通过 | Maven Wrapper 初版版本参数被 Windows 拆分，修正 distributionUrl 后通过 |
| 2026-11-26 | 数据库 | 创建 MySQL 8.4 Compose 与 6 张业务表 | `docker compose up --wait`、`SHOW TABLES` | 容器 healthy，6 张表存在 | Compose 无法从中文目录推导项目名，显式设置 `name` 后通过 |
| 2026-11-26 | 基础能力 | 统一响应、异常处理和健康接口 | 启动 JAR 并请求 `/api/health` | `code=0`，application/database 均为 `UP` | 后台 Maven 进程受沙箱网络限制，改用打包后的 JAR 完成验证 |

