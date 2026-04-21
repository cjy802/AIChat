<script setup>
import { Headset, Users, Send } from 'lucide-vue-next'
import { ref, onMounted } from 'vue'

const currentInput = ref('')
const selectedTicket = ref(1)

const tickets = ref([
  { id: 1, user: '张女士', subject: '产品使用说明', status: '待回复', time: '10:23', unread: 2 },
  { id: 2, user: '王先生', subject: '账号异常登录', status: '处理中', time: '09:45', unread: 0 },
  { id: 3, user: '李先生', subject: '退款申请', status: '已解决', time: '昨天', unread: 0 }
])

const conversation = ref([
  { id: 1, role: 'user', text: '您好，我不太明白这个高级功能怎么开启？' },
  { id: 2, role: 'assistant', text: '您好，张女士！我是智能客服。高级功能需要您前往设置 -> 偏好中开启。我也为您整理了一份指南，是否需要发送给您？' },
  { id: 3, role: 'user', text: '好的，请发给我，谢谢！' }
])

const sendMessage = () => {
  if (!currentInput.value.trim()) return
  conversation.value.push({ id: Date.now(), role: 'assistant', text: currentInput.value })
  currentInput.value = ''
}

const quickReplies = ['好的，马上为您处理。', '请问您还有其他疑问吗？', '非常感谢您的反馈！']

const useQuickReply = (text) => {
  currentInput.value = text
  sendMessage()
}
</script>

<template>
  <div class="cs-container">
    <div class="cs-sidebar glass">
      <div class="sidebar-header">
        <div class="title-wrap">
          <Headset class="icon" :size="20"/>
          <h3>客服台工作区</h3>
        </div>
      </div>
      <div class="ticket-list">
        <div 
          v-for="ticket in tickets" 
          :key="ticket.id" 
          class="ticket-item"
          :class="{ active: selectedTicket === ticket.id }"
          @click="selectedTicket = ticket.id"
        >
          <div class="ticket-top">
            <span class="ticket-user">{{ ticket.user }}</span>
            <span class="ticket-time">{{ ticket.time }}</span>
          </div>
          <div class="ticket-subject">{{ ticket.subject }}</div>
          <div class="ticket-bottom">
            <span class="status-badge" :class="{'pending': ticket.status === '待回复'}">{{ ticket.status }}</span>
            <span v-if="ticket.unread > 0" class="unread-badge">{{ ticket.unread }}</span>
          </div>
        </div>
      </div>
    </div>

    <!-- Main Chat Workspace -->
    <div class="cs-workspace">
      <header class="workspace-header glass">
        <div class="user-info">
          <div class="avatar-circle"><Users :size="20" /></div>
          <div>
            <h4>当前会话: {{ tickets.find(t => t.id === selectedTicket)?.user }}</h4>
            <span class="user-status">在线 | 会员用户</span>
          </div>
        </div>
      </header>

      <div class="chat-area">
        <div v-for="msg in conversation" :key="msg.id" :class="['message', msg.role]">
          <div class="message-content glass" :class="msg.role">
            {{ msg.text }}
          </div>
        </div>
      </div>

      <div class="input-area glass">
        <!-- Quick replies -->
        <div class="quick-replies">
          <button 
            v-for="(reply, idx) in quickReplies" :key="idx" 
            class="reply-chip"
            @click="useQuickReply(reply)"
          >
            {{ reply }}
          </button>
        </div>
        
        <div class="input-wrapper">
          <textarea 
            v-model="currentInput" 
            placeholder="回复客户消息，或输入快捷指令..." 
            @keydown.enter.prevent="sendMessage"
            rows="2"
          ></textarea>
          <button class="send-btn" :disabled="!currentInput.trim()" @click="sendMessage">
            <Send :size="18" />
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.cs-container {
  display: flex;
  height: 100%;
  width: 100%;
  overflow: hidden;
  background-color: var(--bg-color);
}

.cs-sidebar {
  width: 280px;
  border-right: 1px solid var(--border-color);
  display: flex;
  flex-direction: column;
  background: var(--surface-color);
  z-index: 2;
}

.sidebar-header {
  padding: 20px;
  border-bottom: 1px solid var(--border-color);
}

.title-wrap {
  display: flex;
  align-items: center;
  gap: 10px;
  color: var(--text-primary);
}

