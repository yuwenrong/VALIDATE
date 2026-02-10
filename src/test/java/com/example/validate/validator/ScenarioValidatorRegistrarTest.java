package com.example.validate.validator;

import com.example.validate.controller.ProductController;
import com.example.validate.controller.UserController;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 场景校验器注册器测试
 */
@SpringBootTest
class ScenarioValidatorRegistrarTest {
    
    @Autowired
    private ScenarioValidatorManager scenarioValidatorManager;
    
    @Test
    void testUserControllerRegistration() {
        String controllerName = UserController.class.getName();
        
        // 验证UserController的场景已注册
        Set<BusinessScenario> scenarios = scenarioValidatorManager.getSupportedScenarios(controllerName);
        
        assertNotNull(scenarios);
        assertFalse(scenarios.isEmpty());
        
        // 验证注册了正确的场景
        assertTrue(scenarios.contains(BusinessScenario.USER_REGISTER));
        assertTrue(scenarios.contains(BusinessScenario.USER_UPDATE));
        assertTrue(scenarios.contains(BusinessScenario.USER_LOGIN));
    }
    
    @Test
    void testProductControllerRegistration() {
        String controllerName = ProductController.class.getName();
        
        // 验证ProductController的场景已注册
        Set<BusinessScenario> scenarios = scenarioValidatorManager.getSupportedScenarios(controllerName);
        
        assertNotNull(scenarios);
        assertFalse(scenarios.isEmpty());
        
        // 验证注册了正确的场景
        assertTrue(scenarios.contains(BusinessScenario.PRODUCT_CREATE));
        assertTrue(scenarios.contains(BusinessScenario.PRODUCT_UPDATE));
        assertTrue(scenarios.contains(BusinessScenario.PRODUCT_PUBLISH));
    }
    
    @Test
    void testUserRegisterScenarioValidators() {
        String controllerName = UserController.class.getName();
        
        // 获取USER_REGISTER场景的校验器
        var validators = scenarioValidatorManager.getValidators(
                controllerName,
                BusinessScenario.USER_REGISTER
        );
        
        // USER_REGISTER场景应该有3个校验器
        assertEquals(3, validators.size());
    }
    
    @Test
    void testUserUpdateScenarioValidators() {
        String controllerName = UserController.class.getName();
        
        // 获取USER_UPDATE场景的校验器
        var validators = scenarioValidatorManager.getValidators(
                controllerName,
                BusinessScenario.USER_UPDATE
        );
        
        // USER_UPDATE场景应该有2个校验器
        assertEquals(2, validators.size());
    }
    
    @Test
    void testUserLoginScenarioValidators() {
        String controllerName = UserController.class.getName();
        
        // 获取USER_LOGIN场景的校验器
        var validators = scenarioValidatorManager.getValidators(
                controllerName,
                BusinessScenario.USER_LOGIN
        );
        
        // USER_LOGIN场景应该有1个校验器
        assertEquals(1, validators.size());
    }
    
    @Test
    void testProductCreateScenarioValidators() {
        String controllerName = ProductController.class.getName();
        
        // 获取PRODUCT_CREATE场景的校验器
        var validators = scenarioValidatorManager.getValidators(
                controllerName,
                BusinessScenario.PRODUCT_CREATE
        );
        
        // PRODUCT_CREATE场景应该有2个校验器
        assertEquals(2, validators.size());
    }
    
    @Test
    void testProductUpdateScenarioValidators() {
        String controllerName = ProductController.class.getName();
        
        // 获取PRODUCT_UPDATE场景的校验器
        var validators = scenarioValidatorManager.getValidators(
                controllerName,
                BusinessScenario.PRODUCT_UPDATE
        );
        
        // PRODUCT_UPDATE场景应该有1个校验器
        assertEquals(1, validators.size());
    }
    
    @Test
    void testValidatorOrdering() {
        String controllerName = UserController.class.getName();
        
        // 获取校验器列表
        var validators = scenarioValidatorManager.getValidators(
                controllerName,
                BusinessScenario.USER_REGISTER
        );
        
        // 验证校验器按优先级排序
        for (int i = 0; i < validators.size() - 1; i++) {
            assertTrue(validators.get(i).getOrder() <= validators.get(i + 1).getOrder(),
                    "校验器应该按优先级排序");
        }
    }
}