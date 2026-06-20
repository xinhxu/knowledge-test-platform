# API 相关规则

本规则适用于后端 Controller、Service、DTO、Mapper 以及前端 API 调用代码。

## 后端

- Controller 只处理请求响应和参数校验，业务逻辑放在 Service。
- 外部输入必须校验，错误使用项目现有异常处理方式。
- 不在日志或响应中暴露密码、JWT、数据库连接等敏感信息。

## 前端

- API 调用优先复用 `user-frontend/src/api/` 下现有封装。
- 不在前端硬编码密钥或生产环境地址。
- 处理加载、失败和空状态时保持现有交互风格。
