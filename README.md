# AI Blog - 多端消费记账系统

本项目是一个多端合一的消费记账管理系统，包含 Web 管理后台、微信小程序和后端服务。

## 技术栈

### 后端
- **框架**: Spring Boot 4.0.3
- **JDK**: 21
- **ORM**: MyBatis-Plus 3.5.5
- **数据库**: MySQL 8.x + Redis 6.x
- **安全**: Spring Security + JWT
- **定时任务**: Quartz
- **数据库迁移**: Liquibase
- **工具**: Lombok, Hutool

### Web 前端
- **框架**: Vue 3.5.13 + Vite 6.x
- **UI 库**: Element Plus 2.8.4
- **状态管理**: Pinia 2.2.6
- **路由**: Vue Router 4.5.0
- **HTTP 客户端**: Axios 1.7.9
- **图表**: ECharts 6.0.0
- **CSS 预处理器**: Sass

### 微信小程序
- **框架**: uni-app
- **构建工具**: Vite
- **部署平台**: 微信小程序  

---

## 项目结构

```
aiblog/
├── backend/          # Spring Boot 后端
│   ├── src/main/java/com/aiblog/
│   │   ├── config/        # 配置类（线程池、Quartz、Liquibase 等）
│   │   ├── controller/    # REST API 控制器
│   │   ├── dto/           # 数据传输对象
│   │   ├── entity/        # 实体类
│   │   ├── job/           # Quartz 定时任务
│   │   ├── mapper/        # MyBatis Mapper 接口
│   │   ├── security/      # Spring Security 配置
│   │   ├── service/       # 业务逻辑层
│   │   └── util/          # 工具类（JWT 等）
│   ├── src/main/resources/
│   │   ├── db/changelog/  # Liquibase 数据库变更脚本
│   │   ├── mapper/        # MyBatis XML 映射文件
│   │   └── application.yml
│   └── pom.xml
├── frontend/         # Web 管理后台（Vue 3 + Element Plus）
│   ├── src/
│   │   ├── api/           # API 接口封装
│   │   ├── components/    # 公共组件
│   │   ├── layouts/       # 布局组件
│   │   ├── router/        # 路由配置
│   │   ├── stores/        # Pinia 状态管理
│   │   ├── utils/         # 工具函数
│   │   └── views/         # 页面组件
│   ├── index.html
│   └── package.json
├── miniprogram/      # 微信小程序（uni-app）
│   ├── api/             # API 接口封装
│   ├── components/      # 公共组件
│   ├── pages/           # 页面
│   ├── utils/           # 工具函数
│   ├── App.vue
│   ├── main.js
│   └── pages.json
└── README.md
```

---

## 环境要求

### 必需环境
- **JDK 21** (必须，Spring Boot 4.x 要求)
- **Node.js** 18+
- **Maven** 3.6+
- **MySQL** 8.x
- **Redis** 6.x

### 可选环境
- **微信开发者工具** (用于小程序开发)
- **IDE**: IntelliJ IDEA / VS Code

---

## 快速开始

### 一、后端服务 (backend)

#### 1. 创建数据库

```sql
CREATE DATABASE aiblog CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

#### 2. 修改配置文件

编辑 `backend/src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/aiblog?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true
    username: root
    password: your_password
  data:
    redis:
      host: localhost
      port: 6379
      password: your_redis_password  # 如果没有密码可删除此行

# 微信小程序配置
wechat:
  appid: your_wechat_appid
  secret: your_wechat_secret
```

#### 3. 启动后端

```bash
cd backend
mvn spring-boot:run
```

启动成功后访问：
- **健康检查**: http://localhost:8080/api/health
- **API 基础路径**: http://localhost:8080/api

#### 4. 打包部署

```bash
cd backend
mvn clean package -DskipTests
```

生成的 JAR 包位置：`backend/target/aiblog-backend-1.0.0-SNAPSHOT.jar`

运行：
```bash
java -jar backend/target/aiblog-backend-1.0.0-SNAPSHOT.jar
```

---

### 二、Web 管理后台 (frontend)

#### 1. 安装依赖

```bash
cd frontend
npm install
```

#### 2. 启动开发服务器

```bash
npm run dev
```

访问：http://localhost:5173

Vite 已配置代理，`/api` 请求会自动转发到后端 `http://localhost:8080`

#### 3. 构建生产版本

```bash
npm run build
```

产物在 `frontend/dist`,可部署到 Nginx 或其他静态服务器。

---

### 三、微信小程序 (miniprogram)

#### 1. 安装依赖

```bash
cd miniprogram
npm install
```

#### 2. 启动开发模式

```bash
npm run dev
```

或使用平台特定命令:
```bash
# 微信小程序
npm run dev -- -p mp-weixin
```

#### 3. 导入微信开发者工具

1. 打开微信开发者工具
2. 导入项目，选择目录：`miniprogram/unpackage/dist/dev/mp-weixin`
3. 在 `project.config.json` 中填入你的小程序 AppID

#### 4. 构建小程序

```bash
npm run build
```

