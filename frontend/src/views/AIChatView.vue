<script setup>
import { ref, onMounted, nextTick, computed } from 'vue'
import { Send, Bot, User, Loader2, Plus, MessageSquare, Trash2 } from 'lucide-vue-next'
import axios from 'axios'

const sessions = ref([])
const activeSessionId = ref(null)

const createNewSession = () => {
  // 生成独一无二的纯数字 ID（时间戳组合）
  const newId = Date.now().toString()
  sessions.value.unshift({
    id: newId,
    title: '新对话',
    messages: []
  })
  activeSessionId.value = newId
  saveSessions()
}

onMounted(() => {
  // 从本地存储读取历史记录，这样刷新也不会丢
  const saved = localStorage.getItem('spring_ai_chat_sessions')
  if (saved) {
    try {
      const parsed = JSON.parse(saved)
      if (parsed && parsed.length > 0) {
        sessions.value = parsed
        activeSessionId.value = parsed[0].id
      } else {
        createNewSession()
      }
    } catch(e) {
      createNewSession()
    }
  } else {
    createNewSession()
  }
})

const saveSessions = () => {
  localStorage.setItem('spring_ai_chat_sessions', JSON.stringify(sessions.value))
}

const activeSession = computed(() => {
  return sessions.value.find(s => s.id === activeSessionId.value) || sessions.value[0]
})

const selectSession = (id) => {
  activeSessionId.value = id
  scrollToBottom()
}

const deleteSession = (id) => {
  const index = sessions.value.findIndex(s => s.id === id)
  if (index === -1) return
  sessions.value.splice(index, 1)
  // 如果删除的是当前激活的会话，则自动切换到第一个
  if (activeSessionId.value === id) {
    activeSessionId.value = sessions.value.length > 0 ? sessions.value[0].id : null
  }
  // 如果全部删完了，自动新建一个
  if (sessions.value.length === 0) {
    createNewSession()
  }
  saveSessions()
}

const currentInput = ref('')
// 用 Set 记录哪些会话正在加载，而不是用全局布尔值
const loadingSessions = ref(new Set())
const messagesContainer = ref(null)

const scrollToBottom = async () => {
  await nextTick()
  if (messagesContainer.value) {
    messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
  }
}

const sendMessage = async () => {
  if (!currentInput.value.trim() || !activeSession.value) return
  // 如果当前会话正在加载，不允许重复发送
  if (loadingSessions.value.has(activeSession.value.id)) return

  const userText = currentInput.value.trim()
  
  // 锁定当前会话 ID，防止切换会话后回复跑错地方
  const targetSessionId = activeSession.value.id

  // 根据 ID 找到对应会话的辅助函数
  const findSession = (id) => sessions.value.find(s => s.id === id)

  const targetSession = findSession(targetSessionId)
  if (!targetSession) return

  // 如果是这条对话的第一条消息，自动修改标题
  if (targetSession.messages.length === 0) {
    targetSession.title = userText.length > 12 ? userText.substring(0, 12) + '...' : userText
  }

  targetSession.messages.push({ id: Date.now(), role: 'user', text: userText })
  currentInput.value = ''
  loadingSessions.value.add(targetSessionId)
  saveSessions()
  scrollToBottom()

  try {
    const response = await axios.get('/api/ai/chat', { 
      params: { 
        prompt: userText,
        chatId: targetSessionId
      } 
    })
    const reply = response.data?.reply || response.data || '（暂未连接到实际后端，这是一个模拟的回复。）'
    // 回复到来后，依然用锁定的 ID 找到正确的会话写入
    const session = findSession(targetSessionId)
    if (session) {
      session.messages.push({ id: Date.now(), role: 'assistant', text: reply })
    }
  } catch (error) {
    console.error('Failed to send message:', error)
    const session = findSession(targetSessionId)
    if (session) {
      session.messages.push({ 
        id: Date.now(), 
        role: 'assistant', 
        text: '由于后端服务未启动或接口未接通，这是一条模拟回复。' 
      })
    }
  }

  saveSessions()
  loadingSessions.value.delete(targetSessionId)
  scrollToBottom()
}
</script>

