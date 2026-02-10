package com.example.validate.validator;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.HashMap;
import java.util.Map;

/**
 * 校验切面，用于在控制器方法执行前自动进行校验
 * 支持基于业务场景的校验器链选择
 */
@Aspect
@Component
public class ValidationAspect {
    
    @Autowired
    private ValidatorManager validatorManager;
    
    @Autowired
    private ScenarioValidatorManager scenarioValidatorManager;
    
    /**
     * 环绕通知，在控制器方法执行前进行校验
     * @param joinPoint 连接点
     * @return 方法执行结果
     * @throws Throwable 异常
     */
    @Around("@within(org.springframework.web.bind.annotation.RestController)")
    public Object validateBeforeExecution(ProceedingJoinPoint joinPoint) throws Throwable {
        // 获取控制器类名
        String controllerName = joinPoint.getTarget().getClass().getName();
        
        // 获取方法参数
        Object[] args = joinPoint.getArgs();
        
        // 获取方法签名
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        
        // 查找标记了@RequestBody的参数
        Object requestBody = findRequestBody(method, args);
        
        // 如果找到请求体，则进行校验
        if (requestBody != null) {
            ValidationResult result;
            
            // 检查方法是否有场景校验注解
            ValidateWithScenario scenarioAnnotation = method.getAnnotation(ValidateWithScenario.class);
            if (scenarioAnnotation != null) {
                // 使用场景校验
                BusinessScenario scenario = determineScenario(scenarioAnnotation, method, args);
                result = scenarioValidatorManager.validate(controllerName, scenario, requestBody);
            } else {
                // 使用传统校验方式
                result = validatorManager.validate(controllerName, requestBody);
            }
            
            // 如果校验失败，返回错误响应
            if (!result.isValid()) {
                return createErrorResponse(result);
            }
        }
        
        // 校验通过，继续执行原方法
        return joinPoint.proceed();
    }
    
    /**
     * 确定业务场景
     * @param annotation 场景注解
     * @param method 方法
     * @param args 参数
     * @return 业务场景
     */
    private BusinessScenario determineScenario(ValidateWithScenario annotation, Method method, Object[] args) {
        // 如果指定了场景代码，优先使用代码解析
        if (!annotation.scenarioCode().isEmpty()) {
            // 可以从请求头或参数中动态获取场景代码
            String scenarioCode = getScenarioCodeFromRequest(method, args, annotation.scenarioCode());
            if (scenarioCode != null) {
                return BusinessScenario.fromCode(scenarioCode);
            }
        }
        
        // 使用注解中指定的场景
        return annotation.value();
    }
    
    /**
     * 从请求中获取场景代码
     * @param method 方法
     * @param args 参数
     * @param scenarioCodeParam 场景代码参数名
     * @return 场景代码
     */
    private String getScenarioCodeFromRequest(Method method, Object[] args, String scenarioCodeParam) {
        Parameter[] parameters = method.getParameters();
        
        // 查找请求头中的场景代码
        for (int i = 0; i < parameters.length; i++) {
            RequestHeader requestHeader = parameters[i].getAnnotation(RequestHeader.class);
            if (requestHeader != null) {
                String headerName = requestHeader.value().isEmpty() ? requestHeader.name() : requestHeader.value();
                if (scenarioCodeParam.equals(headerName) && args[i] instanceof String) {
                    return (String) args[i];
                }
            }
        }
        
        return null;
    }
    
    /**
     * 查找标记了@RequestBody的参数
     * @param method 方法
     * @param args 参数值
     * @return 请求体对象，如果没有则返回null
     */
    private Object findRequestBody(Method method, Object[] args) {
        Parameter[] parameters = method.getParameters();
        for (int i = 0; i < parameters.length; i++) {
            if (parameters[i].isAnnotationPresent(RequestBody.class)) {
                return args[i];
            }
        }
        return null;
    }
    
    /**
     * 创建错误响应
     * @param result 校验结果
     * @return 错误响应
     */
    private Object createErrorResponse(ValidationResult result) {
        return com.example.validate.common.ApiResponse.error(
                "VALIDATION_ERROR",
                result.getFirstError(),
                result.getErrors()
        );
    }
}