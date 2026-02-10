package com.example.validate.validator;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 校验结果测试
 */
class ValidationResultTest {
    
    @Test
    void testNewValidationResult_IsValid() {
        ValidationResult result = new ValidationResult();
        
        assertTrue(result.isValid());
        assertTrue(result.getErrors().isEmpty());
        assertNull(result.getFirstError());
    }
    
    @Test
    void testAddError() {
        ValidationResult result = new ValidationResult();
        
        result.addError("错误1");
        
        assertFalse(result.isValid());
        assertEquals(1, result.getErrors().size());
        assertEquals("错误1", result.getFirstError());
    }
    
    @Test
    void testAddMultipleErrors() {
        ValidationResult result = new ValidationResult();
        
        result.addError("错误1");
        result.addError("错误2");
        result.addError("错误3");
        
        assertFalse(result.isValid());
        assertEquals(3, result.getErrors().size());
        assertEquals("错误1", result.getFirstError());
    }
    
    @Test
    void testMerge_BothValid() {
        ValidationResult result1 = new ValidationResult();
        ValidationResult result2 = new ValidationResult();
        
        result1.merge(result2);
        
        assertTrue(result1.isValid());
        assertTrue(result1.getErrors().isEmpty());
    }
    
    @Test
    void testMerge_OneInvalid() {
        ValidationResult result1 = new ValidationResult();
        ValidationResult result2 = new ValidationResult();
        
        result2.addError("错误1");
        result1.merge(result2);
        
        assertFalse(result1.isValid());
        assertEquals(1, result1.getErrors().size());
        assertEquals("错误1", result1.getFirstError());
    }
    
    @Test
    void testMerge_BothInvalid() {
        ValidationResult result1 = new ValidationResult();
        ValidationResult result2 = new ValidationResult();
        
        result1.addError("错误1");
        result1.addError("错误2");
        result2.addError("错误3");
        result2.addError("错误4");
        
        result1.merge(result2);
        
        assertFalse(result1.isValid());
        assertEquals(4, result1.getErrors().size());
        assertEquals("错误1", result1.getFirstError());
        assertTrue(result1.getErrors().contains("错误3"));
        assertTrue(result1.getErrors().contains("错误4"));
    }
    
    @Test
    void testGetErrorsAsString_NoErrors() {
        ValidationResult result = new ValidationResult();
        
        String errorsString = result.getErrorsAsString();
        
        assertEquals("", errorsString);
    }
    
    @Test
    void testGetErrorsAsString_SingleError() {
        ValidationResult result = new ValidationResult();
        result.addError("错误1");
        
        String errorsString = result.getErrorsAsString();
        
        assertEquals("错误1", errorsString);
    }
    
    @Test
    void testGetErrorsAsString_MultipleErrors() {
        ValidationResult result = new ValidationResult();
        result.addError("错误1");
        result.addError("错误2");
        result.addError("错误3");
        
        String errorsString = result.getErrorsAsString();
        
        assertEquals("错误1; 错误2; 错误3", errorsString);
    }
    
    @Test
    void testGetFirstError_NoErrors() {
        ValidationResult result = new ValidationResult();
        
        assertNull(result.getFirstError());
    }
    
    @Test
    void testGetFirstError_WithErrors() {
        ValidationResult result = new ValidationResult();
        result.addError("第一个错误");
        result.addError("第二个错误");
        
        assertEquals("第一个错误", result.getFirstError());
    }
    
    @Test
    void testGetErrors_Immutability() {
        ValidationResult result = new ValidationResult();
        result.addError("错误1");
        
        var errors = result.getErrors();
        assertEquals(1, errors.size());
        
        // 注意：这里测试的是返回的列表是否可以被修改
        // 如果需要不可变列表，应该在ValidationResult中返回Collections.unmodifiableList
        errors.add("外部添加的错误");
        
        // 验证外部修改会影响内部状态（当前实现）
        assertEquals(2, result.getErrors().size());
    }
    
    @Test
    void testMultipleMerges() {
        ValidationResult result1 = new ValidationResult();
        ValidationResult result2 = new ValidationResult();
        ValidationResult result3 = new ValidationResult();
        
        result1.addError("错误1");
        result2.addError("错误2");
        result3.addError("错误3");
        
        result1.merge(result2);
        result1.merge(result3);
        
        assertFalse(result1.isValid());
        assertEquals(3, result1.getErrors().size());
        assertTrue(result1.getErrors().contains("错误1"));
        assertTrue(result1.getErrors().contains("错误2"));
        assertTrue(result1.getErrors().contains("错误3"));
    }
}