.title-wrap h3 {
  margin: 0;
  font-size: 1.1rem;
  font-weight: 600;
}

.icon { color: var(--primary-color); }

.ticket-list {
  flex: 1;
  overflow-y: auto;
  padding: 12px;
}

.ticket-item {
  padding: 16px;
  border-radius: 12px;
  margin-bottom: 8px;
  cursor: pointer;
  border: 1px solid transparent;
  transition: all 0.2s;
}

.ticket-item:hover {
  background: rgba(var(--surface-color-rgb), 0.5);
  border-color: var(--border-color);
}

.ticket-item.active {
  background: var(--surface-color);
  border-color: var(--primary-color);
  box-shadow: var(--shadow-sm);
}

.ticket-top {
  display: flex;
  justify-content: space-between;
  margin-bottom: 6px;
}

.ticket-user {
  font-weight: 600;
  color: var(--text-primary);
  font-size: 0.95rem;
}

.ticket-time {
  font-size: 0.8rem;
  color: var(--text-secondary);
}

.ticket-subject {
  font-size: 0.85rem;
  color: var(--text-secondary);
  margin-bottom: 12px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.ticket-bottom {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.status-badge {
  font-size: 0.75rem;
  padding: 2px 8px;
  border-radius: 12px;
  background: var(--border-color);
  color: var(--text-secondary);
}

.status-badge.pending {
  background: rgba(239, 68, 68, 0.1);
  color: #ef4444;
}

.unread-badge {
  background: var(--primary-color);
  color: white;
  font-size: 0.75rem;
  padding: 2px 6px;
  border-radius: 10px;
  font-weight: 600;
}

.cs-workspace {
  flex: 1;
  display: flex;
  flex-direction: column;
  position: relative;
}

.workspace-header {
  padding: 16px 24px;
  border-bottom: 1px solid var(--border-color);
  background: var(--surface-color);
  z-index: 1;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 16px;
}

.user-info h4 {
  margin: 0;
  font-size: 1.1rem;
  font-weight: 600;
  color: var(--text-primary);
}

.user-status {
  font-size: 0.85rem;
  color: #10b981;
}

.avatar-circle {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: rgba(99, 102, 241, 0.1);
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--primary-color);
}

.chat-area {
  flex: 1;
  padding: 24px;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.message {
  display: flex;
  max-width: 75%;
}

.message.user { align-self: flex-start; }
.message.assistant { align-self: flex-end; }

.message-content {
  padding: 12px 16px;
  border-radius: 16px;
  font-size: 0.95rem;
  line-height: 1.5;
}

.message-content.user {
  background: var(--surface-color);
  color: var(--text-primary);
  border: 1px solid var(--border-color);
  border-top-left-radius: 4px;
}

.message-content.assistant {
  background: var(--primary-color);
  color: white;
  border: none;
  border-top-right-radius: 4px;
}

.input-area {
  padding: 20px 24px;
  border-top: 1px solid var(--border-color);
  background: var(--surface-color);
}

.quick-replies {
  display: flex;
  gap: 10px;
  margin-bottom: 12px;
  overflow-x: auto;
  padding-bottom: 4px;
}

.reply-chip {
  padding: 6px 14px;
  border-radius: 16px;
  font-size: 0.85rem;
  background: transparent;
  border: 1px solid var(--border-color);
  color: var(--text-secondary);
  cursor: pointer;
  white-space: nowrap;
  transition: all 0.2s;
}

.reply-chip:hover {
  background: var(--border-color);
  color: var(--text-primary);
}

.input-wrapper {
  display: flex;
  align-items: flex-end;
  gap: 12px;
  background: var(--bg-color);
  border: 1px solid var(--border-color);
  border-radius: 12px;
  padding: 8px 12px;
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
  padding: 4px;
  font-size: 0.95rem;
  color: var(--text-primary);
  outline: none;
  font-family: inherit;
}

.send-btn {
  width: 40px;
  height: 40px;
  border-radius: 10px;
  border: none;
  background: var(--primary-color);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.2s;
  flex-shrink: 0;
}

.send-btn:disabled {
  background: var(--border-color);
  color: var(--text-secondary);
  cursor: not-allowed;
}

.send-btn:hover:not(:disabled) {
  background: var(--primary-hover);
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(99, 102, 241, 0.3);
}
</style>
