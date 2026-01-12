# AIGC Core API - Swagger 文档

## 概述

本项目使用 SpringDoc OpenAPI 3 来生成 API 文档。所有字段都已添加了 `@Schema` 注解，确保在 Swagger UI 中能够正确显示字段描述。

## 访问 Swagger UI

启动应用后，可以通过以下地址访问 Swagger UI：

- **本地开发环境**: http://localhost:8080/swagger-ui.html
- **API 文档 JSON**: http://localhost:8080/v3/api-docs

## 配置说明

### 1. 依赖配置

项目使用 SpringDoc OpenAPI 3：

```xml
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
    <version>2.7.0</version>
</dependency>
```

### 2. 配置文件

`application.yml` 中的 Swagger 配置：

```yaml
springdoc:
  swagger-ui:
    path: /swagger-ui.html
    tags-sorter: alpha
    operations-sorter: alpha
    doc-expansion: none
    disable-swagger-default-url: true
  api-docs:
    path: /v3/api-docs
    enabled: true
  packages-to-scan: org.agent.aigccore.controller
  paths-to-match: /api/**
```

### 3. 注解使用

#### Controller 类注解

```java
@RestController
@RequestMapping("/api/auth")
@Tag(name = "认证接口", description = "处理用户认证相关操作")
public class AuthController {
    // ...
}
```

#### 方法注解

```java
@PostMapping("/login")
@Operation(summary = "用户登录", description = "用户登录接口，成功返回JWT令牌")
@ApiResponses(value = {
    @ApiResponse(responseCode = "200", description = "登录成功"),
    @ApiResponse(responseCode = "400", description = "登录失败")
})
public ResponseEntity<String> login(@RequestBody LoginRequestDTO loginRequest) {
    // ...
}
```

#### 字段注解

```java
@Schema(description = "用户名", example = "admin", required = true)
private String username;

@Schema(description = "密码", example = "123456", required = true)
private String password;
```

## 已配置的模型类

以下模型类已添加完整的 `@Schema` 注解：

### DTO 类
- `LoginRequestDTO` - 登录请求参数
- `ChangePasswordRequestDTO` - 修改密码请求参数
- `TaskFlowRunRuleMode` - 任务流运行规则模式

### VO 类
- `UserVO` - 用户信息视图对象

### BO 类
- `TaskFlowOrderBO` - 任务流订单业务对象

### PO 类
- `UserInfoPO` - 用户信息持久化对象
- `TaskFlowOrderPO` - 任务流订单持久化对象

## 特性

1. **中文支持**: 所有字段描述都使用中文
2. **示例数据**: 每个字段都提供了示例值
3. **必填标识**: 必填字段已标记 `required = true`
4. **类型安全**: 使用枚举类型确保类型安全
5. **分组管理**: 按功能模块分组管理 API

## 使用建议

1. **添加新接口时**: 记得为 Controller 方法添加 `@Operation` 注解
2. **添加新字段时**: 记得为字段添加 `@Schema` 注解
3. **更新字段时**: 同步更新对应的 `@Schema` 注解
4. **测试接口**: 使用 Swagger UI 进行接口测试

## 常见问题

### Q: 字段注释不显示？
A: 确保字段上有 `@Schema(description = "字段描述")` 注解

### Q: 枚举类型显示不正确？
A: 确保枚举类有正确的 `@Schema` 注解

### Q: 嵌套对象不显示？
A: 确保嵌套对象类也有 `@Schema` 注解

## 开发环境

- Java 17
- Spring Boot 3.5.4
- SpringDoc OpenAPI 2.7.0
- Maven

## 联系方式

如有问题，请联系开发团队。
