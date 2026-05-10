@echo off
chcp 65001 >nul
echo ========================================
echo   个人博客系统 - 停止服务
echo ========================================
echo.
echo 正在停止所有容器...
echo.

docker compose down

echo.
echo 所有服务已停止！
pause
