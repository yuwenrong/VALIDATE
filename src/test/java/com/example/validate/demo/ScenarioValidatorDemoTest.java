package com.example.validate.demo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * 场景校验器链演示测试
 * 
 * 运行此测试可以看到完整的演示输出
 */
@SpringBootTest(classes = ScenarioValidatorDemo.class)
class ScenarioValidatorDemoTest {
    
    @Autowired
    private ScenarioValidatorDemo demo;
    
    @Test
    void runDemoTest() {
        System.out.println("\n" + "=".repeat(80));
        System.out.println("场景校验器链演示程序 - JUnit测试版本");
        System.out.println("=".repeat(80) + "\n");
        
        // 运行演示
        demo.runDemo();
        
        System.out.println("\n" + "=".repeat(80));
        System.out.println("演示完成！");
        System.out.println("=".repeat(80) + "\n");
    }
}