# Sky Take-Out (苍穹外卖)

一个基于 Spring Boot 2.7.3 的外卖平台后端项目，包含**管理后台 API** 和 **微信小程序 C 端 API**，配套 Vue 管理后台前端（已编译）和 Uni-app 小程序前端源码。

## 技术栈

| 分类 | 技术 | 版本 | 说明 |
|------|------|------|------|
| 语言 | JDK | 1.8+ | - |
| 框架 | Spring Boot | 2.7.3 | 主框架 |
| ORM | MyBatis-Plus | - | 简化单表 CRUD，XML 写复杂 SQL |
| 分页 | PageHelper | 1.3.0 | 插件式分页 |
| 连接池 | Druid | 1.2.1 | 数据库连接池 |
| 数据库 | MySQL | 8.0 | 数据库 |
| 缓存 | Redis | - | 店铺状态/菜品缓存 |
| 鉴权 | JWT (jjwt) | 0.9.1 | 区分 admin/user 两套 Token |
| AOP | AspectJ | 1.9.4 | 自动填充 createTime/updateTime 等字段 |
| 文件存储 | 腾讯云 COS | - | 菜品图片上传 |
| 支付 | 微信支付 V3 | 0.4.8 | Native (扫码) + JSAPI (小程序) |
| Excel | Apache POI | 3.16 | 销售报表导出 |
| API 文档 | Knife4j | 3.0.2 | Swagger 增强 UI |
| JSON | Jackson + FastJSON | 1.2.76 | 统一日期格式处理 |
| 工具 | Lombok / commons-lang | 1.18.20 / 2.6 | - |
| 实时通信 | WebSocket | - | 催单/订单状态推送 |
| 定时任务 | Spring @Scheduling | - | 超时订单取消、自动完成派送 |

## Maven 坐标与模块

```xml
<groupId>com.sky</groupId>
<artifactId>sky-take-out</artifactId>
<version>1.0-SNAPSHOT</version>
<packaging>pom</packaging>
```

### 模块划分

