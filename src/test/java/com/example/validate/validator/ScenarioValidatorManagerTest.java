package com.example.validate.validator;

import com.example.validate.controller.dto.UserRequest;
import com.example.validate.validator.user.UserBasicValidator;
import com.example.validate.validator.user.UserBusinessValidator;
import com.example.validate.validator.user.UserEmailValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 场景校验器管理器测试
 */
@SpringBootTest
class ScenarioValidatorManagerTest {
    
    @Autowired
    private ScenarioValidatorManager scenarioValidatorManager;
    
    private static final String TEST_CONTROLLER = "TestController";
    
    @BeforeEach
    void setUp() {
        // 清除测试控制器的配置
        scenarioValidatorManager.clearScenarioValidators(TEST_CONTROLLER);
    }
    
    @Test
    void testRegisterScenarioValidators() {
        // 注册场景校验器
        Class<? extends Validator<?>>[] validators = new Class[]{
                UserBasicValidator.class,
                UserEmailValidator.class
        };
        
        scenarioValidatorManager.registerScenarioValidators(
                TEST_CONTROLLER,
                BusinessScenario.USER_REGISTER,
                validators,
                false
        );
        
        // 验证注册成功
        List<Validator<?>> registeredValidators = scenarioValidatorManager.getValidators(
                TEST_CONTROLLER,
                BusinessScenario.USER_REGISTER
        );
        
        assertEquals(2, registeredValidators.size());
    }
    
    @Test
    void testValidate_Success() {
        // 注册校验器
        Class<? extends Validator<?>>[] validators = new Class[]{
                UserBasicValidator.class
        };
        
        scenarioValidatorManager.registerScenarioValidators(
                TEST_CONTROLLER,
                BusinessScenario.USER_LOGIN,
                validators,
                false
        );
        
        // 创建有效的请求
        UserRequest request = new UserRequest();
        request.setUsername("testuser");
        request.setPassword("password123");
        
        // 执行校验
        ValidationResult result = scenarioValidatorManager.validate(
                TEST_CONTROLLER,
                BusinessScenario.USER_LOGIN,
                request
        );
        
        assertTrue(result.isValid());
        assertTrue(result.getErrors().isEmpty());
    }
    
    @Test
    void testValidate_Failure() {
        // 注册校验器
        Class<? extends Validator<?>>[] validators = new Class[]{
                UserBasicValidator.class
        };
        
        scenarioValidatorManager.registerScenarioValidators(
                TEST_CONTROLLER,
                BusinessScenario.USER_LOGIN,
                validators,
                false
        );
        
        // 创建无效的请求
        UserRequest request = new UserRequest();
        request.setUsername("ab"); // 用户名太短
        request.setPassword("123"); // 密码太短
        
        // 执行校验
        ValidationResult result = scenarioValidatorManager.validate(
                TEST_CONTROLLER,
                BusinessScenario.USER_LOGIN,
                request
        );
        
        assertFalse(result.isValid());
        assertEquals(2, result.getErrors().size());
    }
    
    @Test
    void testValidate_FailFast() {
        // 注册校验器，启用快速失败
        Class<? extends Validator<?>>[] validators = new Class[]{
                UserBasicValidator.class,
                UserEmailValidator.class
        };
        
        scenarioValidatorManager.registerScenarioValidators(
                TEST_CONTROLLER,
                BusinessScenario.USER_REGISTER,
                validators,
                true // 快速失败
        );
        
        // 创建无效的请求
        UserRequest request = new UserRequest();
        request.setUsername("ab"); // 用户名太短，第一个校验器就会失败
        request.setPassword("123"); // 密码太短
        request.setEmail("invalid-email"); // 邮箱格式错误
        
        // 执行校验
        ValidationResult result = scenarioValidatorManager.validate(
                TEST_CONTROLLER,
                BusinessScenario.USER_REGISTER,
                request
        );
        
        assertFalse(result.isValid());
        // 快速失败模式下，应该在第一个校验器失败后就返回
        assertTrue(result.getErrors().size() >= 1);
    }
    
