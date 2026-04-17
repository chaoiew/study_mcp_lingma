#!/bin/bash

# MCP订餐服务启动脚本

echo "=========================================="
echo "  Spring AI MCP 订餐服务"
echo "=========================================="
echo ""

# 检查Maven是否安装
if ! command -v mvn &> /dev/null; then
    echo "错误: 未找到Maven，请先安装Maven"
    exit 1
fi

echo "正在编译项目..."
mvn clean compile -q

if [ $? -ne 0 ]; then
    echo "编译失败！"
    exit 1
fi

echo "编译成功！"
echo ""
echo "正在启动MCP Server..."
echo ""

# 启动Spring Boot应用
mvn spring-boot:run
