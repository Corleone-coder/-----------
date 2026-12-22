@echo off
chcp 65001 >nul
REM 中文路径下 mvn spring-boot:run 会因插件 fork JVM 传参编码问题失败，
REM 本脚本通过英文路径链接 C:\libsys 规避，仍使用标准 spring-boot:run。
set LINK=C:\libsys
if not exist "%LINK%" mklink /J "%LINK%" "%~dp0" >nul
cd /d "%LINK%"
echo 使用标准方式启动：mvn spring-boot:run
echo 浏览器访问 http://localhost:8081
mvn spring-boot:run
