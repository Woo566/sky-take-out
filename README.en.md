# Sky Take-Out

A food delivery platform backend project built on Spring Boot 2.7.3, providing **Admin APIs** and **WeChat Mini Program C-side APIs**, along with a pre-compiled Vue admin frontend and Uni-app Mini Program source code.

## Tech Stack

| Category | Technology | Version | Notes |
|----------|------------|---------|-------|
| Language | JDK | 1.8+ | - |
| Framework | Spring Boot | 2.7.3 | Core framework |
| ORM | MyBatis-Plus | - | Simplifies single-table CRUD; XML for complex SQL |
| Pagination | PageHelper | 1.3.0 | Plugin-based pagination |
| Connection Pool | Druid | 1.2.1 | Database connection pool |
| Database | MySQL | 8.0 | Primary database |
| Cache | Redis | - | Shop status / dish caching |
| Auth | JWT (jjwt) | 0.9.1 | Separate admin/user token schemes |
| AOP | AspectJ | 1.9.4 | Auto-fills `createTime` / `updateTime` etc. |
| File Storage | Tencent Cloud COS | - | Dish image uploads |
| Payment | WeChat Pay V3 | 0.4.8 | Native (QR) + JSAPI (Mini Program) |
| Excel | Apache POI | 3.16 | Sales report export |
| API Docs | Knife4j | 3.0.2 | Enhanced Swagger UI |
| JSON | Jackson + FastJSON | 1.2.76 | Unified date formatting |
| Utilities | Lombok / commons-lang | 1.18.20 / 2.6 | - |
| Realtime | WebSocket | - | Order reminder / status push |
| Scheduling | Spring @Scheduling | - | Auto-cancel timeout orders, auto-complete delivery |

## Maven Coordinates & Modules

```xml
<groupId>com.sky</groupId>
<artifactId>sky-take-out</artifactId>
<version>1.0-SNAPSHOT</version>
<packaging>pom</packaging>
```

### Module Layout

