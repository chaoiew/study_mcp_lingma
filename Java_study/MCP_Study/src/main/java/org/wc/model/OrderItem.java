package org.wc.model;

import java.math.BigDecimal;

/**
 * 订单项（OrderItem）数据模型类
 * 
 * 表示订单中的一个具体菜品项，包含菜品信息和数量
 * 这是Order类的组成部分，体现了组合关系
 */
public class OrderItem {
    
    // 菜品ID，关联到具体的MenuItem
    private String menuItemId;
    
    // 菜品名称（冗余存储，方便查询时直接显示，无需再次查询菜单）
    private String menuItemName;
    
    // 单价（下单时的价格，保存快照，即使后续菜单价格调整也不影响已有订单）
    private BigDecimal unitPrice;
    
    // 数量
    private int quantity;
    
    // 小计金额（单价 × 数量）
    private BigDecimal subtotal;

    /**
     * 默认构造函数
     */
    public OrderItem() {
    }

    /**
     * 带参数的构造函数
     * 在创建订单项时自动计算小计金额
     *
     * @param menuItemId   菜品ID
     * @param menuItemName 菜品名称
     * @param unitPrice    单价
     * @param quantity     数量
     */
    public OrderItem(String menuItemId, String menuItemName, BigDecimal unitPrice, int quantity) {
        this.menuItemId = menuItemId;
        this.menuItemName = menuItemName;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
        // 自动计算小计：单价 × 数量
        this.subtotal = unitPrice.multiply(new BigDecimal(quantity));
    }

    /**
     * 更新数量并重新计算小计
     * 这个方法展示了如何保持数据一致性
     *
     * @param quantity 新的数量
     */
    public void setQuantity(int quantity) {
        this.quantity = quantity;
        // 数量改变后，重新计算小计
        this.subtotal = this.unitPrice.multiply(new BigDecimal(quantity));
    }

    // Getter和Setter方法
    
    public String getMenuItemId() {
        return menuItemId;
    }

    public void setMenuItemId(String menuItemId) {
        this.menuItemId = menuItemId;
    }

    public String getMenuItemName() {
        return menuItemName;
    }

    public void setMenuItemName(String menuItemName) {
        this.menuItemName = menuItemName;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    // 注意：setQuantity已经重写，上面已经有了

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }

    /**
     * 重写toString方法
     *
     * @return 订单项的字符串表示
     */
    @Override
    public String toString() {
        return "OrderItem{" +
                "menuItemId='" + menuItemId + '\'' +
                ", menuItemName='" + menuItemName + '\'' +
                ", unitPrice=" + unitPrice +
                ", quantity=" + quantity +
                ", subtotal=" + subtotal +
                '}';
    }
}
