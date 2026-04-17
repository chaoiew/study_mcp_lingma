# Spring AI MCP 订餐服务 Demo

这是一个完整的Spring AI MCP Server示例项目，实现了订餐服务的功能。项目包含了详细的中文注释，覆盖了Spring AI MCP SDK的所有核心知识点。

## 🎯 项目目标

帮助你学习和掌握：
- ✅ MCP协议的三大核心组件（Tools、Resources、Prompts）
- ✅ Spring AI MCP SDK的使用方法
- ✅ 如何创建可被OpenCode等MCP Client访问的服务
- ✅ SSE传输层的配置和使用
- ✅ 最佳实践和设计模式

## 📋 前置要求

- Java 25 或更高版本
- Maven 3.6+
- OpenCode（用于测试MCP Server）

## 🚀 快速开始

### 方法1：使用启动脚本（推荐）

**macOS/Linux:**
```bash
chmod +x start.sh
./start.sh
```

**Windows:**
```bash
start.bat
```

### 方法2：使用Maven命令

```bash
# 编译项目
mvn clean compile

# 运行Server
mvn spring-boot:run
```

Server启动后，会监听在 `http://localhost:8080/mcp/sse`

## 🔧 配置OpenCode

1. 确保MCP Server正在运行

2. 编辑OpenCode配置文件：
   - macOS/Linux: `~/.opencode/config.json`
   - Windows: `%USERPROFILE%\.opencode\config.json`

3. 添加以下配置：
```json
{
  "mcpServers": {
    "food-ordering": {
      "url": "http://localhost:8080/mcp/sse",
      "name": "Food Ordering Service",
      "description": "订餐服务MCP Server"
    }
  }
}
```

4. 重启OpenCode

详细配置说明请查看 [OPENCODE_CONFIG.md](OPENCODE_CONFIG.md)

## 📚 项目结构

```
MCP_Study/
├── src/main/java/org/wc/
│   ├── McpServerApplication.java          # 主启动类
│   ├── model/                              # 数据模型层
│   │   ├── MenuItem.java                  # 菜品模型
│   │   ├── Order.java                     # 订单模型
│   │   └── OrderItem.java                 # 订单项模型
│   ├── service/                            # 服务层（MCP Tools）
│   │   └── OrderingService.java           # 订餐服务（11个Tool方法）
│   ├── resource/                           # 资源层（MCP Resources）
│   │   └── MenuResourceProvider.java      # 菜单资源（6个Resource）
│   ├── prompt/                             # 提示词层（MCP Prompts）
│   │   └── OrderingPromptProvider.java    # 订餐提示词（6个Prompt）
│   └── config/                             # 配置层
│       └── GlobalExceptionHandler.java    # 全局异常处理
├── src/main/resources/
│   └── application.yml                     # 应用配置文件
├── src/test/java/org/wc/
│   └── OrderingServiceTest.java           # 单元测试
├── pom.xml                                 # Maven依赖配置
├── start.sh                                # Linux/Mac启动脚本
├── start.bat                               # Windows启动脚本
├── OPENCODE_CONFIG.md                      # OpenCode配置说明
└── LEARNING_GUIDE.md                       # 学习指南
```

## 🎓 核心知识点

### 1. MCP Tools（工具）

**位置**: `OrderingService.java`

Tools是MCP Server的核心，提供可被Client调用的功能方法。

**关键注解**:
- `@Tool` - 标记方法为MCP Tool
- `@ToolParam` - 标注参数，提供参数描述

**示例**:
```java
@Tool(description = "获取餐厅的完整菜单")
public List<MenuItem> getMenu() {
    // 返回菜单列表
}

@Tool(description = "根据分类筛选菜品")
public List<MenuItem> getMenuByCategory(
    @ToolParam(description = "菜品分类：主食、小吃、饮料、甜品") 
    String category) {
    // 按分类返回菜品
}
```

**本项目提供的Tools**:
1. `getMenu()` - 获取完整菜单
2. `getMenuByCategory(category)` - 按分类获取菜品
3. `searchMenu(keyword)` - 搜索菜品
4. `createOrder(...)` - 创建订单
5. `addOrderItem(...)` - 添加菜品到订单
6. `getOrder(orderId)` - 查询订单详情
7. `getAllOrders()` - 获取所有订单
8. `cancelOrder(orderId)` - 取消订单
9. `calculateEstimatedDeliveryTime(orderId)` - 计算预计送达时间
10. `getDailySpecials()` - 获取今日特价
11. `getOrderStatistics()` - 获取订单统计

### 2. MCP Resources（资源）

**位置**: `MenuResourceProvider.java`

Resources提供静态或动态的数据资源，通过URI访问。

**关键注解**:
- `@McpResource` - 标记方法为MCP Resource

