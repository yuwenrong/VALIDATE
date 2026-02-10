package com.example.validate.validator;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 业务场景枚举测试
 */
class BusinessScenarioTest {
    
    @Test
    void testFromCode_ValidCode() {
        // 测试有效的场景代码
        assertEquals(BusinessScenario.USER_REGISTER, BusinessScenario.fromCode("user_register"));
        assertEquals(BusinessScenario.USER_UPDATE, BusinessScenario.fromCode("user_update"));
        assertEquals(BusinessScenario.USER_LOGIN, BusinessScenario.fromCode("user_login"));
        assertEquals(BusinessScenario.PRODUCT_CREATE, BusinessScenario.fromCode("product_create"));
        assertEquals(BusinessScenario.PRODUCT_UPDATE, BusinessScenario.fromCode("product_update"));
        assertEquals(BusinessScenario.PRODUCT_PUBLISH, BusinessScenario.fromCode("product_publish"));
    }
    
    @Test
    void testFromCode_InvalidCode() {
        // 测试无效的场景代码，应返回默认场景
        assertEquals(BusinessScenario.DEFAULT, BusinessScenario.fromCode("invalid_code"));
        assertEquals(BusinessScenario.DEFAULT, BusinessScenario.fromCode(""));
        assertEquals(BusinessScenario.DEFAULT, BusinessScenario.fromCode(null));
    }
    
    @Test
    void testGetCode() {
        assertEquals("user_register", BusinessScenario.USER_REGISTER.getCode());
        assertEquals("product_create", BusinessScenario.PRODUCT_CREATE.getCode());
        assertEquals("default", BusinessScenario.DEFAULT.getCode());
    }
    
    @Test
    void testGetDescription() {
        assertEquals("用户注册", BusinessScenario.USER_REGISTER.getDescription());
        assertEquals("产品创建", BusinessScenario.PRODUCT_CREATE.getDescription());
        assertEquals("默认", BusinessScenario.DEFAULT.getDescription());
    }
    
    @Test
    void testAllScenarios() {
        // 确保所有场景都能正确获取
        BusinessScenario[] scenarios = BusinessScenario.values();
        assertTrue(scenarios.length >= 8, "应该至少有8个场景");
        
        for (BusinessScenario scenario : scenarios) {
            assertNotNull(scenario.getCode());
            assertNotNull(scenario.getDescription());
            assertFalse(scenario.getCode().isEmpty());
            assertFalse(scenario.getDescription().isEmpty());
        }
    }
}