```
sky-take-out/                      # 父工程 (pom)
├── sky-common/                    # 公共模块 (被 sky-server / sky-pojo 依赖)
│   └── src/main/java/com/sky/
│       ├── constant/              # 常量
│       │   ├── AutoFillConstant       # 自动填充字段名
│       │   ├── JwtClaimsConstant      # JWT Claims Key (empId/userId)
│       │   ├── MessageConstant        # 错误/提示消息
│       │   ├── PasswordConstant       # 默认密码 123456
│       │   └── StatusConstant         # 启用/禁用/售卖状态
│       ├── context/               # ThreadLocal 持有者
│       │   └── BaseContext            # 当前登录员工/用户 ID
│       ├── enumeration/           # 枚举
│       │   └── OperationType          # INSERT / UPDATE
│       ├── exception/             # 自定义异常
│       │   ├── BaseException          # 基础异常
│       │   ├── LoginFailedException   # 登录失败
│       │   ├── AccountNotFoundException / AccountLockedException / PasswordErrorException
│       │   ├── UserNotLoginException
│       │   ├── DeletionNotAllowedException
│       │   ├── OrderBusinessException / ShoppingCartBusinessException
│       │   ├── AddressBookBusinessException
│       │   ├── PasswordEditFailedException
│       │   └── SetmealEnableFailedException
│       ├── json/                  # JSON 配置
│       │   └── JacksonObjectMapper    # 统一日期格式 yyyy-MM-dd HH:mm:ss
│       ├── properties/            # @ConfigurationProperties
│       │   ├── JwtProperties          # admin/user 两套密钥与过期时间
│       │   ├── WeChatProperties       # appid + secret
│       │   └── TencentcosOssProperties # region / secretId / secretKey / bucket
│       ├── result/                # 统一返回
│       │   ├── Result<T>              # {code, msg, data}
│       │   └── PageResult<T>           # {total, records}
│       └── utils/                 # 工具类
│           ├── JwtUtil                # JWT 生成/解析
│           ├── HttpClientUtil         # HTTP GET/POST
│           ├── TencentCosUtil         # COS 文件上传
│           └── WeChatPayUtil          # 微信支付下单/退款
│
├── sky-pojo/                      # POJO 模块 (被 sky-server 依赖)
│   └── src/main/java/com/sky/
│       ├── entity/                # 数据库实体 (11 个)
│       │   ├── Employee               # 员工
│       │   ├── User                   # C 端用户
│       │   ├── Category               # 分类 (菜品/套餐)
│       │   ├── Dish + DishFlavor      # 菜品 + 口味
│       │   ├── Setmeal + SetmealDish  # 套餐 + 套餐菜品关联
│       │   ├── Orders + OrderDetail   # 订单 + 订单明细
│       │   ├── ShoppingCart           # 购物车
│       │   └── AddressBook            # 地址簿
│       ├── dto/                   # 请求参数 DTO
│       │   ├── EmployeeDTO / EmployeeLoginDTO / EmployeePageQueryDTO / PasswordEditDTO
│       │   ├── UserLoginDTO
│       │   ├── CategoryDTO / CategoryPageQueryDTO
│       │   ├── DishDTO / DishPageQueryDTO
│       │   ├── SetmealDTO / SetmealPageQueryDTO
│       │   ├── OrdersDTO / OrdersSubmitDTO / OrdersPaymentDTO / OrdersCancelDTO
│       │   │   ├── OrdersConfirmDTO / OrdersRejectionDTO / OrdersPageQueryDTO
│       │   ├── ShoppingCartDTO
│       │   ├── DataOverViewQueryDTO
│       │   └── GoodsSalesDTO
│       └── vo/                    # 响应 VO
│           ├── EmployeeLoginVO / UserLoginVO
│           ├── DishVO / DishItemVO / DishOverViewVO
│           ├── SetmealVO / SetmealOverViewVO
│           ├── OrderVO / OrderSubmitVO / OrderPaymentVO / OrderStatisticsVO
│           │   ├── OrderReportVO / OrderOverViewVO
│           ├── BusinessDataVO
│           ├── TurnoverReportVO / UserReportVO / SalesTop10ReportVO
│           └── (更多...)
│
└── sky-server/                    # 启动模块 (Spring Boot Application)
    ├── src/main/java/com/sky/
    │   ├── SkyApplication.java          # @SpringBootApplication + @EnableScheduling + @EnableCaching
    │   ├── annotation/
    │   │   └── AutoFill.java                 # 自动填充注解
    │   ├── aspect/
    │   │   └── AutoFillAspect.java           # 拦截 Mapper 的 INSERT/UPDATE 方法自动填充
    │   ├── config/
    │   │   ├── WebMvcConfiguration.java       # 注册拦截器 + 资源处理器
    │   │   ├── RedisConfiguration.java        # RedisTemplate 序列化配置
    │   │   ├── WebSocketConfiguration.java    # WebSocket 端点注册
    │   │   └── CosConfiguration.java          # 腾讯云 COS Bean
    │   ├── controller/
    │   │   ├── admin/                        # ========= 管理后台接口 =========
    │   │   │   ├── EmployeeController         # 员工登录/登出/CRUD
    │   │   │   ├── CategoryController         # 分类 CRUD
    │   │   │   ├── DishController             # 菜品 CRUD + 启停售
    │   │   │   ├── SetmealController          # 套餐 CRUD + 启停售
    │   │   │   ├── OrderController            # 订单搜索/确认/拒单/派送/完成
    │   │   │   ├── ShopController             # 店铺营业状态
    │   │   │   ├── CommonController           # 文件上传 (COS)
    │   │   │   ├── WorkSpaceController        # 今日数据概览
    │   │   │   └── ReportController           # 营业额/订单/用户/Top10 报表 + Excel 导出
    │   │   └── user/                         # ========= C 端接口 =========
    │   │       ├── UserController             # 微信登录 (code2session)
    │   │       ├── AddressBookController      # 地址簿 CRUD + 设默认
    │   │       ├── CategoryController         # 分类列表
    │   │       ├── DishController             # 菜品列表 + 按分类
    │   │       ├── SetmealController          # 套餐列表 + 按分类
    │   │       ├── ShoppingCartController     # 购物车增删改查清空
    │   │       ├── OrderController            # 下单/支付/历史订单/取消/再来一单
    │   │       └── ShopController             # 查询营业状态
    │   ├── handler/
    │   │   └── GlobalExceptionHandler.java   # 全局异常处理
    │   ├── interceptor/
    │   │   ├── JwtTokenAdminInterceptor.java    # 管理端拦截 /admin/**
    │   │   └── JwtTokenUserInterceptor.java     # 用户端拦截 /user/**
    │   ├── mapper/                # MyBatis Mapper 接口
    │   ├── service/ + service/impl/
    │   │   ├── EmployeeService           # 员工管理
    │   │   ├── CategoryService           # 分类管理
    │   │   ├── DishService               # 菜品管理 (含口味)
    │   │   ├── SetmealService            # 套餐管理
    │   │   ├── UserService               # 用户/微信登录
    │   │   ├── AddressBookService        # 地址簿
    │   │   ├── ShoppingCartService       # 购物车
    │   │   ├── OrderService              # 下单/支付/订单流程
    │   │   ├── WorkspaceService          # 工作台统计
    │   │   └── ReportService             # 报表生成 + POI 导出
    │   ├── task/
    │   │   └── OrderTask.java                # 定时任务
    │   │       ├── processTimeoutOrder()     # 扫描超时未支付订单取消
    │   │       └── processDeliveryOrder()    # 扫描派送中订单自动完成
    │   └── websocket/
    │       └── WebSocketServer.java          # 催单/通知推送
    ├── src/main/resources/
    │   ├── application.yml                 # 主配置 (端口 8080)
    │   ├── application-dev.yml             # 开发环境配置
    │   ├── mapper/*.xml                    # MyBatis XML
    │   ├── db/sky.sql                      # 数据库建表 + 初始数据
    │   └── template/运营数据报表模板.xlsx    # POI 报表导出模板
    └── src/test/java/
        └── POITest.java                    # POI 导出功能测试
```

