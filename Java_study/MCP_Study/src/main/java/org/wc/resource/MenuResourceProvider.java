package org.wc.resource;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.ai.mcp.server.annotation.McpResource;
import org.springframework.stereotype.Component;
import org.wc.model.MenuItem;
import org.wc.service.OrderingService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * MCP资源提供者（MenuResourceProvider）
 * 
 * 【重要知识点】MCP Resources（资源）：
 * - Resource是MCP协议中的另一个核心概念，用于提供静态或动态的数据资源
 * - 与Tool不同，Resource主要用于"读取"数据，而不是"执行"操作
 * - Resource通过URI来标识，Client可以通过URI访问特定的资源
 * - Resource适合提供文档、配置、菜单等相对静态的数据
 * 
 * 【重要知识点】@McpResource注解：
 * - 这是Spring AI MCP SDK提供的注解，用于将一个方法标记为MCP Resource
 * - 被注解的方法会被注册为资源，Client可以通过resource URI访问
 * - name属性：资源的唯一标识符
 * - uri属性：资源的URI模板，支持参数化（如menu/{category}）
 * - description属性：资源的描述信息，帮助Client理解资源的用途
 * - mimeType属性：资源的数据格式，如application/json、text/plain等
 * 
 * 在这个类中，我们提供了餐厅相关的各种资源
 */
@Component
public class MenuResourceProvider {

    // 注入订餐服务，获取菜单数据
    private final OrderingService orderingService;
    
    // JSON序列化器，用于将对象转换为JSON字符串
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 构造函数注入OrderingService
     * Spring会自动将OrderingService的实例注入进来
     *
     * @param orderingService 订餐服务实例
     */
    public MenuResourceProvider(OrderingService orderingService) {
        this.orderingService = orderingService;
    }

    /**
     * 提供完整菜单资源
     * 
     * 【知识点】这是一个简单的Resource，返回完整的菜单数据
     * Client可以通过URI "menu://complete" 访问这个资源
     *
     * @return 包含菜单数据的Map
     * @throws Exception JSON序列化异常
     */
    @McpResource(
            name = "complete-menu",                                    // 资源的唯一名称
            uri = "menu://complete",                                   // 资源的URI
            description = "获取餐厅的完整菜单，包含所有可用的菜品",      // 资源描述
            mimeType = "application/json"                             // 数据格式为JSON
    )
    public Map<String, Object> getCompleteMenu() throws Exception {
        // 从服务层获取菜单列表
        List<MenuItem> menuItems = orderingService.getMenu();
        
        // 构建响应Map
        Map<String, Object> response = new HashMap<>();
        response.put("restaurant", "美味中餐厅");
        response.put("totalItems", menuItems.size());
        response.put("menu", menuItems);
        
        return response;
    }

    /**
     * 提供按分类的菜单资源
     * 
     * 【知识点】展示了如何创建参数化的Resource
     * URI中包含参数{category}，Client可以传入不同的分类值
     * 例如：menu://category/主食、menu://category/饮料
     *
     * @param category 菜品分类（由Client在URI中指定）
     * @return 指定分类的菜单数据
     * @throws Exception JSON序列化异常
     */
    @McpResource(
            name = "category-menu",
            uri = "menu://category/{category}",                        // URI模板，{category}是参数
            description = "根据分类获取菜单，支持的分类：主食、小吃、饮料、甜品",
            mimeType = "application/json"
    )
    public Map<String, Object> getMenuByCategory(String category) throws Exception {
        // 从服务层获取指定分类的菜单
        List<MenuItem> menuItems = orderingService.getMenuByCategory(category);
        
        // 构建响应Map
        Map<String, Object> response = new HashMap<>();
        response.put("category", category);
        response.put("itemCount", menuItems.size());
        response.put("menu", menuItems);
        
        return response;
    }

