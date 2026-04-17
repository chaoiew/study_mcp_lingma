@echo off
REM MCP订餐服务启动脚本 (Windows)

echo ==========================================
echo   Spring AI MCP 订餐服务
echo ==========================================
echo.

REM 检查Maven是否安装
where mvn >nul 2>nul
if %ERRORLEVEL% neq 0 (
    echo 错误: 未找到Maven，请先安装Maven
    pause
    exit /b 1
)

echo 正在编译项目...
call mvn clean compile -q

if %ERRORLEVEL% neq 0 (
    echo 编译失败！
    pause
    exit /b 1
)

echo 编译成功！
echo.
echo 正在启动MCP Server...
echo.

REM 启动Spring Boot应用
call mvn spring-boot:run
