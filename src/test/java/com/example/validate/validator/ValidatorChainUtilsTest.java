package com.example.validate.validator;

import com.example.validate.controller.UserController;
import com.example.validate.controller.dto.UserRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 校验器链工具类测试
 */
@SpringBootTest
class ValidatorChainUtilsTest {
    
    @Autowired
    private ValidatorChainUtils validatorChainUtils;
    
    @Test
    void testValidateWithScenario_Success() {
        // 创建有效的请求
        UserRequest request = new UserRequest();
        request.setUsername("testuser");
        request.setPassword("password123");
        request.setEmail("test@example.com");
        
        // 执行场景校验
        ValidationResult result = validatorChainUtils.validateWithScenario(
                UserController.class,
                BusinessScenario.USER_REGISTER,
                request
        );
        
        assertTrue(result.isValid());
    }
    
    @Test
    void testValidateWithScenario_Failure() {
        // 创建无效的请求
        UserRequest request = new UserRequest();
        request.setUsername("ab"); // 用户名太短
        request.setPassword("123"); // 密码太短
        
        // 执行场景校验
        ValidationResult result = validatorChainUtils.validateWithScenario(
                UserController.class,
                BusinessScenario.USER_REGISTER,
                request
        );
        
        assertFalse(result.isValid());
        assertFalse(result.getErrors().isEmpty());
    }
    
    @Test
    void testGetSupportedScenarios() {
        // 获取UserController支持的场景
        Set<BusinessScenario> scenarios = validatorChainUtils.getSupportedScenarios(UserController.class);
        
        assertNotNull(scenarios);
        assertFalse(scenarios.isEmpty());
        
        // UserController应该支持这些场景
        assertTrue(scenarios.contains(BusinessScenario.USER_REGISTER));
        assertTrue(scenarios.contains(BusinessScenario.USER_UPDATE));
        assertTrue(scenarios.contains(BusinessScenario.USER_LOGIN));
    }
    
    @Test
    void testGetScenarioValidators() {
        // 获取注册场景的校验器
        List<Validator<?>> validators = validatorChainUtils.getScenarioValidators(
                UserController.class,
                BusinessScenario.USER_REGISTER
        );
        
        assertNotNull(validators);
        assertFalse(validators.isEmpty());
        
        // 注册场景应该有3个校验器
        assertEquals(3, validators.size());
    }
    
    @Test
    void testSupportsScenario() {
        // 测试支持的场景
        assertTrue(validatorChainUtils.supportsScenario(
                UserController.class,
                BusinessScenario.USER_REGISTER
        ));
        
        assertTrue(validatorChainUtils.supportsScenario(
                UserController.class,
                BusinessScenario.USER_UPDATE
        ));
        
        assertTrue(validatorChainUtils.supportsScenario(
                UserController.class,
                BusinessScenario.USER_LOGIN
        ));
    }
    
    @Test
    void testGetValidatorCount() {
        // 获取注册场景的校验器数量
        int registerCount = validatorChainUtils.getValidatorCount(
                UserController.class,
                BusinessScenario.USER_REGISTER
        );
        assertEquals(3, registerCount);
        
        // 获取更新场景的校验器数量
        int updateCount = validatorChainUtils.getValidatorCount(
                UserController.class,
                BusinessScenario.USER_UPDATE
        );
        assertEquals(2, updateCount);
        
        // 获取登录场景的校验器数量
        int loginCount = validatorChainUtils.getValidatorCount(
                UserController.class,
                BusinessScenario.USER_LOGIN
        );
        assertEquals(1, loginCount);
    }
    
    @Test
    void testDifferentScenarios() {
        UserRequest request = new UserRequest();
        request.setUsername("testuser");
        request.setPassword("password123");
        // 不设置邮箱
        
        // 注册场景需要邮箱校验，可能会失败或警告
        ValidationResult registerResult = validatorChainUtils.validateWithScenario(
                UserController.class,
                BusinessScenario.USER_REGISTER,
                request
        );
        
        // 更新场景不需要邮箱校验，应该通过
        ValidationResult updateResult = validatorChainUtils.validateWithScenario(
                UserController.class,
                BusinessScenario.USER_UPDATE,
                request
        );
        
        // 登录场景只需要基础校验，应该通过
        ValidationResult loginResult = validatorChainUtils.validateWithScenario(
                UserController.class,
                BusinessScenario.USER_LOGIN,
                request
        );
        
        assertTrue(updateResult.isValid());
        assertTrue(loginResult.isValid());
    }
}