<template>
  <div class="chat-layout">
    <!-- 左侧：历史记录面板 -->
    <aside class="history-sidebar glass">
      <div class="sidebar-header">
        <button class="new-chat-btn" @click="createNewSession">
          <Plus :size="16" />
          <span>新建对话</span>
        </button>
      </div>
      
      <div class="history-list">
        <div 
          v-for="session in sessions" 
          :key="session.id"
          class="history-item"
          :class="{ active: session.id === activeSessionId }"
          @click="selectSession(session.id)"
        >
          <MessageSquare :size="16" class="icon" />
          <span class="history-title">{{ session.title }}</span>
          <button class="delete-btn" @click.stop="deleteSession(session.id)" title="删除对话">
            <Trash2 :size="14" />
          </button>
        </div>
      </div>
    </aside>

    <!-- 右侧：主体聊天区域 -->
    <div class="chat-container">
      <!-- Header -->
      <header class="chat-header glass">
        <div class="header-info">
          <div class="avatar-container ai-avatar">
            <Bot :size="20" />
          </div>
          <div>
            <h2 class="title">Spring AI 助手</h2>
            <p class="subtitle">
              <span class="status-dot"></span> Ollama qwen3.5:4b (ID: {{ activeSession?.id || '' }})
            </p>
          </div>
        </div>
      </header>

      <!-- Message List -->
      <div class="messages-list" ref="messagesContainer" v-if="activeSession">
        <div v-if="activeSession.messages.length === 0" class="empty-state">
          <Bot :size="48" class="empty-icon"/>
          <p>我是一个基于大模型的 AI 助手，请随时向我提问。</p>
        </div>

        <div v-for="msg in activeSession.messages" :key="msg.id" :class="['message-wrapper', msg.role]">
          <div class="avatar-container" :class="msg.role === 'assistant' ? 'ai-avatar' : 'user-avatar'">
            <Bot v-if="msg.role === 'assistant'" :size="18" />
            <User v-else :size="18" />
          </div>
          <div class="message-bubble glass">
            <p>{{ msg.text }}</p>
          </div>
        </div>
        
        <!-- Loading indicator -->
        <div v-if="loadingSessions.has(activeSession.id)" class="message-wrapper assistant">
          <div class="avatar-container ai-avatar">
            <Bot :size="18" />
          </div>
          <div class="message-bubble loading-bubble glass">
            <Loader2 class="spinner" :size="18" />
            <span>thinking...</span>
          </div>
        </div>
      </div>

      <!-- Input Area -->
      <div class="input-area glass">
        <div class="input-wrapper">
          <textarea 
            v-model="currentInput" 
            placeholder="给 AI 助手发送消息..." 
            @keydown.enter.prevent="sendMessage"
            rows="1"
          ></textarea>
          <button class="send-button" :disabled="!currentInput.trim() || isLoading" @click="sendMessage">
            <Send :size="18" />
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.chat-layout {
  display: flex;
  height: 100%;
  width: 100%;
  overflow: hidden;
}

/* History Sidebar Styles */
.history-sidebar {
  width: 260px;
  border-right: 1px solid var(--border-color);
  display: flex;
  flex-direction: column;
  background: rgba(var(--surface-color-rgb), 0.3);
  z-index: 5;
}

.sidebar-header {
  padding: 16px;
  border-bottom: 1px solid var(--border-color);
}

.new-chat-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  width: 100%;
  padding: 10px;
  border: 1px solid var(--border-color);
  background: var(--surface-color);
  color: var(--text-primary);
  border-radius: 8px;
  cursor: pointer;
  font-size: 0.95rem;
  font-weight: 500;
  transition: all 0.2s ease;
}

.new-chat-btn:hover {
  border-color: var(--primary-color);
  color: var(--primary-color);
  background: rgba(99, 102, 241, 0.05);
}

.history-list {
  flex: 1;
  overflow-y: auto;
  padding: 12px;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.history-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  border-radius: 8px;
  cursor: pointer;
  color: var(--text-secondary);
  border: 1px solid transparent;
  transition: all 0.2s ease;
}

.history-item:hover {
  background: var(--surface-color);
  color: var(--text-primary);
}

.history-item.active {
  background: var(--surface-color);
  border: 1px solid var(--border-color);
  color: var(--primary-color);
  box-shadow: var(--shadow-sm);
}

.delete-btn {
  display: none;
  align-items: center;
  justify-content: center;
  width: 28px;
  height: 28px;
  border: none;
  background: transparent;
  color: var(--text-secondary);
  border-radius: 6px;
  cursor: pointer;
  flex-shrink: 0;
  transition: all 0.15s ease;
}

