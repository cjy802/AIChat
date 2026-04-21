<script setup>
import { CloudUpload, FileText, Send, Loader2, Bot, User } from 'lucide-vue-next'
import { ref } from 'vue'

const currentFile = ref(null)
const isUploading = ref(false)
const inputMessage = ref('')
const chatLogs = ref([
  { id: 1, role: 'assistant', text: '您好，请先在左侧上传 PDF 文档，之后可以直接向我提问关于文档的内容。' }
])

const handleFileUpload = (e) => {
  const file = e.target.files[0]
  if (!file) return
  if (file.type !== 'application/pdf') {
    alert('请上传 PDF 格式的文件！')
    return
  }

  isUploading.value = true
  // Mock upload delay
  setTimeout(() => {
    currentFile.value = file
    isUploading.value = false
    chatLogs.value.push({ 
      id: Date.now(), 
      role: 'assistant', 
      text: `我已经阅读了《${file.name}》，您可以开始提问了！` 
    })
  }, 1500)
}

const sendMessage = () => {
  if (!inputMessage.value.trim()) return
  
  const userText = inputMessage.value.trim()
  chatLogs.value.push({ id: Date.now(), role: 'user', text: userText })
  inputMessage.value = ''
  
  // Mock thinking
  setTimeout(() => {
    if (!currentFile.value) {
      chatLogs.value.push({ id: Date.now(), role: 'assistant', text: '您还没有上传任何 PDF 文档哦，我无法提供针对性的回答。' })
    } else {
      chatLogs.value.push({ 
        id: Date.now(), 
        role: 'assistant', 
        text: `根据您上传的《${currentFile.value.name}》分析，由于这是一个演示，所以您的文档实际上并未发往云端。您可以修改代码以接入真实的文心一言或 Qwen 接口提取信息。` 
      })
    }
  }, 1000)
}
</script>

<template>
  <div class="chatpdf-container">
    
    <!-- Left Panel: PDF Viewer / Uploader -->
    <div class="pdf-panel glass">
      <div v-if="!currentFile" class="upload-area">
        <label class="upload-box glass">
          <input type="file" accept=".pdf" @change="handleFileUpload" hidden />
          <CloudUpload v-if="!isUploading" :size="48" class="icon" />
          <Loader2 v-else :size="48" class="icon spin" />
          <h3 v-if="!isUploading">点击或拖拽上传 PDF</h3>
          <h3 v-else>正在解析文档中...</h3>
          <p v-if="!isUploading">支持最大 50MB 的 PDF 文件</p>
        </label>
      </div>
      <div v-else class="pdf-viewer">
        <div class="viewer-header">
          <FileText class="icon" :size="20" />
          <span class="filename">{{ currentFile.name }}</span>
        </div>
        <div class="viewer-body">
          <div class="pdf-placeholder">
            <FileText :size="64" class="icon-muted" />
            <p>PDF 文件预览区域</p>
            <span class="text-sm">（在正式环境中这里可以通过 pdf.js 渲染文档内容）</span>
          </div>
        </div>
      </div>
    </div>

    <!-- Right Panel: Chat Interface -->
    <div class="chat-panel">
      <header class="chat-header glass">
        <h3>📄 文档对话助手</h3>
        <p class="subtitle" v-if="currentFile">基于 {{ currentFile.name }} 提供智能回答</p>
      </header>

      <div class="messages-area">
        <div v-for="msg in chatLogs" :key="msg.id" :class="['message', msg.role]">
          <div class="avatar" :class="msg.role">
            <Bot v-if="msg.role === 'assistant'" :size="16" />
            <User v-else :size="16" />
          </div>
          <div class="bubble glass" :class="msg.role">
            {{ msg.text }}
          </div>
        </div>
      </div>

      <div class="input-area glass">
        <div class="input-wrapper">
          <textarea 
            v-model="inputMessage" 
            placeholder="询问关于文档的问题..." 
            @keydown.enter.prevent="sendMessage"
            rows="2"
          ></textarea>
          <button class="send-btn" @click="sendMessage" :disabled="!inputMessage.trim()">
            <Send :size="18" />
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.chatpdf-container {
  display: flex;
  height: 100%;
  width: 100%;
  background: var(--bg-color);
  gap: 20px;
  padding: 20px;
}

.pdf-panel {
  flex: 1;
  border-radius: 16px;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  border: 1px solid var(--border-color);
  background: var(--surface-color);
}

.upload-area {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
}

.upload-box {
  width: 100%;
  max-width: 400px;
  height: 300px;
  border: 2px dashed var(--border-color);
  border-radius: 16px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s;
}

.upload-box:hover {
  border-color: var(--primary-color);
  background: rgba(var(--surface-color-rgb), 0.8);
}

.icon { color: var(--primary-color); margin-bottom: 16px; }
.spin { animation: spin 1s linear infinite; }
.icon-muted { color: var(--border-color); margin-bottom: 20px; }

@keyframes spin { 100% { transform: rotate(360deg); } }

.upload-box h3 {
  font-size: 1.2rem;
  color: var(--text-primary);
  margin-bottom: 8px;
}

.upload-box p {
  color: var(--text-secondary);
  font-size: 0.9rem;
}

.pdf-viewer {
  display: flex;
  flex-direction: column;
  height: 100%;
}

.viewer-header {
  padding: 16px 20px;
  border-bottom: 1px solid var(--border-color);
  display: flex;
  align-items: center;
  gap: 12px;
  background: rgba(var(--surface-color-rgb), 0.5);
}

.filename {
  font-weight: 600;
  color: var(--text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.viewer-body {
  flex: 1;
  background: var(--bg-color);
  display: flex;
  align-items: center;
  justify-content: center;
}

.pdf-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  color: var(--text-secondary);
}

.text-sm {
  font-size: 0.85rem;
  margin-top: 8px;
  opacity: 0.7;
}

.chat-panel {
  width: 400px;
  border-radius: 16px;
  display: flex;
  flex-direction: column;
  border: 1px solid var(--border-color);
  background: var(--surface-color);
  overflow: hidden;
}

.chat-header {
  padding: 16px 20px;
  border-bottom: 1px solid var(--border-color);
}

.chat-header h3 {
  margin: 0 0 4px 0;
  font-size: 1.1rem;
  color: var(--text-primary);
}

.chat-header .subtitle {
  margin: 0;
  font-size: 0.8rem;
  color: var(--text-secondary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.messages-area {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.message {
  display: flex;
  gap: 12px;
  max-width: 90%;
}

.message.user {
  align-self: flex-end;
  flex-direction: row-reverse;
}

.avatar {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.avatar.assistant {
  background: var(--primary-color);
  color: white;
}

.avatar.user {
  background: var(--border-color);
  color: var(--text-primary);
}

.bubble {
  padding: 12px 16px;
  border-radius: 12px;
  font-size: 0.95rem;
  line-height: 1.5;
}

.bubble.user {
  background: var(--primary-color);
  color: white;
  border-top-right-radius: 4px; border: none;
}

.bubble.assistant {
  background: var(--bg-color);
  color: var(--text-primary);
  border: 1px solid var(--border-color);
  border-top-left-radius: 4px;
}

.input-area {
  padding: 16px;
  border-top: 1px solid var(--border-color);
}

.input-wrapper {
  display: flex;
  align-items: flex-end;
  gap: 10px;
  background: var(--bg-color);
  border: 1px solid var(--border-color);
  border-radius: 12px;
  padding: 8px 12px;
}

.input-wrapper:focus-within {
  border-color: var(--primary-color);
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
  width: 36px;
  height: 36px;
  border-radius: 8px;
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
}
</style>