## 项目结构（外层）

```
sky-take-out/
├── sky-common/          # 公共模块 (常量/异常/工具/结果封装)
├── sky-pojo/            # POJO 模块 (Entity/DTO/VO)
├── sky-server/          # 启动模块（后端核心 + SQL 脚本/报表模板）
├── Nginx/nginx-1.20.2/  # Nginx + 预编译管理后台前端 (html/sky) + 反向代理配置
├── mp-weixin/           # 微信小程序前端源码（Uni-app）
├── pom.xml              # 父工程 POM
├── README.md            # 中文说明
└── README.en.md         # English README
```

## 核心功能

### 管理后台 (`/admin/**`)

| 模块 | 功能 |
|------|------|
| 员工 | 登录/登出 (JWT)、分页查询、新增、启用/禁用、修改密码 |
| 分类 | 菜品/套餐分类 CRUD、启用/禁用（存在关联菜品/套餐时禁止删除） |
| 菜品 | CRUD 含多口味、图片上传 (腾讯云 COS)、起售/停售、缓存刷新 |
| 套餐 | CRUD 含菜品关联、起售/停售、缓存刷新 |
| 订单 | 按号/手机号查询、确认接单、拒单、派送、完成、取消 |
| 店铺 | 营业状态设置与查询（Redis 缓存） |
| 工作台 | 今日营业额/订单量/新增用户/有效订单数 |
| 报表 | 营业额统计、用户统计、订单统计、销售 Top10、Excel 导出 (POI) |

### C 端用户 (`/user/**`)

| 模块 | 功能 |
|------|------|
| 用户 | 微信 code2session 静默登录 |
| 地址簿 | CRUD、设置默认地址 |
| 浏览 | 按分类查菜品/套餐、查看详情 |
| 购物车 | 添加/减少/删除/清空（Redis 存储） |
| 下单 | 提交订单 → 微信支付 (JSAPI) → 订单状态流转 |
| 订单 | 历史订单、取消订单、再来一单 |
| 催单 | WebSocket 实时推送给后台 |

## 订单状态流转

```
[待付款] ──支付──▶ [待接单] ──接单──▶ [派送中] ──完成──▶ [已完成]
   │                                                         ▲
   └────────── 超时未支付 ──▶ [已取消]                          │
                                                             │
                 拒单 ──▶ [已取消] ──退款 ◀───────────────────┘
```

- **超时取消**：`OrderTask.processTimeoutOrder()` 定时扫描超时未支付订单自动取消
- **自动完成**：`OrderTask.processDeliveryOrder()` 定时扫描派送中过久的订单自动完成

## 快速开始

### 环境要求

