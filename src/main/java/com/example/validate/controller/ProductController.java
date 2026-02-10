package com.example.validate.controller;

import com.example.validate.common.ApiResponse;
import com.example.validate.controller.dto.ProductRequest;
import com.example.validate.validator.*;
import com.example.validate.validator.product.ProductBasicValidator;
import com.example.validate.validator.product.ProductBusinessValidator;
import org.springframework.web.bind.annotation.*;

/**
 * 产品控制器
 * 演示产品相关的场景校验
 */
@RestController
@RequestMapping("/api/products")
@ScenarioValidatorChain(
    scenario = BusinessScenario.PRODUCT_CREATE,
    validators = {ProductBasicValidator.class, ProductBusinessValidator.class},
    failFast = false
)
@ScenarioValidatorChain(
    scenario = BusinessScenario.PRODUCT_UPDATE,
    validators = {ProductBasicValidator.class},
    failFast = false
)
@ScenarioValidatorChain(
    scenario = BusinessScenario.PRODUCT_PUBLISH,
    validators = {ProductBasicValidator.class, ProductBusinessValidator.class},
    failFast = true
)
public class ProductController {
    
    /**
     * 创建产品
     * @param request 产品请求
     * @return API响应
     */
    @PostMapping
    @ValidateWithScenario(BusinessScenario.PRODUCT_CREATE)
    public ApiResponse<?> createProduct(@RequestBody ProductRequest request) {
        // 创建场景：需要基础校验和业务校验
        return ApiResponse.success("产品创建成功", request);
    }
    
    /**
     * 更新产品
     * @param id 产品ID
     * @param request 产品请求
     * @return API响应
     */
    @PutMapping("/{id}")
    @ValidateWithScenario(BusinessScenario.PRODUCT_UPDATE)
    public ApiResponse<?> updateProduct(@PathVariable Long id, @RequestBody ProductRequest request) {
        // 更新场景：只需要基础校验
        request.setId(id);
        return ApiResponse.success("产品更新成功", request);
    }
    
    /**
     * 产品上架
     * @param id 产品ID
     * @param request 产品请求
     * @return API响应
     */
    @PostMapping("/{id}/publish")
    @ValidateWithScenario(BusinessScenario.PRODUCT_PUBLISH)
    public ApiResponse<?> publishProduct(@PathVariable Long id, @RequestBody ProductRequest request) {
        // 上架场景：需要严格的校验，快速失败
        request.setId(id);
        return ApiResponse.success("产品上架成功", request);
    }
    
    /**
     * 产品下架
     * @param id 产品ID
     * @return API响应
     */
    @PostMapping("/{id}/unpublish")
    public ApiResponse<?> unpublishProduct(@PathVariable Long id) {
        // 下架场景：不需要校验请求体
        return ApiResponse.success("产品下架成功", null);
    }
}