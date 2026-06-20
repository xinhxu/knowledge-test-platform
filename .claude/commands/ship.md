# ship

一键交付检查命令模板。

## 用途

在准备提交或发布前，检查当前改动并运行必要验证。

## 建议流程

1. 查看 git 状态和 diff。
2. 后端改动：运行 `cd backend && mvn test`。
3. 用户端前端改动：运行 `cd user-frontend && npm run lint && npm run build`。
4. 总结变更、测试结果和风险点。