    /**
     * 提供餐厅信息资源
     * 
     * 【知识点】展示了如何提供静态信息资源
     * 这种资源通常返回相对固定的数据，如餐厅基本信息
     *
     * @return 餐厅信息
     * @throws Exception JSON序列化异常
     */
    @McpResource(
            name = "restaurant-info",
            uri = "restaurant://info",                                 // 餐厅信息的URI
            description = "获取餐厅的基本信息，包括名称、地址、营业时间等",
            mimeType = "application/json"
    )
    public Map<String, Object> getRestaurantInfo() throws Exception {
        Map<String, Object> info = new HashMap<>();
        info.put("name", "美味中餐厅");
        info.put("description", "专注于传统中式美食，为您提供地道的中餐体验");
        info.put("address", "北京市朝阳区美食街88号");
        info.put("phone", "010-12345678");
        info.put("openingHours", "周一至周日 10:00-22:00");
        info.put("deliveryRange", "配送范围：周边5公里");
        info.put("minimumOrder", "最低起订金额：30元");
        info.put("deliveryFee", "配送费：5元（满50元免配送费）");
        
        return info;
    }

    /**
     * 提供今日特价资源
     * 
     * 【知识点】展示了如何提供动态变化的资源
     * 这个资源的内容会随时间变化（每日特价）
     *
     * @return 今日特价菜品信息
     * @throws Exception JSON序列化异常
     */
    @McpResource(
            name = "daily-specials",
            uri = "menu://specials/today",                            // 今日特价的URI
            description = "获取今日的特价菜品推荐",
            mimeType = "application/json"
    )
    public Map<String, Object> getDailySpecials() throws Exception {
        List<MenuItem> specials = orderingService.getDailySpecials();
        
        Map<String, Object> response = new HashMap<>();
        response.put("date", java.time.LocalDate.now().toString());
        response.put("specials", specials);
        response.put("note", "特价菜品每日更新，数量有限，售完即止");
        
        return response;
    }

    /**
     * 提供配送政策资源
     * 
     * 【知识点】展示了如何提供文本格式的资源
     * 不是所有资源都必须是JSON格式，也可以是纯文本
     *
     * @return 配送政策文本
     */
    @McpResource(
            name = "delivery-policy",
            uri = "restaurant://policy/delivery",                     // 配送政策的URI
            description = "获取餐厅的配送政策和说明",
            mimeType = "text/plain"                                   // 纯文本格式
    )
    public String getDeliveryPolicy() {
        return "配送政策说明：\n\n" +
                "1. 配送范围：餐厅周边5公里内\n" +
                "2. 配送时间：上午10:00 - 晚上21:30\n" +
                "3. 配送费用：\n" +
                "   - 订单金额满50元：免费配送\n" +
                "   - 订单金额不足50元：收取5元配送费\n" +
                "4. 预计送达时间：下单后约50分钟\n" +
                "5. 特殊说明：\n" +
                "   - 恶劣天气可能影响配送时效\n" +
                "   - 高峰期（12:00-13:00, 18:00-19:00）配送可能延迟\n" +
                "   - 请确保联系电话畅通，以便配送员联系";
    }

    /**
     * 提供退改政策资源
     * 
     * 【知识点】展示了另一个文本资源示例
     *
     * @return 退改政策文本
     */
    @McpResource(
            name = "refund-policy",
            uri = "restaurant://policy/refund",                       // 退改政策的URI
            description = "获取餐厅的退款和订单修改政策",
            mimeType = "text/plain"
    )
    public String getRefundPolicy() {
        return "退改政策说明：\n\n" +
                "1. 订单取消：\n" +
                "   - 仅\"待确认\"状态的订单可以取消\n" +
                "   - 订单确认后无法取消，但可以拒收\n" +
                "\n" +
                "2. 退款条件：\n" +
                "   - 菜品质量问题：全额退款\n" +
                "   - 送错菜品：免费更换或退款\n" +
                "   - 配送超时30分钟以上：可申请部分退款\n" +
                "\n" +
                "3. 退款流程：\n" +
                "   - 联系客服说明情况\n" +
                "   - 提供订单号和问题描述\n" +
                "   - 客服核实后处理退款\n" +
                "   - 退款将在1-3个工作日内原路返回\n" +
                "\n" +
                "4. 联系方式：\n" +
                "   - 客服电话：010-12345678\n" +
                "   - 工作时间：10:00-22:00";
    }
}
