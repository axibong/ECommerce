# 电商造数平台后端

电商造数平台是一个用于生成电商业务测试数据的工具，支持通过图形化界面快速生成用户、商品、订单等核心业务数据。

## 项目简介

- 本项目主要用于测试开发与自动化测试学习：
  - **测试开发学习**：通过构建电商数据生成器，掌握数据建模、接口设计及前后端交互。
  - **自动化测试实践**：
    - **UI自动化测试**：结合 Playwright 框架进行前端功能测试，验证生成数据的完整性与正确性。
    - **后端/API 自动化测试**：使用 pytest 框架进行接口和业务逻辑的自动化测试。
  - **综合能力提升**：学习前后端协作、测试数据管理、UI 与接口自动化测试流程。

## 技术栈

- **后端框架**: Spring Boot 3.2.0
- **ORM框架**: MyBatis-Plus 3.5.5
- **数据库**: MySQL 9.4.0
- **数据生成**: Java Faker 1.0.2+ Hutool 5.8.23
- **构建工具**: Maven
- **JDK版本**: 17

## 数据库表结构（参考电商业务模拟）

项目包含以下8张核心业务表：

1. **users** - 用户表
2. **categories** - 商品分类表
3. **products** - 商品表
4. **addresses** - 收货地址表
5. **cart** - 购物车表
6. **orders** - 订单表
7. **order_items** - 订单详情表
8. **payments** - 支付记录表

## 开始

### 1. 环境要求

- JDK 17+
- Maven 3.6+

### 2. 数据库配置

1. 创建数据库并执行SQL脚本。
2. 修改 `application.yml` 中的数据库连接信息：
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/ecommerce_data_generator?...
    username: root
    password: ...  # 修改为你的数据库密码
```

### 3. 运行项目

配置maven仓库之后直接idea启动运行

启动成功后，访问：http://localhost:8080

## 项目结构

```
ECommerceBE/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/ecommerce/datagenerator/
│   │   │       ├── config/          # 配置类
│   │   │       ├── controller/      # 控制器
│   │   │       ├── dto/             # 数据传输对象
│   │   │       ├── entity/          # 实体类
│   │   │       ├── mapper/          # Mapper接口
│   │   │       ├── service/         # 服务层
│   │   │       └── util/            # 工具类
│   │   └── resources/
│   │       ├── db/                  # 数据库脚本
│   │       └── application.yml      # 配置文件
│   └── test/                        # 测试代码
├── pom.xml                          # Maven配置
└── README.md                        # 项目说明
```

## 注意事项

1. 生成数据时，某些表之间存在依赖关系：
   - `products` 依赖 `categories`
   - `addresses` 依赖 `users`
   - `cart` 依赖 `users` 和 `products`
   - `orders` 依赖 `users` 和 `addresses`
   - `order_items` 依赖 `orders` 和 `products`
   - `payments` 依赖 `orders`

2. 建议使用批量生成接口，它会按照正确的顺序生成数据。

3. 如果字段配置为空，将使用默认的随机生成规则。
