# 小莜AI项目说明

## 📦 项目简介

小莜AI项目基于 Spring Boot 与 LangChain4j 框架，对接通义千问大模型，
开发了一款集成用户认证、多轮对话、工具调用、RAG 文档问答的企业级智能对话助手。
项目实现了用户会话隔离、权限控制、工具化能力扩展，为用户提供安全、稳定、功能丰富的一站式智能交互体验。

---

## 🏗️ 项目结构与模块说明

项目采用多模块Maven结构，主要模块如下：

- **xiaoyou-common**：通用工具类、常量、异常、DTO、VO、实体类、公共配置
- **xiaoyou-auth**：用户认证、权限管理、JWT认证、安全配置
- **xiaoyou-chat**：AI聊天、流式输出、图像处理、AI代理、工具调用、文档处理、主启动类

模块依赖关系如下：
```
xiaoyou-chat (主模块，包含启动类)
├── xiaoyou-auth (权限模块)
│   └── xiaoyou-common (公共模块)
└── xiaoyou-common (公共模块)
```

---

## 🚀 启动前准备

### 1. 环境变量配置
在启动项目前，需要设置以下环境变量：

**Windows (PowerShell):**
```powershell
$env:OPENAI_API_KEY="your-dashscope-api-key"
```

**Linux/Mac:**
```bash
export OPENAI_API_KEY="your-dashscope-api-key"
```

### 2. 数据库配置
确保以下服务正在运行：
- **MySQL** (端口3306)
  - 数据库名：`xiaoyun`
  - 用户名：`root`
  - 密码：`123456`
- **MongoDB** (端口27017)
  - 数据库名：`chat_memory_db`

#### 数据库表结构

可直接运行 `setup_database.sql` 脚本，或参考下方表结构：

```sql
-- 用户表
CREATE TABLE IF NOT EXISTS `users` (
  `user_id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
  `username` VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
  `password` VARCHAR(255) NOT NULL COMMENT '密码(加密后)',
  `email` VARCHAR(100) NOT NULL UNIQUE COMMENT '邮箱',
  `nickname` VARCHAR(50) NOT NULL COMMENT '昵称',
  `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 聊天会话表
CREATE TABLE IF NOT EXISTS `chat_sessions` (
  `session_id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '会话ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `session_name` VARCHAR(100) NOT NULL COMMENT '会话名称',
  `last_message` TEXT COMMENT '最后一条消息',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  INDEX `idx_user_id` (`user_id`),
  INDEX `idx_update_time` (`update_time`),
  FOREIGN KEY (`user_id`) REFERENCES `users`(`user_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='聊天会话表';
```

---

## 🔧 启动步骤

### 方法1: 使用Maven命令
```bash
# 1. 编译项目
mvn clean compile

# 2. 启动项目
cd xiaoyun-chat
mvn spring-boot:run
```

### 方法2: 使用IDE
1. 在IDE中打开项目
2. 找到 `xiaoyou-chat` 模块中的 `XiaoYouApplication.java`
3. 右键运行主类

---

## 📋 验证启动成功

启动成功后可以访问：
- **应用首页**: http://localhost:8080
- **API文档**: http://localhost:8080/doc.html
- **Swagger UI**: http://localhost:8080/swagger-ui.html

---

## 🧑‍💻 用户认证与会话功能

- 支持用户注册、登录，采用JWT Token认证
- 密码加密存储，Token有效期24小时
- 用户可管理自己的聊天会话（增删改查）
- 所有会话相关接口需携带 `Authorization: Bearer <token>`

### 主要API接口

- **POST** `/api/auth/login` 用户登录
- **POST** `/api/auth/register` 用户注册
- **GET** `/api/xiaoyun/sessions` 获取会话列表
- **POST** `/api/xiaoyun/sessions` 创建新会话
- **PUT** `/api/xiaoyun/sessions/{sessionId}` 重命名会话
- **DELETE** `/api/xiaoyun/sessions/{sessionId}` 删除会话
- **POST** `/api/doc/upload` 上传文档

### 测试账号
- 用户名：admin
- 密码：123456

---

## 🎯 功能测试

1. 用户注册/登录
2. AI对话
3. 查询全国天气，推荐旅游景点
4. 翻译功能
5. 上传文档，查询文档内容

---

## 📝 注意事项

1. **数据库配置**: 确保 `xiaoyun-chat/src/main/resources/application.yml` 中的数据库配置正确
2. **依赖版本**: 所有模块使用统一的依赖版本管理
3. **包扫描**: 主启动类已配置扫描所有模块的包
4. **Mapper扫描**: 已配置扫描auth和chat模块的Mapper接口
5. **实体类**: 所有实体类统一在common.entity包中，避免重复

---

## ❗ 常见问题与故障排除

1. **Bean找不到错误**
   - 确保所有模块都已正确编译
   - 检查包扫描路径是否正确
2. **数据库连接失败**
   - 检查MySQL和MongoDB服务是否启动
   - 验证数据库连接配置
   - 确认数据库用户权限
3. **登录失败**
   - 确认数据库表已创建
   - 检查测试用户是否插入成功
   - 验证密码加密逻辑
4. **Token认证失败**
   - 检查JWT配置
   - 确认token格式正确
   - 验证token有效期
5. **会话操作失败**
   - 确认用户已登录
   - 检查会话权限
   - 验证数据库外键约束
6. **API Key错误**
   - 确保OPENAI_API_KEY环境变量已正确设置
   - 验证API Key是否有效

---

## ✅ 已完成的重构与修复

- 完成多模块拆分与依赖配置
- 代码迁移与包路径统一
- 主启动类配置与包扫描
- 实体类、DTO类整理
- 多余代码清理与重复文件删除
- 修复包路径、mog目录等问题

---

## 🔧 后续优化建议

1. 运行测试确保所有功能正常
2. 公共配置可进一步提取到common模块
3. 持续完善API文档和部署文档
4. 支持用户头像上传、找回密码、第三方登录、操作日志、会话分享等

---

项目启动与重构说明合并完毕，祝你开发顺利！🎉