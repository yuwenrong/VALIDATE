package com.example.validate.controller;

import com.example.validate.controller.dto.UserRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 用户控制器集成测试
 */
@SpringBootTest
@AutoConfigureMockMvc
class UserControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Test
    void testRegisterUser_Success() throws Exception {
        UserRequest request = new UserRequest();
        request.setUsername("newuser");
        request.setPassword("password123");
        request.setEmail("newuser@example.com");
        request.setAge(25);
        
        mockMvc.perform(post("/api/users/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("用户注册成功"));
    }
    
    @Test
    void testRegisterUser_InvalidUsername() throws Exception {
        UserRequest request = new UserRequest();
        request.setUsername("ab"); // 用户名太短
        request.setPassword("password123");
        request.setEmail("test@example.com");
        
        mockMvc.perform(post("/api/users/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }
    
    @Test
    void testRegisterUser_InvalidEmail() throws Exception {
        UserRequest request = new UserRequest();
        request.setUsername("testuser");
        request.setPassword("password123");
        request.setEmail("invalid-email"); // 邮箱格式错误
        
        mockMvc.perform(post("/api/users/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }
    
    @Test
    void testRegisterUser_DuplicateEmail() throws Exception {
        UserRequest request = new UserRequest();
        request.setUsername("testuser");
        request.setPassword("password123");
        request.setEmail("admin@example.com"); // 已被注册的邮箱
        
        mockMvc.perform(post("/api/users/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.data").isArray()); // 修改为检查data字段
    }
    
    @Test
    void testLoginUser_Success() throws Exception {
        UserRequest request = new UserRequest();
        request.setUsername("testuser");
        request.setPassword("password123");
        
        mockMvc.perform(post("/api/users/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("用户登录成功"));
    }
    
    @Test
    void testLoginUser_InvalidCredentials() throws Exception {
        UserRequest request = new UserRequest();
        request.setUsername("ab"); // 用户名太短
        request.setPassword("123"); // 密码太短
        
        mockMvc.perform(post("/api/users/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }
    
    @Test
    void testCreateUser_Success() throws Exception {
        UserRequest request = new UserRequest();
        request.setUsername("adminuser");
        request.setPassword("password123");
        request.setEmail("adminuser@example.com");
        
        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("用户创建成功"));
    }
    
    @Test
    void testUpdateUser_Success() throws Exception {
        UserRequest request = new UserRequest();
        request.setUsername("updateduser");
        request.setPassword("newpassword123");
        
        mockMvc.perform(put("/api/users/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("用户更新成功"));
    }
    
    @Test
    void testUpdateUser_InvalidData() throws Exception {
        UserRequest request = new UserRequest();
        request.setUsername("ab"); // 用户名太短
        request.setPassword("123"); // 密码太短
        
        mockMvc.perform(put("/api/users/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }
    
    @Test
    void testDynamicValidation_WithScenarioHeader() throws Exception {
        UserRequest request = new UserRequest();
        request.setUsername("testuser");
        request.setPassword("password123");
        request.setEmail("test@example.com");
        
        mockMvc.perform(post("/api/users/dynamic")
                .header("X-Scenario", "user_register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }
    
    @Test
    void testDifferentScenariosValidation() throws Exception {
        // 创建一个没有邮箱的请求
        UserRequest request = new UserRequest();
        request.setUsername("testuser");
        request.setPassword("password123");
        
        // 登录场景应该通过（只需要基础校验）
        mockMvc.perform(post("/api/users/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
        
        // 更新场景应该通过（不需要邮箱校验）
        mockMvc.perform(put("/api/users/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }
}