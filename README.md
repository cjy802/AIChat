# AIChat - Spring AI 智能对话平台

基于 **Spring AI + Vue 3** 的全栈 AI 对话应用，集成 OpenAI 兼容接口，提供多种 AI 交互场景。

## 功能模块

### AI 聊天
- 支持流式输出（SSE）和阻塞式对话
- 内置对话记忆（基于 `MessageWindowChatMemory`）
- 自定义系统提示词，AI 助手名为"蓝蓝"

### 石头剪刀布模拟器
- 人机对战小游戏，AI 通过大模型随机出招
- 实时计分，动画交互

### 智能客服
- 模拟客服工单系统
- 支持快捷回复模板
- 多工单切换管理

### ChatPDF
- 上传 PDF 文档后基于文档内容进行问答

### AI 课程查询（Tool Calling）
- 通过 Spring AI 的 `@Tool` 注解实现 Function Calling
- 支持按课程类型、学历要求、价格、时长等条件动态查询

## 技术栈

### 后端
| 技术 | 版本 |
|---|---|
| Spring Boot | 3.4.4 |
| Spring AI | 1.1.3 |
| MyBatis-Plus | 3.5.5 |
| MySQL | - |
| Lombok | - |
| Java | 21 |

### 前端
| 技术 | 说明 |
|---|---|
| Vue 3 | Composition API |
| Vite | 构建工具 |
| Vue Router | 路由管理 |
| Axios | HTTP 请求 |
| Lucide Icons | 图标库 |

## 项目结构

```
SpringAi/
├── backend/                  # Spring Boot 后端
│   └── src/main/java/com/example/springai/
│       ├── controller/       # 接口层 (ChatController)
│       ├── config/           # 配置类 (ChatClient 注册)
│       ├── Service/          # 业务层 (接口 + 实现)
│       ├── Dao/              # 数据访问层
│       ├── entity/           # 实体类 (Lesson, School, LessonReservation)
│       └── tools/            # AI Tool Calling (LessonTools)
├── frontend/                 # Vue 3 前端
│   └── src/
│       ├── views/            # 页面组件
│       │   ├── AIChatView.vue
│       │   ├── SimulatorView.vue
│       │   ├── CustomerServiceView.vue
│       │   └── ChatPDFView.vue
│       ├── router/           # 路由配置
│       └── App.vue           # 主布局 (侧边栏 + 暗黑模式)
└── README.md
```

## 快速开始

### 环境要求
- JDK 21+
- Node.js 18+
- MySQL 8.0+
- 可用的 OpenAI 兼容 API

### 1. 后端启动

```bash
cd backend

# 配置环境变量（或直接修改 application.yml）
export OPENAI_API_KEY=your-api-key
export DB_USERNAME=root
export DB_PASSWORD=your-password

# 启动
./mvnw spring-boot:run
```

后端默认端口为 Spring Boot 默认的 `8080`。

### 2. 前端启动

```bash
cd frontend
npm install
npm run dev
```

前端默认运行在 `http://localhost:5173`。

### 3. 数据库

在 MySQL 中创建 `test` 数据库，并确保 `lesson`、`school`、`lesson_reservation` 等表已创建。

## API 接口

| 接口 | 方法 | 说明 |
|---|---|---|
| `/ai/chat?prompt=&chatId=` | GET | 阻塞式对话（带记忆） |
| `/ai/chatflux?prompt=` | GET | 流式对话（SSE） |
| `/ai/stone_chat?prompt=` | GET | 石头剪刀布 AI 出招 |

## 配置说明

敏感配置项通过环境变量注入，见 `backend/src/main/resources/application.yml`：

| 配置项 | 环境变量 | 说明 |
|---|---|---|
| `spring.ai.openai.api-key` | `OPENAI_API_KEY` | OpenAI API 密钥 |
| `spring.datasource.username` | `DB_USERNAME` | 数据库用户名 |
| `spring.datasource.password` | `DB_PASSWORD` | 数据库密码 |

## 界面特性

- 响应式侧边栏导航
- 支持暗黑/浅色主题切换（自动跟随系统偏好）
- 页面切换过渡动画
- 毛玻璃（Glass Morphism）UI 风格

## License

MIT