.history-item:hover .delete-btn {
  display: flex;
}

.delete-btn:hover {
  background: rgba(239, 68, 68, 0.1);
  color: #ef4444;
}

.history-title {
  font-size: 0.9rem;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  flex: 1;
}

/* Original Chat Styles adapted inside .chat-container */
.chat-container {
  flex: 1;
  display: flex;
  flex-direction: column;
  position: relative;
  min-width: 0;
}

.chat-header {
  padding: 16px 24px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1px solid var(--border-color);
  z-index: 10;
  background: var(--surface-color);
}

.header-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.avatar-container {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 36px;
  height: 36px;
  border-radius: 50%;
  flex-shrink: 0;
}

.ai-avatar {
  background: linear-gradient(135deg, var(--primary-color), #818cf8);
  color: white;
  box-shadow: 0 2px 8px rgba(99, 102, 241, 0.4);
}

.user-avatar {
  background: var(--surface-color);
  border: 1px solid var(--border-color);
  color: var(--text-primary);
}

.title {
  font-size: 1.1rem;
  font-weight: 600;
  margin: 0 0 2px 0;
}

.subtitle {
  font-size: 0.8rem;
  color: var(--text-secondary);
  display: flex;
  align-items: center;
  gap: 6px;
  margin: 0;
}

.status-dot {
  width: 8px;
  height: 8px;
  background-color: #10b981;
  border-radius: 50%;
  box-shadow: 0 0 8px rgba(16, 185, 129, 0.6);
}

.messages-list {
  flex: 1;
  overflow-y: auto;
  padding: 24px;
  display: flex;
  flex-direction: column;
  gap: 24px;
  scroll-behavior: smooth;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  color: var(--text-secondary);
  opacity: 0.6;
}

.empty-icon {
  margin-bottom: 16px;
  color: var(--border-color);
}

.message-wrapper {
  display: flex;
  gap: 12px;
  max-width: 80%;
}

.message-wrapper.user {
  align-self: flex-end;
  flex-direction: row-reverse;
}

.message-bubble {
  padding: 12px 16px;
  border-radius: 16px;
  font-size: 0.95rem;
  line-height: 1.5;
  color: var(--text-primary);
  background-color: var(--surface-color);
  border: 1px solid var(--border-color);
  white-space: pre-wrap;
  /* 解决换行问题 */
  
}

.message-wrapper.user .message-bubble {
  background: var(--primary-color);
  color: white;
  border: none;
  border-top-right-radius: 4px;
}

.message-wrapper.assistant .message-bubble {
  border-top-left-radius: 4px;
}

.loading-bubble {
  display: flex;
  align-items: center;
  gap: 8px;
  color: var(--text-secondary);
}

.spinner {
  animation: spin 1s linear infinite;
}

@keyframes spin {
  100% { transform: rotate(360deg); }
}

.input-area {
  padding: 20px 24px;
  border-top: 1px solid var(--border-color);
  background: var(--surface-color);
}

.input-wrapper {
  display: flex;
  align-items: flex-end;
  gap: 12px;
  background: var(--bg-color);
  border: 1px solid var(--border-color);
  border-radius: 16px;
  padding: 8px 12px;
  transition: all 0.2s ease;
}

.input-wrapper:focus-within {
  border-color: var(--primary-color);
  box-shadow: 0 0 0 2px rgba(99, 102, 241, 0.2);
}

textarea {
  flex: 1;
  background: transparent;
  border: none;
  resize: none;
  padding: 8px 4px;
  font-size: 0.95rem;
  color: var(--text-primary);
  outline: none;
  font-family: inherit;
  min-height: 40px;
  max-height: 200px;
}

textarea::placeholder {
  color: var(--text-secondary);
}

.send-button {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 40px;
  border-radius: 12px;
  border: none;
  background: var(--primary-color);
  color: white;
  cursor: pointer;
  transition: all 0.2s ease;
  flex-shrink: 0;
}

.send-button:hover:not(:disabled) {
  background: var(--primary-hover);
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(99, 102, 241, 0.4);
}

.send-button:disabled {
  background: var(--border-color);
  color: var(--text-secondary);
  cursor: not-allowed;
}
</style>
