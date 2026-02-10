package com.example.validate.validator;

/**
 * 抽象校验器基类，提供基础实现
 * @param <T> 需要校验的请求类型
 */
public abstract class AbstractValidator<T> implements Validator<T> {
    
    /**
     * 执行校验逻辑
     * @param request 请求对象
     * @return 校验结果
     */
    @Override
    public ValidationResult validate(T request) {
        ValidationResult result = new ValidationResult();
        doValidate(request, result);
        return result;
    }
    
    /**
     * 具体的校验逻辑，由子类实现
     * @param request 请求对象
     * @param result 校验结果
     */
    protected abstract void doValidate(T request, ValidationResult result);
}