    @Test
    void testValidate_NoFailFast() {
        // 注册校验器，不启用快速失败
        Class<? extends Validator<?>>[] validators = new Class[]{
                UserBasicValidator.class,
                UserEmailValidator.class
        };
        
        scenarioValidatorManager.registerScenarioValidators(
                TEST_CONTROLLER,
                BusinessScenario.USER_REGISTER,
                validators,
                false // 不快速失败
        );
        
        // 创建无效的请求
        UserRequest request = new UserRequest();
        request.setUsername("ab"); // 用户名太短
        request.setPassword("123"); // 密码太短
        request.setEmail("invalid-email"); // 邮箱格式错误
        
        // 执行校验
        ValidationResult result = scenarioValidatorManager.validate(
                TEST_CONTROLLER,
                BusinessScenario.USER_REGISTER,
                request
        );
        
        assertFalse(result.isValid());
        // 非快速失败模式下，应该收集所有错误
        assertTrue(result.getErrors().size() >= 3);
    }
    
    @Test
    void testValidate_FallbackToDefault() {
        // 只注册默认场景
        Class<? extends Validator<?>>[] validators = new Class[]{
                UserBasicValidator.class
        };
        
        scenarioValidatorManager.registerScenarioValidators(
                TEST_CONTROLLER,
                BusinessScenario.DEFAULT,
                validators,
                false
        );
        
        // 创建请求
        UserRequest request = new UserRequest();
        request.setUsername("testuser");
        request.setPassword("password123");
        
        // 使用未注册的场景，应该回退到默认场景
        ValidationResult result = scenarioValidatorManager.validate(
                TEST_CONTROLLER,
                BusinessScenario.USER_REGISTER,
                request
        );
        
        assertTrue(result.isValid());
    }
    
    @Test
    void testValidate_NoValidators() {
        // 不注册任何校验器
        UserRequest request = new UserRequest();
        
        // 执行校验
        ValidationResult result = scenarioValidatorManager.validate(
                TEST_CONTROLLER,
                BusinessScenario.USER_REGISTER,
                request
        );
        
        // 没有校验器时，应该返回成功
        assertTrue(result.isValid());
    }
    
    @Test
    void testGetSupportedScenarios() {
        // 注册多个场景
        Class<? extends Validator<?>>[] validators = new Class[]{
                UserBasicValidator.class
        };
        
        scenarioValidatorManager.registerScenarioValidators(
                TEST_CONTROLLER,
                BusinessScenario.USER_REGISTER,
                validators,
                false
        );
        
        scenarioValidatorManager.registerScenarioValidators(
                TEST_CONTROLLER,
                BusinessScenario.USER_UPDATE,
                validators,
                false
        );
        
        // 获取支持的场景
        Set<BusinessScenario> scenarios = scenarioValidatorManager.getSupportedScenarios(TEST_CONTROLLER);
        
        assertEquals(2, scenarios.size());
        assertTrue(scenarios.contains(BusinessScenario.USER_REGISTER));
        assertTrue(scenarios.contains(BusinessScenario.USER_UPDATE));
    }
    
    @Test
    void testGetValidators() {
        // 注册校验器
        Class<? extends Validator<?>>[] validators = new Class[]{
                UserBasicValidator.class,
                UserEmailValidator.class,
                UserBusinessValidator.class
        };
        
        scenarioValidatorManager.registerScenarioValidators(
                TEST_CONTROLLER,
                BusinessScenario.USER_REGISTER,
                validators,
                false
        );
        
        // 获取校验器列表
        List<Validator<?>> registeredValidators = scenarioValidatorManager.getValidators(
                TEST_CONTROLLER,
                BusinessScenario.USER_REGISTER
        );
        
        assertEquals(3, registeredValidators.size());
        // 验证校验器按优先级排序
        assertTrue(registeredValidators.get(0).getOrder() <= registeredValidators.get(1).getOrder());
        assertTrue(registeredValidators.get(1).getOrder() <= registeredValidators.get(2).getOrder());
    }
    
    @Test
    void testClearScenarioValidators() {
        // 注册校验器
        Class<? extends Validator<?>>[] validators = new Class[]{
                UserBasicValidator.class
        };
        
        scenarioValidatorManager.registerScenarioValidators(
                TEST_CONTROLLER,
                BusinessScenario.USER_REGISTER,
                validators,
                false
        );
        
        // 验证注册成功
        assertFalse(scenarioValidatorManager.getSupportedScenarios(TEST_CONTROLLER).isEmpty());
        
        // 清除配置
        scenarioValidatorManager.clearScenarioValidators(TEST_CONTROLLER);
        
        // 验证清除成功
        assertTrue(scenarioValidatorManager.getSupportedScenarios(TEST_CONTROLLER).isEmpty());
    }
}