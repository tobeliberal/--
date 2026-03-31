# 超市管理系统

基于RFID技术的小型超市管理系统，实现了用户登录、商品入库管理、库存管理和收银功能。

## 技术栈

### 后端
- Spring Boot 2.7.15
- MyBatis 2.2.2
- JWT 0.11.5
- H2 Database（用于测试）

### 前端
- Vue 3
- Vue Router 4
- Pinia 2
- Element Plus
- Vite 4.5.14

## 项目结构

```
├── src/
│   ├── App.vue            # 根组件
│   ├── main.js            # 前端入口文件
│   ├── api/               # API请求模块
│   │   ├── auth.js        # 认证相关API
│   │   ├── checkout.js    # 收银相关API
│   │   ├── inventory.js   # 库存相关API
│   │   ├── rfid.js        # RFID相关API
│   │   └── request.js     # 请求封装
│   ├── components/        # 通用组件
│   ├── router/            # 路由配置
│   ├── stores/            # Pinia状态管理
│   ├── styles/            # 样式文件
│   ├── utils/             # 工具函数
│   ├── views/             # 页面视图
│   │   ├── auth/          # 认证相关页面
│   │   ├── Dashboard.vue  # 仪表盘
│   │   ├── Inventory.vue  # 库存管理
│   │   ├── RFIDInbound.vue # RFID入库管理
│   │   ├── Checkout.vue   # 收银功能
│   │   └── NotFound.vue   # 404页面
│   └── main/              # 后端代码
│       ├── java/          # Java源代码
│       └── resources/     # 后端资源
├── MockServer.java        # 模拟服务器
├── run.bat                # 前端启动脚本
├── run-java.bat           # Java服务启动脚本
└── start-system.bat       # 系统启动脚本
```

## 功能说明

### 用户登录与权限验证模块
- 用户输入用户名和密码进行登录
- 系统验证用户凭证
- 生成JWT Token用于身份认证
- 根据用户角色控制访问权限

### RFID入库管理模块
- RFID读写器初始化与控制
- 商品标签扫描与识别
- 标签与商品绑定功能
- 批量入库操作
- 入库记录查询与管理

### 库存管理模块
- 商品库存实时查询
- 库存预警功能
- 商品信息管理

### 收银管理模块
- 商品扫描与结算
- 交易记录管理

## 测试账户

系统初始化了三个测试账户：

1. **管理员**
   - 用户名：admin
   - 密码：admin123

2. **收银员**
   - 用户名：cashier
   - 密码：cashier123

3. **库管员**
   - 用户名：storekeeper
   - 密码：storekeeper123

## 运行方式

### 一键启动
1. 确保已安装JDK 1.8及以上版本和Node.js 16及以上版本
2. 双击运行 `start-system.bat` 文件，系统将自动启动Java模拟服务器和前端开发服务器
3. 访问：http://localhost:3000

### 单独启动

#### 后端启动
1. 双击运行 `run-java.bat` 文件启动Java模拟服务器

#### 前端启动
1. 双击运行 `run.bat` 文件启动前端开发服务器
2. 访问：http://localhost:3000

## API接口

### 登录接口
- URL: `/api/auth/login`
- 方法: `POST`
- 请求体: `{"username": "admin", "password": "admin123"}`
- 响应: `{"status": "success", "message": "登录成功", "token": "...", "userInfo": {...}}`

### 获取用户信息接口
- URL: `/api/auth/userinfo`
- 方法: `GET`
- 请求头: `Authorization: Bearer {token}`
- 响应: `{"userId": "1", "username": "admin", "realName": "系统管理员", "role": "ADMIN"}`

## 注意事项

1. 系统使用模拟服务器（MockServer）提供API服务，便于开发和测试
2. 本系统为演示版本，部分功能可能是模拟实现
3. RFID功能模拟了读写器的操作，实际部署时需要集成真实的RFID硬件设备