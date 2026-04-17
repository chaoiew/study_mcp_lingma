package org.wc.prompt;

import org.springframework.ai.mcp.server.annotation.McpPrompt;
import org.springframework.ai.mcp.server.annotation.McpPromptArgument;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**# 解决方案：先移除再添加
git remote remove origin
git remote add origin git@github.com:chaoiew/study_mcp_lingma.git

 * MCP提示词模板提供者（OrderingPromptProvider）
 * 
 * 【重要知识点】MCP Prompts（提示词模板）：
 * - Prompt是MCP协议中的第三个核心概念，用于提供预定义的交互模板
 * - Prompt可以帮助AI模型更好地与用户交互，提供结构化的对话流程
 * - 每个Prompt可以包含参数，Client可以提供参数值来定制提示词
 * - Prompt适合用于常见的交互场景，如订餐流程、客服问答等
 * 
 * 【重要知识点】@McpPrompt注解：
 * - 这是Spring AI MCP SDK提供的注解，用于将一个方法标记为MCP Prompt
 * - name属性：Prompt的唯一标识符
 * - description属性：Prompt的描述，说明这个Prompt的用途
 * 
 * 【重要知识点】@McpPromptArgument注解：
 * - 用于标注Prompt方法的参数
 * - name属性：参数名称
 * - description属性：参数描述
 * - required属性：是否必需
 * 
 * 在这个类中，我们提供了订餐相关的各种提示词模板
 */
@Component
public class OrderingPromptProvider {

    /**
     * 订餐助手提示词
     * 
     * 【知识点】这是一个基础的订餐提示词模板
     * 它提供了一个完整的订餐流程指导
     *
     * @return 订餐助手的提示词文本
     */
    @McpPrompt(
            name = "ordering-assistant",                              // Prompt的唯一名称
            description = "订餐助手，帮助用户完成整个订餐流程"         // Prompt的描述
    )
    public String getOrderingAssistant() {
        return "您好！我是美味中餐厅的智能订餐助手。我可以帮您：\n\n" +
                "1. 浏览菜单 - 查看我们的菜品\n" +
                "2. 搜索菜品 - 根据关键词查找您喜欢的菜\n" +
                "3. 创建订单 - 开始新的订餐\n" +
                "4. 添加菜品 - 向订单中添加菜品\n" +
                "5. 查看订单 - 查询订单详情\n" +
                "6. 取消订单 - 取消未确认的订单\n\n" +
                "请问您需要什么帮助？您可以直接告诉我您的需求，例如：\n" +
                "- \"我想看看有什么主食\"\n" +
                "- \"帮我创建一个订单\"\n" +
                "- \"我想吃辣的菜\"";
    }

    /**
     * 个性化推荐提示词
     * 
     * 【知识点】展示了如何创建带参数的Prompt
     * Client可以提供口味偏好，获得个性化的推荐
     *
     * @param tastePreference 口味偏好（如：辣、清淡、酸甜等）
     * @return 个性化推荐的提示词
     */
    @McpPrompt(
            name = "personalized-recommendation",
            description = "根据用户的口味偏好提供个性化菜品推荐"
    )
    public String getPersonalizedRecommendation(
            @McpPromptArgument(
                    name = "tastePreference",                        // 参数名称
                    description = "口味偏好，如：辣、清淡、酸甜、咸鲜", // 参数描述
                    required = true                                  // 必需参数
            ) String tastePreference) {
        
        return "根据您对\"" + tastePreference + "\"口味的偏好，我为您推荐以下菜品：\n\n" +
                "请使用以下步骤获取推荐：\n" +
                "1. 调用 searchMenu 工具，搜索关键词：\"" + tastePreference + "\"\n" +
                "2. 查看返回的菜品列表\n" +
                "3. 如果有特别想吃的，可以调用 createOrder 创建订单\n\n" +
                "温馨提示：\n" +
                "- 如果您对辣度有特殊要求，请在订单备注中说明\n" +
                "- 我们可以根据您的要求调整菜品的口味\n" +
                "- 首次下单可享受9折优惠";
    }

    /**
     * 快速下单提示词
     * 
     * 【知识点】展示了如何提供多参数的Prompt
     * 这个Prompt需要多个参数来完成快速下单流程
     *
     * @param customerName 顾客姓名
     * @param menuItemName 想点的菜品名称
     * @param quantity     数量
     * @return 快速下单的提示词
     */
    @McpPrompt(
            name = "quick-order",
            description = "快速下单模板，用户提供基本信息后自动完成下单流程"
    )
    public String getQuickOrderTemplate(
            @McpPromptArgument(
                    name = "customerName",
                    description = "顾客姓名",
                    required = true
            ) String customerName,
            @McpPromptArgument(
                    name = "menuItemName",
                    description = "想要点的菜品名称",
                    required = true
            ) String menuItemName,
            @McpPromptArgument(
                    name = "quantity",
                    description = "菜品数量",
                    required = false
            ) String quantity) {
        
        // 如果未指定数量，默认为1
        String qty = (quantity == null || quantity.isEmpty()) ? "1" : quantity;
        
        return "好的，我来帮您快速下单！\n\n" +
                "订单信息：\n" +
                "- 顾客姓名：" + customerName + "\n" +
                "- 菜品：" + menuItemName + "\n" +
                "- 数量：" + qty + "\n\n" +
                "接下来我需要您提供：\n" +
                "1. 联系电话\n" +
                "2. 送餐地址\n" +
                "3. 是否有特殊要求（可选）\n\n" +
                "请提供这些信息，我将为您完成下单。\n\n" +
                "操作步骤：\n" +
                "1. 先调用 getMenu 或 searchMenu 找到菜品ID\n" +
                "2. 调用 createOrder 创建订单\n" +
                "3. 调用 addOrderItem 添加菜品到订单";
    }

