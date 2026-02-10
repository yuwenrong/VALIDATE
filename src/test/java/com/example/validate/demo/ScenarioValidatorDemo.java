package com.example.validate.demo;

import com.example.validate.controller.dto.ProductRequest;
import com.example.validate.controller.dto.UserRequest;
import com.example.validate.validator.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

import java.math.BigDecimal;

/**
 * 场景校验器链演示程序
 * 
 * 运行方式：
 * 1. 作为Spring Boot应用运行
 * 2. 或者在测试中调用 runDemo() 方法
 */
@SpringBootApplication
@ComponentScan(basePackages = "com.example.validate")
public class ScenarioValidatorDemo implements CommandLineRunner {
    
    @Autowired
    private ValidatorChainUtils validatorChainUtils;
    
    @Autowired
    private ScenarioValidatorManager scenarioValidatorManager;
    
    public static void main(String[] args) {
        SpringApplication.run(ScenarioValidatorDemo.class, args);
    }
    
    @Override
    public void run(String... args) {
        System.out.println("\n" + "=".repeat(80));
        System.out.println("场景校验器链演示程序");
        System.out.println("=".repeat(80) + "\n");
        
        runDemo();
        
        System.out.println("\n" + "=".repeat(80));
        System.out.println("演示完成！");
        System.out.println("=".repeat(80) + "\n");
    }
    
    /**
     * 运行演示
     */
    public void runDemo() {
        // 演示1：用户注册场景
        demoUserRegister();
        
        // 演示2：用户登录场景
        demoUserLogin();
        
        // 演示3：用户更新场景
        demoUserUpdate();
        
        // 演示4：产品创建场景
        demoProductCreate();
        
        // 演示5：产品上架场景（快速失败）
        demoProductPublish();
        
        // 演示6：场景对比
        demoScenarioComparison();
        
        // 演示7：查询场景信息
        demoScenarioInfo();
    }
    
    /**
     * 演示1：用户注册场景
     */
    private void demoUserRegister() {
        printSection("演示1：用户注册场景（完整校验）");
        
        // 测试1：有效的注册数据
        System.out.println("【测试1】有效的注册数据：");
        UserRequest validUser = new UserRequest();
        validUser.setUsername("zhangsan");
        validUser.setPassword("password123");
        validUser.setEmail("zhangsan@example.com");
        validUser.setAge(25);
        
        ValidationResult result1 = scenarioValidatorManager.validate(
            "com.example.validate.controller.UserController",
            BusinessScenario.USER_REGISTER,
            validUser
        );
        printResult(result1);
        
        // 测试2：无效的注册数据（多个错误）
        System.out.println("\n【测试2】无效的注册数据（用户名太短、密码太短、邮箱格式错误）：");
        UserRequest invalidUser = new UserRequest();
        invalidUser.setUsername("ab");  // 太短
        invalidUser.setPassword("123");  // 太短
        invalidUser.setEmail("invalid-email");  // 格式错误
        
        ValidationResult result2 = scenarioValidatorManager.validate(
            "com.example.validate.controller.UserController",
            BusinessScenario.USER_REGISTER,
            invalidUser
        );
        printResult(result2);
        
        // 测试3：邮箱已被注册
        System.out.println("\n【测试3】邮箱已被注册：");
        UserRequest duplicateUser = new UserRequest();
        duplicateUser.setUsername("testuser");
        duplicateUser.setPassword("password123");
        duplicateUser.setEmail("admin@example.com");  // 已被注册
        
        ValidationResult result3 = scenarioValidatorManager.validate(
            "com.example.validate.controller.UserController",
            BusinessScenario.USER_REGISTER,
            duplicateUser
        );
        printResult(result3);
    }
    
    /**
     * 演示2：用户登录场景
     */
    private void demoUserLogin() {
        printSection("演示2：用户登录场景（仅基础校验，快速失败）");
        
        // 测试1：有效的登录数据
        System.out.println("【测试1】有效的登录数据：");
        UserRequest validLogin = new UserRequest();
        validLogin.setUsername("zhangsan");
        validLogin.setPassword("password123");
        
        ValidationResult result1 = scenarioValidatorManager.validate(
            "com.example.validate.controller.UserController",
            BusinessScenario.USER_LOGIN,
            validLogin
        );
        printResult(result1);
        
        // 测试2：无效的登录数据（快速失败）
        System.out.println("\n【测试2】无效的登录数据（快速失败模式）：");
        UserRequest invalidLogin = new UserRequest();
        invalidLogin.setUsername("ab");  // 太短
        invalidLogin.setPassword("123");  // 太短
        
        ValidationResult result2 = scenarioValidatorManager.validate(
            "com.example.validate.controller.UserController",
            BusinessScenario.USER_LOGIN,
            invalidLogin
        );
        printResult(result2);
        System.out.println("注意：登录场景使用快速失败模式，遇到第一个错误就返回");
    }
    