构建产物位置：`miniprogram/unpackage/dist/build/mp-weixin`

---

## 核心功能模块

### 账户管理
- 账户列表查看
- 账户创建与编辑
- 账户余额统计
- 账户软删除

### 账单管理
- 账单记录添加
- 账单分类统计
- 账单查询与筛选
- 账单删除与恢复

### 支出分析
- 每日支出统计 (定时任务)
- 每周支出统计 (定时任务)
- 每月支出统计 (定时任务)
- 支出趋势图表展示
- 按账户/来源分类统计

### 用户认证
- JWT Token 认证
- 微信小程序登录
- 管理员初始化

---

## 数据库迁移 (Liquibase)

项目使用 Liquibase 管理数据库版本变更，变更文件位于 `backend/src/main/resources/db/changelog/changes/`

主 changelog 文件：`db.changelog-master.xml`

新增数据库变更时:
1. 在 `changes` 目录下创建新的 XML 文件
2. 在 `db.changelog-master.xml` 中引用该文件
3. 应用启动时会自动执行未运行的变更

---

## 定时任务配置

项目使用 Quartz 调度框架，配置了两个独立线程池:

- **业务线程池** (`businessExecutor`): 用于常规异步业务处理
- **定时任务线程池** (`scheduledExecutor`): 专门用于定时任务执行

定时任务包括:
- 每日支出统计：每天凌晨 1 点执行
- 每周支出统计：每周一凌晨 1 点执行
- 每月支出统计：每月 1 号凌晨 1 点执行

---

## 部署说明

### 生产环境部署

#### 1. 后端部署

```bash
# 1. 编译打包
cd backend
mvn clean package -DskipTests

# 2. 上传 JAR 到服务器
scp target/aiblog-backend-1.0.0-SNAPSHOT.jar user@your-server:/path/to/deploy/

# 3. 运行
java -jar aiblog-backend-1.0.0-SNAPSHOT.jar --spring.profiles.active=prod
```

#### 2. Web 前端部署

```bash
# 1. 构建
cd frontend
npm run build

# 2. 上传到 Nginx 或其他 Web 服务器
scp -r dist/* user@your-server:/var/www/html/
```

Nginx 配置示例:
```nginx
server {
    listen 80;
    server_name your-domain.com;

    location / {
        root /var/www/html;
        try_files $uri $uri/ /index.html;
    }

    location /api {
        proxy_pass http://localhost:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }
}
```

#### 3. 小程序部署

1. 在微信开发者工具中构建并上传代码
2. 登录微信公众平台提交审核并发布

---

## 常见问题

### 1. Maven 编译错误：类文件版本不匹配

确保使用 JDK 21:
```bash
java -version
export JAVA_HOME=/path/to/jdk-21
```

清理本地仓库后重新编译:
```bash
rm -rf ~/.m2/repository/org/mybatis
mvn clean install -U
```

### 2. 小程序登录失败

检查以下配置:
- `application.yml` 中的微信 AppID 和 Secret 是否正确
- 小程序服务器域名是否已配置后端地址
- 是否在微信公众平台配置了服务器域名

### 3. Redis 连接失败

确认 Redis 服务已启动且密码正确:
```bash
redis-cli ping
```

### 4. 数据库迁移失败

检查 Liquibase changelog 文件是否有语法错误，或回滚到上一个版本后重新执行。

---

## API 接口文档

### 认证接口
- `POST /api/auth/login` - 管理员登录
- `POST /api/auth/wechat-login` - 微信小程序登录

### 账户接口
- `GET /api/accounts` - 获取账户列表
- `POST /api/accounts` - 创建账户
- `PUT /api/accounts/{id}` - 更新账户
- `DELETE /api/accounts/{id}` - 删除账户

### 账单接口
- `GET /api/bills` - 获取账单列表
- `POST /api/bills` - 创建账单
- `PUT /api/bills/{id}` - 更新账单
- `DELETE /api/bills/{id}` - 删除账单

### 统计分析接口
- `GET /api/stats/daily` - 每日支出统计
- `GET /api/stats/weekly` - 每周支出统计
- `GET /api/stats/monthly` - 每月支出统计
- `GET /api/stats/by-account` - 按账户统计
- `GET /api/stats/by-source` - 按来源统计

详细接口文档请参考后端 Controller 代码或使用 Postman 等工具测试。

---

## 开发规范

### 代码风格
- 后端遵循阿里巴巴 Java 开发手册
- 前端遵循 Vue 3 组合式 API 风格
- 使用 ESLint 和 Prettier 保持代码格式统一

### Git 分支管理
- `main` - 主分支，生产环境代码
- `dev` - 开发分支
- `feature/*` - 功能分支

### 提交信息规范
```
feat: 新功能
fix: 修复 bug
docs: 文档更新
style: 代码格式调整
refactor: 重构代码
test: 测试相关
chore: 构建/工具链相关
```

---

## 许可证

MIT License

---

## 联系方式

如有问题请提交 Issue 或联系开发者。

GitHub: https://github.com/usernameIsJia/bill
