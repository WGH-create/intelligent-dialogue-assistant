# 小莜智能助手 (XiaoYou Chat)
:rocket:

## 项目介绍
:book:
小莜AI项目基于 Spring Boot 与 LangChain4j 框架，对接通义千问大模型，
开发了一款集成用户认证、多轮对话、工具调用、RAG 文档问答的企业级智能对话助手。
项目实现了用户会话隔离、权限控制、工具化能力扩展，为用户提供安全、稳定、功能丰富的一站式智能交互体验。

### 主要特性
- 🔐 **用户认证系统**: JWT token认证，支持用户注册、登录
- 💬 **智能对话**: 基于大语言模型的智能问答
- 📱 **会话管理**: 支持多会话创建、重命名、删除
- 🏗️ **规范架构**: 采用分层架构，代码结构清晰规范
- 🔒 **安全可靠**: 密码加密存储，用户权限隔离
- 📊 **数据持久化**: MySQL数据库存储，MyBatis-Plus数据访问

### 多工具调用体系
-- 构建了可扩展的工具调用框架，支持大模型根据用户意图自动调用外部工具，解决了 “模型幻觉” 问题，保证信息的准确性：
-- 天气查询工具：调用第三方天气 API 获取实时数据，并结合天气状况智能推荐旅游景点。
-- 翻译工具：支持多语言翻译，用户可直接通过对话完成翻译需求。
-- 文档问答工具（RAG）：实现了文档上传、解析、向量化与检索增强生成，支持用户基于私有文档进行精准问答。

## 技术架构
:computer:

### 整体架构
```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   前端 (React)   │────│  后端 (Spring)   │────│  数据库 (MySQL)  │
│                 │    │                 │    │                 │
│ - React 18      │    │ - Spring Boot   │    │ - 用户数据       │
│ - Vite         │    │ - Spring Security│    │ - 会话数据       │
│ - ChatUI       │    │ - JWT认证       │    │ - 消息记录       │
│ - Axios        │    │ - MyBatis-Plus  │    │                 │
└─────────────────┘    └─────────────────┘    └─────────────────┘
```

### 前端技术栈
- **React 18**: 现代化的前端框架
- **Vite**: 快速的构建工具
- **ChatUI**: 专业的聊天界面组件
- **Axios**: HTTP请求库，支持自动token管理

### 后端技术栈
- **Spring Boot 3.2.6**: 主框架
- **Spring Security**: 安全认证框架
- **JWT**: 无状态认证方案
- **MyBatis-Plus**: 数据访问层框架
- **MySQL**: 关系型数据库
- **LangChain4j**: 大语言模型集成框架

## 项目结构
:file_folder:

### 目录结构
```
xiaoyou-chat/
├── chatui-frontend/           # 前端项目
│   ├── src/
│   │   ├── components/       # React组件
│   │   │   ├── Login.jsx    # 登录页面
│   │   │   ├── Sidebar.jsx  # 侧边栏
│   │   │   └── ChatMain.jsx # 聊天主界面
│   │   └── App.jsx          # 主应用组件
│   ├── package.json
│   └── vite.config.js       # Vite配置
├── xiaoyou-ai/               # 后端项目
│   └── src/main/java/com/wenjing/xiaoyou/
│       ├── common/          # 🆕 公共模块
│       │   ├── constant/    # 常量管理
│       │   ├── exception/   # 异常处理
│       │   ├── result/      # 统一返回结果
│       │   └── utils/       # 工具类
│       ├── entity/          # 实体类
│       ├── dto/             # 数据传输对象
│       ├── vo/              # 视图对象
│       ├── controller/      # 控制层
│       ├── service/         # 业务层
│       ├── mapper/          # 数据访问层
│       └── config/          # 配置类
└── README.md
```

### 后端分层架构

#### 1. 公共模块 (common/)
- **CommonConstant.java**: 系统常量定义
- **Result.java**: 统一API返回结果封装
- **BusinessException.java**: 自定义业务异常
- **UserContextUtils.java**: 用户上下文工具类

#### 2. 数据层
- **Entity**: 实体类，对应数据库表
- **DTO**: 数据传输对象，接收前端参数
- **VO**: 视图对象，返回给前端的数据

#### 3. 业务层
- **Controller**: 接收HTTP请求，参数校验
- **Service**: 业务逻辑处理，事务管理
- **Mapper**: 数据访问，与数据库交互

#### 4. 配置层
- **SecurityConfig**: Spring Security配置
- **JwtUtils**: JWT令牌工具
- **GlobalExceptionHandler**: 全局异常处理

