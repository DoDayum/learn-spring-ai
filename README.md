# learn-spring-ai

> 聚焦 **my-agent** 和 **view** 模块

---

## 📖 项目介绍

### my-agent

一个基于 Spring AI 的智能 Agent 系统，扮演「高级运维工程师」角色。

**核心能力：**
- 💬 **对话记忆** - 基于 MySQL 持久化会话历史
- 🔧 **工具调用（Function Calling）**
  - `查询操作系统信息` - 获取 JVM、系统环境变量
  - `shell执行器` - 安全沙箱执行 Shell 命令（禁用危险命令）
  - `联网查询` - 通过 SerpAPI 搜索互联网（高成本，慎用）
- 🎭 **角色扮演** - 内置 SystemPrompt，响应"运维专家"人设
- 📄 **RAG（检索增强生成）** - 上传文档构建向量库，基于文档内容回答

**技术栈：**
- Spring Boot 3.5 + Spring AI 1.1.2
- MyBatis-Plus + MySQL（会话持久化）
- Ollama 本地模型（qwen3.5:0.8b）
- Redis（向量存储）
- SerpAPI（联网搜索）

---

### view

前端界面（Vue 3），包含 5 个功能页面：

| 组件 | 说明 |
|------|------|
| MainPage | 主页面 |
| FuntctionOne | 页面一（功能入口） |
| FuntctionTwo | 页面二 |
| FuntctionThree | 页面三 |
| FuntctionFour | 页面四 |

**技术栈：**
- Vue 3 + Vue Router
- Element Plus UI
- marked（Markdown 渲染）
- DOMPurify（XSS 防护）
- SSE 流式响应

---

## 🚀 启动教程

### 环境要求

- JDK 17+
- Maven 3.6+
- Node.js 16+
- MySQL 8.0+
- Redis 7.0+
- Ollama（本地模型服务）

### 1. 启动 Ollama

```bash
# 安装 ollama（macOS）
brew install ollama

# 拉取模型
ollama pull qwen3.5:0.8b
ollama pull qwen3-embedding:0.6b

# 启动服务（默认端口 11434）
ollama serve
```

### 2. 启动 Redis

```bash
# macOS
brew services start redis

# 验证
redis-cli ping
# → PONG
```

### 3. 初始化数据库

```bash
# 创建数据库
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS \`my-agent\` DEFAULT CHARACTER SET utf8mb4;"

# 执行初始化脚本
mysql -u root -p my-agent < init.sql
```

### 4. 配置 my-agent

编辑 `my-agent/src/main/resources/application.yml`：

```yaml
spring:
  ai:
    ollama:
      base-url: http://localhost:11434
      chat:
        model: qwen3.5:0.8b
      embedding:
        model: qwen3-embedding:0.6b

  datasource:
    url: jdbc:mysql://127.0.0.1:3306/my-agent
    username: root
    password: root

  data:
    redis:
      host: localhost
      port: 6379

serpApi:
  api_key: your-serpapi-key  # 去 serpapi.com 申请
  engine: baidu
```

### 5. 启动后端

```bash
cd my-agent
mvn spring-boot:run
# 或直接运行 MyAgentApplication.java
```

### 6. 启动前端

```bash
cd view
npm install
npm run serve
# 访问 http://localhost:8080
```

---

## 📡 接口文档

### ChatAgentController

**基础路径：** `/chat/agent`

---

#### POST `/chat/agent/default`

流式对话（SSE）

**请求体：**
```json
{
  "text": "查询系统信息",
  "conversationId": "可选，不传则自动生成UUID"
}
```

**响应：** SSE 流，格式：
```
data: {"conversationId":"xxx","content":"内容片段"}
data: [DONE]
```

---

#### POST `/chat/agent/call`

同步对话（非流式）

**请求体：**
```json
{
  "text": "查询系统信息",
  "conversationId": "可选"
}
```

**响应：**
```json
"AI回复内容"
```

---

### RagController

**基础路径：** `/chat/rag`

---

#### POST `/chat/rag/buildVector`

上传文档并构建向量库

**请求：** `multipart/form-data`
- `file`: 文本文件

**响应：**
```json
"矢量化构建完成"
```

---

#### POST `/chat/rag/ask`

基于 RAG 的流式对话

**请求：** `multipart/form-data`
- `request`: 用户问题
- `conversationId`: 可选，会话ID

**响应：** SSE 流（同 `/chat/agent/default`）

---

## 📁 项目结构

```
learn-spring-ai/
├── my-agent/                    # 后端 Agent 服务
│   └── src/main/java/com/dodayum/
│       ├── MyAgentApplication.java          # 启动类
│       ├── controller/
│       │   ├── ChatAgentController.java     # Agent 对话接口
│       │   └── RagController.java           # RAG 接口
│       ├── config/
│       │   ├── ModelConfig.java             # 模型配置
│       │   └── MvcConfiguration.java         # MVC 配置
│       ├── service/
│       │   ├── MyChatMemoryService.java     # 会话记忆服务
│       │   ├── AgentMessageService.java     # 消息存储服务
│       │   └── ToolMessageLogService.java   # 工具调用日志服务
│       ├── tools/
│       │   └── SystemTools.java             # 工具类（3个）
│       ├── entity/
│       │   ├── AgentMessage.java            # 消息实体
│       │   └── ToolMessageLog.java          # 工具日志实体
│       ├── mapper/
│       │   ├── AgentMessageMapper.java      # 消息 Mapper
│       │   └── ToolMessageLogMapper.java    # 工具日志 Mapper
│       ├── aspect/
│       │   └── AgentToolAspect.java        # 工具调用切面
│       └── constants/
│           └── SystemPrompt.java            # System Prompt
│
├── view/                       # 前端界面
│   └── src/
│       ├── App.vue
│       ├── views/Home.vue
│       ├── components/
│       │   ├── MainPage.vue
│       │   ├── FuntctionOne.vue
│       │   ├── FuntctionTwo.vue
│       │   ├── FuntctionThree.vue
│       │   └── FuntctionFour.vue
│       ├── router/index.js
│       └── composables/
│           └── useStream.js                 # SSE 流处理
│
└── init.sql                    # 数据库初始化脚本
```

---

## ⚠️ 注意事项

1. **SerpAPI 是付费服务**，成本较高，仅用于用户明确要求的实时查询
2. **Shell 执行器有安全限制**，危险命令（rm, mv, dd, chmod 等）会被拦截
3. **RAG 功能依赖 Redis**，确保 Redis 服务正常运行
4. **向量嵌入模型**需要单独拉取：`ollama pull qwen3-embedding:0.6b`

---

## 🔧 开发相关

### 本地开发

```bash
# 安装依赖
cd my-agent && mvn install

# 运行测试
mvn test

# 打包
mvn package -DskipTests
```

### 日志级别配置

`application.yml` 中已配置：

```yaml
logging:
  level:
    org:
      springframework.ai.chat.client.advisor: debug
      springframework.ai.tool: debug
      com.dodayum: debug
```
