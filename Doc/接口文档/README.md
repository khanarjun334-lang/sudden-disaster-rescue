# API 接口文档

## 如何查看最新的 API 文档

本项目使用 SpringDoc (Swagger 3) 自动生成 API 文档。

### 访问方式

1. 启动后端服务 `SuddenDisasterRescue`
2. 在浏览器中访问：`http://localhost:8080/swagger-ui.html`
3. 可以在线查看所有接口的详细信息，包括：
   - 请求方法和路径
   - 请求参数和响应格式
   - 在线测试接口

### 导出文档

如需导出 API 文档，可以访问：
- JSON 格式：`http://localhost:8080/v3/api-docs`
- YAML 格式：`http://localhost:8080/v3/api-docs.yaml`

## 注意事项

- 旧的静态 API 文档已删除，请使用 Swagger UI 查看最新文档
- 所有接口变更会自动反映在 Swagger 文档中
- 建议在开发过程中使用 Swagger UI 进行接口测试
