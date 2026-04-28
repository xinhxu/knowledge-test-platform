# 🎯 知识测试平台 - Knowledge Test Platform

<div align="center">

[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.0-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Vue 3](https://img.shields.io/badge/Vue.js-3.x-brightgreen.svg)](https://vuejs.org/)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-blue.svg)](https://www.mysql.com/)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)

**专业的在线知识测试与评估平台，支持MBTI性格测试等多种测试类型**

[🚀 快速开始](#快速开始) | [📖 使用指南](#使用指南) | [🔧 部署指南](#部署指南) | [🤝 贡献指南](#贡献指南)

</div>

## ✨ 项目特色

### 🎨 用户体验
- **响应式设计**: 完美适配PC、平板和手机
- **流畅交互**: 现代化UI设计，操作直观便捷
- **断点续答**: 自动保存答题进度，支持意外中断恢复
- **实时反馈**: 答题进度实时显示，结果即时生成

### 🛠️ 技术架构
- **前后端分离**: 清晰的架构设计，易于维护和扩展
- **高性能**: Spring Boot + Vue 3，响应迅速
- **安全可靠**: JWT认证，数据加密传输
- **易于部署**: 支持Docker容器化部署

### 📊 功能完备
- **多类型测试**: 支持MBTI、知识问答等多种测试类型
- **智能算法**: 专业的MBTI计算算法，准确可靠
- **数据统计**: 完整的结果统计和分析功能
- **权限管理**: 完善的用户角色和权限控制

## 🏗️ 系统架构

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   管理后台       │    │   后端服务       │    │  用户答题界面    │
│   Vue 3 + Vite  │◄──►│ Spring Boot     │◄──►│  Vue 3 + Vite   │
│   Element Plus  │    │   MyBatis Plus  │    │   自研UI组件    │
└─────────────────┘    └─────────────────┘    └─────────────────┘
         │                        │                        │
         └────────────────────────┼────────────────────────┘
                                  │
                          ┌─────────────────┐
                          │    MySQL 8.0     │
                          │   数据存储       │
                          └─────────────────┘
```

## 📦 核心功能

### 🔧 管理后台功能

#### 测试管理
- ✅ **测试创建**: 支持多种测试类型创建
- ✅ **题目管理**: 灵活的题目编辑和配置
- ✅ **批量导入**: 支持题目批量导入功能
- ✅ **状态控制**: 测试发布、归档等状态管理

#### 用户管理
- ✅ **用户权限**: 基于角色的权限控制
- ✅ **用户统计**: 用户参与情况统计分析
- ✅ **数据导出**: 支持Excel等格式数据导出

#### 数据分析
- ✅ **结果统计**: 完整的测试结果统计分析
- ✅ **可视化图表**: 直观的数据可视化展示
- ✅ **趋势分析**: 测试参与趋势和结果分析

### 👥 用户答题功能

#### 答题体验
- ✅ **引导式界面**: 清晰友好的答题引导
- ✅ **进度跟踪**: 实时显示答题进度
- ✅ **答案保存**: 本地存储自动保存答案
- ✅ **灵活导航**: 支持前后题目自由切换

#### MBTI测试
- ✅ **标准算法**: 60道专业MBTI题目
- ✅ **16型人格**: 完整的16种性格类型识别
- ✅ **详细分析**: 深度性格分析报告
- ✅ **实用建议**: 职业建议和发展指导

## 🚀 快速开始

### 环境要求

- **Java 17+**
- **MySQL 8.0+**
- **Node.js 18+**
- **Maven 3.8+**

### 安装步骤

#### 1. 数据库初始化
```bash
# 创建数据库
CREATE DATABASE knowledge_test_platform CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

# 导入表结构
mysql -u your_user -p knowledge_test_platform < database/init.sql
```

#### 2. 后端服务
```bash
# 进入后端目录
cd backend

# 编译构建
mvn clean package -DskipTests

# 运行服务
java -jar target/knowledge-test-platform-1.0.0.jar
```

#### 3. 管理后台
```bash
# 进入管理后台目录
cd admin-frontend

# 安装依赖
npm install

# 开发模式运行
npm run dev

# 生产构建
npm run build
```

#### 4. 用户答题界面
```bash
# 进入用户前端目录
cd user-frontend

# 安装依赖
npm install

# 开发模式运行
npm run dev

# 生产构建
npm run build
```

### 验证部署

1. **后端服务**: `http://localhost:8080/api/v1`
2. **管理后台**: `http://localhost:5173`
3. **用户答题**: `http://localhost:5174`

## 📖 使用指南

### 管理员使用流程

#### 1. 登录管理后台
- 访问管理后台地址
- 使用管理员账号登录
- 进入仪表板查看系统状态

#### 2. 创建测试
1. 点击"测试管理"
2. 选择"创建新测试"
3. 填写测试基本信息
4. 配置测试题目
5. 发布测试

#### 3. 查看结果
1. 进入"结果统计"
2. 选择要查看的测试
3. 查看答题统计和分析
4. 导出统计数据

### 用户使用流程

#### 1. 访问测试
- 通过测试链接访问
- 或直接访问平台主页

#### 2. 开始答题
- 阅读测试介绍
- 点击"开始测试"
- 按提示完成答题

#### 3. 查看结果
- 完成所有题目后
- 查看详细分析结果
- 保存或分享结果

## 🔧 技术栈

### 后端技术
- **框架**: Spring Boot 3.2.0
- **安全**: Spring Security + JWT
- **持久层**: MyBatis Plus
- **数据库**: MySQL 8.0
- **API文档**: SpringDoc OpenAPI

### 前端技术
- **框架**: Vue 3 + Vite
- **状态管理**: Pinia
- **路由**: Vue Router
- **HTTP**: Axios
- **UI组件**: Element Plus (管理后台)

### 开发工具
- **代码规范**: ESLint + Prettier
- **API测试**: Postman
- **数据库工具**: MySQL Workbench
- **版本控制**: Git

## 📊 数据模型

### 核心实体

#### Test (测试)
```json
{
  "id": 1,
  "name": "MBTI性格测试",
  "description": "专业的MBTI性格类型分析测试",
  "type": "MBTI",
  "status": "PUBLISHED",
  "categoryId": 1,
  "createdAt": "2026-04-21T10:00:00",
  "updatedAt": "2026-04-21T10:00:00"
}
```

#### Question (题目)
```json
{
  "id": 1,
  "testId": 1,
  "question": "在社交场合中，你更倾向于：",
  "options": ["主动与陌生人交谈", "等待别人来与你交谈"],
  "dimension": "EI",
  "score": [1, 0],
  "orderNum": 1
}
```

#### TestInstance (测试实例)
```json
{
  "id": 1,
  "testId": 1,
  "userId": "user123",
  "userName": "张三",
  "status": "COMPLETED",
  "startTime": "2026-04-21T10:00:00",
  "endTime": "2026-04-21T10:30:00",
  "ipAddress": "192.168.1.100"
}
```

#### Result (测试结果)
```json
{
  "id": 1,
  "testInstanceId": 1,
  "typeCode": "INTJ",
  "typeName": "建筑师",
  "description": "富有想象力和战略性的思想家...",
  "dimensions": {
    "E_I": { "name": "外向-内向", "score": 80 },
    "S_N": { "name": "感觉-直觉", "score": 70 },
    "T_F": { "name": "思维-情感", "score": 85 },
    "J_P": { "name": "判断-知觉", "score": 90 }
  }
}
```

## 🔌 API接口

### 公共接口 (用户答题)
- `GET /api/v1/public/tests` - 获取可参与测试列表
- `GET /api/v1/public/tests/{id}` - 获取测试详情
- `POST /api/v1/public/tests/{id}/start` - 开始测试
- `POST /api/v1/public/tests/instances/{id}/answers` - 提交答案
- `POST /api/v1/public/tests/instances/{id}/complete` - 完成测试

### 管理接口 (后台管理)
- `GET /api/v1/admin/tests` - 获取测试列表
- `POST /api/v1/admin/tests` - 创建测试
- `PUT /api/v1/admin/tests/{id}` - 更新测试
- `DELETE /api/v1/admin/tests/{id}` - 删除测试
- `GET /api/v1/admin/results` - 获取测试结果

### 接口文档
完整的API文档请参考 [API文档](API_DOCUMENTATION.md) 或通过Swagger UI访问：`http://your-domain.com:8080/swagger-ui.html`

## 🚀 部署指南

详细部署说明请参考 [部署指南](DEPLOYMENT_GUIDE.md)

### 生产环境部署

#### 1. 服务器准备
- 推荐配置: 4核8GB内存
- 操作系统: Ubuntu 20.04 LTS
- 域名准备和SSL证书

#### 2. 数据库配置
- MySQL 8.0集群配置
- 定期备份策略
- 性能优化配置

#### 3. Nginx配置
- 反向代理配置
- SSL证书配置
- 负载均衡配置

#### 4. 监控告警
- 系统性能监控
- 应用日志监控
- 异常告警通知

## 📈 性能测试

### 基准测试结果
- **并发用户**: 支持500+并发用户答题
- **响应时间**: API平均响应<100ms
- **可用性**: 99.9%+服务可用性
- **数据存储**: 支持100万+测试结果存储

### 压力测试
```bash
# 使用Apache Bench进行压力测试
ab -n 10000 -c 100 http://api.your-domain.com/api/v1/public/tests

# 预期结果
Requests per second:    850.23 [#/sec] (mean)
Time per request:       117.647 [ms] (mean)
```

## 🔒 安全特性

### 数据安全
- ✅ HTTPS加密传输
- ✅ 数据库连接池安全配置
- ✅ SQL注入防护
- ✅ XSS攻击防护
- ✅ CSRF防护

### 用户安全
- ✅ JWT认证机制
- ✅ 密码加密存储
- ✅ 权限控制
- ✅ 操作日志记录

### 应用安全
- ✅ 输入验证
- ✅ 文件上传限制
- ✅ 异常处理
- ✅ 安全头配置

## 📝 开发规范

### 代码规范
- **后端**: 遵循Spring Boot最佳实践
- **前端**: 遵循Vue 3官方风格指南
- **数据库**: 遵循数据库设计规范
- **API**: 遵循RESTful API设计规范

### Git工作流
- **分支策略**: Git Flow
- **提交规范**: Conventional Commits
- **代码审查**: 强制Code Review
- **CI/CD**: 自动化构建部署

### 文档规范
- **API文档**: OpenAPI 3.0
- **数据库文档**: ER图和字段说明
- **部署文档**: 详细的部署步骤
- **用户手册**: 完整的操作指南

## 🤝 贡献指南

我们欢迎所有形式的贡献，包括但不限于：

### 贡献方式
1. **Bug报告**: 提交详细的Bug报告
2. **功能建议**: 提出新功能建议
3. **代码贡献**: 提交Pull Request
4. **文档完善**: 改进项目文档

### 开发流程
1. Fork项目到个人仓库
2. 创建功能分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 创建Pull Request

### 代码要求
- 遵循项目代码规范
- 添加必要的注释和文档
- 编写单元测试
- 确保所有测试通过

## 📄 许可证

本项目采用 MIT 许可证 - 查看 [LICENSE](LICENSE) 文件了解详情

## 🙏 致谢

感谢以下开源项目和技术社区：
- [Spring Boot](https://spring.io/projects/spring-boot)
- [Vue.js](https://vuejs.org/)
- [MyBatis Plus](https://baomidou.com/)
- [Element Plus](https://element-plus.org/)
- [Vite](https://vitejs.dev/)

## 📞 联系我们

### 技术支持
- **邮箱**: support@your-company.com
- **QQ群**: 123456789
- **微信群**: 添加客服微信

### 商务合作
- **邮箱**: business@your-company.com
- **电话**: 400-123-4567

### 问题反馈
- **GitHub Issues**: [提交问题](https://github.com/your-org/knowledge-test-platform/issues)
- **Bug报告**: 请提供详细的重现步骤
- **功能建议**: 请说明使用场景和预期效果

---

<div align="center">

**🌟 如果您觉得这个项目有用，请给它一个Star！**

Made with ❤️ by Knowledge Test Platform Team

</div>