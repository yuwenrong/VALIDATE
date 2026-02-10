package com.example.validate.validator.user;

import com.example.validate.controller.dto.UserRequest;
import com.example.validate.validator.AbstractValidator;
import com.example.validate.validator.ValidationResult;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.regex.Pattern;

/**
 * 用户邮箱校验器
 */
@Component
public class UserEmailValidator extends AbstractValidator<UserRequest> {
    
    // 邮箱正则表达式
    private static final Pattern EMAIL_PATTERN = 
            Pattern.compile("^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$");
    
    @Override
    protected void doValidate(UserRequest request, ValidationResult result) {
        // 校验邮箱
        if (StringUtils.hasText(request.getEmail())) {
            if (!EMAIL_PATTERN.matcher(request.getEmail()).matches()) {
                result.addError("邮箱格式不正确");
            }
            
            // 模拟检查邮箱是否已被注册
            if ("admin@example.com".equals(request.getEmail())) {
                result.addError("该邮箱已被注册");
            }
        }
    }
    
    @Override
    public int getOrder() {
        // 邮箱校验优先级次之
        return 1;
    }
}