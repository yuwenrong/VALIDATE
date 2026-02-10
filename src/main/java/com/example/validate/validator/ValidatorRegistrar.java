package com.example.validate.validator;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.PostConstruct;
import java.util.Arrays;
import java.util.Map;

/**
 * 校验器注册器，用于自动注册和初始化校验器
 */
@Component
public class ValidatorRegistrar {
    
    @Autowired
    private ApplicationContext applicationContext;
    
    @Autowired
    private ValidatorManager validatorManager;
    
    /**
     * 初始化方法，在Spring容器启动后自动注册校验器
     */
    @PostConstruct
    public void init() {
        // 获取所有标记了@RestController的控制器
        Map<String, Object> controllers = applicationContext.getBeansWithAnnotation(RestController.class);
        
        // 遍历所有控制器
        for (Object controller : controllers.values()) {
            Class<?> controllerClass = controller.getClass();
            String controllerName = controllerClass.getName();
            
            // 检查控制器是否标记了@UseValidators注解
            UseValidators useValidators = controllerClass.getAnnotation(UseValidators.class);
            if (useValidators != null) {
                // 获取指定的校验器类
                Class<? extends Validator<?>>[] validatorClasses = useValidators.value();
                
                // 注册每个校验器
                Arrays.stream(validatorClasses).forEach(validatorClass -> {
                    try {
                        // 从Spring容器中获取校验器实例
                        Validator<?> validator = applicationContext.getBean(validatorClass);
                        validatorManager.registerValidator(controllerName, validator);
                    } catch (Exception e) {
                        // 处理异常，例如校验器不存在或无法实例化
                        System.err.println("Failed to register validator " + validatorClass.getName() 
                                + " for controller " + controllerName + ": " + e.getMessage());
                    }
                });
            }
        }
    }
}