```
sky-take-out/                      # Parent POM
├── sky-common/                    # Shared module (depended on by sky-server / sky-pojo)
│   └── src/main/java/com/sky/
│       ├── constant/              # Constants
│       │   ├── AutoFillConstant       # Auto-fill field names
│       │   ├── JwtClaimsConstant      # JWT claim keys (empId / userId)
│       │   ├── MessageConstant        # Error / info messages
│       │   ├── PasswordConstant       # Default password 123456
│       │   └── StatusConstant         # Enable / disable / on-sale status
│       ├── context/               # ThreadLocal holder
│       │   └── BaseContext            # Current login employee / user ID
│       ├── enumeration/           # Enums
│       │   └── OperationType          # INSERT / UPDATE
│       ├── exception/             # Custom exceptions
│       │   ├── BaseException
│       │   ├── LoginFailedException
│       │   ├── AccountNotFoundException / AccountLockedException / PasswordErrorException
│       │   ├── UserNotLoginException
│       │   ├── DeletionNotAllowedException
│       │   ├── OrderBusinessException / ShoppingCartBusinessException
│       │   ├── AddressBookBusinessException
│       │   ├── PasswordEditFailedException
│       │   └── SetmealEnableFailedException
│       ├── json/                  # JSON config
│       │   └── JacksonObjectMapper    # Unified date format yyyy-MM-dd HH:mm:ss
│       ├── properties/            # @ConfigurationProperties
│       │   ├── JwtProperties          # Admin/user secret keys & TTL
│       │   ├── WeChatProperties       # AppID + secret
│       │   └── TencentcosOssProperties # region / secretId / secretKey / bucket
│       ├── result/                # Unified response
│       │   ├── Result<T>              # {code, msg, data}
│       │   └── PageResult<T>           # {total, records}
│       └── utils/                 # Utilities
│           ├── JwtUtil                # JWT generation / parsing
│           ├── HttpClientUtil         # HTTP GET/POST
│           ├── TencentCosUtil          # COS upload
│           └── WeChatPayUtil          # WeChat Pay order / refund
│
├── sky-pojo/                      # POJO module (depended on by sky-server)
│   └── src/main/java/com/sky/
│       ├── entity/                # Database entities (11)
│       │   ├── Employee
│       │   ├── User
│       │   ├── Category
│       │   ├── Dish + DishFlavor
│       │   ├── Setmeal + SetmealDish
│       │   ├── Orders + OrderDetail
│       │   ├── ShoppingCart
│       │   └── AddressBook
│       ├── dto/                   # Request DTOs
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
│       └── vo/                    # Response VOs
│           ├── EmployeeLoginVO / UserLoginVO
│           ├── DishVO / DishItemVO / DishOverViewVO
│           ├── SetmealVO / SetmealOverViewVO
│           ├── OrderVO / OrderSubmitVO / OrderPaymentVO / OrderStatisticsVO
│           │   ├── OrderReportVO / OrderOverViewVO
│           ├── BusinessDataVO
│           ├── TurnoverReportVO / UserReportVO / SalesTop10ReportVO
│           └── ...
│
└── sky-server/                    # Boot module (Spring Boot Application)
    ├── src/main/java/com/sky/
    │   ├── SkyApplication.java          # @SpringBootApplication + @EnableScheduling + @EnableCaching
    │   ├── annotation/
    │   │   └── AutoFill.java                 # Auto-fill annotation
    │   ├── aspect/
    │   │   └── AutoFillAspect.java           # Intercepts Mapper INSERT/UPDATE to auto-fill fields
    │   ├── config/
    │   │   ├── WebMvcConfiguration.java       # Registers interceptors + resource handlers
    │   │   ├── RedisConfiguration.java        # RedisTemplate serialization
    │   │   ├── WebSocketConfiguration.java    # WebSocket endpoint registration
    │   │   └── CosConfiguration.java          # Tencent Cloud COS Bean
    │   ├── controller/
    │   │   ├── admin/                        # ========= Admin APIs =========
    │   │   │   ├── EmployeeController         # Employee login/logout/CRUD
    │   │   │   ├── CategoryController         # Category CRUD
    │   │   │   ├── DishController             # Dish CRUD + on/off sale
    │   │   │   ├── SetmealController          # Setmeal CRUD + on/off sale
    │   │   │   ├── OrderController            # Search/confirm/reject/deliver/complete
    │   │   │   ├── ShopController             # Shop open/close status
    │   │   │   ├── CommonController           # File upload (COS)
    │   │   │   ├── WorkSpaceController        # Today's data overview
    │   │   │   └── ReportController           # Turnover/order/user/Top10 reports + Excel export
    │   │   └── user/                         # ========= C-side APIs =========
    │   │       ├── UserController             # WeChat login (code2session)
    │   │       ├── AddressBookController      # Address book CRUD + set default
    │   │       ├── CategoryController         # Category list
    │   │       ├── DishController             # Dish list + by category
    │   │       ├── SetmealController          # Setmeal list + by category
    │   │       ├── ShoppingCartController     # Cart add/reduce/delete/clear
    │   │       ├── OrderController            # Place/pay/list/cancel/reorder
    │   │       └── ShopController             # Query open/close status
    │   ├── handler/
    │   │   └── GlobalExceptionHandler.java   # Global exception handler
    │   ├── interceptor/
    │   │   ├── JwtTokenAdminInterceptor.java    # Intercepts /admin/**
    │   │   └── JwtTokenUserInterceptor.java     # Intercepts /user/**
    │   ├── mapper/                # MyBatis Mapper interfaces
    │   ├── service/ + service/impl/
    │   │   ├── EmployeeService
    │   │   ├── CategoryService
    │   │   ├── DishService               # Dish management (incl. flavors)
    │   │   ├── SetmealService
    │   │   ├── UserService               # User / WeChat login
    │   │   ├── AddressBookService
    │   │   ├── ShoppingCartService
    │   │   ├── OrderService              # Placement / payment / workflow
    │   │   ├── WorkspaceService          # Dashboard stats
    │   │   └── ReportService             # Report generation + POI export
    │   ├── task/
    │   │   └── OrderTask.java                # Scheduled tasks
    │   │       ├── processTimeoutOrder()     # Scan & cancel unpaid timeout orders
    │   │       └── processDeliveryOrder()    # Scan & auto-complete delivered orders
    │   └── websocket/
    │       └── WebSocketServer.java          # Reminder / notification push
    ├── src/main/resources/
    │   ├── application.yml                 # Main config (port 8080)
    │   ├── application-dev.yml             # Dev profile config
    │   ├── mapper/*.xml                    # MyBatis XML
    │   ├── db/sky.sql                      # Database schema + seed data
    │   └── template/运营数据报表模板.xlsx    # POI report export template
    └── src/test/java/
        └── POITest.java                    # POI export test
```

## Top-Level Layout

```
sky-take-out/
├── sky-common/          # Shared module (constants / exceptions / utils / result wrapper)
├── sky-pojo/            # POJO module (Entity / DTO / VO)
├── sky-server/          # Boot module (backend core + SQL scripts / report template)
├── Nginx/nginx-1.20.2/  # Nginx + pre-compiled admin frontend (html/sky) + reverse proxy config
├── mp-weixin/           # WeChat Mini Program frontend (Uni-app)
├── pom.xml              # Parent POM
├── README.md            # Chinese README
└── README.en.md         # English README
```

## Core Features

### Admin (`/admin/**`)

| Module | Features |
|--------|----------|
| Employee | Login / logout (JWT), paginated query, add, enable/disable, change password |
| Category | Dish / setmeal category CRUD, enable/disable (deletion blocked when linked to dishes/setmeals) |
| Dish | CRUD with multiple flavors, image upload (Tencent COS), on/off sale, cache refresh |
| Setmeal | CRUD with dish association, on/off sale, cache refresh |
| Order | Search by number / phone, accept, reject, deliver, complete, cancel |
| Shop | Open/close status set & query (Redis cache) |
| Workspace | Today's turnover / orders / new users / valid orders |
| Report | Turnover, user, order stats, sales Top 10, Excel export (POI) |

