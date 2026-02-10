package com.example.validate.validator;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

/**
 * 校验器链工具类
 * 提供便捷的校验器链管理和查询功能
 */
@Component
public class ValidatorChainUtils {
    
    @Autowired
    private ScenarioValidatorManager scenarioValidatorManager;
    
    /**
     * 手动执行场景校验
     * @param controllerClass 控制器类
     * @param scenario 业务场景
     * @param request 请求对象
     * @param <T> 请求类型
     * @return 校验结果
     */
    public <T> ValidationResult validateWithScenario(Class<?> controllerClass, BusinessScenario scenario, T request) {
        return scenarioValidatorManager.validate(controllerClass.getName(), scenario, request);
    }
    
    /**
     * 获取控制器支持的所有场景
     * @param controllerClass 控制器类
     * @return 场景列表
     */
    public Set<BusinessScenario> getSupportedScenarios(Class<?> controllerClass) {
        return scenarioValidatorManager.getSupportedScenarios(controllerClass.getName());
    }
    
    /**
     * 获取指定场景的校验器列表
     * @param controllerClass 控制器类
     * @param scenario 业务场景
     * @return 校验器列表
     */
    public List<Validator<?>> getScenarioValidators(Class<?> controllerClass, BusinessScenario scenario) {
        return scenarioValidatorManager.getValidators(controllerClass.getName(), scenario);
    }
    
    /**
     * 检查控制器是否支持指定场景
     * @param controllerClass 控制器类
     * @param scenario 业务场景
     * @return 是否支持
     */
    public boolean supportsScenario(Class<?> controllerClass, BusinessScenario scenario) {
        return getSupportedScenarios(controllerClass).contains(scenario);
    }
    
    /**
     * 获取场景的校验器数量
     * @param controllerClass 控制器类
     * @param scenario 业务场景
     * @return 校验器数量
     */
    public int getValidatorCount(Class<?> controllerClass, BusinessScenario scenario) {
        return getScenarioValidators(controllerClass, scenario).size();
    }
}