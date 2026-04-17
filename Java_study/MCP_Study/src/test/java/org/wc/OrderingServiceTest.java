package org.wc;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.wc.model.MenuItem;
import org.wc.model.Order;
import org.wc.service.OrderingService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 订餐服务测试类
 * 
 * 这个测试类演示了如何对MCP Tools进行单元测试
 * 在实际开发中，应该为所有Tool方法编写测试用例
 */
@SpringBootTest
class OrderingServiceTest {

    // 自动注入OrderingService Bean
    @Autowired
    private OrderingService orderingService;

    /**
     * 测试获取菜单功能
     * 验证能够正确返回菜单列表
     */
    @Test
    void testGetMenu() {
        // 调用getMenu方法
        List<MenuItem> menu = orderingService.getMenu();
        
        // 验证返回值不为null
        assertNotNull(menu);
        
        // 验证菜单不为空（应该有我们初始化的菜品）
        assertFalse(menu.isEmpty());
        
        // 打印菜单信息
        System.out.println("菜单中共有 " + menu.size() + " 个菜品");
        menu.forEach(item -> System.out.println("- " + item.getName() + ": ¥" + item.getPrice()));
    }

    /**
     * 测试按分类获取菜单
     * 验证能够根据分类筛选菜品
     */
    @Test
    void testGetMenuByCategory() {
        // 获取主食类菜品
        List<MenuItem> mainDishes = orderingService.getMenuByCategory("主食");
        
        // 验证返回值
        assertNotNull(mainDishes);
        assertFalse(mainDishes.isEmpty());
        
        // 验证所有返回的菜品都是"主食"分类
        mainDishes.forEach(item -> assertEquals("主食", item.getCategory()));
        
        System.out.println("主食类菜品有 " + mainDishes.size() + " 个");
    }

    /**
     * 测试搜索菜品功能
     * 验证能够根据关键词搜索菜品
     */
    @Test
    void testSearchMenu() {
        // 搜索包含"鸡"的菜品
        List<MenuItem> results = orderingService.searchMenu("鸡");
        
        // 验证搜索结果
        assertNotNull(results);
        assertFalse(results.isEmpty());
        
        // 验证结果中至少有一个菜品名称包含"鸡"
        boolean found = results.stream()
                .anyMatch(item -> item.getName().contains("鸡"));
        assertTrue(found);
        
        System.out.println("搜索'鸡'找到 " + results.size() + " 个结果");
    }

    /**
     * 测试创建订单功能
     * 验证能够成功创建新订单
     */
    @Test
    void testCreateOrder() {
        // 创建订单
        Order order = orderingService.createOrder(
                "李四",
                "13900139000",
                "北京市海淀区xxx街道xxx号",
                "请不要放香菜"
        );
        
        // 验证订单创建成功
        assertNotNull(order);
        assertNotNull(order.getOrderId());
        assertEquals("李四", order.getCustomerName());
        assertEquals("13900139000", order.getCustomerPhone());
        assertEquals("待确认", order.getStatus());
        
        System.out.println("创建订单成功，订单ID: " + order.getOrderId());
    }

    /**
     * 测试添加订单项功能
     * 验证能够向订单中添加菜品
     */
    @Test
    void testAddOrderItem() {
        // 先创建一个订单
        Order order = orderingService.createOrder(
                "王五",
                "13700137000",
                "北京市东城区xxx路xxx号",
                null
        );
        
        // 获取订单ID
        String orderId = order.getOrderId();
        
        // 先查看菜单，找到一个菜品ID
        List<MenuItem> menu = orderingService.getMenu();
        MenuItem firstItem = menu.get(0);
        
        // 向订单中添加菜品
        Order updatedOrder = orderingService.addOrderItem(
                orderId,
                firstItem.getId(),
                2  // 数量为2
        );
        
        // 验证添加成功
        assertNotNull(updatedOrder);
        assertFalse(updatedOrder.getItems().isEmpty());
        assertEquals(1, updatedOrder.getItems().size());
        assertNotNull(updatedOrder.getTotalAmount());
        
        System.out.println("添加菜品成功，订单总金额: ¥" + updatedOrder.getTotalAmount());
    }

    /**
     * 测试查询订单功能
     * 验证能够查询订单详情
     */
    @Test
    void testGetOrder() {
        // 先创建一个订单
        Order createdOrder = orderingService.createOrder(
                "赵六",
                "13600136000",
                "北京市西城区xxx街xxx号",
                null
        );
        
        // 查询订单
        Order fetchedOrder = orderingService.getOrder(createdOrder.getOrderId());
        
        // 验证查询结果
        assertNotNull(fetchedOrder);
        assertEquals(createdOrder.getOrderId(), fetchedOrder.getOrderId());
        assertEquals("赵六", fetchedOrder.getCustomerName());
        
        System.out.println("查询订单成功: " + fetchedOrder);
    }

    /**
     * 测试取消订单功能
     * 验证能够取消待确认状态的订单
     */
    @Test
    void testCancelOrder() {
        // 先创建一个订单
        Order order = orderingService.createOrder(
                "孙七",
                "13500135000",
                "北京市丰台区xxx大道xxx号",
                null
        );
        
        // 取消订单
        Order cancelledOrder = orderingService.cancelOrder(order.getOrderId());
        
        // 验证取消成功
        assertNotNull(cancelledOrder);
        assertEquals("已取消", cancelledOrder.getStatus());
        
        System.out.println("订单取消成功");
    }

    /**
     * 测试获取今日特价
     * 验证能够返回特价菜品
     */
    @Test
    void testGetDailySpecials() {
        List<MenuItem> specials = orderingService.getDailySpecials();
        
        // 验证返回值
        assertNotNull(specials);
        assertFalse(specials.isEmpty());
        
        System.out.println("今日特价菜品有 " + specials.size() + " 个");
        specials.forEach(item -> System.out.println("- " + item.getName()));
    }

    /**
     * 测试获取订单统计
     * 验证能够返回订单统计数据
     */
    @Test
    void testGetOrderStatistics() {
        var statistics = orderingService.getOrderStatistics();
        
        // 验证返回值
        assertNotNull(statistics);
        assertTrue(statistics.containsKey("totalOrders"));
        assertTrue(statistics.containsKey("ordersByStatus"));
        assertTrue(statistics.containsKey("totalRevenue"));
        
        System.out.println("订单统计: " + statistics);
    }
}
