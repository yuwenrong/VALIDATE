package com.example.validate.validator;

/**
 * 校验器接口，所有校验器都需要实现此接口
 * @param <T> 需要校验的请求类型
 */
public interface Validator<T> {
    
    /**
     * 执行校验逻辑
     * @param request 请求对象
     * @return 校验结果
     */
    ValidationResult validate(T request);
    
    /**
     * 获取校验器优先级，数字越小优先级越高
     * @return 优先级
     */
    default int getOrder() {
        return 0;
    }
}