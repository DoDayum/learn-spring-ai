# learn-spring-ai

> Focused on **my-agent** and **view** modules

---

## 📖 Project Introduction

### my-agent

An intelligent Agent system based on Spring AI, acting as a "Senior DevOps Engineer".

**Core Capabilities:**
- 💬 **Conversation Memory** - MySQL-based session history persistence
- 🔧 **Function Calling**
  - `Query OS Information` - Get JVM and system environment variables
  - `Shell Executor` - Safe sandbox for shell command execution (dangerous commands blocked)
  - `Web Search` - Internet search via SerpAPI (high cost, use sparingly)
- 🎭 **Role Playing** - Built-in SystemPrompt, responds with "DevOps Expert" persona
- 📄 **RAG (Retrieval-Augmented Generation)** - Upload documents to build vector store, answer questions based on document content

**Tech Stack:**
- Spring Boot 3.5 + Spring AI 1.1.2
- MyBatis-Plus + MySQL (session persistence)
- Ollama local model (qwen3.5:0.8b)
- Redis (vector storage)
- SerpAPI (web search)

---

### view

Frontend interface (Vue 3), containing 5 functional pages:

| Component | Description |
|-----------|-------------|
| MainPage | Main page |
| FuntctionOne | Page 1 (function entry) |
| FuntctionTwo | Page 2 |
| FuntctionThree | Page 3 |
| FuntctionFour | Page 4 |

**Tech Stack:**
- Vue 3 + Vue Router
- Element Plus UI
- marked (Markdown rendering)
- DOMPurify (XSS protection)
- SSE streaming response

---

## 🚀 Quick Start

### Prerequisites

- JDK 17+
- Maven 3.6+
- Node.js 16+
- MySQL 8.0+
- Redis 7.0+
- Ollama (local model service)

### 1. Start Ollama

```bash
# Install ollama (macOS)
brew install ollama

# Pull models
ollama pull qwen3.5:0.8b
ollama pull qwen3-embedding:0.6b

# Start service (default port 11434)
ollama serve
```

### 2. Start Redis

```bash
# macOS
brew services start redis

# Verify
redis-cli ping
# → PONG
```

### 3. Initialize Database

```bash
# Create database
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS \`my-agent\` DEFAULT CHARACTER SET utf8mb4;"

# Run initialization script
mysql -u root -p my-agent < init.sql
```

### 4. Configure my-agent

Edit `my-agent/src/main/resources/application.yml`:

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
  api_key: your-serpapi-key  # Apply at serpapi.com
  engine: baidu
```

### 5. Start Backend

```bash
cd my-agent
mvn spring-boot:run
# Or run MyAgentApplication.java directly
```

### 6. Start Frontend

```bash
cd view
npm install
npm run serve
# Visit http://localhost:8080
```

---

## 📡 API Documentation

### ChatAgentController

**Base Path:** `/chat/agent`

---

#### POST `/chat/agent/default`

Streaming chat (SSE)

**Request Body:**
```json
{
  "text": "Query system information",
  "conversationId": "Optional, auto-generates UUID if not provided"
}
```

**Response:** SSE stream, format:
```
data: {"conversationId":"xxx","content":"content chunk"}
data: [DONE]
```

---

#### POST `/chat/agent/call`

Synchronous chat (non-streaming)

**Request Body:**
```json
{
  "text": "Query system information",
  "conversationId": "Optional"
}
```

**Response:**
```json
"AI response content"
```

---

### RagController

**Base Path:** `/chat/rag`

---

#### POST `/chat/rag/buildVector`

Upload document and build vector store

**Request:** `multipart/form-data`
- `file`: Text file

**Response:**
```json
"Vectorization complete"
```

---

#### POST `/chat/rag/ask`

RAG-based streaming chat

**Request:** `multipart/form-data`
- `request`: User question
- `conversationId`: Optional, session ID

**Response:** SSE stream (same as `/chat/agent/default`)

---

## 📁 Project Structure

```
learn-spring-ai/
├── my-agent/                    # Backend Agent service
│   └── src/main/java/com/dodayum/
│       ├── MyAgentApplication.java          # Main class
│       ├── controller/
│       │   ├── ChatAgentController.java     # Agent chat endpoints
│       │   └── RagController.java           # RAG endpoints
│       ├── config/
│       │   ├── ModelConfig.java             # Model configuration
│       │   └── MvcConfiguration.java        # MVC configuration
│       ├── service/
│       │   ├── MyChatMemoryService.java     # Session memory service
│       │   ├── AgentMessageService.java     # Message storage service
│       │   └── ToolMessageLogService.java   # Tool call log service
│       ├── tools/
│       │   └── SystemTools.java             # Tool classes (3 tools)
│       ├── entity/
│       │   ├── AgentMessage.java            # Message entity
│       │   └── ToolMessageLog.java          # Tool log entity
│       ├── mapper/
│       │   ├── AgentMessageMapper.java      # Message mapper
│       │   └── ToolMessageLogMapper.java    # Tool log mapper
│       ├── aspect/
│       │   └── AgentToolAspect.java        # Tool call aspect
│       └── constants/
│           └── SystemPrompt.java            # System Prompt
│
├── view/                       # Frontend interface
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
│           └── useStream.js                 # SSE stream handling
│
└── init.sql                    # Database initialization script
```

---

## ⚠️ Notes

1. **SerpAPI is a paid service**, high cost, only use when explicitly requested by user
2. **Shell executor has security restrictions**, dangerous commands (rm, mv, dd, chmod, etc.) are blocked
3. **RAG functionality depends on Redis**, ensure Redis service is running
4. **Vector embedding model** needs to be pulled separately: `ollama pull qwen3-embedding:0.6b`

---

## 🔧 Development

### Local Development

```bash
# Install dependencies
cd my-agent && mvn install

# Run tests
mvn test

# Package
mvn package -DskipTests
```

### Logging Configuration

Already configured in `application.yml`:

```yaml
logging:
  level:
    org:
      springframework.ai.chat.client.advisor: debug
      springframework.ai.tool: debug
      com.dodayum: debug
```
