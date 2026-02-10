package com.example.validate.validator;

import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 校验器管理器，用于管理和执行控制器的校验器
 */
@Component
public class ValidatorManager {
    
    // 存储控制器类名到对应校验器列表的映射
    private final Map<String, List<Validator<?>>> validatorMap = new ConcurrentHashMap<>();
    
    /**
     * 注册校验器
     * @param controllerName 控制器类名
     * @param validator 校验器
     * @param <T> 请求类型
     */
    public <T> void registerValidator(String controllerName, Validator<T> validator) {
        validatorMap.computeIfAbsent(controllerName, k -> new ArrayList<>())
                .add(validator);
        
        // 按优先级排序
        validatorMap.get(controllerName).sort(Comparator.comparingInt(Validator::getOrder));
    }
    
    /**
     * 执行指定控制器的所有校验器
     * @param controllerName 控制器类名
     * @param request 请求对象
     * @param <T> 请求类型
     * @return 校验结果
     */
    @SuppressWarnings("unchecked")
    public <T> ValidationResult validate(String controllerName, T request) {
        ValidationResult result = new ValidationResult();
        
        List<Validator<?>> validators = validatorMap.getOrDefault(controllerName, Collections.emptyList());
        for (Validator<?> validator : validators) {
            try {
                Validator<T> typedValidator = (Validator<T>) validator;
                ValidationResult validationResult = typedValidator.validate(request);
                result.merge(validationResult);
                
                // 如果校验失败，可以选择立即返回或继续执行其他校验器
                if (!validationResult.isValid()) {
                    // 如果需要快速失败，可以在这里返回
                    // return result;
                }
            } catch (ClassCastException e) {
                // 类型不匹配，跳过此校验器
                result.addError("校验器类型不匹配: " + validator.getClass().getSimpleName());
            }
        }
        
        return result;
    }
    
    /**
     * 获取指定控制器的所有校验器
     * @param controllerName 控制器类名
     * @return 校验器列表
     */
    public List<Validator<?>> getValidators(String controllerName) {
        return validatorMap.getOrDefault(controllerName, Collections.emptyList());
    }
    
    /**
     * 清除指定控制器的所有校验器
     * @param controllerName 控制器类名
     */
    public void clearValidators(String controllerName) {
        validatorMap.remove(controllerName);
    }
}