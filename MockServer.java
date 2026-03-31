import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.io.OutputStream;
import java.io.InputStream;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;
import java.util.Random;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class MockServer {
    // 模拟商品数据
    private static List<Map<String, Object>> mockProducts = new ArrayList<>();
    // 模拟优惠券数据
    private static List<Map<String, Object>> mockCoupons = new ArrayList<>();
    // 模拟交易历史数据
    private static List<Map<String, Object>> mockOrderHistory = new ArrayList<>();
    // 模拟RFID入库记录
    private static List<Map<String, Object>> mockInboundRecords = new ArrayList<>();
    // 随机数生成器
    private static Random random = new Random();
    // 时间格式化
    private static DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    static {
        // 初始化模拟数据
        initMockData();
    }
    
    private static void initMockData() {
        // 初始化商品数据
        mockProducts.add(createProduct("1", "苹果iPhone 15 Pro", "手机", "A001", "IP15P", 7999.00, 100, "Apple", "全新原装", "15.5cm×7.6cm×0.8cm"));
        mockProducts.add(createProduct("2", "华为 Mate 60 Pro", "手机", "A002", "HWM60P", 6999.00, 80, "Huawei", "全新原装", "16.0cm×7.7cm×0.9cm"));
        mockProducts.add(createProduct("3", "小米 14 Pro", "手机", "A003", "XM14P", 4999.00, 120, "Xiaomi", "全新原装", "15.8cm×7.5cm×0.85cm"));
        mockProducts.add(createProduct("4", "三星 Galaxy S24 Ultra", "手机", "A004", "SGS24U", 9499.00, 60, "Samsung", "全新原装", "16.2cm×7.9cm×0.92cm"));
        mockProducts.add(createProduct("5", "vivo X100 Pro", "手机", "A005", "VIVOX100", 5999.00, 90, "vivo", "全新原装", "15.9cm×7.6cm×0.88cm"));
        mockProducts.add(createProduct("6", "OPPO Find X7 Pro", "手机", "A006", "OPPFX7", 5999.00, 75, "OPPO", "全新原装", "15.7cm×7.6cm×0.87cm"));
        mockProducts.add(createProduct("7", "AirPods Pro 2", "耳机", "B001", "APP2", 1899.00, 150, "Apple", "全新原装", "充电盒：4.6cm×5.4cm×2.1cm"));
        mockProducts.add(createProduct("8", "索尼 WH-1000XM5", "耳机", "B002", "SONYXM5", 2999.00, 50, "Sony", "全新原装", "折叠后：18.0cm×15.0cm×8.0cm"));
        mockProducts.add(createProduct("9", "华为 MateBook X Pro 2024", "笔记本电脑", "C001", "HWMX2024", 11999.00, 40, "Huawei", "全新原装", "31.0cm×22.1cm×1.4cm"));
        mockProducts.add(createProduct("10", "MacBook Pro 14寸 M3", "笔记本电脑", "C002", "MBP14M3", 15999.00, 35, "Apple", "全新原装", "31.2cm×22.1cm×1.5cm"));
        
        // 初始化优惠券数据
        mockCoupons.add(createCoupon("1", "满1000减100", "fixed", 100.00, 1000.00));
        mockCoupons.add(createCoupon("2", "满5000减500", "fixed", 500.00, 5000.00));
        mockCoupons.add(createCoupon("3", "全场9折", "percentage", 0.10, 0));
        mockCoupons.add(createCoupon("4", "满2000减150", "fixed", 150.00, 2000.00));
        
        // 初始化交易历史数据
        initOrderHistory();
        
        // 初始化RFID入库记录
        initInboundRecords();
    }
    
    private static Map<String, Object> createProduct(String id, String name, String category, String barcode, String rfid, double price, int stock, String brand, String description, String dimensions) {
        Map<String, Object> product = new HashMap<>();
        product.put("id", id);
        product.put("productName", name);
        product.put("category", category);
        product.put("barcode", barcode);
        product.put("rfid", rfid);
        product.put("unitPrice", price);
        product.put("stockQuantity", stock);
        product.put("brand", brand);
        product.put("description", description);
        product.put("dimensions", dimensions);
        product.put("createdTime", LocalDateTime.now().minusDays(random.nextInt(30)).format(formatter));
        product.put("updatedTime", LocalDateTime.now().format(formatter));
        return product;
    }
    
    private static Map<String, Object> createCoupon(String id, String name, String type, double discount, double minSpend) {
        Map<String, Object> coupon = new HashMap<>();
        coupon.put("id", id);
        coupon.put("name", name);
        coupon.put("type", type); // fixed: 固定金额, percentage: 百分比
        coupon.put("discount", discount);
        coupon.put("minSpend", minSpend);
        coupon.put("validUntil", LocalDateTime.now().plusMonths(1).format(formatter));
        return coupon;
    }
    
    private static void initOrderHistory() {
        for (int i = 0; i < 50; i++) {
            mockOrderHistory.add(createOrderHistory(i + 1));
        }
    }
    
    private static Map<String, Object> createOrderHistory(int index) {
        Map<String, Object> order = new HashMap<>();
        order.put("orderNo", "ORD" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + String.format("%06d", index));
        order.put("totalAmount", 1000 + random.nextDouble() * 9000);
        order.put("discountAmount", random.nextDouble() * 500);
        order.put("actualAmount", order.get("totalAmount") instanceof Double ? 
                (Double)order.get("totalAmount") - (Double)order.get("discountAmount") : 0);
        
        String[] paymentMethods = {"cash", "alipay", "wechat", "card"};
        order.put("paymentMethod", paymentMethods[random.nextInt(paymentMethods.length)]);
        
        order.put("createTime", LocalDateTime.now().minusDays(random.nextInt(7)).minusHours(random.nextInt(24)).format(formatter));
        order.put("itemCount", random.nextInt(5) + 1);
        order.put("cashierId", "2");
        order.put("cashierName", "张三");
        
        // 创建订单商品列表
        List<Map<String, Object>> items = new ArrayList<>();
        int itemCount = (int) order.get("itemCount");
        for (int i = 0; i < itemCount; i++) {
            Map<String, Object> product = mockProducts.get(random.nextInt(mockProducts.size()));
            Map<String, Object> orderItem = new HashMap<>();
            orderItem.put("productId", product.get("id"));
            orderItem.put("productName", product.get("productName"));
            orderItem.put("barcode", product.get("barcode"));
            orderItem.put("unitPrice", product.get("unitPrice"));
            orderItem.put("quantity", random.nextInt(3) + 1);
            orderItem.put("subtotal", ((Double)product.get("unitPrice")) * ((Integer)orderItem.get("quantity")));
            items.add(orderItem);
        }
        order.put("items", items);
        
        return order;
    }
    
    private static void initInboundRecords() {
        for (int i = 0; i < 20; i++) {
            mockInboundRecords.add(createInboundRecord(i + 1));
        }
    }
    
    private static Map<String, Object> createInboundRecord(int index) {
        Map<String, Object> record = new HashMap<>();
        record.put("id", String.valueOf(index));
        record.put("inboundNo", "INB" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + String.format("%04d", index));
        record.put("supplierName", "供应商" + (random.nextInt(5) + 1));
        record.put("totalAmount", 5000 + random.nextDouble() * 25000);
        record.put("totalQuantity", random.nextInt(50) + 10);
        record.put("status", "COMPLETED");
        record.put("createTime", LocalDateTime.now().minusDays(random.nextInt(14)).minusHours(random.nextInt(24)).format(formatter));
        record.put("createdBy", "3");
        record.put("createdByName", "李四");
        
        // 创建入库商品列表
        List<Map<String, Object>> items = new ArrayList<>();
        int productCount = random.nextInt(5) + 1;
        for (int i = 0; i < productCount; i++) {
            Map<String, Object> product = mockProducts.get(random.nextInt(mockProducts.size()));
            Map<String, Object> inboundItem = new HashMap<>();
            inboundItem.put("productId", product.get("id"));
            inboundItem.put("productName", product.get("productName"));
            inboundItem.put("barcode", product.get("barcode"));
            inboundItem.put("unitPrice", product.get("unitPrice"));
            inboundItem.put("quantity", random.nextInt(10) + 1);
            inboundItem.put("totalPrice", ((Double)product.get("unitPrice")) * ((Integer)inboundItem.get("quantity")));
            items.add(inboundItem);
        }
        record.put("items", items);
        
        return record;
    }
    
    public static void main(String[] args) throws IOException {
        // 创建HTTP服务器，监听8080端口
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        
        // 注册认证相关接口处理器
        server.createContext("/auth/login", new LoginHandler());
        server.createContext("/auth/logout", new LogoutHandler());
        server.createContext("/auth/info", new UserInfoHandler());
        
        // 注册库存管理接口处理器
        server.createContext("/inventory/products", new InventoryProductsHandler());
        server.createContext("/inventory/stock-logs", new StockLogsHandler());
        server.createContext("/inventory/low-stock", new LowStockHandler());
        
        // 注册收银相关接口处理器
        server.createContext("/checkout/scan", new ScanHandler());
        server.createContext("/checkout/orders", new OrderHandler());
        server.createContext("/checkout/quick", new QuickCheckoutHandler());
        server.createContext("/checkout/coupons", new CouponsHandler());
        server.createContext("/checkout/orders/history", new OrderHistoryHandler());
        server.createContext("/checkout/stats/today", new TodayStatsHandler());
        server.createContext("/checkout/products/search", new ProductSearchHandler());
        
        // 注册RFID相关接口处理器
        server.createContext("/rfid/inbound/records", new InboundRecordsHandler());
        server.createContext("/rfid/scan", new RFIDScanHandler());
        server.createContext("/rfid/tags/unbound", new UnboundTagsHandler());
        server.createContext("/rfid/inbound/stats", new InboundStatsHandler());
        
        // 注册OPTIONS请求处理器（用于CORS）
        server.createContext("/", new OptionsHandler());
        
        // 启动服务器
        server.start();
        System.out.println("模拟服务器已启动，监听端口: 8080");
    }
    
    // 通用请求体解析方法
    private static String parseRequestBody(InputStream is) throws IOException {
        StringBuilder body = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                body.append(line);
            }
        }
        return body.toString();
    }
    
    // 通用响应发送方法
    private static void sendResponse(HttpExchange exchange, String response, int statusCode) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "*");
        
        exchange.sendResponseHeaders(statusCode, response.getBytes(StandardCharsets.UTF_8).length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(response.getBytes(StandardCharsets.UTF_8));
        }
    }
    
    // 登录处理器
    static class LoginHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (exchange.getRequestMethod().equals("POST")) {
                // 读取请求体
                String requestBody = parseRequestBody(exchange.getRequestBody());
                
                // 检查用户名和密码
                String response = "{\"code\": 401, \"message\": \"用户名或密码错误\"}";
                
                if (requestBody.contains("\"username\":\"admin\"")) {
                    if (requestBody.contains("\"password\":\"admin123\"")) {
                        response = "{\"code\": 200, \"message\": \"登录成功\", \"data\": {\"token\": \"mock-token-admin\", \"userInfo\": {\"userId\": \"1\", \"username\": \"admin\", \"realName\": \"系统管理员\", \"role\": \"ADMIN\"}}}";
                    }
                } else if (requestBody.contains("\"username\":\"cashier\"")) {
                    if (requestBody.contains("\"password\":\"cashier123\"")) {
                        response = "{\"code\": 200, \"message\": \"登录成功\", \"data\": {\"token\": \"mock-token-cashier\", \"userInfo\": {\"userId\": \"2\", \"username\": \"cashier\", \"realName\": \"张三\", \"role\": \"CASHIER\"}}}";
                    }
                } else if (requestBody.contains("\"username\":\"storekeeper\"")) {
                    if (requestBody.contains("\"password\":\"storekeeper123\"")) {
                        response = "{\"code\": 200, \"message\": \"登录成功\", \"data\": {\"token\": \"mock-token-storekeeper\", \"userInfo\": {\"userId\": \"3\", \"username\": \"storekeeper\", \"realName\": \"李四\", \"role\": \"STOREKEEPER\"}}}";
                    }
                }
                
                sendResponse(exchange, response, 200);
            }
        }
    }
    
    // 登出处理器
    static class LogoutHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (exchange.getRequestMethod().equals("POST")) {
                String response = "{\"code\": 200, \"message\": \"登出成功\"}";
                sendResponse(exchange, response, 200);
            }
        }
    }
    
    // 用户信息处理器
    static class UserInfoHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (exchange.getRequestMethod().equals("GET")) {
                // 从请求头获取token
                String token = exchange.getRequestHeaders().getFirst("Authorization");
                
                String response = "{\"code\": 401, \"message\": \"未授权\"}";
                
                // 根据token返回用户信息
                if (token != null) {
                    if (token.contains("mock-token-admin")) {
                        response = "{\"code\": 200, \"message\": \"success\", \"data\": {\"userId\": \"1\", \"username\": \"admin\", \"realName\": \"系统管理员\", \"role\": \"ADMIN\"}}";
                    } else if (token.contains("mock-token-cashier")) {
                        response = "{\"code\": 200, \"message\": \"success\", \"data\": {\"userId\": \"2\", \"username\": \"cashier\", \"realName\": \"张三\", \"role\": \"CASHIER\"}}";
                    } else if (token.contains("mock-token-storekeeper")) {
                        response = "{\"code\": 200, \"message\": \"success\", \"data\": {\"userId\": \"3\", \"username\": \"storekeeper\", \"realName\": \"李四\", \"role\": \"STOREKEEPER\"}}";
                    }
                }
                
                sendResponse(exchange, response, 200);
            }
        }
    }
    
    // 库存商品处理器
    static class InventoryProductsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            // 统一处理CORS
            sendCORSHeaders(exchange);
            
            String response;
            String path = exchange.getRequestURI().getPath();
            
            if (exchange.getRequestMethod().equals("GET")) {
                // 获取商品列表
                // 简单的分页处理
                String query = exchange.getRequestURI().getQuery();
                int page = 1;
                int pageSize = 10;
                String keyword = "";
                
                if (query != null) {
                    String[] params = query.split("&");
                    for (String param : params) {
                        String[] keyValue = param.split("=");
                        if (keyValue.length == 2) {
                            if (keyValue[0].equals("page")) {
                                page = Integer.parseInt(keyValue[1]);
                            } else if (keyValue[0].equals("pageSize")) {
                                pageSize = Integer.parseInt(keyValue[1]);
                            } else if (keyValue[0].equals("keyword")) {
                                keyword = keyValue[1];
                            }
                        }
                    }
                }
                
                // 过滤和分页
                List<Map<String, Object>> filteredProducts = new ArrayList<>();
                for (Map<String, Object> product : mockProducts) {
                    if (keyword.isEmpty() || 
                        ((String)product.get("productName")).contains(keyword) ||
                        ((String)product.get("barcode")).contains(keyword) ||
                        ((String)product.get("rfid")).contains(keyword)) {
                        filteredProducts.add(product);
                    }
                }
                
                int startIndex = (page - 1) * pageSize;
                int endIndex = Math.min(startIndex + pageSize, filteredProducts.size());
                List<Map<String, Object>> paginatedProducts = filteredProducts.subList(
                    startIndex < filteredProducts.size() ? startIndex : 0,
                    endIndex
                );
                
                response = "{\"code\": 200, \"message\": \"success\", \"data\": {\"list\": " + 
                           toJsonArray(paginatedProducts) + 
                           ", \"total\": " + filteredProducts.size() + 
                           ", \"page\": " + page + 
                           ", \"pageSize\": " + pageSize + "}}";
                
            } else if (exchange.getRequestMethod().equals("POST")) {
                // 新增商品
                String requestBody = parseRequestBody(exchange.getRequestBody());
                // 简单处理，实际应用中需要解析JSON
                response = "{\"code\": 200, \"message\": \"商品添加成功\", \"data\": {\"id\": \"" + 
                           (mockProducts.size() + 1) + "\"}}";
                
            } else if (exchange.getRequestMethod().equals("OPTIONS")) {
                // 处理预检请求
                exchange.sendResponseHeaders(204, -1);
                return;
            } else {
                response = "{\"code\": 405, \"message\": \"不支持的请求方法\"}";
            }
            
            sendResponse(exchange, response, 200);
        }
    }
    
    // 库存变动记录处理器
    static class StockLogsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            sendCORSHeaders(exchange);
            
            if (exchange.getRequestMethod().equals("GET")) {
                // 模拟库存变动记录
                List<Map<String, Object>> stockLogs = new ArrayList<>();
                for (int i = 0; i < 20; i++) {
                    Map<String, Object> log = new HashMap<>();
                    log.put("id", String.valueOf(i + 1));
                    log.put("productId", String.valueOf(random.nextInt(10) + 1));
                    log.put("productName", mockProducts.get(random.nextInt(mockProducts.size())).get("productName"));
                    log.put("changeType", random.nextBoolean() ? "INBOUND" : "OUTBOUND");
                    log.put("changeQuantity", random.nextInt(20) + 1);
                    log.put("beforeStock", random.nextInt(100) + 20);
                    log.put("afterStock", random.nextInt(100) + 20);
                    log.put("operator", "管理员");
                    log.put("operateTime", LocalDateTime.now().minusDays(random.nextInt(30)).format(formatter));
                    log.put("remark", "自动生成的模拟数据");
                    stockLogs.add(log);
                }
                
                String response = "{\"code\": 200, \"message\": \"success\", \"data\": {\"list\": " + 
                               toJsonArray(stockLogs) + ", \"total\": 20}}";
                sendResponse(exchange, response, 200);
            }
        }
    }
    
    // 库存预警处理器
    static class LowStockHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            sendCORSHeaders(exchange);
            
            if (exchange.getRequestMethod().equals("GET")) {
                // 模拟库存预警商品（库存小于50的商品）
                List<Map<String, Object>> lowStockProducts = new ArrayList<>();
                for (Map<String, Object> product : mockProducts) {
                    if ((Integer)product.get("stockQuantity") < 50) {
                        Map<String, Object> lowStock = new HashMap<>(product);
                        lowStock.put("warningThreshold", 50);
                        lowStockProducts.add(lowStock);
                    }
                }
                
                String response = "{\"code\": 200, \"message\": \"success\", \"data\": {\"list\": " + 
                               toJsonArray(lowStockProducts) + ", \"total\": " + lowStockProducts.size() + "}}";
                sendResponse(exchange, response, 200);
            }
        }
    }
    
    // 商品扫描处理器
    static class ScanHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            sendCORSHeaders(exchange);
            
            if (exchange.getRequestMethod().equals("POST")) {
                String requestBody = parseRequestBody(exchange.getRequestBody());
                // 简单解析请求体中的code
                String code = extractCodeFromRequestBody(requestBody);
                
                // 查找对应的商品
                Map<String, Object> foundProduct = null;
                for (Map<String, Object> product : mockProducts) {
                    if (product.get("barcode").equals(code) || product.get("rfid").equals(code)) {
                        foundProduct = product;
                        break;
                    }
                }
                
                String response;
                if (foundProduct != null) {
                    response = "{\"code\": 200, \"message\": \"success\", \"data\": {" +
                               \"productId\": \"" + foundProduct.get("id") + "\"," +
                               \"productName\": \"" + foundProduct.get("productName") + "\"," +
                               \"barcode\": \"" + foundProduct.get("barcode") + "\"," +
                               \"rfid\": \"" + foundProduct.get("rfid") + "\"," +
                               \"unitPrice\": " + foundProduct.get("unitPrice") + "," +
                               \"stockQuantity\": " + foundProduct.get("stockQuantity") + 
                               "}}";
                } else {
                    response = "{\"code\": 404, \"message\": \"未找到商品\"}";
                }
                
                sendResponse(exchange, response, 200);
            }
        }
        
        private String extractCodeFromRequestBody(String requestBody) {
            // 简单解析JSON格式的请求体
            if (requestBody.contains("\"code\"")) {
                int start = requestBody.indexOf("\"code\":\"") + 8;
                int end = requestBody.indexOf("\"", start);
                if (start > 0 && end > start) {
                    return requestBody.substring(start, end);
                }
            }
            return "";
        }
    }
    
    // 订单处理器
    static class OrderHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            sendCORSHeaders(exchange);
            
            if (exchange.getRequestMethod().equals("POST")) {
                // 创建订单
                String orderNo = "ORD" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
                double totalAmount = 1000 + random.nextDouble() * 9000;
                double discountAmount = 0;
                double actualAmount = totalAmount;
                
                String response = "{\"code\": 200, \"message\": \"订单创建成功\", \"data\": {" +
                               \"orderNo\": \"" + orderNo + "\"," +
                               \"totalAmount\": " + totalAmount + "," +
                               \"discountAmount\": " + discountAmount + "," +
                               \"actualAmount\": " + actualAmount + "," +
                               \"createTime\": \"" + LocalDateTime.now().format(formatter) + "\"" +
                               "}}";
                
                sendResponse(exchange, response, 200);
            } else if (exchange.getRequestMethod().equals("GET")) {
                // 获取订单详情
                String path = exchange.getRequestURI().getPath();
                String orderId = path.substring(path.lastIndexOf("/") + 1);
                
                // 查找订单
                Map<String, Object> foundOrder = null;
                for (Map<String, Object> order : mockOrderHistory) {
                    if (order.get("orderNo").equals(orderId)) {
                        foundOrder = order;
                        break;
                    }
                }
                
                String response;
                if (foundOrder != null) {
                    response = "{\"code\": 200, \"message\": \"success\", \"data\": " + 
                               mapToJson(foundOrder) + "}";
                } else {
                    response = "{\"code\": 404, \"message\": \"订单不存在\"}";
                }
                
                sendResponse(exchange, response, 200);
            }
        }
    }
    
    // 快速结账处理器
    static class QuickCheckoutHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            sendCORSHeaders(exchange);
            
            if (exchange.getRequestMethod().equals("POST")) {
                String orderNo = "ORD" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + "QC";
                double totalAmount = 2000 + random.nextDouble() * 8000;
                
                String response = "{\"code\": 200, \"message\": \"快速结账成功\", \"data\": {" +
                               \"orderNo\": \"" + orderNo + "\"," +
                               \"totalAmount\": " + totalAmount + "," +
                               \"actualAmount\": " + totalAmount + "," +
                               \"createTime\": \"" + LocalDateTime.now().format(formatter) + "\"" +
                               "}}";
                
                sendResponse(exchange, response, 200);
            }
        }
    }
    
    // 优惠券处理器
    static class CouponsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            sendCORSHeaders(exchange);
            
            if (exchange.getRequestMethod().equals("GET")) {
                String response = "{\"code\": 200, \"message\": \"success\", \"data\": " + 
                               toJsonArray(mockCoupons) + "}";
                sendResponse(exchange, response, 200);
            } else if (exchange.getRequestMethod().equals("POST") && 
                      exchange.getRequestURI().getPath().endsWith("/validate")) {
                // 验证优惠券
                String requestBody = parseRequestBody(exchange.getRequestBody());
                // 简单返回有效
                String response = "{\"code\": 200, \"message\": \"优惠券有效\", \"data\": {\"valid\": true}}";
                sendResponse(exchange, response, 200);
            }
        }
    }
    
    // 订单历史处理器
    static class OrderHistoryHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            sendCORSHeaders(exchange);
            
            if (exchange.getRequestMethod().equals("GET")) {
                // 简单的分页处理
                String query = exchange.getRequestURI().getQuery();
                int page = 1;
                int pageSize = 10;
                
                if (query != null) {
                    String[] params = query.split("&");
                    for (String param : params) {
                        String[] keyValue = param.split("=");
                        if (keyValue.length == 2) {
                            if (keyValue[0].equals("page")) {
                                page = Integer.parseInt(keyValue[1]);
                            } else if (keyValue[0].equals("pageSize")) {
                                pageSize = Integer.parseInt(keyValue[1]);
                            }
                        }
                    }
                }
                
                int startIndex = (page - 1) * pageSize;
                int endIndex = Math.min(startIndex + pageSize, mockOrderHistory.size());
                List<Map<String, Object>> paginatedOrders = mockOrderHistory.subList(
                    startIndex < mockOrderHistory.size() ? startIndex : 0,
                    endIndex
                );
                
                String response = "{\"code\": 200, \"message\": \"success\", \"data\": {\"list\": " + 
                               toJsonArray(paginatedOrders) + 
                               ", \"total\": " + mockOrderHistory.size() + "}}";
                sendResponse(exchange, response, 200);
            }
        }
    }
    
    // 今日统计处理器
    static class TodayStatsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            sendCORSHeaders(exchange);
            
            if (exchange.getRequestMethod().equals("GET")) {
                Map<String, Object> stats = new HashMap<>();
                stats.put("totalOrderCount", 23);
                stats.put("totalSalesAmount", 58923.50);
                stats.put("averageOrderAmount", 2561.89);
                stats.put("totalItemCount", 87);
                stats.put("topSellingProduct", "苹果iPhone 15 Pro");
                
                String response = "{\"code\": 200, \"message\": \"success\", \"data\": " + 
                               mapToJson(stats) + "}";
                sendResponse(exchange, response, 200);
            }
        }
    }
    
    // 商品搜索处理器
    static class ProductSearchHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            sendCORSHeaders(exchange);
            
            if (exchange.getRequestMethod().equals("GET")) {
                String query = exchange.getRequestURI().getQuery();
                String keyword = "";
                
                if (query != null) {
                    String[] params = query.split("&");
                    for (String param : params) {
                        String[] keyValue = param.split("=");
                        if (keyValue.length == 2 && keyValue[0].equals("keyword")) {
                            keyword = keyValue[1];
                        }
                    }
                }
                
                // 搜索商品
                List<Map<String, Object>> searchResults = new ArrayList<>();
                for (Map<String, Object> product : mockProducts) {
                    if (keyword.isEmpty() || 
                        ((String)product.get("productName")).contains(keyword) ||
                        ((String)product.get("barcode")).contains(keyword) ||
                        ((String)product.get("rfid")).contains(keyword)) {
                        Map<String, Object> result = new HashMap<>();
                        result.put("productId", product.get("id"));
                        result.put("productName", product.get("productName"));
                        result.put("barcode", product.get("barcode"));
                        result.put("rfid", product.get("rfid"));
                        result.put("unitPrice", product.get("unitPrice"));
                        searchResults.add(result);
                    }
                }
                
                String response = "{\"code\": 200, \"message\": \"success\", \"data\": " + 
                               toJsonArray(searchResults) + "}";
                sendResponse(exchange, response, 200);
            }
        }
    }
    
    // RFID入库记录处理器
    static class InboundRecordsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            sendCORSHeaders(exchange);
            
            if (exchange.getRequestMethod().equals("GET")) {
                // 简单的分页处理
                String query = exchange.getRequestURI().getQuery();
                int page = 1;
                int pageSize = 10;
                
                if (query != null) {
                    String[] params = query.split("&");
                    for (String param : params) {
                        String[] keyValue = param.split("=");
                        if (keyValue.length == 2) {
                            if (keyValue[0].equals("page")) {
                                page = Integer.parseInt(keyValue[1]);
                            } else if (keyValue[0].equals("pageSize")) {
                                pageSize = Integer.parseInt(keyValue[1]);
                            }
                        }
                    }
                }
                
                int startIndex = (page - 1) * pageSize;
                int endIndex = Math.min(startIndex + pageSize, mockInboundRecords.size());
                List<Map<String, Object>> paginatedRecords = mockInboundRecords.subList(
                    startIndex < mockInboundRecords.size() ? startIndex : 0,
                    endIndex
                );
                
                String response = "{\"code\": 200, \"message\": \"success\", \"data\": {\"list\": " + 
                               toJsonArray(paginatedRecords) + 
                               ", \"total\": " + mockInboundRecords.size() + "}}";
                sendResponse(exchange, response, 200);
            } else if (exchange.getRequestMethod().equals("POST")) {
                // 创建入库记录
                String inboundNo = "INB" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
                
                String response = "{\"code\": 200, \"message\": \"入库记录创建成功\", \"data\": {" +
                               \"id\": \"" + (mockInboundRecords.size() + 1) + "\"," +
                               \"inboundNo\": \"" + inboundNo + "\"," +
                               \"createTime\": \"" + LocalDateTime.now().format(formatter) + "\"" +
                               "}}";
                
                sendResponse(exchange, response, 200);
            }
        }
    }
    
    // RFID扫描处理器
    static class RFIDScanHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            sendCORSHeaders(exchange);
            
            if (exchange.getRequestMethod().equals("POST")) {
                // 模拟RFID扫描结果
                Map<String, Object> scanResult = new HashMap<>();
                scanResult.put("rfidCode", "RFID" + System.currentTimeMillis());
                scanResult.put("status", "SUCCESS");
                scanResult.put("productInfo", mockProducts.get(random.nextInt(mockProducts.size())));
                
                String response = "{\"code\": 200, \"message\": \"扫描成功\", \"data\": " + 
                               mapToJson(scanResult) + "}";
                sendResponse(exchange, response, 200);
            }
        }
    }
    
    // 未绑定RFID标签处理器
    static class UnboundTagsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            sendCORSHeaders(exchange);
            
            if (exchange.getRequestMethod().equals("GET")) {
                // 模拟未绑定的RFID标签
                List<Map<String, Object>> unboundTags = new ArrayList<>();
                for (int i = 0; i < 10; i++) {
                    Map<String, Object> tag = new HashMap<>();
                    tag.put("rfidCode", "RFID-UNTAG-" + String.format("%06d", i + 1));
                    tag.put("status", "UNBOUND");
                    tag.put("createTime", LocalDateTime.now().minusDays(random.nextInt(7)).format(formatter));
                    unboundTags.add(tag);
                }
                
                String response = "{\"code\": 200, \"message\": \"success\", \"data\": {\"list\": " + 
                               toJsonArray(unboundTags) + ", \"total\": 10}}";
                sendResponse(exchange, response, 200);
            }
        }
    }
    
    // 入库统计处理器
    static class InboundStatsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            sendCORSHeaders(exchange);
            
            if (exchange.getRequestMethod().equals("GET")) {
                Map<String, Object> stats = new HashMap<>();
                stats.put("totalInboundCount", 15);
                stats.put("totalInboundAmount", 235890.75);
                stats.put("totalInboundQuantity", 428);
                stats.put("topSupplier", "供应商1");
                
                String response = "{\"code\": 200, \"message\": \"success\", \"data\": " + 
                               mapToJson(stats) + "}";
                sendResponse(exchange, response, 200);
            }
        }
    }
    
    // OPTIONS请求处理器（用于CORS）
    static class OptionsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            sendCORSHeaders(exchange);
            exchange.sendResponseHeaders(204, -1);
        }
    }
    
    // 通用CORS头设置
    private static void sendCORSHeaders(HttpExchange exchange) {
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "*");
    }
    
    // 辅助方法：将Map转换为JSON字符串
    private static String mapToJson(Map<String, Object> map) {
        StringBuilder json = new StringBuilder("{");
        boolean first = true;
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            if (!first) {
                json.append(",");
            }
            first = false;
            json.append("\"").append(entry.getKey()).append("\":");
            
            Object value = entry.getValue();
            if (value instanceof String) {
                json.append("\"").append(value).append("\"");
            } else if (value instanceof Number || value instanceof Boolean) {
                json.append(value);
            } else if (value instanceof List) {
                json.append(toJsonArray((List<?>) value));
            } else if (value instanceof Map) {
                json.append(mapToJson((Map<String, Object>) value));
            } else {
                json.append("\"").append(value).append("\"");
            }
        }
        json.append("}");
        return json.toString();
    }
    
    // 辅助方法：将List转换为JSON数组字符串
    private static String toJsonArray(List<?> list) {
        StringBuilder json = new StringBuilder("[");
        boolean first = true;
        for (Object item : list) {
            if (!first) {
                json.append(",");
            }
            first = false;
            
            if (item instanceof Map) {
                json.append(mapToJson((Map<String, Object>) item));
            } else if (item instanceof String) {
                json.append("\"").append(item).append("\"");
            } else if (item instanceof Number || item instanceof Boolean) {
                json.append(item);
            } else {
                json.append("\"").append(item).append("\"");
            }
        }
        json.append("]");
        return json.toString();
    }
}