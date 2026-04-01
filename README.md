# 记账小程序

个人记账管理微信小程序，支持收支记录、分类管理、统计分析。

---

## How to Run

### 方式一：Docker Compose 一键启动（推荐）

```bash
# 1. 启动服务（MySQL + 后端）
docker-compose up -d --build

# 2. 查看服务状态
docker-compose ps

# 3. 打开微信开发者工具，导入 frontend-mp/dist/build/mp-weixin 目录

# 4. 停止所有服务
docker-compose down
```

> 小程序构建产物已包含在仓库中，无需手动构建前端。

### 方式二：本地开发环境

**1. 启动数据库**
```bash
# 使用 Docker 启动 MySQL
docker run -d --name ledger-mysql \
  -e MYSQL_ROOT_PASSWORD=root123456 \
  -e MYSQL_DATABASE=ledger_db \
  -p 3306:3306 \
  mysql:8.0

# 导入初始数据
mysql -h localhost -u root -proot123456 ledger_db < backend/mysql-init/schema.sql
```

**2. 启动后端**
```bash
cd backend
mvn spring-boot:run
```

**3. 构建前端**
```bash
cd frontend-mp
npm install
npm run build:mp-weixin
```

**4. 运行小程序**
- 打开微信开发者工具
- 导入项目，选择 `frontend-mp/dist/build/mp-weixin` 目录
  - 注意：`dist` 目录是构建生成的，首次需要先执行 `npm run build:mp-weixin` 构建
- 在"详情" → "本地设置"中勾选"不校验合法域名"

---

## Services

| 服务 | 地址 | 说明 |
|------|------|------|
| 后端 API | http://localhost:8081 | Spring Boot 服务 |
| MySQL | localhost:3306 | 数据库服务 |

> ⚠️ **注意**：微信小程序构建产物不能通过浏览器访问，必须导入到微信开发者工具中运行。

---

## 测试账号

| 类型 | 账号 | 密码 |
|------|------|------|
| 数据库 | root | root123456 |
| 管理员 | admin | admin123 |

**小程序登录说明：**
- 开发模式下（appid 为 "your-appid"），系统自动使用 Mock 登录
- 无需真实微信 AppID 即可测试所有功能

---

## 题目内容

```
新建立一个记账的小程序，使用uniapp。后端使用java，springboot。持久层使用mybatisplus。构建项目
```

---

## 技术栈

- **前端**: UniApp + Vue 3 + Pinia + SCSS
- **后端**: Java 17 + Spring Boot 3 + MyBatis-Plus
- **数据库**: MySQL 8.0
- **容器化**: Docker + Docker Compose

---

## 项目结构

```
├── backend/                 # 后端服务
│   ├── java/com/ledger/    # Java 源码
│   │   ├── common/         # 公共模块(异常处理/AOP日志/JWT工具)
│   │   ├── controller/     # 控制器层
│   │   ├── service/        # 服务层
│   │   ├── mapper/         # 数据访问层
│   │   └── entity/         # 实体类(PO/DTO/VO)
│   ├── resources/          # 配置和资源
│   │   ├── application.yml # 应用配置
│   │   ├── schema.sql      # 数据库初始化脚本
│   │   └── mapper/         # MyBatis XML映射
│   ├── Dockerfile
│   └── pom.xml
├── frontend-mp/            # UniApp 小程序
│   ├── src/                # 源码目录
│   │   ├── api/            # 接口定义
│   │   ├── store/          # Pinia 状态管理
│   │   ├── pages/          # 页面组件
│   │   ├── styles/         # 全局样式
│   │   ├── utils/          # 工具函数
│   │   ├── static/         # 静态资源
│   │   ├── App.vue         # 应用入口
│   │   ├── main.js         # 主入口
│   │   ├── manifest.json   # 应用配置
│   │   ├── pages.json      # 页面配置
│   │   └── uni.scss        # 全局样式变量
│   ├── Dockerfile
│   └── package.json
├── docs/                   # 设计文档
│   ├── project_design.md   # 项目设计文档
│   └── project_history.md  # 开发轨迹
├── docker-compose.yml
└── README.md
```

