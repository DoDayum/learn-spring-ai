# Spring AI Learning Project

A learning example project based on the Spring AI framework, featuring implementations of various AI functionalities including chat conversations, intelligent customer service, game interactions, and PDF document Q&A.

## Project Overview

This project is a hands-on learning example using the Spring AI framework to integrate multiple large language models (LLMs), including:

- **Ollama** - Local large model service
- **OpenAI** - OpenAI API
- **Alibaba Qwen** - Alibaba's open-source large model

## Project Structure

```
learn-spring-ai/
├── demo/                      # Main demo module
│   └── src/main/java/com/dodayum/
│       ├── controller/        # REST controllers
│       ├── config/            # Configuration classes
│       ├── service/           # Business services
│       ├── tools/             # AI utility classes
│       └── repository/        # Data repositories
├── my-agent/                  # AI Agent module
│   └── src/main/java/com/dodayum/
│       ├── controller/        # Agent controllers
│       ├── config/            # Model configurations
│       ├── service/           # Agent services
│       └── tools/             # Agent tools
├── spring-ai-protal/          # Frontend project (Vue.js)
├── init.sql                   # Database initialization script
└── pom.xml                    # Maven parent POM
```

## Key Features

### Demo Module

1. **Basic Chat Functionality** - Supports both synchronous and streaming conversations
2. **Intelligent Customer Service** - Integrated with Alibaba Qwen for course inquiries and bookings
3. **Game Interaction** - Interactive game powered by OpenAI
4. **PDF Document Q&A** - Intelligent Q&A for PDF documents using RAG (Retrieval-Augmented Generation)
5. **Chat History Management** - Supports persistence and retrieval of conversation history

### My-Agent Module

1. **Chat Agent** - Basic conversational functionality
2. **Tool Calling** - Supports AI tool invocation (e.g., retrieving system information)
3. **RAG Demonstration** - Example of document retrieval-augmented generation
4. **Battle Agent** - Multi-agent interaction demonstration

## Technology Stack

- **Backend Framework**: Spring Boot
- **AI Framework**: Spring AI
- **ORM**: MyBatis-Plus
- **Vector Storage**: SimpleVectorStore
- **Frontend**: Vue.js + TypeScript
- **PDF Processing**: Built-in PDF parsing and vectorization

## Quick Start

### Prerequisites

- JDK 17+
- Maven 3.6+
- Node.js 16+ (for frontend)
- MySQL (optional, for data persistence)

### Configuration

Configure API keys in `application.yml`:

```yaml
spring:
  ai:
    openai:
      api-key: your-openai-api-key
    ollama:
      base-url: http://localhost:11434
```

### Running the Project

1. Clone the project
```bash
git clone https://gitee.com/dodayum/learn-spring-ai.git
cd learn-spring-ai
```

2. Initialize the database (optional)
```bash
mysql -u root -p < init.sql
```

3. Start the backend service
```bash
cd demo
mvn spring-boot:run
```

4. Start the frontend (optional)
```bash
cd spring-ai-protal
npm install
npm run dev
```

## API Endpoints

### Chat Endpoint
- `GET /ai/chat/call` - Synchronous chat
- `GET /ai/chat` - Streaming chat

### Intelligent Customer Service
- `GET /ai/service` - Customer service chat (supports course queries and bookings)

### PDF Q&A
- `POST /ai/pdf/upload/{chatId}` - Upload PDF file
- `GET /ai/pdf/chat` - PDF document Q&A

### Chat History
- `GET /ai/history/{type}` - Retrieve list of chat sessions
- `GET /ai/history/{type}/{chatId}` - Retrieve message history for a specific session

## Features

- ✅ Multi-model support (OpenAI, Ollama, Alibaba Qwen)
- ✅ Streaming response output
- ✅ Conversation memory management
- ✅ Tool calling (Function Calling)
- ✅ RAG-based document Q&A
- ✅ Vector storage and retrieval
- ✅ Cross-origin support

## License

This project is licensed under an open-source license. See the [LICENSE](LICENSE) file for details.

## References

- [Spring AI Official Documentation](https://docs.spring.io/spring-ai/reference/)
- [Ollama Official Website](https://ollama.ai/)
- [Alibaba Qwen](https://tongyi.aliyun.com/)