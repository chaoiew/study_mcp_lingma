package org.wc.config;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 全局异常处理器（GlobalExceptionHandler）
 * 
 * 【重要知识点】异常处理：
 * - 在MCP Server中，良好的异常处理非常重要
 * - 当Tool或Resource执行出错时，需要返回友好的错误信息
 * - @RestControllerAdvice是Spring的全局异常处理注解
 * - 它可以捕获所有Controller层抛出的异常，统一处理
 * 
 * 这个类展示了如何处理各种异常情况，并返回标准的错误响应
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理非法参数异常
     * 当用户传入无效参数时触发
     *
     * @param ex IllegalArgumentException异常对象
     * @return 包含错误信息的ResponseEntity
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalArgumentException(IllegalArgumentException ex) {
        // 构建错误响应
        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("timestamp", LocalDateTime.now().toString());  // 错误发生时间
        errorResponse.put("status", HttpStatus.BAD_REQUEST.value());      // HTTP状态码400
        errorResponse.put("error", "参数错误");                           // 错误类型
        errorResponse.put("message", ex.getMessage());                    // 错误详细信息
        errorResponse.put("suggestion", "请检查输入参数是否正确");         // 解决建议
        
        // 返回400 Bad Request响应
        return ResponseEntity.badRequest().body(errorResponse);
    }

    /**
     * 处理非法状态异常
     * 当操作在不合适的状态下执行时触发（如取消已确认的订单）
     *
     * @param ex IllegalStateException异常对象
     * @return 包含错误信息的ResponseEntity
     */
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalStateException(IllegalStateException ex) {
        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("timestamp", LocalDateTime.now().toString());
        errorResponse.put("status", HttpStatus.CONFLICT.value());        // HTTP状态码409
        errorResponse.put("error", "状态冲突");
        errorResponse.put("message", ex.getMessage());
        errorResponse.put("suggestion", "请检查当前状态是否允许执行此操作");
        
        return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse);
    }

    /**
     * 处理通用异常
     * 捕获所有未明确处理的异常
     *
     * @param ex Exception异常对象
     * @return 包含错误信息的ResponseEntity
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGeneralException(Exception ex) {
        // 打印堆栈跟踪，方便调试
        ex.printStackTrace();
        
        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("timestamp", LocalDateTime.now().toString());
        errorResponse.put("status", HttpStatus.INTERNAL_SERVER_ERROR.value());  // HTTP状态码500
        errorResponse.put("error", "服务器内部错误");
        errorResponse.put("message", "系统遇到意外错误，请稍后重试");
        errorResponse.put("detail", ex.getMessage());
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
    }
}
