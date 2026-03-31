@echo off

REM 启动MockServer（后端模拟服务）
start cmd /k "title MockServer && javac MockServer.java && java MockServer"

REM 等待2秒让MockServer启动
ping -n 2 127.0.0.1 > nul

REM 启动前端服务
start cmd /k "title 前端服务 && npm run dev"

echo 系统正在启动中...
echo MockServer后端服务和前端服务将在不同的命令窗口中运行。
echo 请访问 http://localhost:3000 进行登录测试。
echo 测试账户：
echo - 管理员: admin / admin123
echo - 收银员: cashier / cashier123
echo - 库管员: storekeeper / storekeeper123

pause