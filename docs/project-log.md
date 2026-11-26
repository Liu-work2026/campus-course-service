# 项目日志

| 日期 | 阶段 | 完成内容 | 验证方式 | 实际结果 | 问题与处理 |
| --- | --- | --- | --- | --- | --- |
| 2026-11-26 | 初始化 | 创建 Spring Boot 3.5.16、MyBatis-Plus 3.5.18.1 项目骨架 | `mvnw.cmd test` | 成功，5 个测试通过 | Maven Wrapper 初版版本参数被 Windows 拆分，修正 distributionUrl 后通过 |
| 2026-11-26 | 数据库 | 创建 MySQL 8.4 Compose 与 6 张业务表 | `docker compose up --wait`、`SHOW TABLES` | 容器 healthy，6 张表存在 | Compose 无法从中文目录推导项目名，显式设置 `name` 后通过 |
| 2026-11-26 | 基础能力 | 统一响应、异常处理和健康接口 | 启动 JAR 并请求 `/api/health` | `code=0`，application/database 均为 `UP` | 后台 Maven 进程受沙箱网络限制，改用打包后的 JAR 完成验证 |
| 2026-11-26 | 业务接口 | 完成 JWT 鉴权、课程、选课、行为、热门推荐和管理员接口 | `mvn test` | 11 个测试全部通过 | 原项目结构不使用课程编码和已选人数，改为事务锁与选课记录统计 |
| 2026-11-26 | 数据初始化 | 增加 2 个演示用户、3 个分类、8 门模拟课程 | `mysql -e "SELECT COUNT(*)"` | 2 用户、8 课程，联调数据已清理 | 管道导入存在 Windows 编码问题，容器内 `SOURCE` 配合 utf8mb4 解决 |
| 2026-11-26 | 接口联调 | 验证登录、分页、选课、重复选课、行为、推荐和管理员权限 | `Invoke-RestMethod` | 全部通过：重复选课 409、未登录 401、越权 403 | 热门课程按选课人数实时排序，不伪造推荐准确率 |
| 2026-11-26 | 构建工具 | 修复 Windows PowerShell 5.1 下 `mvnw.cmd` 对普通 `.m2` 目录 `Target` 为空时直接索引的问题 | `mvnw.cmd -v`、`mvnw.cmd test` | Maven 3.9.11 正常识别，11 个测试全部通过 | 仅修正空值判断，不改变 Maven Wrapper 版本或项目依赖 |
| 2026-11-26 | 验收自动化 | 增加一键验收脚本，覆盖 Docker、测试、打包、启动和全部核心接口 | `powershell -File .\scripts\acceptance.ps1` | PASS；11/11 测试、8 门课程、409/401/403、退课和清理均通过 | 脚本自动停止应用并删除验收行为记录 |

