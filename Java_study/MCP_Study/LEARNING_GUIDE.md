# Spring AI MCP 订餐服务学习指南

## 项目概述

这是一个基于Spring AI MCP SDK构建的订餐服务示例项目，旨在帮助开发者全面学习和理解MCP (Model Context Protocol) 的核心概念和使用方法。

## 核心知识点覆盖

### 1. MCP三大核心组件

#### Tools（工具）
- **位置**: `org.wc.service.OrderingService`
- **作用**: 提供可被Client调用的功能方法
- **关键注解**: 
  - `@Tool` - 标记方法为MCP Tool
  - `@ToolParam` - 标注方法参数，提供参数描述
- **示例方法**:
  - `getMenu()` - 获取完整菜单
  - `createOrder()` - 创建订单
  - `addOrderItem()` - 添加菜品到订单
  - `searchMenu()` - 搜索菜品

#### Resources（资源）
- **位置**: `org.wc.resource.MenuResourceProvider`
- **作用**: 提供静态或动态的数据资源
- **关键注解**: `@McpResource`
- **属性**:
  - `name` - 资源唯一标识
  - `uri` - 资源URI（支持参数化）
  - `description` - 资源描述
  - `mimeType` - 数据格式
- **示例资源**:
  - `menu://complete` - 完整菜单
  - `menu://category/{category}` - 分类菜单
  - `restaurant://info` - 餐厅信息

#### Prompts（提示词模板）
- **位置**: `org.wc.prompt.OrderingPromptProvider`
- **作用**: 提供预定义的交互模板
- **关键注解**: 
  - `@McpPrompt` - 标记方法为MCP Prompt
  - `@McpPromptArgument` - 标注Prompt参数
- **示例Prompt**:
  - `ordering-assistant` - 订餐助手
  - `personalized-recommendation` - 个性化推荐
  - `quick-order` - 快速下单

### 2. 传输层（Transport）

本项目使用 **SSE (Server-Sent Events)** 传输方式：
- **配置位置**: `application.yml`
- **端点**: `/mcp/sse`
- **特点**: 
  - 基于HTTP长连接
  - Server可以主动向Client推送消息
  - 适合Web环境

Spring AI MCP还支持其他传输方式：
- **Stdio** - 标准输入输出，适合命令行工具
- **WebSocket** - 双向通信

### 3. 数据模型设计

- **MenuItem** - 菜品模型
- **Order** - 订单模型
- **OrderItem** - 订单项模型

展示了：
- Java Bean规范
- 数据封装
- 业务逻辑封装（如自动计算总价）

### 4. 依赖注入和服务层

- 使用Spring的依赖注入（DI）
- `@Service` 标记服务层
- `@Component` 标记组件
- 构造函数注入

### 5. 异常处理

- **位置**: `org.wc.config.GlobalExceptionHandler`
- **注解**: 
  - `@RestControllerAdvice` - 全局异常处理
  - `@ExceptionHandler` - 异常处理方法
- 提供友好的错误响应

### 6. 配置管理

- **位置**: `src/main/resources/application.yml`
- 配置内容：
  - Server端口
  - MCP Server名称、版本、描述
  - SSE端点配置
  - 日志级别

## 项目结构

```
MCP_Study/
├── src/main/java/org/wc/
│   ├── McpServerApplication.java          # 主启动类
│   ├── model/                              # 数据模型
│   │   ├── MenuItem.java                  # 菜品模型
│   │   ├── Order.java                     # 订单模型
│   │   └── OrderItem.java                 # 订单项模型
│   ├── service/                            # 服务层（Tools）
│   │   └── OrderingService.java           # 订餐服务（包含所有Tools）
│   ├── resource/                           # 资源提供者
│   │   └── MenuResourceProvider.java      # 菜单资源
│   ├── prompt/                             # 提示词提供者
│   │   └── OrderingPromptProvider.java    # 订餐提示词
│   └── config/                             # 配置类
│       └── GlobalExceptionHandler.java    # 全局异常处理
├── src/main/resources/
│   └── application.yml                     # 应用配置
└── pom.xml                                 # Maven配置
```

## 运行步骤

### 1. 编译项目
```bash
mvn clean compile
```

### 2. 运行Server
```bash
mvn spring-boot:run
```

Server会在 `http://localhost:8080/mcp/sse` 启动

### 3. 配置OpenCode

参考 `OPENCODE_CONFIG.md` 文件配置OpenCode连接到MCP Server

### 4. 测试功能

在OpenCode中尝试以下对话：

```
1. "请显示今天的特价菜品"
2. "我想看看有什么主食"
3. "帮我创建一个订单，姓名：张三，电话：13800138000，地址：北京市朝阳区xxx"
4. "给订单ORD1001添加2份宫保鸡丁"
5. "查询订单ORD1001的状态"
```

## 深入学习建议

### 第一阶段：理解基础
1. 阅读 `OrderingService.java` - 理解Tool的工作原理
2. 阅读 `MenuResourceProvider.java` - 理解Resource的工作原理
3. 阅读 `OrderingPromptProvider.java` - 理解Prompt的工作原理

### 第二阶段：实践修改
1. 添加新的Tool方法（如：修改订单、评价菜品等）
2. 添加新的Resource（如：营养师建议、食材来源等）
3. 添加新的Prompt（如：投诉处理、会员服务等）

### 第三阶段：进阶学习
1. 研究MCP协议规范
2. 尝试其他传输方式（Stdio、WebSocket）
3. 集成真实数据库（MySQL、MongoDB等）
4. 添加用户认证和授权
5. 实现更复杂的业务逻辑

## 常见问题

### Q1: Tool、Resource、Prompt有什么区别？

- **Tool**: 用于执行操作，有副作用（如创建订单）
- **Resource**: 用于读取数据，无副作用（如获取菜单）
- **Prompt**: 用于提供交互模板，指导AI如何与用户对话

### Q2: 如何选择使用哪种？

- 需要执行操作 → 使用Tool
- 需要提供数据 → 使用Resource
- 需要标准化对话流程 → 使用Prompt

### Q3: 如何调试MCP Server？

1. 查看控制台日志（已配置DEBUG级别）
2. 使用浏览器访问 `http://localhost:8080/mcp/sse`
3. 检查OpenCode的连接日志

### Q4: 如何添加新的Tool？

1. 在 `OrderingService` 类中添加新方法
2. 使用 `@Tool` 注解标记方法
3. 使用 `@ToolParam` 注解标记参数
4. 提供清晰的 `description`
5. 重启Server即可

## 技术栈

- **Java 25** - 编程语言
- **Spring Boot 3.4.1** - 应用框架
- **Spring AI 1.0.0-M6** - AI集成框架
- **Spring AI MCP Server** - MCP协议实现
- **Maven** - 构建工具

## 扩展阅读

1. [Spring AI官方文档](https://spring.io/projects/spring-ai)
2. [MCP协议规范](https://modelcontextprotocol.io/)
3. [Spring Boot文档](https://spring.io/projects/spring-boot)

## 总结

通过这个项目，你应该能够：

✅ 理解MCP协议的三大核心组件（Tools、Resources、Prompts）  
✅ 掌握Spring AI MCP SDK的使用方法  
✅ 学会创建和配置MCP Server  
✅ 了解如何通过SSE传输层与Client通信  
✅ 能够将MCP Server与AI助手（如OpenCode）集成  
✅ 具备扩展和定制MCP Server的能力  

祝你学习愉快！如有问题，欢迎查阅代码中的详细注释。
