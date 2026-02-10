package com.example.validate.validator;

import java.lang.annotation.*;

/**
 * 用于标记控制器需要使用的校验器
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface UseValidators {
    
    /**
     * 指定控制器使用的校验器类
     * @return 校验器类数组
     */
    Class<? extends Validator<?>>[] value();
}