### 数据库设计
```sql
users (用户表)
├── user_id (主键)
├── username (用户名)
├── password (加密密码)
├── email (邮箱)
├── nickname (昵称)
└── status (状态)

chat_sessions (会话表)
├── session_id (主键)
├── user_id (外键)
├── session_name (会话名称)
├── last_message (最后消息)
└── create_time (创建时间)
```

## 安装教程
:wrench:

### 环境要求
:green_apple: 

#### 前端环境
- **Node.js**: 16.0.0 或更高版本
- **npm**: 8.0.0 或更高版本

#### 后端环境
- **Java**: JDK 17 或更高版本
- **Maven**: 3.6.0 或更高版本
- **MySQL**: 8.0 或更高版本

#### 外部服务
- **阿里百炼服务**: 需要申请API密钥用于大语言模型调用
- **天气服务** ： 需要申请高德API

### 数据库初始化
:floppy_disk:

1. **创建数据库**
```sql
CREATE DATABASE xiaoyun CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

2. **执行初始化脚本**
```bash
# 在MySQL中执行项目中的数据库脚本
mysql -u root -p xiaoyun < xiaoyun-ai/setup_database.sql
```

3. **默认测试账号**
- 用户名: `admin`
- 密码: `123456`

## 快速开始
:bulb:

### 1. 配置环境变量
```bash
# 设置阿里百炼API密钥
export OPENAI_API_KEY=your_dashscope_api_key
```

### 2. 启动后端服务
:seedling: 

```bash
# 1. 进入后端项目目录
cd xiaoyun-ai

# 2. 修改数据库配置 (application.yml)
# 确保MySQL连接信息正确

# 3. 安装依赖并启动
mvn clean install
mvn spring-boot:run

# 或使用IDE启动 XiaoYouApplication.java
```

**后端服务地址**: http://localhost:8080

### 3. 启动前端服务
:computer:     

```bash
# 1. 进入前端项目目录
cd chatui-frontend

# 2. 安装依赖
npm install

# 3. 启动开发服务器
npm run dev
```

**前端访问地址**: http://localhost:10010

### 4. 访问应用
1. 打开浏览器访问 http://localhost:10010
2. 使用测试账号登录：`admin` / `123456`
3. 或点击注册创建新账号
4. 开始与小云智能助手对话！

## API接口文档
:bookmark_tabs:

### 认证接口
- `POST /api/auth/login` - 用户登录
- `POST /api/auth/register` - 用户注册

### 会话管理
- `GET /api/xiaoyun/sessions` - 获取会话列表
- `POST /api/xiaoyun/sessions` - 创建新会话
- `PUT /api/xiaoyun/sessions/{id}` - 重命名会话
- `DELETE /api/xiaoyun/sessions/{id}` - 删除会话

### 聊天接口
- `POST /api/xiaoyun/chat` - 发送消息并获取AI回复

**Swagger文档**: http://localhost:8080/doc.html

## 部署说明
:rocket:

### Docker部署 (推荐)
```bash
# 1. 构建前端
cd chatui-frontend
npm run build

# 2. 构建后端
cd ../xiaoyun-ai
mvn clean package

# 3. 使用Docker Compose部署
docker-compose up -d
```

### 手动部署
1. **前端打包**: `npm run build` 
2. **后端打包**: `mvn clean package`
3. **部署到服务器**: 将生成的文件部署到Web服务器

## 项目特色
:star:

### 🏗️ 架构优势
- **分层清晰**: Controller/Service/Mapper分层架构
- **代码规范**: 统一的编码规范和注释
- **异常处理**: 全局异常处理，统一错误返回
- **安全可靠**: JWT认证，密码加密，权限控制

### 🔧 开发体验
- **热重载**: 前端支持热重载开发
- **API文档**: Swagger自动生成API文档
- **日志完善**: 详细的日志记录
- **错误提示**: 友好的错误提示信息

### 📱 用户体验
- **响应式设计**: 支持多种设备访问
- **流式输出**: AI回复支持流式显示
- **会话管理**: 支持多会话切换
- **美观界面**: 现代化的聊天界面



## 许可证
:page_facing_up:

本项目采用 MIT 许可证 - 查看 [LICENSE](LICENSE) 文件了解详情

## 原作者
https://gitee.com/jiang_shizhang/xiaoyun.git
---

⭐ 如果这个项目对您有帮助，请给我们一个 Star！



