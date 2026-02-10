package com.example.validate.validator;

import java.lang.annotation.*;

/**
 * 场景校验注解
 * 用于在方法级别指定校验场景
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface ValidateWithScenario {
    
    /**
     * 业务场景
     * @return 业务场景
     */
    BusinessScenario value();
    
    /**
     * 场景代码（可选）
     * 如果指定了场景代码，会优先使用代码解析场景
     * @return 场景代码
     */
    String scenarioCode() default "";
}