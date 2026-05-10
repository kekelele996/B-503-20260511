@echo off
chcp 65001 >nul
echo ========================================
echo   清理并重新启动博客系统
echo ========================================
echo.
echo 此操作将：
echo 1. 停止所有容器
echo 2. 删除所有容器和数据卷（包括数据库数据）
echo 3. 重新构建并启动所有服务
echo.
echo 警告：这将删除所有现有数据！
echo.
pause

echo.
echo 正在停止容器...
docker compose down -v

echo.
echo 正在重新构建并启动...
docker compose up --build

pause