    /**
     * 订单状态查询提示词
     * 
     * 【知识点】展示了如何提供查询类的Prompt
     *
     * @param orderId 订单ID
     * @return 订单查询的提示词
     */
    @McpPrompt(
            name = "order-status-check",
            description = "查询订单状态的提示词模板"
    )
    public String getOrderStatusCheck(
            @McpPromptArgument(
                    name = "orderId",
                    description = "要查询的订单ID",
                    required = true
            ) String orderId) {
        
        return "我来帮您查询订单 " + orderId + " 的状态。\n\n" +
                "正在调用 getOrder 工具获取订单详情...\n\n" +
                "订单状态说明：\n" +
                "- 待确认：订单已提交，等待餐厅确认\n" +
                "- 已确认：餐厅已确认订单，准备制作\n" +
                "- 制作中：厨师正在制作您的菜品\n" +
                "- 配送中：订单已交给配送员\n" +
                "- 已完成：订单已送达\n" +
                "- 已取消：订单已取消\n\n" +
                "如果您需要取消订单，请注意：\n" +
                "只有\"待确认\"状态的订单可以取消。";
    }

    /**
     * 客服问答提示词
     * 
     * 【知识点】展示了如何提供帮助文档类的Prompt
     * 这个Prompt提供了常见问题的答案
     *
     * @param questionType 问题类型
     * @return 客服问答的提示词
     */
    @McpPrompt(
            name = "customer-service-faq",
            description = "常见问题解答，提供各类客户服务的标准回复"
    )
    public String getCustomerServiceFAQ(
            @McpPromptArgument(
                    name = "questionType",
                    description = "问题类型：配送、退款、营业时间、其他",
                    required = true
            ) String questionType) {
        
        Map<String, String> faqMap = new HashMap<>();
        faqMap.put("配送", 
                "关于配送的问题：\n\n" +
                "Q: 多久能送到？\n" +
                "A: 通常下单后约50分钟送达。\n\n" +
                "Q: 配送范围是多少？\n" +
                "A: 餐厅周边5公里内。\n\n" +
                "Q: 配送费多少？\n" +
                "A: 订单满50元免配送费，否则收取5元配送费。\n\n" +
                "如需了解更多，可查看资源：restaurant://policy/delivery");
        
        faqMap.put("退款",
                "关于退款的问题：\n\n" +
                "Q: 什么情况下可以退款？\n" +
                "A: 菜品质量问题、送错菜品、严重超时等情况。\n\n" +
                "Q: 退款多久到账？\n" +
                "A: 1-3个工作日内原路返回。\n\n" +
                "Q: 如何申请退款？\n" +
                "A: 联系客服010-12345678，提供订单号和问题描述。\n\n" +
                "如需了解更多，可查看资源：restaurant://policy/refund");
        
        faqMap.put("营业时间",
                "关于营业时间：\n\n" +
                "我们的营业时间是：周一至周日 10:00-22:00\n" +
                "配送时间：10:00-21:30\n" +
                "客服电话：010-12345678（工作时间内）");
        
        faqMap.put("其他",
                "如有其他问题，请联系客服：\n" +
                "- 电话：010-12345678\n" +
                "- 工作时间：10:00-22:00\n" +
                "我们将竭诚为您服务！");
        
        return faqMap.getOrDefault(questionType, "抱歉，我没有找到相关问题的答案。请联系客服获取帮助。");
    }

    /**
     * 团体订餐提示词
     * 
     * 【知识点】展示了如何处理特殊场景的Prompt
     *
     * @param personCount 人数
     * @return 团体订餐的提示词
     */
    @McpPrompt(
            name = "group-ordering",
            description = "团体订餐建议，根据人数推荐合适的菜品组合"
    )
    public String getGroupOrderingSuggestion(
            @McpPromptArgument(
                    name = "personCount",
                    description = "用餐人数",
                    required = true
            ) String personCount) {
        
        int count = Integer.parseInt(personCount);
        String suggestion;
        
        if (count <= 2) {
            suggestion = "2人用餐建议：\n" +
                    "- 主菜：1-2道\n" +
                    "- 小吃：1道\n" +
                    "- 饮料：2份\n" +
                    "推荐搭配：宫保鸡丁 + 春卷 + 酸梅汤 x2";
        } else if (count <= 5) {
            suggestion = "3-5人用餐建议：\n" +
                    "- 主菜：2-3道\n" +
                    "- 小吃：1-2道\n" +
                    "- 饮料：每人1份\n" +
                    "- 甜品：1-2份\n" +
                    "推荐搭配：宫保鸡丁 + 鱼香肉丝 + 麻婆豆腐 + 小笼包 + 饮料 + 红豆沙";
        } else {
            suggestion = "6人以上团体用餐建议：\n" +
                    "- 主菜：每人至少1道\n" +
                    "- 小吃：2-3道\n" +
                    "- 饮料：每人1份\n" +
                    "- 甜品：每人1份\n" +
                    "温馨提示：\n" +
                    "- 团体订单请提前30分钟下单\n" +
                    "- 可在备注中说明具体需求\n" +
                    "- 满200元可享受团体优惠";
        }
        
        return suggestion + "\n\n请使用 getMenu 查看完整菜单，然后创建订单。";
    }
}
