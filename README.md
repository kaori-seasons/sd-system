# SD System - 销售与分销管理系统

## 项目简介

SD System 是一个完整的企业级销售与分销管理系统，采用前后端分离架构，提供客户管理、产品管理、询价管理、报价管理、订单管理、库存管理等核心功能。

## 技术栈

### 后端技术
- **Java 8** - 编程语言
- **Spring Boot 2.7.0** - 应用框架
- **MyBatis** - ORM框架
- **MySQL 8.0** - 数据库
- **Redis** - 缓存
- **Maven** - 构建工具

### 前端技术
- **Vue 2.6.14** - 前端框架
- **Element UI** - UI组件库
- **Vue Router** - 路由管理
- **Vuex** - 状态管理
- **Axios** - HTTP客户端
- **Webpack** - 构建工具

## 功能特性

### 核心业务模块
- **客户管理** - 客户信息维护、联系人管理
- **产品管理** - 产品信息维护、价格管理
- **询价管理** - 客户询价处理、询价转报价
- **报价管理** - 报价单创建、审批流程、报价转订单
- **订单管理** - 订单创建、状态跟踪、订单明细
- **发货管理** - 发货单创建、物流跟踪、发货状态管理
- **库存管理** - 库存查询、库存预警、库存增删改查

### 系统功能
- **权限控制** - 基于角色的权限验证
- **审计日志** - 完整的操作审计追踪
- **数据验证** - 自定义验证注解
- **报表统计** - 销售报表、客户统计、产品分析
- **仪表板** - 实时数据展示

## 项目结构

```
sd-system/
├── src/main/java/com/sd/
│   ├── common/           # 公共组件
│   │   ├── audit/       # 审计日志
│   │   ├── security/    # 权限控制
│   │   └── validation/  # 数据验证
│   ├── controller/      # 控制器层
│   ├── entity/          # 实体类
│   ├── mapper/          # 数据访问层
│   └── service/         # 业务逻辑层
├── src/main/resources/
│   ├── mapper/          # MyBatis映射文件
│   └── application.yml  # 配置文件
├── frontend/            # 前端项目
│   ├── src/
│   │   ├── components/  # 组件
│   │   ├── views/       # 页面
│   │   ├── router/      # 路由
│   │   └── store/       # 状态管理
│   └── package.json
└── database/            # 数据库脚本
```

## 快速开始

### 环境要求
- JDK 8+
- Maven 3.6+
- MySQL 8.0+
- Node.js 14+

### 后端启动
1. 创建数据库并导入脚本
```bash
mysql -u root -p < database/schema.sql
```

2. 修改数据库配置
```yaml
# src/main/resources/application.yml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/sd_system?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
    username: your_username
    password: your_password
```

3. 启动应用
```bash
mvn spring-boot:run
```

### 前端启动
1. 安装依赖
```bash
cd frontend
npm install
```

2. 启动开发服务器
```bash
npm run serve
```

3. 访问应用
```
http://localhost:8080
```

## API文档

### 客户管理
- `GET /api/customers` - 获取客户列表
- `POST /api/customers` - 创建客户
- `PUT /api/customers/{id}` - 更新客户
- `DELETE /api/customers/{id}` - 删除客户

### 产品管理
- `GET /api/products` - 获取产品列表
- `POST /api/products` - 创建产品
- `PUT /api/products/{id}` - 更新产品
- `DELETE /api/products/{id}` - 删除产品

### 询价管理
- `GET /api/inquiries` - 获取询价列表
- `POST /api/inquiries` - 创建询价
- `PUT /api/inquiries/{id}` - 更新询价
- `POST /api/inquiries/{id}/convert` - 询价转报价

### 报价管理
- `GET /api/quotations` - 获取报价列表
- `POST /api/quotations` - 创建报价
- `PUT /api/quotations/{id}` - 更新报价
- `POST /api/quotations/{id}/approve` - 审批报价
- `POST /api/quotations/{id}/reject` - 拒绝报价
- `POST /api/quotations/{id}/convert` - 报价转订单

### 订单管理
- `GET /api/orders` - 获取订单列表
- `POST /api/orders` - 创建订单
- `PUT /api/orders/{id}` - 更新订单
- `DELETE /api/orders/{id}` - 删除订单
- `PUT /api/orders/{id}/status` - 更新订单状态
- `POST /api/orders/{id}/confirm` - 确认订单
- `POST /api/orders/{id}/start-production` - 开始生产
- `POST /api/orders/{id}/complete` - 完成订单

