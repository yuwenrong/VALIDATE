# 场景校验器链单元测试文档

## 测试概述

本测试套件为场景校验器链系统提供全面的单元测试和集成测试覆盖。

## 测试文件结构

### 1. 单元测试

#### BusinessScenarioTest
- **测试目标**: `BusinessScenario` 枚举
- **测试内容**:
  - 场景代码解析（有效/无效代码）
  - 场景属性获取（code、description）
  - 所有场景枚举值验证

#### ValidationResultTest
- **测试目标**: `ValidationResult` 类
- **测试内容**:
  - 校验结果初始状态
  - 添加单个/多个错误
  - 合并校验结果
  - 错误信息格式化
  - 获取第一个错误

#### ScenarioValidatorManagerTest
- **测试目标**: `ScenarioValidatorManager` 类
- **测试内容**:
  - 场景校验器注册
  - 校验执行（成功/失败）
  - 快速失败模式
  - 非快速失败模式
  - 默认场景回退
  - 无校验器场景处理
  - 支持场景查询
  - 校验器列表获取
  - 配置清除

#### ValidatorChainUtilsTest
- **测试目标**: `ValidatorChainUtils` 工具类
- **测试内容**:
  - 手动场景校验
  - 支持场景查询
  - 场景校验器获取
  - 场景支持检查
  - 校验器数量统计
  - 不同场景对比

#### ScenarioValidatorRegistrarTest
- **测试目标**: `ScenarioValidatorRegistrar` 注册器
- **测试内容**:
  - UserController 场景注册验证
  - ProductController 场景注册验证
  - 各场景校验器数量验证
  - 校验器优先级排序验证

### 2. 集成测试

#### UserControllerTest
- **测试目标**: `UserController` REST API
- **测试场景**:
  - 用户注册（成功/失败）
  - 用户登录（成功/失败）
  - 用户创建（成功/失败）
  - 用户更新（成功/失败）
  - 动态场景校验
  - 不同场景校验对比
- **校验点**:
  - 用户名长度校验
  - 密码强度校验
  - 邮箱格式校验
  - 邮箱重复校验
  - 年龄范围校验

#### ProductControllerTest
- **测试目标**: `ProductController` REST API
- **测试场景**:
  - 产品创建（成功/失败）
  - 产品更新（成功/失败）
  - 产品上架（成功/失败）
  - 产品下架
  - 不同场景校验对比
- **校验点**:
  - 产品名称校验
  - 价格校验
  - 库存校验
  - 分类校验

## 运行测试

### 运行所有测试
```bash
mvn test
```

### 运行特定测试类
```bash
mvn test -Dtest=BusinessScenarioTest
mvn test -Dtest=UserControllerTest
```

### 运行特定测试方法
```bash
mvn test -Dtest=UserControllerTest#testRegisterUser_Success
```

### 生成测试报告
```bash
mvn test
# 报告位置: target/surefire-reports/
```

## 测试覆盖率

### 核心组件覆盖
- ✅ BusinessScenario: 100%
- ✅ ValidationResult: 100%
- ✅ ScenarioValidatorManager: 95%+
- ✅ ValidatorChainUtils: 90%+
- ✅ ScenarioValidatorRegistrar: 85%+

### 集成测试覆盖
- ✅ UserController: 所有场景
- ✅ ProductController: 所有场景
- ✅ 校验切面: 自动触发

## 测试数据

### 有效测试数据
```java
// 有效用户
username: "testuser" (3-20字符)
password: "password123" (6-20字符)
email: "test@example.com" (有效格式)
age: 25 (0-150)

// 有效产品
name: "Test Product"
price: 99.99
stock: 100
category: "Electronics"
```

### 无效测试数据
```java
// 无效用户
username: "ab" (太短)
password: "123" (太短)
email: "invalid-email" (格式错误)
email: "admin@example.com" (已注册)
age: 200 (超出范围)

// 无效产品
name: null (必填)
price: -10 (负数)
stock: -5 (负数)
```

## 场景测试矩阵

### 用户场景
| 场景 | 校验器 | 快速失败 | 测试用例 |
|------|--------|----------|----------|
| USER_REGISTER | Basic + Email + Business | ❌ | ✅ |
| USER_UPDATE | Basic + Business | ❌ | ✅ |
| USER_LOGIN | Basic | ✅ | ✅ |

### 产品场景
| 场景 | 校验器 | 快速失败 | 测试用例 |
|------|--------|----------|----------|
| PRODUCT_CREATE | Basic + Business | ❌ | ✅ |
| PRODUCT_UPDATE | Basic | ❌ | ✅ |
| PRODUCT_PUBLISH | Basic + Business | ✅ | ✅ |

## 最佳实践

1. **测试隔离**: 每个测试方法独立运行，不依赖其他测试
2. **数据清理**: 使用 `@BeforeEach` 清理测试数据
3. **断言明确**: 使用具体的断言消息
4. **边界测试**: 测试边界条件和异常情况
5. **场景覆盖**: 确保每个业务场景都有对应测试

## 持续集成

测试可以集成到 CI/CD 流程中：

```yaml
# GitHub Actions 示例
- name: Run Tests
  run: mvn test
  
- name: Generate Coverage Report
  run: mvn jacoco:report
```

## 故障排查

### 常见问题

1. **测试失败: 校验器未注册**
   - 确保 Spring 容器已启动
   - 检查 `@Component` 注解
   - 验证 `ScenarioValidatorRegistrar` 执行

2. **测试失败: 校验结果不符合预期**
   - 检查测试数据是否正确
   - 验证校验器逻辑
   - 确认场景配置

3. **集成测试失败**
   - 检查 MockMvc 配置
   - 验证 JSON 序列化
   - 确认 AOP 切面生效

## 扩展测试

添加新场景时，需要：

1. 在对应的测试类中添加测试方法
2. 验证场景注册
3. 测试校验逻辑
4. 更新测试文档

示例：
```java
@Test
void testNewScenario_Success() {
    // 准备测试数据
    // 执行校验
    // 验证结果
}
```