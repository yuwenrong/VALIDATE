package com.example.validate.demo;

import com.example.validate.controller.dto.UserRequest;
import com.example.validate.validator.BusinessScenario;
import com.example.validate.validator.ScenarioValidatorManager;
import com.example.validate.validator.ValidationResult;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * 快速演示 - 最简单的使用示例
 */
@SpringBootTest
public class QuickDemo {
    
    @Autowired
    private ScenarioValidatorManager scenarioValidatorManager;
    
    @Test
    public void quickDemo() {
        System.out.println("\n========== 快速演示：场景校验器链 ==========\n");
        
        // 示例1：用户注册 - 完整校验
        System.out.println("【示例1】用户注册场景");
        UserRequest registerUser = new UserRequest();
        registerUser.setUsername("zhangsan");
        registerUser.setPassword("password123");
        registerUser.setEmail("zhangsan@example.com");
        
        ValidationResult registerResult = scenarioValidatorManager.validate(
            "com.example.validate.controller.UserController",
            BusinessScenario.USER_REGISTER,
            registerUser
        );
        
        System.out.println("结果: " + (registerResult.isValid() ? "✅ 通过" : "❌ 失败"));
        if (!registerResult.isValid()) {
            registerResult.getErrors().forEach(error -> System.out.println("  - " + error));
        }
        
        // 示例2：用户登录 - 仅基础校验
        System.out.println("\n【示例2】用户登录场景");
        UserRequest loginUser = new UserRequest();
        loginUser.setUsername("zhangsan");
        loginUser.setPassword("password123");
        // 登录不需要邮箱
        
        ValidationResult loginResult = scenarioValidatorManager.validate(
            "com.example.validate.controller.UserController",
            BusinessScenario.USER_LOGIN,
            loginUser
        );
        
        System.out.println("结果: " + (loginResult.isValid() ? "✅ 通过" : "❌ 失败"));
        if (!loginResult.isValid()) {
            loginResult.getErrors().forEach(error -> System.out.println("  - " + error));
        }
        
        // 示例3：校验失败的情况
        System.out.println("\n【示例3】校验失败示例");
        UserRequest invalidUser = new UserRequest();
        invalidUser.setUsername("ab");  // 太短
        invalidUser.setPassword("123");  // 太短
        invalidUser.setEmail("invalid");  // 格式错误
        
        ValidationResult failResult = scenarioValidatorManager.validate(
            "com.example.validate.controller.UserController",
            BusinessScenario.USER_REGISTER,
            invalidUser
        );
        
        System.out.println("结果: " + (failResult.isValid() ? "✅ 通过" : "❌ 失败"));
        if (!failResult.isValid()) {
            System.out.println("错误列表:");
            failResult.getErrors().forEach(error -> System.out.println("  - " + error));
        }
        
        System.out.println("\n========== 演示完成 ==========\n");
    }
}