### 发货管理
- `GET /api/deliveries` - 获取发货单列表
- `POST /api/deliveries` - 创建发货单
- `PUT /api/deliveries/{id}` - 更新发货单
- `DELETE /api/deliveries/{id}` - 删除发货单
- `PUT /api/deliveries/{id}/status` - 更新发货单状态
- `POST /api/deliveries/{id}/ship` - 发货操作
- `POST /api/deliveries/{id}/complete` - 完成发货
- `POST /api/deliveries/from-order/{orderId}` - 根据订单创建发货单

### 报表统计
- `GET /api/reports/customer` - 客户统计
- `GET /api/reports/product` - 产品统计
- `GET /api/reports/sales` - 销售统计
- `GET /api/reports/revenue` - 收入统计
- `GET /api/reports/dashboard` - 仪表板数据

### 审计日志
- `GET /api/audit-logs` - 获取审计日志
- `GET /api/audit-logs/target/{type}/{id}` - 获取目标审计日志

## 业务流程

### 标准销售流程
1. **客户询价** → 客户提交产品询价
2. **创建报价** → 销售员根据询价创建报价单
3. **报价审批** → 经理审批报价单
4. **客户确认** → 客户确认报价，转为订单
5. **订单执行** → 生产、发货、完成
6. **发货管理** → 创建发货单、物流跟踪
7. **开票收款** → 开具发票、客户付款

### 状态流转
- **询价状态**: 待处理 → 已报价 → 已关闭
- **报价状态**: 草稿 → 待审批 → 已批准/已拒绝 → 已接受
- **订单状态**: 已确认 → 生产中 → 已发货 → 已完成
- **发货状态**: 已创建 → 已发货 → 已签收
- **发票状态**: 已开票 → 已发送 → 已确认
- **付款状态**: 已付款 → 已确认

## 权限控制

系统采用基于注解的权限控制机制：

```java
@RequiresPermission("customer:create")
public void createCustomer(Customer customer) {
    // 业务逻辑
}
```

## 审计日志

系统自动记录所有重要操作：

- 数据创建、更新、删除
- 业务审批、拒绝操作
- 状态变更操作
- 用户登录、登出

## 数据验证

使用自定义验证注解：

```java
@ValidStatus(values = {1, 2, 3})
private Integer status;
```

## 部署说明

### 生产环境部署
1. 打包应用
```bash
mvn clean package
```

2. 部署到服务器
```bash
java -jar target/sd-system-1.0.0.jar
```

3. 配置Nginx反向代理
```nginx
server {
    listen 80;
    server_name your-domain.com;
    
    location /api {
        proxy_pass http://localhost:8080;
    }
    
    location / {
        root /path/to/frontend/dist;
        try_files $uri $uri/ /index.html;
    }
}
```

## 开发指南

### 添加新模块
1. 创建实体类
2. 创建Mapper接口和XML
3. 创建Service接口和实现
4. 创建Controller
5. 添加前端页面和路由

### 代码规范
- 遵循阿里巴巴Java开发手册
- 使用统一的命名规范
- 添加完整的注释
- 编写单元测试

## 贡献指南

1. Fork 项目
2. 创建功能分支
3. 提交代码
4. 创建 Pull Request

## 更新日志

### 2025-08-04
- **修复删除功能问题**
  - 添加了库存删除接口 (`DELETE /api/inventory/{id}`)
  - 修复了订单删除时的外键约束问题，现在会先删除相关的发货单和发货单明细
  - 修复了发货单删除功能
  - 修复了前端删除操作的确认对话框问题
  - 优化了删除操作的状态检查逻辑，允许删除更多状态的记录

- **修复新增功能空白页面问题**
  - 创建了库存表单组件 (`InventoryForm.vue`)，支持新增和编辑库存记录
  - 创建了询价表单组件 (`InquiryForm.vue`)，支持新增和编辑询价记录
  - 添加了相应的路由配置：`/inventory/create`、`/inventory/edit/:id`、`/inquiries/create`、`/inquiries/edit/:id`
  - 修复了询价表单中客户联系人接口路径问题

- **修复前端交互问题**
  - 修复了所有页面的对话框关闭问题
  - 修复了下拉框数据加载问题
  - 修复了订单状态更新功能（确认、开始生产、完成）
  - 修复了发货单状态更新功能（发货、完成）

- **API接口完善**
  - 添加了订单状态更新接口
  - 添加了发货单状态更新接口
  - 完善了库存管理相关接口

## 许可证

MIT License

## 联系方式

- 项目维护者: [Your Name]
- 邮箱: [your.email@example.com]
- 项目地址: [GitHub Repository URL]