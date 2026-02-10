package com.example.validate.validator;

/**
 * 业务场景枚举
 * 用于标识不同的业务场景，以便选择相应的校验器链
 */
public enum BusinessScenario {
    
    /**
     * 用户注册场景
     */
    USER_REGISTER("user_register", "用户注册"),
    
    /**
     * 用户更新场景
     */
    USER_UPDATE("user_update", "用户更新"),
    
    /**
     * 用户登录场景
     */
    USER_LOGIN("user_login", "用户登录"),
    
    /**
     * 产品创建场景
     */
    PRODUCT_CREATE("product_create", "产品创建"),
    
    /**
     * 产品更新场景
     */
    PRODUCT_UPDATE("product_update", "产品更新"),
    
    /**
     * 产品上架场景
     */
    PRODUCT_PUBLISH("product_publish", "产品上架"),
    
    /**
     * 产品下架场景
     */
    PRODUCT_UNPUBLISH("product_unpublish", "产品下架"),
    
    /**
     * 默认场景
     */
    DEFAULT("default", "默认");
    
    private final String code;
    private final String description;
    
    BusinessScenario(String code, String description) {
        this.code = code;
        this.description = description;
    }
    
    public String getCode() {
        return code;
    }
    
    public String getDescription() {
        return description;
    }
    
    /**
     * 根据代码获取业务场景
     * @param code 场景代码
     * @return 业务场景
     */
    public static BusinessScenario fromCode(String code) {
        for (BusinessScenario scenario : values()) {
            if (scenario.code.equals(code)) {
                return scenario;
            }
        }
        return DEFAULT;
    }
}