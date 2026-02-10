package com.example.validate.validator.user;

import com.example.validate.controller.dto.UserRequest;
import com.example.validate.validator.AbstractValidator;
import com.example.validate.validator.ValidationResult;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * 用户基本信息校验器
 */
@Component
public class UserBasicValidator extends AbstractValidator<UserRequest> {
    
    @Override
    protected void doValidate(UserRequest request, ValidationResult result) {
        // 校验用户名
        if (!StringUtils.hasText(request.getUsername())) {
            result.addError("用户名不能为空");
        } else if (request.getUsername().length() < 3 || request.getUsername().length() > 20) {
            result.addError("用户名长度必须在3-20个字符之间");
        }
        
        // 校验密码
        if (!StringUtils.hasText(request.getPassword())) {
            result.addError("密码不能为空");
        } else if (request.getPassword().length() < 6 || request.getPassword().length() > 20) {
            result.addError("密码长度必须在6-20个字符之间");
        }
        
        // 校验年龄
        if (request.getAge() != null && (request.getAge() < 0 || request.getAge() > 150)) {
            result.addError("年龄必须在0-150岁之间");
        }
    }
    
    @Override
    public int getOrder() {
        // 基本校验优先级最高
        return 0;
    }
}