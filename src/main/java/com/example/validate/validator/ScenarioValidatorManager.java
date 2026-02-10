package com.example.validate.validator;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 场景校验器管理器
 * 支持根据业务场景动态选择校验器链
 */
@Component
public class ScenarioValidatorManager {
    
    @Autowired
    private ApplicationContext applicationContext;
    
    // 存储控制器类名 -> 场景 -> 校验器配置的映射
    private final Map<String, Map<BusinessScenario, ValidatorChainConfig>> scenarioValidatorMap = new ConcurrentHashMap<>();
    
    /**
     * 校验器链配置
     */
    public static class ValidatorChainConfig {
        private final List<Validator<?>> validators;
        private final boolean failFast;
        
        public ValidatorChainConfig(List<Validator<?>> validators, boolean failFast) {
            this.validators = validators;
            this.failFast = failFast;
        }
        
        public List<Validator<?>> getValidators() {
            return validators;
        }
        
        public boolean isFailFast() {
            return failFast;
        }
    }
    
    /**
     * 注册场景校验器链
     * @param controllerName 控制器类名
     * @param scenario 业务场景
     * @param validatorClasses 校验器类列表
     * @param failFast 是否快速失败
     */
    public void registerScenarioValidators(String controllerName, BusinessScenario scenario, 
                                         Class<? extends Validator<?>>[] validatorClasses, boolean failFast) {
        List<Validator<?>> validators = new ArrayList<>();
        
        // 创建校验器实例
        for (Class<? extends Validator<?>> validatorClass : validatorClasses) {
            try {
                Validator<?> validator = applicationContext.getBean(validatorClass);
                validators.add(validator);
            } catch (Exception e) {
                throw new RuntimeException("无法创建校验器实例: " + validatorClass.getName(), e);
            }
        }
        
        // 按优先级排序
        validators.sort(Comparator.comparingInt(Validator::getOrder));
        
        // 存储配置
        scenarioValidatorMap.computeIfAbsent(controllerName, k -> new ConcurrentHashMap<>())
                .put(scenario, new ValidatorChainConfig(validators, failFast));
    }
    
    /**
     * 执行指定场景的校验器链
     * @param controllerName 控制器类名
     * @param scenario 业务场景
     * @param request 请求对象
     * @param <T> 请求类型
     * @return 校验结果
     */
    @SuppressWarnings("unchecked")
    public <T> ValidationResult validate(String controllerName, BusinessScenario scenario, T request) {
        ValidationResult result = new ValidationResult();
        
        // 获取场景配置
        Map<BusinessScenario, ValidatorChainConfig> scenarioMap = scenarioValidatorMap.get(controllerName);
        if (scenarioMap == null) {
            return result; // 没有配置校验器，返回成功
        }
        
        ValidatorChainConfig config = scenarioMap.get(scenario);
        if (config == null) {
            // 尝试使用默认场景
            config = scenarioMap.get(BusinessScenario.DEFAULT);
            if (config == null) {
                return result; // 没有配置校验器，返回成功
            }
        }
        
        // 执行校验器链
        for (Validator<?> validator : config.getValidators()) {
            try {
                Validator<T> typedValidator = (Validator<T>) validator;
                ValidationResult validationResult = typedValidator.validate(request);
                result.merge(validationResult);
                
                // 如果配置了快速失败且校验失败，立即返回
                if (config.isFailFast() && !validationResult.isValid()) {
                    return result;
                }
            } catch (ClassCastException e) {
                // 类型不匹配，跳过此校验器
                result.addError("校验器类型不匹配: " + validator.getClass().getSimpleName());
                if (config.isFailFast()) {
                    return result;
                }
            }
        }
        
        return result;
    }
    
    /**
     * 获取指定场景的校验器列表
     * @param controllerName 控制器类名
     * @param scenario 业务场景
     * @return 校验器列表
     */
    public List<Validator<?>> getValidators(String controllerName, BusinessScenario scenario) {
        Map<BusinessScenario, ValidatorChainConfig> scenarioMap = scenarioValidatorMap.get(controllerName);
        if (scenarioMap == null) {
            return Collections.emptyList();
        }
        
        ValidatorChainConfig config = scenarioMap.get(scenario);
        if (config == null) {
            config = scenarioMap.get(BusinessScenario.DEFAULT);
            if (config == null) {
                return Collections.emptyList();
            }
        }
        
        return config.getValidators();
    }
    
    /**
     * 获取控制器支持的所有场景
     * @param controllerName 控制器类名
     * @return 场景列表
     */
    public Set<BusinessScenario> getSupportedScenarios(String controllerName) {
        Map<BusinessScenario, ValidatorChainConfig> scenarioMap = scenarioValidatorMap.get(controllerName);
        return scenarioMap != null ? scenarioMap.keySet() : Collections.emptySet();
    }
    
    /**
     * 清除指定控制器的所有场景配置
     * @param controllerName 控制器类名
     */
    public void clearScenarioValidators(String controllerName) {
        scenarioValidatorMap.remove(controllerName);
    }
}