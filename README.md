# 个人博客系统

一个基于前后端分离架构的现代化个人博客系统，使用 Spring Boot + Vue 3 + MySQL 构建。

## 🛠 技术栈

### 后端
- **框架**: Spring Boot 2.7.18
- **ORM**: MyBatis
- **数据库**: MySQL 8.0
- **认证**: JWT (JSON Web Token)
- **密码加密**: BCrypt
- **日志**: SLF4J + Logback

### 前端
- **框架**: Vue 3 (Composition API)
- **UI组件**: Element Plus 3
- **状态管理**: Pinia
- **路由**: Vue Router 4
- **HTTP客户端**: Axios
- **构建工具**: Vite
- **Markdown渲染**: markdown-it

### 基础设施
- **容器化**: Docker + Docker Compose
- **Web服务器**: Nginx (前端)
- **Java运行时**: Eclipse Temurin 11

## ✨ 核心功能

- 📝 文章发布与管理（增删改查）
- 🎛️ 文章管理后台（需管理员登录）
- ✍️ 文章创建和编辑（支持Markdown）
- 🏷️ 分类和标签管理（增删改查）
- 📂 分类系统
- 🔖 标签系统（支持颜色自定义）
- 👍 文章点赞
- 🔍 文章搜索
- 📊 浏览量统计
- 🔐 管理员登录认证（JWT）
- 📌 文章置顶功能
- 📱 响应式设计（适配移动端）
- 🎨 现代化UI设计

## 🚀 启动指南

### 前置要求

确保已安装以下软件：
- Docker Desktop（最新版本）
- Docker Compose（通常包含在 Docker Desktop 中）

### 一键启动

1. **克隆项目**（或直接使用项目目录）

2. **启动所有服务**
```bash
docker compose up --build
```

3. **等待构建和启动**
   - 首次启动需要下载依赖和构建镜像
   - **已配置国内镜像源加速**：
     - Maven依赖：使用阿里云镜像源（`maven.aliyun.com`）
     - npm依赖：使用淘宝镜像源（`registry.npmmirror.com`）
   - 构建时间：约 3-5 分钟（国内网络环境）
   - 看到以下日志表示启动成功：
     - `blog-mysql` - MySQL 数据库已就绪
     - `blog-backend` - 后端服务启动完成
     - `blog-frontend` - 前端服务启动完成

4. **访问应用**
   - 前端页面: http://localhost:3000 (Hash路由模式，URL格式如: http://localhost:3000/#/)
   - 后端API: http://localhost:8080/api
   - 健康检查: http://localhost:8080/api/health

### 停止服务

```bash
# 停止所有容器
docker compose down

# 停止并删除所有数据（包括数据库）
docker compose down -v
```

### 重新初始化数据库

如需重新初始化数据库（例如修改初始数据），请执行清理重启：

**方法1：使用脚本**
```bash
# 双击 clean-restart.bat
```

**方法2：命令行**
```bash
# 停止并删除所有数据
docker compose down -v

# 重新构建启动（会重新初始化数据库）
docker compose up --build
```

**说明：** 系统使用Java代码自动初始化数据库，确保中文UTF-8编码正确。

## 🔗 服务地址

| 服务 | 地址 | 说明 |
|------|------|------|
| 前端首页 | http://localhost:3000/#/ | 博客首页 |
| 登录页面 | http://localhost:3000/#/login | 管理员登录 |
| 文章管理 | http://localhost:3000/#/admin | 后台管理（需登录） |
| 分类管理 | http://localhost:3000/#/admin/categories | 分类管理（需登录） |
| 标签管理 | http://localhost:3000/#/admin/tags | 标签管理（需登录） |
| 后端API | http://localhost:8080/api | Spring Boot REST API |
| 健康检查 | http://localhost:8080/api/health | 后端健康状态 |
| MySQL | localhost:3306 | 数据库连接 |

## 🎯 使用说明

### 管理员账户
- **用户名**：`admin`
- **密码**：`admin123`
- 账户在应用启动时由Java代码自动创建

### 访问流程

1. **浏览博客**
   - 访问 http://localhost:3000/#/ 查看所有已发布的文章
   - 无需登录即可浏览文章、点赞

2. **管理后台**
   - 点击右上角"管理员登录"按钮
   - 输入用户名 `admin` 和密码 `admin123`
   - 登录成功后自动跳转到管理页面
   - 可以创建、编辑、删除文章
   - 可以管理分类和标签

3. **退出登录**
   - 点击右上角用户头像
   - 选择"退出登录"

### 功能权限
- **游客**：浏览文章、点赞
- **管理员**：所有功能（创建/编辑/删除文章、管理分类标签）

## 📁 项目结构

```
.
├── backend/                  # Spring Boot 后端
│   ├── src/
│   │   └── main/
│   │       ├── java/com/blog/
│   │       │   ├── controller/    # REST 控制器
│   │       │   ├── service/       # 业务逻辑层
│   │       │   ├── mapper/        # MyBatis Mapper
│   │       │   ├── entity/        # 实体类
│   │       │   ├── dto/           # 数据传输对象
│   │       │   ├── config/        # 配置类
│   │       │   └── util/          # 工具类
│   │       └── resources/
│   │           ├── mapper/        # MyBatis XML
│   │           └── application.yml
│   ├── Dockerfile
│   └── pom.xml
│
├── frontend/                 # Vue 3 前端
│   ├── src/
│   │   ├── api/              # API 接口
│   │   ├── stores/           # Pinia 状态管理
│   │   ├── router/           # 路由配置
│   │   ├── views/            # 页面组件
│   │   ├── App.vue
│   │   └── main.js
│   ├── Dockerfile
│   ├── nginx.conf
│   ├── vite.config.js
│   └── package.json
│
├── database/                 # 数据库初始化
│   └── init.sql             # 建表和种子数据
│
├── docker-compose.yml       # Docker 编排配置
├── .gitignore
├── .dockerignore
└── README.md
```

