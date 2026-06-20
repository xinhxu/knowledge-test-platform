# CLAUDE.md

项目级 Claude Code 规则文件。请优先遵守本文件中的项目上下文、命令和协作约定。

## 项目概览

知识测试平台，采用前后端分离架构：

- `backend/`：Spring Boot 3.2、Java 17、Maven、MyBatis Plus、MySQL。
- `user-frontend/`：Vue 3、Vite、Pinia、Vue Router、Axios。
- `admin-frontend/`：管理后台前端。

## 常用命令

后端：

```bash
cd backend
mvn test
mvn clean package -DskipTests
```

用户端前端：

```bash
cd user-frontend
npm run dev
npm run build
npm run lint
npm run format
```

## 工作规则

- 修改代码前先阅读相关文件，理解现有实现。
- 优先做最小必要改动，不做无关重构。
- 不要提交 `node_modules/`、IDE 配置、本地个人配置或密钥文件。
- 涉及数据库、认证、权限、发布链接、测试结果计算时，优先考虑安全和数据一致性。
- 后端改动后尽量运行对应 Maven 测试；前端改动后尽量运行 lint/build。
- 回复默认使用中文，保持简洁。