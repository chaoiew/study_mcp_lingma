# 快速参考卡片

## 🚀 一键启动

```bash
# macOS/Linux
./start.sh

# Windows
start.bat

# 或手动启动
mvn spring-boot:run
```

## 🔗 连接信息

- **Server URL**: `http://localhost:8080/mcp/sse`
- **Server Name**: `food-ordering-service`
- **Version**: `1.0.0`

## 📝 OpenCode配置

```json
{
  "mcpServers": {
    "food-ordering": {
      "url": "http://localhost:8080/mcp/sse"
    }
  }
}
```

## 🛠️ 可用Tools（11个）

| Tool名称 | 功能 | 参数 |
|---------|------|------|
| getMenu | 获取完整菜单 | 无 |
| getMenuByCategory | 按分类获取菜品 | category |
| searchMenu | 搜索菜品 | keyword |
| createOrder | 创建订单 | customerName, customerPhone, deliveryAddress, notes |
| addOrderItem | 添加菜品到订单 | orderId, menuItemId, quantity |
| getOrder | 查询订单详情 | orderId |
| getAllOrders | 获取所有订单 | 无 |
| cancelOrder | 取消订单 | orderId |
| calculateEstimatedDeliveryTime | 计算预计送达时间 | orderId |
| getDailySpecials | 获取今日特价 | 无 |
| getOrderStatistics | 获取订单统计 | 无 |

## 📚 可用Resources（6个）

| Resource URI | 功能 | 格式 |
|-------------|------|------|
| menu://complete | 完整菜单 | JSON |
| menu://category/{category} | 分类菜单 | JSON |
| restaurant://info | 餐厅信息 | JSON |
| menu://specials/today | 今日特价 | JSON |
| restaurant://policy/delivery | 配送政策 | 文本 |
| restaurant://policy/refund | 退改政策 | 文本 |

## 💬 可用Prompts（6个）

| Prompt名称 | 功能 | 参数 |
|-----------|------|------|
| ordering-assistant | 订餐助手 | 无 |
| personalized-recommendation | 个性化推荐 | tastePreference |
| quick-order | 快速下单 | customerName, menuItemName, quantity |
| order-status-check | 订单状态查询 | orderId |
| customer-service-faq | 客服问答 | questionType |
| group-ordering | 团体订餐 | personCount |

## 💡 常用对话示例

### 查看菜单
```
显示完整菜单
```

### 按分类查看
```
有什么主食？
```

### 搜索菜品
```
找一下辣的菜
```

### 创建订单
```
创建订单：张三，13800138000，北京市朝阳区xxx路
```

### 添加菜品
```
给ORD1001添加2份宫保鸡丁
```

### 查询订单
```
查询订单ORD1001
```

### 获取推荐
```
我喜欢吃甜的，有什么推荐？
```

## 🔍 调试命令

```bash
# 检查端口占用
lsof -i :8080

# 查看Java进程
jps -l

# 编译项目
mvn clean compile

# 运行测试
mvn test

# 打包项目
mvn package
```

## 📂 重要文件位置

| 文件 | 路径 | 说明 |
|-----|------|------|
| 主启动类 | `src/main/java/org/wc/McpServerApplication.java` | 应用入口 |
| Tools实现 | `src/main/java/org/wc/service/OrderingService.java` | 11个Tool方法 |
| Resources实现 | `src/main/java/org/wc/resource/MenuResourceProvider.java` | 6个Resource |
| Prompts实现 | `src/main/java/org/wc/prompt/OrderingPromptProvider.java` | 6个Prompt |
| 配置文件 | `src/main/resources/application.yml` | 应用配置 |
| 学习指南 | `LEARNING_GUIDE.md` | 详细学习文档 |
| 配置说明 | `OPENCODE_CONFIG.md` | OpenCode配置 |

## ⚙️ 配置修改

### 修改端口
编辑 `application.yml`:
```yaml
server:
  port: 9090  # 改为其他端口
```

### 修改日志级别
编辑 `application.yml`:
```yaml
logging:
  level:
    org.springframework.ai.mcp: DEBUG  # 或 INFO, WARN, ERROR
```

## 🐛 常见问题速查

| 问题 | 解决方案 |
|-----|---------|
| 端口被占用 | 修改application.yml中的port，或关闭占用程序 |
| Maven下载慢 | 配置国内镜像源 |
| OpenCode连不上 | 检查Server是否启动，URL是否正确 |
| 编译失败 | 检查Java版本是否为25+ |
| 找不到依赖 | 执行 `mvn clean install` |

## 📖 学习顺序建议

1. ✅ 阅读 README.md
2. ✅ 启动项目并测试
3. ✅ 阅读 OrderingService.java（重点）
4. ✅ 阅读 MenuResourceProvider.java
5. ✅ 阅读 OrderingPromptProvider.java
6. ✅ 配置OpenCode并实践
7. ✅ 尝试添加新功能

## 🎯 核心概念速记

**Tool** = 可执行的操作（有副作用）  
**Resource** = 可读取的数据（无副作用）  
**Prompt** = 对话模板（指导交互）

**SSE** = Server-Sent Events（服务器推送）  
**URI** = 资源的唯一标识  
**Annotation** = 注解（标记功能）

## 🔗 有用链接

- Spring AI: https://spring.io/projects/spring-ai
- MCP协议: https://modelcontextprotocol.io/
- Spring Boot: https://spring.io/projects/spring-boot

---

**提示**: 将此文件保存为书签，方便随时查阅！