    /**
     * 演示3：用户更新场景
     */
    private void demoUserUpdate() {
        printSection("演示3：用户更新场景（不包含邮箱校验）");
        
        // 测试1：有效的更新数据（不需要邮箱）
        System.out.println("【测试1】有效的更新数据（无邮箱）：");
        UserRequest updateUser = new UserRequest();
        updateUser.setUsername("zhangsan");
        updateUser.setPassword("newpassword123");
        // 不设置邮箱
        
        ValidationResult result1 = scenarioValidatorManager.validate(
            "com.example.validate.controller.UserController",
            BusinessScenario.USER_UPDATE,
            updateUser
        );
        printResult(result1);
        System.out.println("注意：更新场景不需要邮箱校验，因此即使不提供邮箱也能通过");
    }
    
    /**
     * 演示4：产品创建场景
     */
    private void demoProductCreate() {
        printSection("演示4：产品创建场景");
        
        // 测试1：有效的产品数据
        System.out.println("【测试1】有效的产品数据：");
        ProductRequest validProduct = new ProductRequest();
        validProduct.setName("智能手机");
        validProduct.setDescription("高性能智能手机");
        validProduct.setPrice(new BigDecimal("2999.00"));
        validProduct.setStock(100);
        validProduct.setCategory("电子产品");
        
        ValidationResult result1 = scenarioValidatorManager.validate(
            "com.example.validate.controller.ProductController",
            BusinessScenario.PRODUCT_CREATE,
            validProduct
        );
        printResult(result1);
        
        // 测试2：无效的产品类别
        System.out.println("\n【测试2】无效的产品类别：");
        ProductRequest invalidCategory = new ProductRequest();
        invalidCategory.setName("测试产品");
        invalidCategory.setDescription("测试描述");
        invalidCategory.setPrice(new BigDecimal("99.00"));
        invalidCategory.setStock(50);
        invalidCategory.setCategory("InvalidCategory");  // 无效类别
        
        ValidationResult result2 = scenarioValidatorManager.validate(
            "com.example.validate.controller.ProductController",
            BusinessScenario.PRODUCT_CREATE,
            invalidCategory
        );
        printResult(result2);
        
        // 测试3：电子产品价格过低
        System.out.println("\n【测试3】电子产品价格过低（业务规则）：");
        ProductRequest lowPrice = new ProductRequest();
        lowPrice.setName("便宜手机");
        lowPrice.setDescription("低价手机");
        lowPrice.setPrice(new BigDecimal("50.00"));  // 低于100元
        lowPrice.setStock(50);
        lowPrice.setCategory("电子产品");
        
        ValidationResult result3 = scenarioValidatorManager.validate(
            "com.example.validate.controller.ProductController",
            BusinessScenario.PRODUCT_CREATE,
            lowPrice
        );
        printResult(result3);
    }
    
    /**
     * 演示5：产品上架场景（快速失败）
     */
    private void demoProductPublish() {
        printSection("演示5：产品上架场景（快速失败模式）");
        
        // 测试1：有效的上架数据
        System.out.println("【测试1】有效的上架数据：");
        ProductRequest validPublish = new ProductRequest();
        validPublish.setName("精品图书");
        validPublish.setDescription("优质图书产品");
        validPublish.setPrice(new BigDecimal("59.00"));
        validPublish.setStock(200);
        validPublish.setCategory("图书");
        
        ValidationResult result1 = scenarioValidatorManager.validate(
            "com.example.validate.controller.ProductController",
            BusinessScenario.PRODUCT_PUBLISH,
            validPublish
        );
        printResult(result1);
        
        // 测试2：多个错误（快速失败）
        System.out.println("\n【测试2】多个错误（快速失败模式）：");
        ProductRequest invalidPublish = new ProductRequest();
        invalidPublish.setName("测试产品");
        invalidPublish.setDescription("描述");  // 太短
        invalidPublish.setPrice(new BigDecimal("-10.00"));  // 负数
        invalidPublish.setStock(-5);  // 负数
        invalidPublish.setCategory("InvalidCategory");  // 无效类别
        
        ValidationResult result2 = scenarioValidatorManager.validate(
            "com.example.validate.controller.ProductController",
            BusinessScenario.PRODUCT_PUBLISH,
            invalidPublish
        );
        printResult(result2);
        System.out.println("注意：上架场景使用快速失败模式，遇到第一个错误就返回");
    }
    