## 🗄️ 数据库设计

### 核心表结构

- **user** - 用户表
- **category** - 分类表
- **tag** - 标签表
- **article** - 文章表
- **article_tag** - 文章标签关联表
- **comment** - 评论表

### ER关系

```
user 1:N article (作者关系)
category 1:N article
article N:M tag (通过 article_tag)
article 1:N comment
user 1:N comment
```

## 🔌 API 接口

### 认证接口
- `POST /api/auth/login` - 管理员登录

### 文章接口
- `GET /api/articles` - 获取文章列表（支持分页、分类筛选、关键词搜索）
- `GET /api/articles/{id}` - 获取文章详情
- `POST /api/articles` - 创建文章（需登录）
- `PUT /api/articles/{id}` - 更新文章（需登录）
- `DELETE /api/articles/{id}` - 删除文章（需登录）
- `POST /api/articles/{id}/like` - 点赞文章

### 分类接口
- `GET /api/categories` - 获取所有分类
- `GET /api/categories/{id}` - 获取分类详情
- `POST /api/categories` - 创建分类（需登录）
- `PUT /api/categories/{id}` - 更新分类（需登录）
- `DELETE /api/categories/{id}` - 删除分类（需登录）

### 标签接口
- `GET /api/tags` - 获取所有标签
- `GET /api/tags/{id}` - 获取标签详情
- `POST /api/tags` - 创建标签（需登录）
- `PUT /api/tags/{id}` - 更新标签（需登录）
- `DELETE /api/tags/{id}` - 删除标签（需登录）

## 🎨 设计特点

### 视觉风格
- 现代简洁的UI设计
- 渐变背景和磨砂玻璃效果
- 流畅的过渡动画
- 响应式布局，完美适配PC和移动端

### 交互细节
- 卡片悬停效果
- 骨架屏加载状态
- Toast消息提示
- 页面切换动画

## 📦 容器化说明

### 多阶段构建
- 后端：Maven构建 + 精简JRE运行
- 前端：Node构建 + Nginx服务

### 网络通信
- 容器间通过服务名通信（如 `backend:8080`）
- 严禁使用 `localhost`

### 数据持久化
- MySQL 数据通过 Docker Volume 持久化
- 容器重启数据不丢失

### 健康检查
- 数据库健康检查（mysqladmin ping）
- 后端健康检查（/api/health）
- 依赖管理：后端等待数据库就绪

## 🔧 开发模式

如需本地开发（不使用Docker）：

### 后端开发
```bash
cd backend
mvn spring-boot:run
```

### 前端开发
```bash
cd frontend
npm install
npm run dev
```

### 数据库配置
修改 `backend/src/main/resources/application.yml` 中的数据库连接信息。

## 🚀 镜像源配置（国内加速）

项目已配置国内镜像源，确保在国内网络环境下快速构建：

### Maven 镜像源（后端）
- **配置文件**: `backend/settings.xml`
- **镜像源**: 阿里云 Maven 仓库（`https://maven.aliyun.com/repository/public`）
- **加速效果**: Maven 依赖下载速度提升 5-10 倍

### npm 镜像源（前端）
- **配置位置**: `frontend/Dockerfile`
- **镜像源**: 淘宝 npm 镜像（`https://registry.npmmirror.com`）
- **构建方式**: 使用 `npm ci` 替代 `npm install`，速度更快且更可靠
- **加速效果**: npm 依赖下载速度提升 3-5 倍

### 验证镜像源配置

**检查 Maven 镜像源**：
```bash
docker compose run --rm backend cat /usr/share/maven/ref/settings.xml
```

**检查 npm 镜像源**：
```bash
docker compose run --rm frontend npm config get registry
```

### 常见问题

**Q: 构建仍然很慢？**  
A: 确保网络连接正常，首次构建需要下载所有依赖，后续构建会利用缓存加速。

**Q: 如何更换其他镜像源？**  
A: 
- Maven: 修改 `backend/settings.xml` 中的 `<url>` 标签
- npm: 修改 `frontend/Dockerfile` 中的 `npm config set registry` 命令

**Q: 是否需要配置 Docker Hub 镜像加速器？**  
A: 通常不需要，官方镜像可以直接拉取。如遇到 Docker 镜像拉取慢的问题，可以在 Docker Desktop 中配置镜像加速器。

## 📝 日志查看

```bash
# 查看所有容器日志
docker compose logs

# 查看特定容器日志
docker compose logs backend
docker compose logs frontend
docker compose logs db

# 实时跟踪日志
docker compose logs -f backend
```

## 🛡️ 安全说明

- 管理员密码使用 BCrypt 加密存储
- JWT Token 进行身份验证
- 路由守卫保护管理页面
- CORS 跨域配置
- SQL注入防护（MyBatis参数化查询）
- XSS防护（前端内容转义）

**注意：** 本项目适合个人使用。如需部署到公网，建议：
- 修改默认管理员密码
- 使用HTTPS
- 配置防火墙规则
- 添加访问日志

## 🚧 待优化项

- [ ] 文章富文本编辑器
- [ ] 图片上传功能
- [ ] 修改管理员密码功能
- [ ] Redis缓存
- [ ] 全文搜索（Elasticsearch）
- [ ] 文章导出功能
- [ ] 数据统计看板

## 📄 许可证

MIT License

## 👨‍💻 技术支持

如遇到问题，请检查：
1. Docker Desktop 是否正常运行
2. 端口 3000、8080、3306 是否被占用
3. 查看容器日志排查错误

---

**开箱即用，一键启动，享受现代化的博客体验！** 🎉
