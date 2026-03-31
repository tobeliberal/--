@echo off

rem 超市管理系统启动脚本
setlocal enabledelayedexpansion

echo 超市管理系统启动脚本

rem 检查Java版本
echo 正在检查Java环境...
java -version >nul 2>&1
if %ERRORLEVEL% neq 0 (
    echo 错误: 未找到Java环境。请确保已安装Java并添加到系统环境变量中。
    pause
    exit /b 1
)

rem 设置类路径
echo 设置类路径...
set CLASSPATH=

rem 添加target/classes目录
set CLASSPATH=!CLASSPATH!;target\classes

rem 添加Maven依赖（需要先构建项目）
if exist "%USERPROFILE%\.m2" (
    echo 添加Maven本地仓库依赖...
    for /r "%USERPROFILE%\.m2\repository" %%i in (*.jar) do (
        set CLASSPATH=!CLASSPATH!;%%i
    )
) else (
    echo 未找到Maven本地仓库。将使用基本类路径。
)

rem 显示类路径信息
echo 类路径设置完成。

rem 启动应用
echo 正在启动超市管理系统...
java -cp !CLASSPATH! com.supermarket.SupermarketApplication

rem 检查启动状态
if %ERRORLEVEL% neq 0 (
    echo.    
    echo 应用启动失败！
    echo 建议：
    echo 1. 首先尝试构建项目: mvn clean package
    echo 2. 然后使用jar文件运行: java -jar target\supermarket-management-system-1.0.0.jar
    echo 3. 或者使用批处理脚本: run.bat
    
    pause
    exit /b 1
)

endlocal