- **JDK** 1.8
- **Maven** 3.6+
- **MySQL** 8.0
- **Redis** 5.0+
- **Nginx** 1.20.2（可选，用于托管管理后台前端并反向代理，已随仓库提供）
- **微信小程序 AppID** (用于用户登录 + JSAPI 支付)
- **微信商户号** (用于 Native/JSAPI 支付)
- **腾讯云 COS** (SecretId / SecretKey / BucketName / Region)

### 1. 初始化数据库

```bash
# 进入 MySQL
mysql -uroot -p

# 执行脚本
source sky-server/src/main/resources/db/sky.sql;
```

脚本会创建 `sky_take_out` 数据库，建表并插入初始数据（含管理员账号）。

### 2. 配置 `application-dev.yml`

默认配置如下，请根据自己的环境修改：

```yaml
sky:
  datasource:
    driver-class-name: com.mysql.cj.jdbc.Driver
    host: localhost
    port: 3306
    database: sky_take_out
    username: root
    password: 123456       # ← 改成你的 MySQL 密码
  redis:
    host: localhost
    port: 6379
  tencentcos:
    region: ap-shanghai
    secret-id: AKIDxxxxxxxxxxxx        # ← 改成你的
    secret-key: xxxxxxxxxxxxxxxx       # ← 改成你的
    bucket-name: your-bucket-name      # ← 改成你的
  wechat:
    appid: xxxxxxxxxxxxxxxx          # ← 改成你的
    secret: xxxxxxxxxxxxxxxx           # ← 改成你的
```

> ⚠️ **请不要将真实密钥提交到公开仓库**。建议将 `application-dev.yml` 加入 `.gitignore` 或使用环境变量占位。

### 3. 运行后端

直接运行主类：

```
sky-server/src/main/java/com/sky/SkyApplication.java
```

启动后访问：

- API 根路径：http://localhost:8080
- Knife4j 文档：http://localhost:8080/doc.html

### 4. 默认管理员账号

```
用户名: admin
密码:   123456
```

### 5. 运行管理后台前端（Nginx）

管理后台前端已经预编译，与 Nginx 一起放在项目根目录的 `Nginx/nginx-1.20.2/`（页面文件在 `html/sky/`），不再放在 `sky-server` 的 resources 下。

```bash
# Windows
cd Nginx\nginx-1.20.2
start nginx

# 停止 / 重载
nginx -s stop
nginx -s reload

# 浏览器访问
http://localhost/
```

Nginx 默认监听 `80` 端口并做反向代理（见 `Nginx/nginx-1.20.2/conf/nginx.conf`）：

| 路径 | 代理目标 | 说明 |
|------|----------|------|
| `/` | `html/sky` | 管理后台静态页面 |
| `/api/` | `http://localhost:8080/admin/` | 管理端接口 |
| `/user/` | `http://localhost:8080/user/` | C 端接口 |
| `/ws/` | `http://localhost:8080/ws/` | WebSocket（已配置 Upgrade） |

> 启动 Nginx 前请先确保后端 8080 端口已运行；如果源码有修改，需要用 Vue CLI 重新 build 并替换 `html/sky/` 下的文件。

### 6. 运行微信小程序

使用 **HBuilderX** 打开 `mp-weixin/` 目录：

1. 配置 `manifest.json` 中的微信小程序 AppID
2. 运行 → 运行到小程序模拟器 → 微信开发者工具
3. 在微信开发者工具中编译预览

## API 路由前缀

| 客户端 | 前缀 | 鉴权方式 | 放行接口 |
|--------|------|----------|----------|
| 管理后台 | `/admin/**` | JWT (`token`) | `/admin/employee/login` |
| C 端小程序 | `/user/**` | JWT (`authentication`) | `/user/user/login`、浏览类接口 |

## 数据库主要表

| 表名 | 说明 |
|------|------|
| `employee` | 后台员工 |
| `user` | C 端用户 |
| `category` | 分类 (菜品/套餐) |
| `dish` + `dish_flavor` | 菜品 + 口味 |
| `setmeal` + `setmeal_dish` | 套餐 + 菜品关联 |
| `orders` + `order_detail` | 订单 + 订单明细 |
| `shopping_cart` | 购物车 |
| `address_book` | 地址簿 |

## License

仅供学习交流使用。