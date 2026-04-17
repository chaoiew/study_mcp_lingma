package org.wc.model;

import java.math.BigDecimal;

/**
 * 菜品（MenuItem）数据模型类
 * 
 * 这是一个简单的Java Bean，用于表示餐厅中的一个菜品
 * 在MCP中，这样的数据模型会被序列化为JSON格式传输给Client
 */
public class MenuItem {
    
    // 菜品ID，唯一标识一个菜品
    private String id;
    
    // 菜品名称
    private String name;
    
    // 菜品描述，详细介绍菜品的特点
    private String description;
    
    // 菜品价格，使用BigDecimal保证精度，避免浮点数计算误差
    private BigDecimal price;
    
    // 菜品分类（如：主食、小吃、饮料等）
    private String category;
    
    // 是否可用（true表示可以点餐，false表示已售罄或下架）
    private boolean available;

    /**
     * 默认构造函数
     * Java Bean规范要求必须有无参构造函数，用于反序列化
     */
    public MenuItem() {
    }

    /**
     * 全参数构造函数，方便创建完整的MenuItem对象
     *
     * @param id          菜品ID
     * @param name        菜品名称
     * @param description 菜品描述
     * @param price       菜品价格
     * @param category    菜品分类
     * @param available   是否可用
     */
    public MenuItem(String id, String name, String description, BigDecimal price, String category, boolean available) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.category = category;
        this.available = available;
    }

    // Getter和Setter方法，用于访问和修改私有字段
    // 这是Java Bean的标准做法，封装字段并提供受控的访问方式
    
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    /**
     * 重写toString方法，方便打印和调试
     * 当对象被转换为字符串时（如日志输出），会自动调用此方法
     *
     * @return 菜品的字符串表示
     */
    @Override
    public String toString() {
        return "MenuItem{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", price=" + price +
                ", category='" + category + '\'' +
                ", available=" + available +
                '}';
    }
}
