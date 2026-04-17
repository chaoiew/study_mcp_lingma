package org.wc;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Spring Boot应用主启动类
 * 
 * 这是整个MCP Server应用的入口点，@SpringBootApplication注解包含了：
 * 1. @Configuration - 标记这是一个配置类
 * 2. @EnableAutoConfiguration - 启用Spring Boot的自动配置机制
 * 3. @ComponentScan - 扫描当前包及其子包下的所有组件（@Component, @Service, @Controller等）
 * 
 * MCP (Model Context Protocol) 是一个开放协议，用于在AI模型和应用程序之间建立标准化的连接
 * Spring AI提供了MCP的实现，让我们可以轻松地创建MCP Server
 */
@SpringBootApplication
public class McpServerApplication {

    /**
     * 应用启动入口方法
     * SpringApplication.run()会：
     * 1. 创建Spring应用上下文
     * 2. 执行自动配置
     * 3. 扫描并注册所有的Bean
     * 4. 启动内嵌的Web服务器（Tomcat）
     * 5. 初始化MCP Server相关组件
     *
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        // 启动Spring Boot应用，run方法会阻塞直到应用关闭
        SpringApplication.run(McpServerApplication.class, args);
        
        // 在控制台打印提示信息，说明MCP Server已经启动
        System.out.println("===========================================");
        System.out.println("   MCP订餐服务已启动！");
        System.out.println("   SSE端点: http://localhost:8080/mcp/sse");
        System.out.println("   可以通过OpenCode或其他MCP Client连接");
        System.out.println("===========================================");
    }
}
