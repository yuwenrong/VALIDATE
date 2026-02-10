package com.example.validate.validator.user;

import com.example.validate.controller.dto.UserRequest;
import com.example.validate.validator.AbstractValidator;
import com.example.validate.validator.ValidationResult;
import org.springframework.stereotype.Component;

/**
 * 用户业务逻辑校验器
 */
@Component
public class UserBusinessValidator extends AbstractValidator<UserRequest> {
    
    @Override
    protected void doValidate(UserRequest request, ValidationResult result) {
        // 模拟业务规则校验
        
        // 例如：特定用户名限制
        if ("admin".equalsIgnoreCase(request.getUsername())) {
            result.addError("不允许使用admin作为用户名");
        }
        
        // 例如：特定年龄段需要额外信息
        if (request.getAge() != null && request.getAge() < 18) {
            // 模拟未成年用户需要监护人信息
            result.addError("未成年用户需要提供监护人信息");
        }
        
        // 例如：模拟检查用户名是否已存在
        if ("john".equalsIgnoreCase(request.getUsername())) {
            result.addError("该用户名已被注册");
        }
        
        // 可以添加更多复杂的业务规则校验
    }
    
    @Override
    public int getOrder() {
        // 业务校验优先级最低
        return 2;
    }
}