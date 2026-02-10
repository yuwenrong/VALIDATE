package com.example.validate.controller;

import com.example.validate.common.ApiResponse;
import com.example.validate.controller.dto.UserRequest;
import com.example.validate.validator.*;
import com.example.validate.validator.user.UserBasicValidator;
import com.example.validate.validator.user.UserBusinessValidator;
import com.example.validate.validator.user.UserEmailValidator;
import org.springframework.web.bind.annotation.*;

/**
 * 用户控制器
 * 使用场景校验器链，根据不同业务场景应用不同的校验规则
 */
@RestController
@RequestMapping("/api/users")
@ScenarioValidatorChain(
    scenario = BusinessScenario.USER_REGISTER,
    validators = {UserBasicValidator.class, UserEmailValidator.class, UserBusinessValidator.class},
    failFast = false
)
@ScenarioValidatorChain(
    scenario = BusinessScenario.USER_UPDATE,
    validators = {UserBasicValidator.class, UserBusinessValidator.class},
    failFast = false
)
@ScenarioValidatorChain(
    scenario = BusinessScenario.USER_LOGIN,
    validators = {UserBasicValidator.class},
    failFast = true
)
public class UserController {
    
    /**
     * 用户注册
     * @param request 用户请求
     * @return API响应
     */
    @PostMapping("/register")
    @ValidateWithScenario(BusinessScenario.USER_REGISTER)
    public ApiResponse<?> registerUser(@RequestBody UserRequest request) {
        // 注册场景：需要完整的基础校验、邮箱校验和业务校验
        return ApiResponse.success("用户注册成功", request);
    }
    
    /**
     * 用户登录
     * @param request 用户请求
     * @return API响应
     */
    @PostMapping("/login")
    @ValidateWithScenario(BusinessScenario.USER_LOGIN)
    public ApiResponse<?> loginUser(@RequestBody UserRequest request) {
        // 登录场景：只需要基础校验，快速失败
        return ApiResponse.success("用户登录成功", request);
    }
    
    /**
     * 创建用户（管理员功能）
     * @param request 用户请求
     * @return API响应
     */
    @PostMapping
    @ValidateWithScenario(BusinessScenario.USER_REGISTER)
    public ApiResponse<?> createUser(@RequestBody UserRequest request) {
        // 使用注册场景的校验规则
        return ApiResponse.success("用户创建成功", request);
    }
    
    /**
     * 更新用户
     * @param id 用户ID
     * @param request 用户请求
     * @return API响应
     */
    @PutMapping("/{id}")
    @ValidateWithScenario(BusinessScenario.USER_UPDATE)
    public ApiResponse<?> updateUser(@PathVariable Long id, @RequestBody UserRequest request) {
        // 更新场景：不需要邮箱校验（假设邮箱不能修改）
        request.setId(id);
        return ApiResponse.success("用户更新成功", request);
    }
    
    /**
     * 动态场景校验示例
     * 根据请求头中的场景代码动态选择校验规则
     * @param scenarioCode 场景代码
     * @param request 用户请求
     * @return API响应
     */
    @PostMapping("/dynamic")
    @ValidateWithScenario(value = BusinessScenario.DEFAULT, scenarioCode = "X-Scenario")
    public ApiResponse<?> dynamicValidation(
            @RequestHeader("X-Scenario") String scenarioCode,
            @RequestBody UserRequest request) {
        // 根据请求头中的X-Scenario动态选择校验场景
        return ApiResponse.success("动态校验成功，场景: " + scenarioCode, request);
    }
}