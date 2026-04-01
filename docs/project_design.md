# 记账小程序 - 项目设计文档

## 1. 系统架构

```mermaid
flowchart TD
    subgraph 用户端[用户端 - UniApp小程序]
        A1[记账页面] --> A2[统计页面]
        A2 --> A3[分类管理]
        A3 --> A4[个人中心]
    end
    
    subgraph 后端服务[Spring Boot 后端]
        C1[Gateway/Filter] --> C2[Controller层]
        C2 --> C3[Service层]
        C3 --> C4[Mapper层]
        C4 --> C5[(MySQL)]
    end
    
    用户端 -->|HTTP/JWT| 后端服务
```

## 2. ER 图

```mermaid
erDiagram
    USER ||--o{ BILL : creates
    USER ||--o{ CATEGORY : owns
    USER ||--o{ OPERATION_LOG : generates
    CATEGORY ||--o{ BILL : belongs
    
    USER {
        bigint id PK
        varchar openid UK
        varchar nickname
        varchar avatar_url
        varchar phone
        tinyint role "0-用户 1-管理员"
        datetime create_time
        datetime update_time
        tinyint deleted
    }
    
    CATEGORY {
        bigint id PK
        bigint user_id FK
        varchar name
        varchar icon
        tinyint type "0-支出 1-收入"
        int sort_order
        tinyint is_default "0-自定义 1-系统默认"
        datetime create_time
        datetime update_time
        tinyint deleted
    }
    
    BILL {
        bigint id PK
        bigint user_id FK
        bigint category_id FK
        tinyint type "0-支出 1-收入"
        decimal amount
        varchar remark
        date bill_date
        datetime create_time
        datetime update_time
        tinyint deleted
    }
    
    OPERATION_LOG {
        bigint id PK
        bigint user_id FK
        varchar module
        varchar action
        varchar content
        varchar ip
        datetime create_time
    }
```

## 3. 接口清单

### 3.1 认证模块 (AuthController)
| Method | Path | Description |
|--------|------|-------------|
| POST | /api/auth/wx-login | 微信小程序登录 |
| POST | /api/auth/admin-login | 管理后台登录 |
| GET | /api/auth/user-info | 获取当前用户信息 |

### 3.2 账单模块 (BillController)
| Method | Path | Description |
|--------|------|-------------|
| POST | /api/bill | 新增账单 |
| PUT | /api/bill | 更新账单 |
| DELETE | /api/bill/{id} | 删除账单 |
| GET | /api/bill/page | 分页查询账单 |
| GET | /api/bill/list-by-date | 按日期查询账单 |

### 3.3 分类模块 (CategoryController)
| Method | Path | Description |
|--------|------|-------------|
| POST | /api/category | 新增分类 |
| PUT | /api/category | 更新分类 |
| DELETE | /api/category/{id} | 删除分类 |
| GET | /api/category/list | 获取分类列表 |

### 3.4 统计模块 (StatisticsController)
| Method | Path | Description |
|--------|------|-------------|
| GET | /api/statistics/overview | 总览统计(今日/本月/本年) |
| GET | /api/statistics/trend | 趋势统计(按日/周/月) |
| GET | /api/statistics/category | 分类占比统计 |

> 注：管理后台功能（用户管理、操作日志等）未在当前版本实现，仅保留了基础的小程序端功能。

## 4. UI/UX 规范

### 4.1 色彩体系
```scss
// 主色调
$primary-color: #4F8EF7;      // 主题蓝
$primary-light: #E8F1FF;      // 浅蓝背景

// 语义色
$success-color: #52C41A;      // 收入绿
$danger-color: #FF6B6B;       // 支出红
$warning-color: #FAAD14;      // 警告黄

// 中性色
$text-primary: #1F2937;       // 主文字
$text-secondary: #6B7280;     // 次要文字
$text-placeholder: #9CA3AF;   // 占位文字
$border-color: #E5E7EB;       // 边框
$bg-color: #F5F7FA;           // 页面背景
$card-bg: #FFFFFF;            // 卡片背景
```

### 4.2 字体规范
```scss
$font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'PingFang SC', 'Microsoft YaHei', sans-serif;

$font-size-xs: 20rpx;    // 辅助文字
$font-size-sm: 24rpx;    // 次要文字
$font-size-base: 28rpx;  // 正文
$font-size-lg: 32rpx;    // 小标题
$font-size-xl: 36rpx;    // 标题
$font-size-xxl: 48rpx;   // 大标题/金额
```

### 4.3 间距规范
```scss
$spacing-xs: 8rpx;
$spacing-sm: 16rpx;
$spacing-md: 24rpx;
$spacing-lg: 32rpx;
$spacing-xl: 48rpx;
```

### 4.4 圆角规范
```scss
$radius-sm: 8rpx;
$radius-md: 16rpx;
$radius-lg: 24rpx;
$radius-full: 9999rpx;  // 胶囊按钮
```

### 4.5 阴影规范
```scss
$shadow-sm: 0 2rpx 8rpx rgba(0, 0, 0, 0.04);
$shadow-md: 0 4rpx 16rpx rgba(0, 0, 0, 0.08);
$shadow-lg: 0 8rpx 24rpx rgba(0, 0, 0, 0.12);
```

## 5. 目录结构

### 5.1 后端结构
```
backend/
├── java/com/ledger/
│   ├── LedgerApplication.java
│   ├── common/
│   │   ├── config/          # 配置类
│   │   ├── exception/       # 异常处理
│   │   ├── result/          # 统一响应
│   │   ├── aspect/          # AOP切面
│   │   └── utils/           # 工具类
│   ├── controller/          # 控制器
│   ├── service/             # 服务层
│   │   └── impl/
│   ├── mapper/              # 数据访问层
│   └── entity/              # 实体类
│       ├── po/              # 持久化对象
│       ├── dto/             # 数据传输对象
│       └── vo/              # 视图对象
├── resources/
│   ├── application.yml
│   └── mapper/              # MyBatis XML
├── mysql-init/
│   ├── Dockerfile
│   └── schema.sql            # MySQL 初始化脚本（含管理员 BCrypt 密码）
├── Dockerfile
└── pom.xml
```

### 5.2 前端结构 (UniApp)
```
frontend-mp/
├── src/                 # 源码目录
│   ├── api/             # 接口定义
│   ├── store/           # Pinia状态管理
│   ├── pages/           # 页面
│   │   ├── index/       # 首页(记账)
│   │   ├── statistics/  # 统计
│   │   ├── category/    # 分类管理
│   │   ├── add-bill/    # 记账页
│   │   └── mine/        # 我的
│   ├── static/          # 静态资源
│   ├── styles/          # 全局样式
│   ├── utils/           # 工具函数
│   ├── App.vue
│   ├── main.js
│   ├── manifest.json
│   ├── pages.json
│   └── uni.scss
├── Dockerfile
├── package.json
└── vite.config.js
```
