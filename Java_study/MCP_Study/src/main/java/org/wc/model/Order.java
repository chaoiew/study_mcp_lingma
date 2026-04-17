package org.wc.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 订单（Order）数据模型类
 * 
 * 表示用户的一个订餐订单，包含订单基本信息和订单项列表
 * 这个类展示了如何在MCP中处理复杂的数据结构（嵌套对象和集合）
 */
public class Order {
    
    // 订单ID，唯一标识一个订单
    private String orderId;
    
    // 顾客姓名
    private String customerName;
    
    // 顾客电话
    private String customerPhone;
    
    // 送餐地址
    private String deliveryAddress;
    
    // 订单项列表，一个订单可以包含多个菜品
    private List<OrderItem> items;
    
    // 订单总金额
    private BigDecimal totalAmount;
    
    // 订单状态（待确认、已确认、制作中、配送中、已完成、已取消）
    private String status;
    
    // 下单时间
    private LocalDateTime orderTime;
    
    // 备注信息（如：不要辣、少盐等特殊要求）
    private String notes;

    /**
     * 默认构造函数
     * 初始化订单项列表为空列表，避免NullPointerException
     */
    public Order() {
        this.items = new ArrayList<>();
        this.status = "待确认"; // 新订单默认状态为"待确认"
        this.orderTime = LocalDateTime.now(); // 设置下单时间为当前时间
    }

    /**
     * 带参数的构造函数
     *
     * @param orderId         订单ID
     * @param customerName    顾客姓名
     * @param customerPhone   顾客电话
     * @param deliveryAddress 送餐地址
     */
    public Order(String orderId, String customerName, String customerPhone, String deliveryAddress) {
        this(); // 调用默认构造函数，初始化items、status和orderTime
        this.orderId = orderId;
        this.customerName = customerName;
        this.customerPhone = customerPhone;
        this.deliveryAddress = deliveryAddress;
    }

    /**
     * 添加订单项到订单中
     * 这个方法展示了如何在业务逻辑中维护数据的一致性
     *
     * @param item 要添加的订单项
     */
    public void addItem(OrderItem item) {
        this.items.add(item);
        // 每次添加订单项后，重新计算订单总金额
        recalculateTotal();
    }

    /**
     * 重新计算订单总金额
     * 遍历所有订单项，累加每个订单项的小计金额
     * 这种方法确保了totalAmount始终与items保持一致
     */
    private void recalculateTotal() {
        this.totalAmount = items.stream()
                .map(OrderItem::getSubtotal) // 获取每个订单项的小计
                .reduce(BigDecimal.ZERO, BigDecimal::add); // 累加所有小计
    }

    // Getter和Setter方法
    
    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCustomerPhone() {
        return customerPhone;
    }

    public void setCustomerPhone(String customerPhone) {
        this.customerPhone = customerPhone;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public void setDeliveryAddress(String deliveryAddress) {
        this.deliveryAddress = deliveryAddress;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public void setItems(List<OrderItem> items) {
        this.items = items;
        // 设置items后也需要重新计算总金额
        recalculateTotal();
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getOrderTime() {
        return orderTime;
    }

    public void setOrderTime(LocalDateTime orderTime) {
        this.orderTime = orderTime;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    /**
     * 重写toString方法，提供订单的可读字符串表示
     *
     * @return 订单的字符串表示
     */
    @Override
    public String toString() {
        return "Order{" +
                "orderId='" + orderId + '\'' +
                ", customerName='" + customerName + '\'' +
                ", customerPhone='" + customerPhone + '\'' +
                ", deliveryAddress='" + deliveryAddress + '\'' +
                ", items=" + items +
                ", totalAmount=" + totalAmount +
                ", status='" + status + '\'' +
                ", orderTime=" + orderTime +
                ", notes='" + notes + '\'' +
                '}';
    }
}
