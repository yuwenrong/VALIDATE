# 场景校验器链演示程序

## 概述

本目录包含三个演示程序，用于展示场景校验器链系统的功能和使用方法。

## 演示程序列表

### 1. QuickDemo - 快速演示
**文件**: `QuickDemo.java`

最简单的演示，展示基本用法。

**运行方式**:
```bash
mvn test -Dtest=QuickDemo
```

**演示内容**:
- 用户注册场景（完整校验）
- 用户登录场景（基础校验）
- 校验失败示例

**适合**: 快速了解基本用法

---

### 2. ScenarioValidatorDemoTest - 完整演示测试
**文件**: `ScenarioValidatorDemoTest.java`

完整的功能演示，包含所有场景和功能。

**运行方式**:
```bash
mvn test -Dtest=ScenarioValidatorDemoTest
```

**演示内容**:
1. 用户注册场景（完整校验）
2. 用户登录场景（快速失败）
3. 用户更新场景（部分校验）
4. 产品创建场景
5. 产品上架场景（快速失败）
6. 场景对比（同一数据不同场景）
7. 场景信息查询

**适合**: 全面了解系统功能

---

### 3. ScenarioValidatorDemo - Spring Boot应用
**文件**: `ScenarioValidatorDemo.java`

可以作为独立的Spring Boot应用运行。

**运行方式**:

方式1 - 使用Maven:
```bash
mvn spring-boot:run -Dstart-class=com.example.validate.demo.ScenarioValidatorDemo
```

方式2 - 使用IDE:
直接运行 `ScenarioValidatorDemo.main()` 方法

方式3 - 打包后运行:
```bash
mvn package
java -cp target/validate-0.0.1-SNAPSHOT.jar com.example.validate.demo.ScenarioValidatorDemo
```

**演示内容**: 与 ScenarioValidatorDemoTest 相同

**适合**: 独立运行或集成到其他系统

---

## 演示输出示例

### 快速演示输出

```
========== 快速演示：场景校验器链 ==========

【示例1】用户注册场景
结果: ✅ 通过

【示例2】用户登录场景
结果: ✅ 通过

【示例3】校验失败示例
结果: ❌ 失败
错误列表:
  - 用户名长度必须在3-20个字符之间
  - 密码长度必须在6-20个字符之间
  - 邮箱格式不正确

========== 演示完成 ==========
```

### 完整演示输出片段

```
================================================================================
场景校验器链演示程序
================================================================================

--------------------------------------------------------------------------------
演示1：用户注册场景（完整校验）
--------------------------------------------------------------------------------
【测试1】有效的注册数据：
✅ 校验通过

【测试2】无效的注册数据（用户名太短、密码太短、邮箱格式错误）：
❌ 校验失败
错误列表：
  1. 用户名长度必须在3-20个字符之间
  2. 密码长度必须在6-20个字符之间
  3. 邮箱格式不正确

【测试3】邮箱已被注册：
❌ 校验失败
错误列表：
  1. 该邮箱已被注册

--------------------------------------------------------------------------------
演示2：用户登录场景（仅基础校验，快速失败）
--------------------------------------------------------------------------------
【测试1】有效的登录数据：
✅ 校验通过

【测试2】无效的登录数据（快速失败模式）：
❌ 校验失败
错误列表：
  1. 用户名长度必须在3-20个字符之间
注意：登录场景使用快速失败模式，遇到第一个错误就返回

...（更多演示内容）
```

## 演示场景说明

### 用户场景

| 场景 | 校验器 | 特点 | 演示内容 |
|------|--------|------|----------|
| USER_REGISTER | Basic + Email + Business | 完整校验 | 用户名、密码、邮箱格式、邮箱重复 |
| USER_LOGIN | Basic | 快速失败 | 仅用户名和密码 |
| USER_UPDATE | Basic + Business | 部分校验 | 不需要邮箱校验 |

### 产品场景

| 场景 | 校验器 | 特点 | 演示内容 |
|------|--------|------|----------|
| PRODUCT_CREATE | Basic + Business | 完整校验 | 名称、价格、库存、类别 |
| PRODUCT_UPDATE | Basic | 基础校验 | 仅基础字段 |
| PRODUCT_PUBLISH | Basic + Business | 快速失败 | 严格的上架校验 |

## 关键演示点

### 1. 场景差异
演示同一数据在不同场景下的不同校验结果：
- 注册需要邮箱，更新不需要
- 登录快速失败，注册收集所有错误

### 2. 快速失败 vs 完整收集
- **快速失败**: 遇到第一个错误立即返回（登录、上架）
- **完整收集**: 执行所有校验器，收集所有错误（注册、创建）

### 3. 业务规则校验
- 邮箱重复检查
- 产品类别验证
- 电子产品价格限制
- 高价产品库存限制

### 4. 场景信息查询
- 查询控制器支持的场景
- 查询场景使用的校验器
- 查看校验器优先级

## 自定义演示

你可以基于这些演示程序创建自己的测试：

```java
@SpringBootTest
public class MyCustomDemo {
    
    @Autowired
    private ScenarioValidatorManager scenarioValidatorManager;
    
    @Test
    public void myTest() {
        // 创建测试数据
        UserRequest user = new UserRequest();
        user.setUsername("testuser");
        user.setPassword("password123");
        
        // 执行校验
        ValidationResult result = scenarioValidatorManager.validate(
            "com.example.validate.controller.UserController",
            BusinessScenario.USER_REGISTER,
            user
        );
        
        // 检查结果
        if (result.isValid()) {
            System.out.println("校验通过");
        } else {
            System.out.println("校验失败:");
            result.getErrors().forEach(System.out::println);
        }
    }
}
```

## 常见问题

### Q: 如何添加新的演示场景？
A: 在 `ScenarioValidatorDemo.java` 中添加新的 `demoXxx()` 方法，然后在 `runDemo()` 中调用。

### Q: 如何修改测试数据？
A: 直接修改演示方法中的 `UserRequest` 或 `ProductRequest` 对象。

### Q: 如何查看详细的校验过程？
A: 在 `application.properties` 中添加：
```properties
logging.level.com.example.validate.validator=DEBUG
```

### Q: 演示程序可以在生产环境运行吗？
A: 不建议。这些是测试演示程序，仅用于开发和学习。

## 扩展阅读

- [场景校验器链使用指南](../../../../../../../SCENARIO_VALIDATION_GUIDE.md)
- [单元测试文档](../README_TESTS.md)
- [测试总结](../../../../../../../TEST_SUMMARY.md)

## 反馈

如果你有任何问题或建议，欢迎提出Issue或Pull Request。