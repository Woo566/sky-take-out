# Sky Takeout Project Documentation

This is a fully functional **food delivery order management backend system** and **WeChat Mini Program user client**. The project adopts a front-end/back-end separated architecture. The back-end is built on Spring Boot, the front-end management console is built on Vue.js + Element UI, and the user-end mini program is built on Uni-app.

## 📋 Project Introduction

This project aims to provide a complete catering management solution. Merchants can handle dishes, set meals, and orders through the management console, and view business data; customers can place orders, pay, view orders, etc., through the WeChat Mini Program.

## 🛠 Tech Stack

*   **Backend Framework**: Spring Boot
*   **Project Management Tool**: Maven
*   **Database**: MySQL 8.0
*   **ORM Framework**: MyBatis (Mapper XML)
*   **Cache**: Redis
*   **Frontend Framework**: Vue.js 2/3 + Element UI
*   **Mini Program Framework**: Uni-app (WeChat Mini Program)
*   **File Storage**: Tencent Cloud Object Storage (COS)
*   **Payment Integration**: WeChat Pay (Native & JSAPI)
*   **Security Authentication**: JWT (JSON Web Token)
*   **Real-time Communication**: WebSocket (for real-time notifications such as order reminders)
*   **Server**: Nginx (Static Resource Service & Reverse Proxy)

## 📂 Project Structure

The project is divided into multiple modules by responsibility:

```text
sky-wm/
├── sky-common/            # Common Module
│   ├── constant/          # Constant Definitions (Status codes, auto-fill fields, etc.)
│   ├── context/           # Context Utilities (e.g., current user retrieval based on ThreadLocal)
│   ├── exception/         # Custom Exception Classes
│   ├── json/              # JSON Processing Configuration (Jackson)
│   ├── properties/        # Configuration Property Classes (JWT, WeChat, Tencent Cloud COS)
│   ├── result/            # Unified Return Result Encapsulation
│   └── utils/             # Utility Classes (JWT, HttpClient, WeChat Pay, COS Upload, etc.)
│
├── sky-pojo/              # Entity and Data Transfer Object Module
│   ├── dto/               # Data Transfer Objects (Used for API request parameters)
│   ├── entity/            # Entity Classes (Database Mapping)
│   └── vo/                # View Objects (Used for API return display)
│
├── sky-server/            # Core Business Module
│   ├── annotation/        # Custom Annotations (e.g., @AutoFill)
│   ├── aspect/            # AOP Aspects (Auto-fill Aspect)
│   ├── config/            # Configuration Classes (WebSocket, Redis, MVC, COS)
│   ├── controller/        # Controllers
│   │   ├── admin/         # Management Console APIs
│   │   └── user/          # C-side User APIs
│   ├── handler/           # Global Exception Handler
│   ├── interceptor/       # JWT Interceptors (Admin & User)
│   ├── mapper/            # MyBatis Mapper Interfaces
│   ├── service/           # Business Logic Layer
│   │   └── impl/          # Service Implementation Classes
│   ├── task/              # Scheduled Tasks (Order Timeout Handling)
│   ├── utils/             # WebSocket Server Utils
│   └── resources/         # Configuration Files & Mapper XML
│
├── mp-weixin/             # WeChat Mini Program Frontend Source Code
│
├── Nginx/                 # Pre-compiled Management Console Frontend Static Resources
│   └── nginx-1.20.2/      # Includes pre-configured Nginx & Frontend Resources
│
└── SQL/                   # Database Scripts
    └── sky.sql            # Database Structure & Initial Data
```

## ✨ Core Functions

### 1. Employee Management (Admin)
*   **Authentication**: Employee login/logout (JWT Authentication).
*   **Operations**: CRUD for employee information, enable/disable account status.

### 2. Category & Dish Management (Admin)
*   **Category Management**: Maintain dish categories (e.g., "Best Sellers", "Staples", "Drinks").
*   **Dish Management**: CRUD for dish information, including flavor options (DishFlavor), image upload (Integrated with COS), and on-sale/off-sale status.

### 3. Set Meal Management (Admin)
*   **Set Meal Management**: Package multiple dishes into set meals for sale, manage associations between set meals and dishes.

### 4. Order Management (Admin & C-side)
*   **Order Placement**: Address book management, shopping cart management, order submission.
*   **Order Payment**: Integrated WeChat Pay.
*   **Admin Scheduling**: 
    *   Automatically cancel overdue unpaid orders (Scheduled Task).
    *   Automatically complete delivery orders for the day (Scheduled Task).
*   **Admin Operations**: Accept order, reject order, start delivery, complete order, handle order reminders.

### 5. Data Statistics (Admin)
*   **Dashboard**: Display today's overview (Turnover, Order Volume, New Users, etc.).
*   **Financial Reports**: Turnover statistics, user statistics, order statistics, export of Top 10 sales reports.
*   **Overview**: Statistics on on-sale/off-sale quantities for dishes/set meals.

### 6. User Client (WeChat Mini Program)
*   **Home Page**: Browse categories, dishes, and set meals.
*   **Shopping Cart**: Add, reduce, and clear items.
*   **Orders**: Place order, pay, view historical orders, cancel/reorder.
*   **Personal Center**: Address management, login authorization.

## 🚀 Quick Start

### Environment Preparation
*   JDK 1.8+
*   Maven 3.6+
*   MySQL 8.0
*   Redis
*   Tencent Cloud Account (Obtain SecretId, SecretKey, BucketName for image storage)
*   WeChat Open Platform Account (Obtain AppId, MchId for payment)

### Initialize Database
Execute the `SQL/sky.sql` script to create database tables and initial data (includes admin account).

### Configure Backend
Modify `sky-server/src/main/resources/application.yml` or create a corresponding development configuration file to configure database connection, Redis, WeChat Pay, and Tencent Cloud COS keys.

### Run Backend
Directly run the `SkyApplication` main method under the `sky-server` module.

### Run Frontend (Management Console)
Enter the `Nginx/nginx-1.20.2/` directory to start Nginx, or use Vue CLI to rebuild and deploy the frontend source code in the `Nginx/html/sky` directory.

### Run Mini Program
Open the `mp-weixin` directory using HBuilderX, configure the WeChat Mini Program AppID, and then run or publish.

## 📝 License
This project is for learning purposes only.