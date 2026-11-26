# Campus Course Service

校园课程服务与推荐接口后端。当前版本完成项目骨架、MySQL 8 容器、统一响应结构、
基础异常处理和健康检查，业务接口将在后续阶段实现。

## 技术栈

- JDK 17
- Spring Boot 3.5.16
- MyBatis-Plus 3.5.18.1
- MySQL 8.4
- Maven Wrapper
- Docker Compose
- JUnit 5

## 本地启动

首次运行先创建本地环境文件：

```powershell
Copy-Item .env.example .env
```

编辑 `.env` 中的数据库密码，然后启动 MySQL：

```powershell
docker compose up -d
docker compose ps
```

构建并运行应用：

```powershell
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```

验证健康接口：

```powershell
curl.exe http://localhost:8080/api/health
```

预期响应：

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "status": "UP",
    "database": "UP"
  }
}
```

## 数据库初始化

首次创建 `mysql-data` 数据卷时会自动执行
`database/init/001-schema.sql`。如需重新初始化：

```powershell
docker compose down -v
docker compose up -d
```

注意：`down -v` 会删除本地数据库数据。

