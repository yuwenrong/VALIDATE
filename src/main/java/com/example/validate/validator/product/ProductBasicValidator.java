package com.example.validate.validator.product;

import com.example.validate.controller.dto.ProductRequest;
import com.example.validate.validator.AbstractValidator;
import com.example.validate.validator.ValidationResult;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;

/**
 * 产品基本信息校验器
 */
@Component
public class ProductBasicValidator extends AbstractValidator<ProductRequest> {
    
    @Override
    protected void doValidate(ProductRequest request, ValidationResult result) {
        // 校验产品名称
        if (!StringUtils.hasText(request.getName())) {
            result.addError("产品名称不能为空");
        } else if (request.getName().length() < 2 || request.getName().length() > 50) {
            result.addError("产品名称长度必须在2-50个字符之间");
        }
        
        // 校验产品价格
        if (request.getPrice() == null) {
            result.addError("产品价格不能为空");
        } else if (request.getPrice().compareTo(BigDecimal.ZERO) < 0) {
            result.addError("产品价格不能为负数");
        }
        
        // 校验产品库存
        if (request.getStock() == null) {
            result.addError("产品库存不能为空");
        } else if (request.getStock() < 0) {
            result.addError("产品库存不能为负数");
        }
        
        // 校验产品类别
        if (!StringUtils.hasText(request.getCategory())) {
            result.addError("产品类别不能为空");
        }
    }
    
    @Override
    public int getOrder() {
        // 基本校验优先级最高
        return 0;
    }
}