**示例**:
```java
@McpResource(
    name = "complete-menu",
    uri = "menu://complete",
    description = "获取餐厅的完整菜单",
    mimeType = "application/json"
)
public Map<String, Object> getCompleteMenu() {
    // 返回菜单数据
}
```

**本项目提供的Resources**:
1. `menu://complete` - 完整菜单
2. `menu://category/{category}` - 分类菜单（参数化URI）
3. `restaurant://info` - 餐厅信息
4. `menu://specials/today` - 今日特价
5. `restaurant://policy/delivery` - 配送政策（纯文本）
6. `restaurant://policy/refund` - 退改政策（纯文本）

### 3. MCP Prompts（提示词模板）

**位置**: `OrderingPromptProvider.java`

Prompts提供预定义的交互模板，指导AI如何与用户对话。

**关键注解**:
- `@McpPrompt` - 标记方法为MCP Prompt
- `@McpPromptArgument` - 标注Prompt参数

**示例**:
```java
@McpPrompt(
    name = "ordering-assistant",
    description = "订餐助手，帮助用户完成整个订餐流程"
)
public String getOrderingAssistant() {
    return "您好！我是美味中餐厅的智能订餐助手...";
}
```

**本项目提供的Prompts**:
1. `ordering-assistant` - 订餐助手
2. `personalized-recommendation(tastePreference)` - 个性化推荐
3. `quick-order(customerName, menuItemName, quantity)` - 快速下单
4. `order-status-check(orderId)` - 订单状态查询
5. `customer-service-faq(questionType)` - 客服问答
6. `group-ordering(personCount)` - 团体订餐

## 💡 使用示例

启动Server并配置OpenCode后，你可以这样使用：

### 查看菜单
```
请帮我看看有什么主食可以选择？
```

### 创建订单
```
我想创建一个订单，我叫张三，电话13800138000，送到北京市朝阳区xxx路xxx号
```

### 添加菜品
```
给订单ORD1001添加2份宫保鸡丁
```

### 查询订单
```
查询订单ORD1001的状态
```

### 获取推荐
```
我喜欢吃辣的，有什么推荐吗？
```

## 🧪 运行测试

```bash
mvn test
```

测试类位于 `src/test/java/org/wc/OrderingServiceTest.java`

## 📖 学习路径

### 初学者
1. 阅读 [LEARNING_GUIDE.md](LEARNING_GUIDE.md)
2. 查看 `OrderingService.java` 中的Tool实现
3. 尝试修改和添加新的Tool方法

### 进阶学习
1. 研究 `MenuResourceProvider.java` 的Resource实现
2. 学习 `OrderingPromptProvider.java` 的Prompt设计
3. 理解SSE传输层的工作原理
4. 尝试集成真实数据库

### 高级应用
1. 添加用户认证和授权
2. 实现更复杂的业务逻辑
3. 优化性能和并发处理
4. 部署到生产环境

## 🔍 调试技巧

### 查看日志
项目已配置DEBUG级别的日志，可以在控制台看到详细的MCP交互信息。

### 测试端点
浏览器访问: `http://localhost:8080/mcp/sse`

### 检查连接
```bash
# 检查端口是否被监听
lsof -i :8080

# 或使用netstat
netstat -an | grep 8080
```

## 🛠️ 技术栈

- **Java 25** - 编程语言
- **Spring Boot 3.4.1** - 应用框架
- **Spring AI 1.0.0-M6** - AI集成框架
- **Spring AI MCP Server WebMvc Starter** - MCP协议实现
- **Maven** - 构建工具

## 📝 代码特点

✅ **详细的中文注释** - 每行关键代码都有说明  
✅ **完整的示例** - 覆盖所有MCP核心功能  
✅ **良好的架构** - 分层清晰，易于理解  
✅ **最佳实践** - 遵循Spring Boot和MCP规范  
✅ **可直接运行** - 无需额外配置  

## 🤝 贡献

欢迎提出问题和改进建议！

## 📄 许可证

本项目仅供学习使用。

## 🔗 相关链接

- [Spring AI官方文档](https://spring.io/projects/spring-ai)
- [MCP协议规范](https://modelcontextprotocol.io/)
- [Spring Boot文档](https://spring.io/projects/spring-boot)
- [OpenCode官网](https://opencode.ai/)

## 💬 常见问题

**Q: 为什么启动失败？**  
A: 检查Java版本是否为25+，Maven是否正确安装。

**Q: OpenCode连接不上？**  
A: 确认Server已启动，URL配置正确（`http://localhost:8080/mcp/sse`）。

**Q: 如何添加新的Tool？**  
A: 在`OrderingService`中添加方法，使用`@Tool`注解即可。

**Q: 可以修改端口吗？**  
A: 可以，在`application.yml`中修改`server.port`。

---

祝你学习愉快！🎉

如有问题，请查阅代码中的详细注释或参考学习指南。
