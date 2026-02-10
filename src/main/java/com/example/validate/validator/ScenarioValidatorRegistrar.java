package com.example.validate.validator;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 场景校验器注册器
 * 在Spring容器启动完成后自动扫描并注册场景校验器
 */
@Component
public class ScenarioValidatorRegistrar implements ApplicationListener<ContextRefreshedEvent> {
    
    @Autowired
    private ScenarioValidatorManager scenarioValidatorManager;
    
    @Override
    public void onApplicationEvent(ContextRefreshedEvent event) {
        // 获取所有标记了@RestController的Bean
        Map<String, Object> controllers = event.getApplicationContext()
                .getBeansWithAnnotation(RestController.class);
        
        for (Object controller : controllers.values()) {
            // 获取真实的类（处理CGLIB代理）
            Class<?> controllerClass = getRealClass(controller.getClass());
            String controllerName = controllerClass.getName();
            
            // 处理场景校验器链注解
            processScenarioValidatorChains(controllerName, controllerClass);
        }
    }
    
    /**
     * 获取真实的类（处理CGLIB代理）
     * @param clazz 可能是代理类
     * @return 真实的类
     */
    private Class<?> getRealClass(Class<?> clazz) {
        // 如果是CGLIB代理类，获取父类
        if (clazz.getName().contains("$$")) {
            return clazz.getSuperclass();
        }
        return clazz;
    }
    
    /**
     * 处理场景校验器链注解
     * @param controllerName 控制器名称
     * @param controllerClass 控制器类
     */
    private void processScenarioValidatorChains(String controllerName, Class<?> controllerClass) {
        // 处理单个@ScenarioValidatorChain注解
        ScenarioValidatorChain singleChain = controllerClass.getAnnotation(ScenarioValidatorChain.class);
        if (singleChain != null) {
            registerSingleChain(controllerName, singleChain);
        }
        
        // 处理多个@ScenarioValidatorChain注解
        ScenarioValidatorChains multipleChains = controllerClass.getAnnotation(ScenarioValidatorChains.class);
        if (multipleChains != null) {
            for (ScenarioValidatorChain chain : multipleChains.value()) {
                registerSingleChain(controllerName, chain);
            }
        }
    }
    
    /**
     * 注册单个校验器链
     * @param controllerName 控制器名称
     * @param chain 校验器链配置
     */
    private void registerSingleChain(String controllerName, ScenarioValidatorChain chain) {
        scenarioValidatorManager.registerScenarioValidators(
                controllerName,
                chain.scenario(),
                chain.validators(),
                chain.failFast()
        );
    }
}