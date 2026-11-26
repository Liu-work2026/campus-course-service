# Campus Course Service

校园课程服务与推荐接口后端，提供登录鉴权、课程分页查询、选课/退课、
用户行为记录、热门课程推荐和管理员课程维护。

## 技术栈

- JDK 17
- Spring Boot 3.5.16
- MyBatis-Plus 3.5.18.1
- MySQL 8.4
- Maven Wrapper 3.3.4
- Docker Compose
- JUnit 5

## 本地启动

项目已提供本地数据库配置。启动 MySQL：

```powershell
docker compose up -d --wait
```

运行测试并启动应用：

```powershell
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```

验证健康接口：

```powershell
curl.exe http://localhost:8080/api/health
```

预期返回 `application/database=UP` 和 `code=0`。

## 演示账号

- 学生：`student / student123`
- 管理员：`admin / admin123`

密码仅用于本地演示，正式环境必须修改。

## 接口

除健康检查和登录外，请求需携带：

```text
Authorization: Bearer <token>
```

| 模块 | 方法 | 路径 | 说明 |
| --- | --- | --- | --- |
| 健康检查 | GET | `/api/health` | 应用和数据库健康状态 |
| 登录 | POST | `/api/auth/login` | 登录并获取令牌 |
| 课程 | GET | `/api/courses` | 分页、关键词、分类、状态查询 |
| 课程 | GET | `/api/courses/{id}` | 课程详情 |
| 选课 | POST | `/api/enrollments` | 学生选课 |
| 选课 | DELETE | `/api/enrollments/{courseId}` | 学生退课 |
| 选课 | GET | `/api/enrollments/my` | 我的课程 |
| 行为 | POST | `/api/behaviors` | 记录 VIEW/FAVORITE 行为 |
| 推荐 | GET | `/api/recommendations/hot` | 按选课人数返回热门课程 |
| 管理 | POST | `/api/admin/courses` | 管理员新增课程 |
| 管理 | PUT | `/api/admin/courses/{id}` | 管理员修改课程 |

## 数据库初始化

首次创建数据卷时会按顺序执行：

- `database/init/001-schema.sql`
- `database/init/002-data.sql`

演示数据均为模拟数据，不包含真实学生信息。

## 测试

```powershell
.\mvnw.cmd test
```

测试覆盖统一响应、健康检查、密码散列、令牌签名、重复选课、课程容量和
行为类型校验。接口联调记录见 `docs/`。

## 一键验收

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\acceptance.ps1
```

脚本会自动检查 Docker、运行测试、打包并启动应用，验证核心接口和权限，
最后停止应用并清理验收产生的数据。