### C-side User (`/user/**`)

| Module | Features |
|--------|----------|
| User | WeChat code2session silent login |
| Address Book | CRUD, set default address |
| Browse | Query dishes / setmeals by category, view details |
| Cart | Add / reduce / delete / clear (Redis-backed) |
| Checkout | Submit order → WeChat Pay (JSAPI) → Order state machine |
| Orders | History, cancel, reorder |
| Reminder | WebSocket real-time push to admin |

## Order State Machine

```
[UNPAID] ──pay──▶ [PENDING] ──accept──▶ [DELIVERING] ──complete──▶ [COMPLETED]
   │                                                          ▲
   └──── timeout (unpaid) ──▶ [CANCELLED]                     │
                                                              │
               reject ──▶ [CANCELLED] ──refund ◀──────────────┘
```

- **Timeout cancel**: `OrderTask.processTimeoutOrder()` periodically scans unpaid timeout orders and auto-cancels them
- **Auto-complete**: `OrderTask.processDeliveryOrder()` periodically scans long-delivering orders and auto-completes them

## Quick Start

### Environment

- **JDK** 1.8
- **Maven** 3.6+
- **MySQL** 8.0
- **Redis** 5.0+
- **Nginx** 1.20.2 (optional; serves the admin frontend and reverse-proxies the API, bundled in the repo)
- **WeChat Mini Program AppID** (user login + JSAPI payment)
- **WeChat Merchant ID** (Native / JSAPI payment)
- **Tencent Cloud COS** (SecretId / SecretKey / BucketName / Region)

### 1. Initialize Database

```bash
mysql -uroot -p
source sky-server/src/main/resources/db/sky.sql;
```

This creates the `sky_take_out` database, tables, and seeds initial data (including an admin account).

### 2. Configure `application-dev.yml`

Tweak the following to match your environment:

```yaml
sky:
  datasource:
    driver-class-name: com.mysql.cj.jdbc.Driver
    host: localhost
    port: 3306
    database: sky_take_out
    username: root
    password: 123456       # ← change to your MySQL password
  redis:
    host: localhost
    port: 6379
  tencentcos:
    region: ap-shanghai
    secret-id: AKIDxxxxxxxxxxxx        # ← your value
    secret-key: xxxxxxxxxxxxxxxx       # ← your value
    bucket-name: your-bucket-name      # ← your value
  wechat:
    appid: xxxxxxxxxxxxxxxxx           # ← your value
    secret: xxxxxxxxxxxxxxxx           # ← your value
```

> ⚠️ **Never commit real secrets to a public repository.** Consider adding `application-dev.yml` to `.gitignore` or using env-var placeholders.

### 3. Run Backend

Run the main class directly:

```
sky-server/src/main/java/com/sky/SkyApplication.java
```

After startup:

- API root: http://localhost:8080
- Knife4j docs: http://localhost:8080/doc.html

### 4. Default Admin Account

```
Username: admin
Password: 123456
```

### 5. Run Admin Frontend (Nginx)

The admin frontend ships pre-compiled together with Nginx at `Nginx/nginx-1.20.2/` in the project root (static pages under `html/sky/`), instead of `sky-server` resources.

```bash
# Windows
cd Nginx\nginx-1.20.2
start nginx

# Stop / reload
nginx -s stop
nginx -s reload
```

Then open:

```
http://localhost/
```

Nginx listens on port `80` and reverse-proxies as configured in `Nginx/nginx-1.20.2/conf/nginx.conf`:

| Path | Target | Purpose |
|------|--------|---------|
| `/` | `html/sky` | Admin static pages |
| `/api/` | `http://localhost:8080/admin/` | Admin APIs |
| `/user/` | `http://localhost:8080/user/` | C-side APIs |
| `/ws/` | `http://localhost:8080/ws/` | WebSocket (Upgrade headers configured) |

> Make sure the backend is running on port 8080 first. If you modify the frontend source, rebuild with Vue CLI and replace files under `html/sky/`.

### 6. Run Mini Program

Open the `mp-weixin/` directory in **HBuilderX**:

1. Set the WeChat Mini Program AppID in `manifest.json`
2. Run → Run to Mini Program Simulator → WeChat DevTools
3. Compile & preview in WeChat DevTools

## API Route Prefixes

| Client | Prefix | Auth | Whitelisted |
|--------|--------|------|-------------|
| Admin Console | `/admin/**` | JWT (`token`) | `/admin/employee/login` |
| Mini Program | `/user/**` | JWT (`authentication`) | `/user/user/login`, browse endpoints |

## Main Database Tables

| Table | Description |
|-------|-------------|
| `employee` | Admin employees |
| `user` | C-side users |
| `category` | Dish / setmeal categories |
| `dish` + `dish_flavor` | Dishes + flavors |
| `setmeal` + `setmeal_dish` | Setmeals + dish associations |
| `orders` + `order_detail` | Orders + order line items |
| `shopping_cart` | Shopping cart |
| `address_book` | Address book |

## License

For learning purposes only.