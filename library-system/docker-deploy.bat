@echo off
chcp 65001 >nul
REM 中文路径下 docker compose 的 context 可能异常，用英文路径链接规避
set LINK=C:\libsysdocker
if not exist "%LINK%" mklink /J "%LINK%" "%~dp0" >nul
cd /d "%LINK%"

echo ============================================
echo  高校图书馆借阅管理系统 - Docker 部署
echo ============================================
echo.
echo [1/3] 构建并启动容器（MySQL 8 + 应用）...
docker compose up -d --build
if errorlevel 1 goto :fail

echo.
echo [2/3] 等待应用启动...
timeout /t 30 /nobreak >nul

echo.
echo [3/3] 容器状态：
docker compose ps
echo.
echo 启动完成！浏览器访问 http://localhost:8081
echo 停止服务请运行 docker-stop.bat
echo.
pause
exit /b 0

:fail
echo 启动失败，请检查 Docker Desktop 是否已运行。
pause
exit /b 1
