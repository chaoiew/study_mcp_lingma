package org.wc.service;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;
import org.wc.model.MenuItem;
import org.wc.model.Order;
import org.wc.model.OrderItem;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 订餐服务类（OrderingService）
 * 
 * 这是MCP Server的核心业务逻辑类，提供了所有与订餐相关的功能
 * 
 * 【重要知识点】@Tool注解：
 * - @Tool是Spring AI MCP SDK提供的注解，用于将一个方法标记为MCP Tool
 * - Tool是MCP协议中的核心概念之一，它允许Client调用Server端的功能
 * - 被@Tool注解的方法会被自动注册到MCP Server中，Client可以发现并调用这些方法
 * - 方法的参数和返回值会自动序列化为JSON格式在Client和Server之间传输
 * 
 * 【重要知识点】@ToolParam注解：
 * - 用于标注Tool方法的参数，提供参数的元数据信息
 * - 可以指定参数的描述信息，帮助AI模型理解每个参数的用途
 * - 这对于AI模型正确调用Tool非常重要
 * 
 * 在这个类中，我们使用内存存储（ConcurrentHashMap）来模拟数据库
 * 实际项目中应该替换为真实的数据库（如MySQL、MongoDB等）
 */
@Service
public class OrderingService {

    // 菜单数据存储，使用ConcurrentHashMap保证线程安全
    // key: 菜品ID, value: 菜品对象
    private final Map<String, MenuItem> menuDatabase = new ConcurrentHashMap<>();
    
    // 订单数据存储
    // key: 订单ID, value: 订单对象
    private final Map<String, Order> orderDatabase = new ConcurrentHashMap<>();
    
    // 订单计数器，用于生成唯一的订单ID
    private int orderCounter = 1000;

    /**
     * 构造函数
     * 在Service创建时初始化菜单数据
     * 这里使用硬编码的数据，实际项目中应该从数据库加载
     */
    public OrderingService() {
        initializeMenu();
    }

    /**
     * 初始化菜单数据
     * 创建一个示例菜单，包含多个分类的菜品
     */
    private void initializeMenu() {
        // 添加主食类菜品
        menuDatabase.put("item001", new MenuItem("item001", "宫保鸡丁", "经典川菜，鸡肉配花生，微辣口味", 
                new BigDecimal("38.00"), "主食", true));
        menuDatabase.put("item002", new MenuItem("item002", "鱼香肉丝", "猪肉丝配木耳胡萝卜，酸甜口味", 
                new BigDecimal("35.00"), "主食", true));
        menuDatabase.put("item003", new MenuItem("item003", "麻婆豆腐", "嫩豆腐配肉末，麻辣鲜香", 
                new BigDecimal("28.00"), "主食", true));
        
        // 添加小吃类菜品
        menuDatabase.put("item004", new MenuItem("item004", "春卷", "酥脆外皮，蔬菜馅料", 
                new BigDecimal("18.00"), "小吃", true));
        menuDatabase.put("item005", new MenuItem("item005", "小笼包", "薄皮大馅，汤汁丰富", 
                new BigDecimal("25.00"), "小吃", true));
        
        // 添加饮料类
        menuDatabase.put("item006", new MenuItem("item006", "酸梅汤", "传统饮品，清凉解暑", 
                new BigDecimal("12.00"), "饮料", true));
        menuDatabase.put("item007", new MenuItem("item007", "豆浆", "现磨豆浆，营养健康", 
                new BigDecimal("8.00"), "饮料", true));
        
        // 添加甜品类
        menuDatabase.put("item008", new MenuItem("item008", "红豆沙", "甜蜜红豆熬制，温暖甜品", 
                new BigDecimal("15.00"), "甜品", true));
    }

    /**
     * 获取完整菜单
     * 
     * 【知识点】这是一个简单的Tool，没有参数，返回所有可用的菜品
     * Client可以通过调用这个Tool来获取餐厅的完整菜单
     *
     * @return 所有菜品的列表
     */
    @Tool(description = "获取餐厅的完整菜单，包括所有可用的菜品信息")
    public List<MenuItem> getMenu() {
        // 返回所有available为true的菜品
        return menuDatabase.values().stream()
                .filter(MenuItem::isAvailable) // 只返回可用的菜品
                .collect(Collectors.toList());
    }

    /**
     * 根据分类获取菜品
     * 
     * 【知识点】展示了如何使用@ToolParam提供参数描述
     * 参数描述会传递给AI模型，帮助模型理解应该传入什么值
     *
     * @param category 菜品分类（主食、小吃、饮料、甜品）
     * @return 指定分类的菜品列表
     */
    @Tool(description = "根据分类筛选菜品，可以查看特定类型的菜品")
    public List<MenuItem> getMenuByCategory(
            @ToolParam(description = "菜品分类，可选值：主食、小吃、饮料、甜品") String category) {
        
        // 参数验证
        if (category == null || category.trim().isEmpty()) {
            throw new IllegalArgumentException("分类不能为空");
        }
        
        // 根据分类过滤菜品
        return menuDatabase.values().stream()
                .filter(item -> item.isAvailable()) // 只返回可用的菜品
                .filter(item -> category.equals(item.getCategory())) // 匹配分类
                .collect(Collectors.toList());
    }

