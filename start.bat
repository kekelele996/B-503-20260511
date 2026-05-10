@echo off
chcp 65001 >nul
echo ========================================
echo   个人博客系统 - 一键启动
echo ========================================
echo.
echo 正在启动 Docker 容器...
echo.

docker compose up --build

pause
