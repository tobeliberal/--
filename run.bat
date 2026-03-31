@echo off

rem 设置Java环境变量
set JAVA_HOME=%JAVA_HOME%
set PATH=%JAVA_HOME%\bin;%PATH%

rem 显示Java版本
echo Java版本:
java -version

echo.rem 构建并运行Spring Boot应用
echo 正在使用Maven包装器构建并运行应用...

rem 检查是否存在Maven包装器
if exist mvnw.cmd (
    echo 使用Maven包装器
    call mvnw.cmd spring-boot:run
) else (
    echo 没有找到Maven包装器，尝试直接使用mvn命令
    call mvn spring-boot:run
    
    rem 如果mvn命令失败，提示用户
    if %ERRORLEVEL% neq 0 (
        echo.        
        echo 错误: 无法运行mvn命令。请确保已安装Maven并添加到系统环境变量中。
        echo 或者，您可以先构建项目生成jar文件，然后使用java -jar命令运行。
        echo 构建命令: mvn clean package
        echo 运行命令: java -jar target\supermarket-management-system-1.0.0.jar
    )
)

pause