    /**
     * 搜索菜品
     * 
     * 【知识点】展示了如何实现搜索功能，支持模糊匹配
     *
     * @param keyword 搜索关键词，会在菜品名称和描述中搜索
     * @return 匹配的菜品列表
     */
    @Tool(description = "搜索菜品，可以根据菜品名称或描述中的关键词进行搜索")
    public List<MenuItem> searchMenu(
            @ToolParam(description = "搜索关键词，可以是菜品名称的一部分或描述中的词语") String keyword) {
        
        // 参数验证
        if (keyword == null || keyword.trim().isEmpty()) {
            throw new IllegalArgumentException("搜索关键词不能为空");
        }
        
        String lowerKeyword = keyword.toLowerCase();
        
        // 在菜品名称和描述中进行模糊搜索（不区分大小写）
        return menuDatabase.values().stream()
                .filter(item -> item.isAvailable())
                .filter(item -> item.getName().toLowerCase().contains(lowerKeyword) || 
                        item.getDescription().toLowerCase().contains(lowerKeyword))
                .collect(Collectors.toList());
    }

    /**
     * 创建新订单
     * 
     * 【知识点】展示了如何创建复杂对象的Tool
     * 这个方法接收多个参数，创建一个新的订单
     *
     * @param customerName    顾客姓名
     * @param customerPhone   顾客电话
     * @param deliveryAddress 送餐地址
     * @param notes           备注信息（可选）
     * @return 创建的订单对象
     */
    @Tool(description = "创建新的订餐订单，需要提供顾客信息和送餐地址")
    public Order createOrder(
            @ToolParam(description = "顾客姓名") String customerName,
            @ToolParam(description = "顾客联系电话") String customerPhone,
            @ToolParam(description = "送餐地址，需要详细的地址信息") String deliveryAddress,
            @ToolParam(description = "订单备注，如特殊要求（可选）") String notes) {
        
        // 参数验证
        if (customerName == null || customerName.trim().isEmpty()) {
            throw new IllegalArgumentException("顾客姓名不能为空");
        }
        if (customerPhone == null || customerPhone.trim().isEmpty()) {
            throw new IllegalArgumentException("顾客电话不能为空");
        }
        if (deliveryAddress == null || deliveryAddress.trim().isEmpty()) {
            throw new IllegalArgumentException("送餐地址不能为空");
        }
        
        // 生成唯一的订单ID
        String orderId = "ORD" + (++orderCounter);
        
        // 创建新订单对象
        Order order = new Order(orderId, customerName, customerPhone, deliveryAddress);
        order.setNotes(notes);
        
        // 保存订单到数据库
        orderDatabase.put(orderId, order);
        
        System.out.println("创建新订单: " + orderId);
        
        return order;
    }

    /**
     * 向订单中添加菜品
     * 
     * 【知识点】展示了如何在已有订单上执行操作
     * 这个方法会查找指定的订单和菜品，然后添加订单项
     *
     * @param orderId    订单ID
     * @param menuItemId 菜品ID
     * @param quantity   数量
     * @return 更新后的订单对象
     */
    @Tool(description = "向指定订单中添加菜品，需要提供订单ID、菜品ID和数量")
    public Order addOrderItem(
            @ToolParam(description = "订单ID，格式如ORD1001") String orderId,
            @ToolParam(description = "菜品ID，可以从getMenu工具获取") String menuItemId,
            @ToolParam(description = "菜品数量，必须大于0") int quantity) {
        
        // 参数验证
        if (orderId == null || orderId.trim().isEmpty()) {
            throw new IllegalArgumentException("订单ID不能为空");
        }
        if (menuItemId == null || menuItemId.trim().isEmpty()) {
            throw new IllegalArgumentException("菜品ID不能为空");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("数量必须大于0");
        }
        
        // 查找订单
        Order order = orderDatabase.get(orderId);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在: " + orderId);
        }
        
        // 查找菜品
        MenuItem menuItem = menuDatabase.get(menuItemId);
        if (menuItem == null) {
            throw new IllegalArgumentException("菜品不存在: " + menuItemId);
        }
        
        // 检查菜品是否可用
        if (!menuItem.isAvailable()) {
            throw new IllegalArgumentException("菜品已售罄: " + menuItem.getName());
        }
        
        // 创建订单项并添加到订单
        OrderItem orderItem = new OrderItem(
                menuItemId,
                menuItem.getName(),
                menuItem.getPrice(),
                quantity
        );
        order.addItem(orderItem);
        
