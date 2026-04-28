# 知识付费答题平台 - 管理后台

基于 Vue 3 + Vite + Element Plus 构建的管理后台系统

## 技术栈

- Vue 3
- Vite 5
- Element Plus
- Pinia
- Vue Router
- Axios
- ECharts
- Day.js

## 项目结构

```
src/
├── api/           # API 接口封装
├── components/    # 公共组件
├── router/        # 路由配置
├── stores/        # 状态管理 (Pinia)
├── styles/        # 全局样式
├── utils/         # 工具函数
├── views/         # 页面组件
│   ├── auth/      # 认证相关页面
│   ├── users/     # 用户管理
│   ├── questions/ # 题目管理
│   ├── categories/# 分类管理
│   ├── exams/     # 考试管理
│   ├── statistics/# 统计分析
│   └── error/     # 错误页面
├── App.vue        # 根组件
└── main.js        # 应用入口
```

## 开发环境要求

- Node.js >= 18.0.0
- npm >= 8.0.0

## 安装和运行

```bash
# 安装依赖
npm install

# 启动开发服务器
npm run dev

# 构建生产版本
npm run build

# 预览生产版本
npm run preview

# 代码检查和修复
npm run lint

# 代码格式化
npm run format
```

## 主要页面功能

### 仪表板
- 统计数据展示
- 用户增长趋势图表
- 分类占比分析
- 最近考试和用户列表

### 用户管理
- 用户列表查看
- 用户信息编辑
- 用户状态管理

### 题目管理
- 题目列表管理
- 题目分类
- 题目导入导出

### 分类管理
- 分类树形结构
- 分类增删改查

### 考试管理
- 考试创建编辑
- 考试发布管理
- 考试统计分析

### 统计分析
- 用户数据报表
- 考试数据分析
- 系统使用统计

## 环境配置

开发环境 API 地址：http://localhost:3000/api
生产环境 API 地址：根据实际部署配置

## 构建部署

```bash
# 构建生产版本
npm run build

# 构建后的文件在 dist/ 目录
# 可部署到任何静态文件服务器
```

## 开发规范

- 使用 ESLint 进行代码检查
- 使用 Prettier 进行代码格式化
- 遵循 Vue 3 组合式 API 最佳实践
- 使用 TypeScript（可选）