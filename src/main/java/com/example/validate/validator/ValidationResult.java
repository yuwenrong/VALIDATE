package com.example.validate.validator;

import java.util.ArrayList;
import java.util.List;

/**
 * 校验结果类，用于存储校验过程中的错误信息
 */
public class ValidationResult {
    private boolean valid = true;
    private List<String> errors = new ArrayList<>();
    
    /**
     * 添加错误信息
     * @param error 错误信息
     */
    public void addError(String error) {
        this.valid = false;
        this.errors.add(error);
    }
    
    /**
     * 合并另一个校验结果
     * @param other 另一个校验结果
     */
    public void merge(ValidationResult other) {
        if (!other.isValid()) {
            this.valid = false;
            this.errors.addAll(other.getErrors());
        }
    }
    
    /**
     * 判断校验是否通过
     * @return 是否校验通过
     */
    public boolean isValid() {
        return valid;
    }
    
    /**
     * 获取所有错误信息
     * @return 错误信息列表
     */
    public List<String> getErrors() {
        return errors;
    }
    
    /**
     * 获取第一个错误信息
     * @return 第一个错误信息，如果没有错误则返回null
     */
    public String getFirstError() {
        return errors.isEmpty() ? null : errors.get(0);
    }
    
    /**
     * 获取所有错误信息的字符串表示
     * @return 错误信息字符串
     */
    public String getErrorsAsString() {
        return String.join("; ", errors);
    }
}