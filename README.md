# 控制器校验器系统

这是一个用于Spring Boot应用程序的控制器校验器系统，它允许每个控制器拥有自己的一个或多个校验器，实现业务逻辑校验与控制器分离，保持代码的可维护性、简洁性和可扩展性。

## 系统架构

该校验器系统由以下组件组成：

1. **校验器接口（Validator）**：定义校验器的基本行为
2. **抽象校验器基类（AbstractValidator）**：提供校验器的通用实现
3. **校验结果类（ValidationResult）**：存储校验结果和错误信息
4. **校验器管理器（ValidatorManager）**：管理和执行控制器的校验器
5. **校验器注册器（ValidatorRegistrar）**：自动注册和初始化校验器
6. **校验切面（ValidationAspect）**：在控制器方法执行前自动进行校验
7. **控制器注解（UseValidators）**：标记控制器使用的校验器

## 使用方法

### 1. 创建请求DTO

首先，创建一个请求DTO类，用于接收客户端请求数据：

```java
public class UserRequest {
    private String username;
    private String password;
    private String email;
    // getter和setter方法
}
```

### 2. 创建校验器

创建一个或多个校验器，继承AbstractValidator类，实现具体的校验逻辑：

```java
@Component
public class UserBasicValidator extends AbstractValidator<UserRequest> {
    
    @Override
    protected void doValidate(UserRequest request, ValidationResult result) {
        // 实现校验逻辑
        if (request.getUsername() == null || request.getUsername().isEmpty()) {
            result.addError("用户名不能为空");
        }
        // 更多校验逻辑...
    }
    
    @Override
    public int getOrder() {
        // 设置校验器优先级
        return 0;
    }
}
```

### 3. 在控制器上使用校验器

使用@UseValidators注解标记控制器使用的校验器：

```java
@RestController
@RequestMapping("/api/users")
@UseValidators({
    UserBasicValidator.class,
    UserEmailValidator.class,
    UserBusinessValidator.class
})
public class UserController {
    
    @PostMapping
    public ApiResponse<?> createUser(@RequestBody UserRequest request) {
        // 校验已经通过ValidationAspect自动完成
        // 这里只需要处理正常的业务逻辑
        return ApiResponse.success("用户创建成功", request);
    }
}
```

## 校验流程

1. 当请求到达控制器时，ValidationAspect会拦截请求
2. ValidationAspect从ValidatorManager获取该控制器注册的所有校验器
3. 按照优先级顺序执行校验器的validate方法
4. 如果校验失败，返回错误响应；如果校验通过，继续执行控制器方法

## 特点

1. **解耦**：业务逻辑校验与控制器分离
2. **可维护**：每个校验器只负责特定的校验逻辑，易于维护
3. **可扩展**：可以方便地添加新的校验器，不影响现有代码
4. **灵活**：每个控制器可以有一个或多个校验器，校验器可以设置优先级
5. **统一返回**：校验结果统一返回，格式一致

## 示例

系统中已经包含了两个示例控制器及其校验器：

1. **用户控制器（UserController）**：
   - UserBasicValidator：基本信息校验
   - UserEmailValidator：邮箱格式校验
   - UserBusinessValidator：业务规则校验

2. **产品控制器（ProductController）**：
   - ProductBasicValidator：基本信息校验
   - ProductBusinessValidator：业务规则校验