        System.out.println("订单 " + orderId + " 添加菜品: " + menuItem.getName() + " x" + quantity);
        
        return order;
    }

    /**
     * 查询订单详情
     * 
     * 【知识点】展示了如何查询单个对象
     *
     * @param orderId 订单ID
     * @return 订单详情
     */
    @Tool(description = "查询订单的详细信息，包括订单状态、菜品列表和总金额")
    public Order getOrder(
            @ToolParam(description = "订单ID，格式如ORD1001") String orderId) {
        
        // 参数验证
        if (orderId == null || orderId.trim().isEmpty()) {
            throw new IllegalArgumentException("订单ID不能为空");
        }
        
        // 查找订单
        Order order = orderDatabase.get(orderId);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在: " + orderId);
        }
        
        return order;
    }

    /**
     * 获取所有订单
     * 
     * 【知识点】展示了如何返回列表数据
     *
     * @return 所有订单的列表
     */
    @Tool(description = "获取所有订单的列表，可以用于查看历史订单")
    public List<Order> getAllOrders() {
        // 返回所有订单，按订单时间倒序排列（最新的在前）
        return orderDatabase.values().stream()
                .sorted((o1, o2) -> o2.getOrderTime().compareTo(o1.getOrderTime()))
                .collect(Collectors.toList());
    }

    /**
     * 取消订单
     * 
     * 【知识点】展示了如何修改订单状态
     *
     * @param orderId 订单ID
     * @return 更新后的订单
     */
    @Tool(description = "取消指定的订单，只有待确认状态的订单可以取消")
    public Order cancelOrder(
            @ToolParam(description = "要取消的订单ID") String orderId) {
        
        // 参数验证
        if (orderId == null || orderId.trim().isEmpty()) {
            throw new IllegalArgumentException("订单ID不能为空");
        }
        
        // 查找订单
        Order order = orderDatabase.get(orderId);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在: " + orderId);
        }
        
        // 检查订单状态，只有"待确认"的订单可以取消
        if (!"待确认".equals(order.getStatus())) {
            throw new IllegalStateException("订单当前状态为: " + order.getStatus() + "，无法取消");
        }
        
        // 更新订单状态
        order.setStatus("已取消");
        
        System.out.println("订单 " + orderId + " 已取消");
        
        return order;
    }

    /**
     * 计算订单预计送达时间
     * 
     * 【知识点】展示了如何基于业务规则进行计算
     *
     * @param orderId 订单ID
     * @return 预计送达时间的字符串描述
     */
    @Tool(description = "计算订单的预计送达时间，基于当前时间和配送距离估算")
    public String calculateEstimatedDeliveryTime(
            @ToolParam(description = "订单ID") String orderId) {
        
        // 参数验证
        if (orderId == null || orderId.trim().isEmpty()) {
            throw new IllegalArgumentException("订单ID不能为空");
        }
        
        // 查找订单
        Order order = orderDatabase.get(orderId);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在: " + orderId);
        }
        
        // 模拟计算配送时间（实际项目中应该基于真实地址计算）
        // 假设制作时间30分钟，配送时间20分钟
        LocalDateTime estimatedTime = order.getOrderTime().plusMinutes(50);
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String estimatedTimeString = estimatedTime.format(formatter);
        
        return "订单 " + orderId + " 的预计送达时间为: " + estimatedTimeString;
    }

    /**
     * 获取今日特价菜品
     * 
     * 【知识点】展示了如何实现动态业务逻辑
     * 这个方法模拟了每日特价的功能
     *
     * @return 今日特价菜品列表
     */
    @Tool(description = "获取今日的特价菜品，这些菜品有特别优惠")
    public List<MenuItem> getDailySpecials() {
        // 模拟特价逻辑：返回前3个可用菜品作为特价菜
        return menuDatabase.values().stream()
                .filter(MenuItem::isAvailable)
                .limit(3)
                .collect(Collectors.toList());
    }

    /**
     * 获取订单统计信息
     * 
     * 【知识点】展示了如何返回聚合数据
     *
     * @return 订单统计信息的Map
     */
    @Tool(description = "获取订单统计信息，包括总订单数、各状态订单数量等")
    public Map<String, Object> getOrderStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        
        // 总订单数
        statistics.put("totalOrders", orderDatabase.size());
        
        // 按状态统计订单数
        Map<String, Long> statusCount = orderDatabase.values().stream()
                .collect(Collectors.groupingBy(Order::getStatus, Collectors.counting()));
        statistics.put("ordersByStatus", statusCount);
        
        // 总收入（已完成订单的总金额）
        BigDecimal totalRevenue = orderDatabase.values().stream()
                .filter(order -> "已完成".equals(order.getStatus()))
                .map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        statistics.put("totalRevenue", totalRevenue);
        
        return statistics;
    }
}
