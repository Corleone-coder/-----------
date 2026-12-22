@echo off
chcp 65001 >nul
cd /d "%~dp0"
echo 正在构建...
call mvn -q clean package -DskipTests
if errorlevel 1 (
  echo 构建失败，请检查上面的错误信息
  pause
  exit /b 1
)
echo 启动应用，浏览器访问 http://localhost:8081
java -jar target\library-system-1.0.0.jar