---

## 功能特性

### 用户端（小程序）
- ✅ 微信一键登录
- ✅ 收支记录（增删改查）
- ✅ 自定义分类管理
- ✅ 多维度统计分析（周/月/年）
- ✅ 历史数据查询
- ✅ 分类占比统计

### 技术特性
- ✅ JWT Token 认证
- ✅ 全局异常处理
- ✅ AOP 操作日志记录
- ✅ 参数校验 (@Valid)
- ✅ MyBatis-Plus 分页
- ✅ BCrypt 密码加密
- ✅ 分类归属权限校验
- ✅ Docker 容器化部署
- ✅ 开发模式 Mock 登录

---

## API 接口

| 模块 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 认证 | POST | /api/auth/wx-login | 微信登录 |
| 认证 | GET | /api/auth/user-info | 获取用户信息 |
| 账单 | POST | /api/bill | 新增账单 |
| 账单 | PUT | /api/bill | 更新账单 |
| 账单 | DELETE | /api/bill/{id} | 删除账单 |
| 账单 | GET | /api/bill/list-by-date | 按日期查询 |
| 分类 | GET | /api/category/list | 分类列表 |
| 分类 | POST | /api/category | 新增分类 |
| 分类 | PUT | /api/category | 更新分类 |
| 分类 | DELETE | /api/category/{id} | 删除分类 |
| 统计 | GET | /api/statistics/overview | 统计概览 |
| 统计 | GET | /api/statistics/category | 分类统计 |

详细接口文档见 [docs/project_design.md](docs/project_design.md)

---

## 配置说明

### 后端配置 (backend/resources/application.yml)

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/ledger_db?useUnicode=true&characterEncoding=utf-8&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
    username: root
    password: root123456

jwt:
  secret: your-jwt-secret-key-at-least-256-bits
  expiration: 604800000  # 7天

wechat:
  appid: your-appid      # 开发模式使用 your-appid 即可
  secret: your-secret
```

### 前端配置

**1. manifest.json** - 修改微信小程序 AppID
```json
{
  "mp-weixin": {
    "appid": "your-wechat-appid"
  }
}
```

**2. utils/request.js** - 修改后端API地址
```javascript
// 开发环境（模拟器）
const BASE_URL = 'http://localhost:8080'

// 真机调试（需要同一WiFi）
const BASE_URL = 'http://192.168.x.x:8080'

// 生产环境
const BASE_URL = 'https://your-domain.com'
```

---

## 常见问题

### Q: 微信登录失败？
A: 开发模式下，确保 `application.yml` 中的 `wechat.appid` 设置为 `your-appid`，系统会自动使用 Mock 登录。

### Q: 数据库连接失败？
A: 确认 MySQL 服务已启动，检查连接配置是否正确，确保 URL 中包含 `allowPublicKeyRetrieval=true`。

### Q: 真机扫码提示网络连接失败？
A: 真机无法访问 `localhost`，需要：
1. 确保手机和电脑在同一 WiFi
2. 将 `request.js` 中的 `BASE_URL` 改为电脑内网 IP（如 `http://192.168.1.3:8080`）
3. 重新构建前端

### Q: 前端编译报错？
A: 确保 Node.js 版本 >= 18，删除 node_modules 后重新 `npm install`。

### Q: 分类显示中文乱码？
A: 需要重建数据库容器以重新初始化数据：
```bash
docker-compose down -v        # 删除容器和数据卷
docker-compose up -d --build  # 重新构建并启动
```
注意：必须加 `--build` 参数重新构建 MySQL 镜像。

---

## 开发文档

- [项目设计文档](docs/project_design.md) - 系统架构、ER图、接口清单、UI规范
- [开发轨迹](docs/project_history.md) - 开发时间线、问题修复记录、功能清单

---

## License

MIT
