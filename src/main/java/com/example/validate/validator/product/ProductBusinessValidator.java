package com.example.validate.validator.product;

import com.example.validate.controller.dto.ProductRequest;
import com.example.validate.validator.AbstractValidator;
import com.example.validate.validator.ValidationResult;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * 产品业务逻辑校验器
 */
@Component
public class ProductBusinessValidator extends AbstractValidator<ProductRequest> {
    
    // 有效的产品类别
    private static final Set<String> VALID_CATEGORIES = new HashSet<>(
            Arrays.asList("电子产品", "服装", "食品", "家居", "图书", "其他")
    );
    
    @Override
    protected void doValidate(ProductRequest request, ValidationResult result) {
        // 校验产品类别是否有效
        if (request.getCategory() != null && !VALID_CATEGORIES.contains(request.getCategory())) {
            result.addError("无效的产品类别，有效类别为：" + String.join(", ", VALID_CATEGORIES));
        }
        
        // 根据不同类别进行特定校验
        if ("电子产品".equals(request.getCategory())) {
            // 电子产品价格不能太低，模拟业务规则
            if (request.getPrice() != null && request.getPrice().compareTo(new BigDecimal("100")) < 0) {
                result.addError("电子产品价格不能低于100元");
            }
        } else if ("食品".equals(request.getCategory())) {
            // 食品必须有详细描述，模拟业务规则
            if (request.getDescription() == null || request.getDescription().length() < 20) {
                result.addError("食品类产品描述不能少于20个字符");
            }
        }
        
        // 模拟检查产品名称是否已存在
        if ("iPhone".equalsIgnoreCase(request.getName())) {
            result.addError("该产品名称已被使用");
        }
        
        // 高价产品库存限制，模拟业务规则
        if (request.getPrice() != null && request.getStock() != null 
                && request.getPrice().compareTo(new BigDecimal("10000")) > 0 
                && request.getStock() > 50) {
            result.addError("高价产品（价格超过10000元）库存不能超过50个");
        }
    }
    
    @Override
    public int getOrder() {
        // 业务校验优先级较低
        return 1;
    }
}