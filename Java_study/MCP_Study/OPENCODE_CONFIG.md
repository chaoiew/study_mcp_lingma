# OpenCode 配置说明

## 如何配置 OpenCode 连接到 MCP Server

### 1. 启动 MCP Server

首先，确保MCP Server正在运行：

```bash
# 在项目根目录执行
mvn spring-boot:run
```

Server启动后，会监听在 `http://localhost:8080/mcp/sse`

### 2. OpenCode 配置文件

OpenCode使用配置文件来定义MCP Server连接。配置文件通常位于：
- macOS/Linux: `~/.opencode/config.json`
- Windows: `%USERPROFILE%\.opencode\config.json`

### 3. 配置示例

在 `config.json` 中添加以下配置：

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

### 4. 验证连接

配置完成后，重启OpenCode，它会自动连接到MCP Server。

你可以通过以下方式验证连接是否成功：

1. **查看可用Tools**：OpenCode应该能够发现并列出所有可用的Tools
   - getMenu - 获取完整菜单
   - getMenuByCategory - 按分类获取菜品
   - searchMenu - 搜索菜品
   - createOrder - 创建订单
   - addOrderItem - 添加菜品到订单
   - getOrder - 查询订单详情
   - getAllOrders - 获取所有订单
   - cancelOrder - 取消订单
   - calculateEstimatedDeliveryTime - 计算预计送达时间
   - getDailySpecials - 获取今日特价
   - getOrderStatistics - 获取订单统计

2. **查看可用Resources**：
   - menu://complete - 完整菜单
   - menu://category/{category} - 分类菜单
   - restaurant://info - 餐厅信息
   - menu://specials/today - 今日特价
   - restaurant://policy/delivery - 配送政策
   - restaurant://policy/refund - 退改政策

3. **查看可用Prompts**：
   - ordering-assistant - 订餐助手
   - personalized-recommendation - 个性化推荐
   - quick-order - 快速下单
   - order-status-check - 订单状态查询
   - customer-service-faq - 客服问答
   - group-ordering - 团体订餐

### 5. 使用示例

在OpenCode中，你可以这样使用：

#### 示例1：查看菜单
```
请帮我看看有什么主食可以选择？
```

OpenCode会自动调用 `getMenuByCategory` Tool，参数为 "主食"

#### 示例2：创建订单
```
我想创建一个订单，我叫张三，电话13800138000，送到北京市朝阳区xxx路xxx号
```

OpenCode会调用 `createOrder` Tool创建订单

#### 示例3：添加菜品
```
给订单ORD1001添加2份宫保鸡丁
```

OpenCode会先搜索宫保鸡丁的ID，然后调用 `addOrderItem`

#### 示例4：使用Prompt
```
使用ordering-assistant提示词
```

这会加载订餐助手的提示词模板

### 6. 故障排查

如果连接失败，请检查：

1. **MCP Server是否启动**
   ```bash
   # 检查8080端口是否被监听
   lsof -i :8080
   ```

2. **URL是否正确**
   - 确保是 `http://localhost:8080/mcp/sse`
   - 注意是 `/mcp/sse` 而不是其他路径

3. **防火墙设置**
   - 确保本地防火墙没有阻止8080端口

4. **查看日志**
   - MCP Server启动时会在控制台输出日志
   - 检查是否有错误信息

### 7. 高级配置

如果需要自定义配置，可以在 `application.yml` 中修改：

```yaml
spring:
  ai:
    mcp:
      server:
        name: food-ordering-service  # 修改Server名称
        version: 1.0.0               # 修改版本号
        
server:
  port: 8080                         # 修改端口号
```

修改后需要重启MCP Server。

### 8. 学习资源

- Spring AI官方文档: https://spring.io/projects/spring-ai
- MCP协议规范: https://modelcontextprotocol.io/
- 本项目代码中有详细的注释，建议阅读各个类的源码
