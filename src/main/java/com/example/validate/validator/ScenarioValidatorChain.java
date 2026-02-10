package com.example.validate.validator;

import java.lang.annotation.*;

/**
 * 场景校验器链注解
 * 用于配置不同业务场景下的校验器链
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Repeatable(ScenarioValidatorChains.class)
public @interface ScenarioValidatorChain {
    
    /**
     * 业务场景
     * @return 业务场景
     */
    BusinessScenario scenario();
    
    /**
     * 校验器类列表
     * @return 校验器类数组
     */
    Class<? extends Validator<?>>[] validators();
    
    /**
     * 是否快速失败
     * 如果为true，遇到第一个校验失败就立即返回
     * 如果为false，会执行所有校验器并收集所有错误
     * @return 是否快速失败
     */
    boolean failFast() default false;
}