    /**
     * 演示6：场景对比
     */
    private void demoScenarioComparison() {
        printSection("演示6：场景对比（同一数据在不同场景下的校验结果）");
        
        // 创建一个没有邮箱的用户数据
        UserRequest user = new UserRequest();
        user.setUsername("testuser");
        user.setPassword("password123");
        // 不设置邮箱
        
        System.out.println("测试数据：用户名=testuser, 密码=password123, 邮箱=未设置\n");
        
        // 在注册场景下校验
        System.out.println("【场景1】用户注册（需要邮箱校验）：");
        ValidationResult registerResult = scenarioValidatorManager.validate(
            "com.example.validate.controller.UserController",
            BusinessScenario.USER_REGISTER,
            user
        );
        printResult(registerResult);
        
        // 在更新场景下校验
        System.out.println("\n【场景2】用户更新（不需要邮箱校验）：");
        ValidationResult updateResult = scenarioValidatorManager.validate(
            "com.example.validate.controller.UserController",
            BusinessScenario.USER_UPDATE,
            user
        );
        printResult(updateResult);
        
        // 在登录场景下校验
        System.out.println("\n【场景3】用户登录（仅基础校验）：");
        ValidationResult loginResult = scenarioValidatorManager.validate(
            "com.example.validate.controller.UserController",
            BusinessScenario.USER_LOGIN,
            user
        );
        printResult(loginResult);
        
        System.out.println("\n结论：同一数据在不同场景下有不同的校验规则！");
    }
    
    /**
     * 演示7：查询场景信息
     */
    private void demoScenarioInfo() {
        printSection("演示7：查询场景信息");
        
        // 查询UserController支持的场景
        System.out.println("【UserController支持的场景】：");
        var userScenarios = scenarioValidatorManager.getSupportedScenarios(
            "com.example.validate.controller.UserController"
        );
        for (BusinessScenario scenario : userScenarios) {
            var validators = scenarioValidatorManager.getValidators(
                "com.example.validate.controller.UserController",
                scenario
            );
            System.out.println(String.format("  - %s (%s): %d个校验器",
                scenario.getCode(),
                scenario.getDescription(),
                validators.size()
            ));
        }
        
        // 查询ProductController支持的场景
        System.out.println("\n【ProductController支持的场景】：");
        var productScenarios = scenarioValidatorManager.getSupportedScenarios(
            "com.example.validate.controller.ProductController"
        );
        for (BusinessScenario scenario : productScenarios) {
            var validators = scenarioValidatorManager.getValidators(
                "com.example.validate.controller.ProductController",
                scenario
            );
            System.out.println(String.format("  - %s (%s): %d个校验器",
                scenario.getCode(),
                scenario.getDescription(),
                validators.size()
            ));
        }
        
        // 详细显示用户注册场景的校验器
        System.out.println("\n【用户注册场景的校验器详情】：");
        var registerValidators = scenarioValidatorManager.getValidators(
            "com.example.validate.controller.UserController",
            BusinessScenario.USER_REGISTER
        );
        for (int i = 0; i < registerValidators.size(); i++) {
            Validator<?> validator = registerValidators.get(i);
            System.out.println(String.format("  %d. %s (优先级: %d)",
                i + 1,
                validator.getClass().getSimpleName(),
                validator.getOrder()
            ));
        }
    }
    
    /**
     * 打印章节标题
     */
    private void printSection(String title) {
        System.out.println("\n" + "-".repeat(80));
        System.out.println(title);
        System.out.println("-".repeat(80));
    }
    
    /**
     * 打印校验结果
     */
    private void printResult(ValidationResult result) {
        if (result.isValid()) {
            System.out.println("✅ 校验通过");
        } else {
            System.out.println("❌ 校验失败");
            System.out.println("错误列表：");
            for (int i = 0; i < result.getErrors().size(); i++) {
                System.out.println(String.format("  %d. %s", i + 1, result.getErrors().get(i)));
            }
        }
    }
}