# AI Blog - 前后端分离项目

- **前端**: Vue 3 + Element Plus + Vite  
- **后端**: Java JDK 21 + Spring Boot 4.0.3 + MyBatis-Plus + MySQL + Redis  
- **打包**: 后端 JAR，前端静态资源可单独部署或由 Nginx 代理  

---

## 项目结构

```
aiblog/
├── backend/          # Spring Boot 后端
│   ├── src/
│   │   ├── main/java/com/aiblog/
│   │   └── main/resources/
│   └── pom.xml
├── frontend/         # Vue 3 前端
│   ├── src/
│   └── package.json
└── README.md
```

---

## 环境要求

- **JDK 21**
- **Node.js** 18+
- **Maven** 3.6+
- **MySQL** 8.x（需先创建数据库 `aiblog`）
- **Redis** 6.x

---

## 后端 (backend)

### 1. 创建数据库

```sql
CREATE DATABASE aiblog CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 2. 修改配置

编辑 `backend/src/main/resources/application.yml`：

- `spring.datasource.url`：MySQL 地址、端口、库名
- `spring.datasource.username` / `password`：数据库账号密码
- `spring.data.redis.host` / `port` / `password`：Redis 连接信息

持久层使用 **MyBatis-Plus**：实体放在 `com.aiblog.entity`，Mapper 接口放在 `com.aiblog.mapper`（继承 `BaseMapper<T>` 即可），XML 可选放在 `resources/mapper/`。

### 3. 运行

```bash
cd backend
mvn spring-boot:run
```

后端默认: **http://localhost:8080**，接口前缀 **/api**（如 `/api/health`）。

### 4. 打包

```bash
cd backend
mvn clean package -DskipTests
```

JAR 位置: `backend/target/aiblog-backend-1.0.0-SNAPSHOT.jar`  
运行: `java -jar target/aiblog-backend-1.0.0-SNAPSHOT.jar`

---

## 前端 (frontend)

### 1. 安装依赖

```bash
cd frontend
npm install
```

### 2. 开发

```bash
npm run dev
```

前端: **http://localhost:5173**，通过 Vite 代理将 `/api` 转发到后端 `http://localhost:8080`。

### 3. 打包

```bash
npm run build
```

产物在 `frontend/dist`，可部署到 Nginx 等静态服务器；生产环境需配置 Nginx 将 `/api` 代理到后端地址。

---

## 跨域说明

- 开发时：前端 5173，后端 8080，后端已配置 CORS，允许 `localhost` 访问。
- 生产：建议前端与后端同域（Nginx 反向代理），或在后端继续按需配置 CORS。

---

## 接口示例

- **健康检查**: `GET /api/health`  
  返回示例: `{ "status": "UP", "application": "aiblog-backend", "timestamp": ... }`

---

## 后续可做

- 在 `backend` 中增加实体、Repository、Service、Controller（如文章、用户等）
- 在前端增加登录、列表、详情等页面，并调用上述接口
