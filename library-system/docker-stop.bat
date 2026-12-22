@echo off
chcp 65001 >nul
set LINK=C:\libsysdocker
if exist "%LINK%" cd /d "%LINK%"
echo 停止容器（数据卷会保留）...
docker compose down
echo 已停止。再次启动运行 docker-deploy.bat
pause
