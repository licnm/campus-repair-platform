@echo off
chcp 65001 >nul
title 校园智慧报修服务平台
echo ========================================
echo      校园智慧报修服务平台  v1.0.0
echo ========================================
echo.
echo 正在启动服务，请稍候...
echo 启动完成后浏览器访问: http://localhost:8080
echo.
set JAVA_HOME=C:\Program Files\Java\jdk-19
if not exist "%JAVA_HOME%\bin\java.exe" (
    echo 错误：找不到 Java，请检查路径 %JAVA_HOME%
    pause
    exit /b 1
)
"%JAVA_HOME%\bin\java" -jar "%~dp0校园智慧报修平台.jar"
pause
