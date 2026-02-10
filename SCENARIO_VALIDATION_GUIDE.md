# 业务场景校验器链使用指南

## 概述

业务场景校验器链系统允许你根据不同的业务场景动态选择和组合校验器，提供更灵活和精确的校验控制。

## 核心概念

### 1. 业务场景 (BusinessScenario)
预定义的业务场景枚举，如用户注册、用户更新、产品上架等。

### 2. 场景校验器链 (@ScenarioValidatorChain)
配置特定场景下使用的校验器列表和执行策略。

### 3. 场景校验注解 (@ValidateWithScenario)
在方法级别指定使用的校验场景。

## 使用方式

### 1. 基本配置

在控制器类上使用 `@ScenarioValidatorChain` 注解配置不同场景的校验器链：

```java
@RestController
@RequestMapping("/api/users")
@ScenarioValidatorChain(
    scenario = BusinessScenario.USER_REGISTER,
    validators = {UserBasicValidator.class, UserEmailValidator.class, UserBusinessValidator.class},
    failFast = false
)
@ScenarioValidatorChain(
    scenario = BusinessScenario.USER_UPDATE,
    validators = {UserBasicValidator.class, UserBusinessValidator.class},
    failFast = false
)
public class UserController {
    // ...
}
```

### 2. 方法级别场景指定

在具体方法上使用 `@ValidateWithScenario` 注解指定校验场景：

```java
@PostMapping("/register")
@ValidateWithScenario(BusinessScenario.USER_REGISTER)
public ApiResponse<?> registerUser(@RequestBody UserRequest request) {
    return ApiResponse.success("用户注册成功", request);
}

@PutMapping("/{id}")
@ValidateWithScenario(BusinessScenario.USER_UPDATE)
public ApiResponse<?> updateUser(@PathVariable Long id, @RequestBody UserRequest request) {
    return ApiResponse.success("用户更新成功", request);
}
```

### 3. 动态场景选择

支持根据请求头动态选择校验场景：

```java
@PostMapping("/dynamic")
@ValidateWithScenario(value = BusinessScenario.DEFAULT, scenarioCode = "X-Scenario")
public ApiResponse<?> dynamicValidation(
        @RequestHeader("X-Scenario") String scenarioCode,
        @RequestBody UserRequest request) {
    return ApiResponse.success("动态校验成功", request);
}
```

客户端请求时在请求头中指定场景：
```
POST /api/users/dynamic
X-Scenario: user_register
Content-Type: application/json

{
  "username": "john",
  "email": "john@example.com"
}
```

## 配置选项

### failFast 参数
- `true`: 遇到第一个校验失败立即返回
- `false`: 执行所有校验器并收集所有错误

### 场景优先级
1. 方法级别的 `@ValidateWithScenario` 注解
2. 请求头中的动态场景代码
3. 默认场景 (BusinessScenario.DEFAULT)

## 扩展场景

在 `BusinessScenario` 枚举中添加新的业务场景：

```java
public enum BusinessScenario {
    // 现有场景...
    
    /**
     * 用户密码重置场景
     */
    USER_PASSWORD_RESET("user_password_reset", "用户密码重置"),
    
    /**
     * 批量导入场景
     */
    BATCH_IMPORT("batch_import", "批量导入");
    
    // ...
}
```

## 工具类使用

使用 `ValidatorChainUtils` 进行手动校验和查询：

```java
@Autowired
private ValidatorChainUtils validatorChainUtils;

// 手动执行场景校验
ValidationResult result = validatorChainUtils.validateWithScenario(
    UserController.class, 
    BusinessScenario.USER_REGISTER, 
    userRequest
);

// 查询支持的场景
Set<BusinessScenario> scenarios = validatorChainUtils.getSupportedScenarios(UserController.class);

// 检查是否支持特定场景
boolean supports = validatorChainUtils.supportsScenario(UserController.class, BusinessScenario.USER_LOGIN);
```

## 最佳实践

1. **场景命名**: 使用清晰的业务场景命名，便于理解和维护
2. **校验器复用**: 相同的校验器可以在多个场景中复用
3. **快速失败**: 对于性能敏感的场景，考虑使用 `failFast = true`
4. **场景文档**: 为每个场景编写清晰的文档说明
5. **测试覆盖**: 为每个场景编写对应的测试用例

## 示例场景

### 用户管理场景
- **USER_REGISTER**: 用户注册，需要完整校验
- **USER_LOGIN**: 用户登录，只需基础校验
- **USER_UPDATE**: 用户更新，部分校验

### 产品管理场景
- **PRODUCT_CREATE**: 产品创建，基础+业务校验
- **PRODUCT_UPDATE**: 产品更新，基础校验
- **PRODUCT_PUBLISH**: 产品上架，严格校验

这种设计让你能够根据具体的业务需求灵活配置校验规则，提高系统的可维护性和扩展性。