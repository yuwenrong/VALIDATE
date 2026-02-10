package com.example.validate.validator;

import java.lang.annotation.*;

/**
 * 场景校验器链容器注解
 * 用于支持在同一个类上配置多个场景的校验器链
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface ScenarioValidatorChains {
    
    /**
     * 场景校验器链数组
     * @return 场景校验器链数组
     */
    ScenarioValidatorChain[] value();
}