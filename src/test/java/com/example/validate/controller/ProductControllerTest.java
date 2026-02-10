package com.example.validate.controller;

import com.example.validate.controller.dto.ProductRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 产品控制器集成测试
 */
@SpringBootTest
@AutoConfigureMockMvc
class ProductControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Test
    void testCreateProduct_Success() throws Exception {
        ProductRequest request = new ProductRequest();
        request.setName("Test Product");
        request.setDescription("This is a test product");
        request.setPrice(new BigDecimal("99.99"));
        request.setStock(100);
        request.setCategory("其他"); // 使用有效的中文类别
        
        mockMvc.perform(post("/api/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("产品创建成功"));
    }
    
    @Test
    void testCreateProduct_InvalidData() throws Exception {
        ProductRequest request = new ProductRequest();
        // 不设置必要字段
        
        mockMvc.perform(post("/api/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }
    
    @Test
    void testUpdateProduct_Success() throws Exception {
        ProductRequest request = new ProductRequest();
        request.setName("Updated Product");
        request.setDescription("Updated description");
        request.setPrice(new BigDecimal("149.99"));
        request.setStock(50);
        request.setCategory("图书"); // 使用有效的中文类别
        
        mockMvc.perform(put("/api/products/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("产品更新成功"));
    }
    
    @Test
    void testPublishProduct_Success() throws Exception {
        ProductRequest request = new ProductRequest();
        request.setName("Product to Publish");
        request.setDescription("Ready to publish");
        request.setPrice(new BigDecimal("199.99"));
        request.setStock(200);
        request.setCategory("图书"); // 使用有效的中文类别
        
        mockMvc.perform(post("/api/products/1/publish")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("产品上架成功"));
    }
    
    @Test
    void testPublishProduct_InvalidData() throws Exception {
        ProductRequest request = new ProductRequest();
        // 不完整的数据
        request.setName("Incomplete Product");
        
        mockMvc.perform(post("/api/products/1/publish")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }
    
    @Test
    void testUnpublishProduct_Success() throws Exception {
        mockMvc.perform(post("/api/products/1/unpublish"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("产品下架成功"));
    }
    
    @Test
    void testDifferentScenarios() throws Exception {
        ProductRequest request = new ProductRequest();
        request.setName("Test Product");
        request.setPrice(new BigDecimal("99.99"));
        request.setStock(100);
        
        // 创建场景 - 需要基础和业务校验
        mockMvc.perform(post("/api/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
        
        // 更新场景 - 只需要基础校验
        mockMvc.perform(put("/api/products/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }
}