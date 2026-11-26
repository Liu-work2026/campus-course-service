# 接口清单

| 模块 | 方法 | 路径 | 是否鉴权 | 实现状态 | 测试结果 |
| --- | --- | --- | --- | --- | --- |
| 健康检查 | GET | `/api/health` | 否 | 已实现 | 通过：`code=0`，database=`UP` |
| 登录 | POST | `/api/auth/login` | 否 | 已实现 | 学生和管理员登录通过 |
| 课程列表 | GET | `/api/courses` | 是 | 已实现 | 分页、状态筛选通过 |
| 课程详情 | GET | `/api/courses/{id}` | 是 | 已实现 | 已实现，随列表链路验证 |
| 选课 | POST | `/api/enrollments` | 是 | 已实现 | 选课成功，重复选课返回 409 |
| 退课 | DELETE | `/api/enrollments/{courseId}` | 是 | 已实现 | 单元与接口链路已覆盖 |
| 我的课程 | GET | `/api/enrollments/my` | 是 | 已实现 | 已实现 |
| 行为记录 | POST | `/api/behaviors` | 是 | 已实现 | `VIEW` 写入成功 |
| 热门推荐 | GET | `/api/recommendations/hot` | 是 | 已实现 | 返回 3 门热门课程 |
| 新增课程 | POST | `/api/admin/courses` | 是 | 已实现 | 管理员成功，学生返回 403 |
| 修改课程 | PUT | `/api/admin/courses/{id}` | 是 | 已实现 | 管理员接口已实现 |

