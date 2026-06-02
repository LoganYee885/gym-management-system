<template>
  <div class="chat-wrapper">
    <!-- Session sidebar -->
    <div class="chat-sidebar">
      <div class="sidebar-header">
        <span>历史对话</span>
        <el-button :icon="Plus" text size="small" @click="handleNewSession">新建</el-button>
      </div>
      <div class="session-list" v-loading="sessionsLoading">
        <div
          v-for="s in sessions"
          :key="s.id"
          class="session-item"
          :class="{ active: currentSessionId === s.id }"
          @click="selectSession(s)"
        >
          <div class="session-info">
            <div class="session-title">{{ s.title }}</div>
            <div class="session-time">{{ formatTime(s.updateTime || s.createTime) }}</div>
          </div>
          <el-icon class="session-delete" @click.stop="handleDeleteSession(s)" :size="14"><Close /></el-icon>
        </div>
        <el-empty v-if="!sessionsLoading && sessions.length === 0" description="暂无历史对话" :image-size="48" />
      </div>
    </div>

    <!-- Chat area -->
    <div class="chat-container">
      <div class="chat-header">
        <div class="chat-title">
          <div class="chat-ai-icon">🤖</div>
          <div>
            <div style="font-weight:600;font-size:16px">AI 健身助手</div>
            <div style="font-size:12px;color:#909399;font-weight:400">
              {{ currentSessionId ? `会话 #${currentSessionId}` : '新对话' }}
            </div>
          </div>
        </div>
      </div>

      <div class="chat-messages" ref="chatBox">
        <div v-if="messages.length === 0" class="chat-placeholder">
          <div class="placeholder-icon">💬</div>
          <div class="placeholder-text">向 AI 助手提问健身、饮食相关问题吧！</div>
          <div class="placeholder-hints">
            <span class="hint-chip" v-for="hint in hints" :key="hint" @click="sendHint(hint)">{{ hint }}</span>
          </div>
        </div>
        <div v-for="(msg, i) in messages" :key="i" class="message-item" :class="msg.role">
          <div class="message-meta">
            <div class="message-avatar" :style="msg.role === 'user' ? 'background:#ecf5ff;color:#409eff' : 'background:#f0f5ff;color:#667eea'">
              {{ msg.role === 'user' ? '👤' : '🤖' }}
            </div>
            <span>{{ msg.role === 'user' ? authStore.name || '我' : 'AI 助手' }}</span>
          </div>
          <div class="message-bubble">{{ msg.content }}</div>
          <div v-if="msg.role === 'assistant' && msg.suggestions && msg.suggestions.length > 0 && i === lastAssistantIndex"
               class="suggestions-box">
            <div class="suggest-label">💡 你可能还想问：</div>
            <div class="suggest-chips">
              <span class="hint-chip" v-for="s in msg.suggestions" :key="s" @click="sendHint(s)">{{ s }}</span>
            </div>
          </div>
        </div>
        <div v-if="sending" class="message-item assistant">
          <div class="message-meta">
            <div class="message-avatar" style="background:#f0f5ff;color:#667eea">🤖</div>
            <span>AI 助手</span>
          </div>
          <div class="message-bubble">
            <div class="typing-indicator">
              <span></span><span></span><span></span>
            </div>
          </div>
        </div>
      </div>

      <div class="chat-input-area">
        <el-input
          v-model="inputMsg"
          placeholder="输入你的问题，如：我该怎么减脂？"
          :rows="2"
          type="textarea"
          :disabled="sending"
          @keyup.enter.ctrl="handleSend"
          resize="none"
        />
        <el-button type="primary" :loading="sending" @click="handleSend" :disabled="!inputMsg.trim()" size="large">
          <el-icon><Promotion /></el-icon>
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, nextTick, onMounted } from 'vue'
import { Promotion, Plus, Close } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { chatAsk, getChatSessions, getChatMessages, deleteChatSession } from '@/api/member'
import { useAuthStore } from '@/store/auth'

const authStore = useAuthStore()
const messages = ref<{ role: string; content: string; suggestions?: string[] }[]>([])
const inputMsg = ref('')
const sending = ref(false)
const chatBox = ref<HTMLElement>()
const currentSessionId = ref<number | null>(null)
const sessions = ref<any[]>([])
const sessionsLoading = ref(false)

const lastAssistantIndex = computed(() => {
  for (let i = messages.value.length - 1; i >= 0; i--) {
    if (messages.value[i].role === 'assistant') return i
  }
  return -1
})

const hints = [
  '如何制定减脂计划？',
  '增肌训练怎么安排？',
  '健身饮食有什么建议？',
  '新手该从哪些动作开始？',
  '如何提高跑步耐力？',
]

function formatTime(t: string) {
  if (!t) return ''
  const d = new Date(t)
  const now = new Date()
  const diff = now.getTime() - d.getTime()
  if (diff < 3600000) return Math.floor(diff / 60000) + '分钟前'
  if (diff < 86400000) return Math.floor(diff / 3600000) + '小时前'
  return d.toLocaleDateString('zh-CN', { month: 'short', day: 'numeric' })
}

async function handleSend() {
  const text = inputMsg.value.trim()
  if (!text || sending.value) return

  messages.value.push({ role: 'user', content: text })
  inputMsg.value = ''
  await scrollToBottom()

  sending.value = true
  try {
    const res = await chatAsk({ sessionId: currentSessionId.value, message: text })
    const reply = res.data.reply
    const sessionId = res.data.sessionId
    if (sessionId) {
      currentSessionId.value = sessionId
      loadSessions()
    }
    messages.value.push({ role: 'assistant', content: reply, suggestions: res.data.suggestions || [] })
  } catch { /* handled */ } finally {
    sending.value = false
    await scrollToBottom()
  }
}

function sendHint(hint: string) {
  inputMsg.value = hint
  handleSend()
}

async function handleNewSession() {
  currentSessionId.value = null
  messages.value = []
}

async function handleDeleteSession(session: any) {
  try {
    await ElMessageBox.confirm('确定删除此对话？', '删除确认', { type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消' })
  } catch { return }
  try {
    await deleteChatSession(session.id)
    ElMessage.success('已删除')
    if (currentSessionId.value === session.id) {
      currentSessionId.value = null
      messages.value = []
    }
    loadSessions()
  } catch { /* handled */ }
}

async function selectSession(session: any) {
  currentSessionId.value = session.id
  messages.value = []
  try {
    const res = await getChatMessages(session.id)
    messages.value = res.data.map((m: any) => ({ role: m.role, content: m.content }))
    await scrollToBottom()
  } catch { /* handled */ }
}

async function scrollToBottom() {
  await nextTick()
  if (chatBox.value) {
    chatBox.value.scrollTop = chatBox.value.scrollHeight
  }
}

async function loadSessions() {
  sessionsLoading.value = true
  try {
    const res = await getChatSessions()
    sessions.value = res.data
  } catch { /* handled */ } finally { sessionsLoading.value = false }
}

onMounted(loadSessions)
</script>

<style scoped>
.chat-wrapper {
  display: flex;
  height: calc(100vh - 130px);
  gap: 0;
  border-radius: var(--radius-lg);
  overflow: hidden;
  box-shadow: var(--shadow-sm);
}

/* ---- Hint chip (shared) ---- */
.hint-chip {
  padding: 8px 16px;
  background: var(--bg-page);
  border: 1px solid var(--border-light);
  border-radius: 10px;
  font-size: 13px;
  color: var(--text-regular);
  cursor: pointer;
  transition: all var(--transition-fast);
  box-shadow: var(--shadow-sm);
  white-space: nowrap;
}
.hint-chip:hover {
  border-color: var(--primary-color);
  color: var(--primary-color);
  background: rgba(64, 158, 255, 0.08);
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.15);
}

/* ---- Sidebar ---- */
.chat-sidebar {
  width: 240px;
  background: var(--bg-card);
  border-right: 1px solid var(--border-light);
  display: flex;
  flex-direction: column;
  flex-shrink: 0;
}

@media (max-width: 768px) {
  .chat-wrapper { flex-direction: column; }
  .chat-sidebar { width: 100%; max-height: 200px; }
}

.sidebar-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 14px 16px;
  font-size: 14px;
  font-weight: 600;
  color: var(--text-primary);
  border-bottom: 1px solid var(--border-light);
}

.session-list {
  flex: 1;
  overflow-y: auto;
  padding: 6px;
}

.session-item {
  display: flex;
  align-items: center;
  padding: 10px 12px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.15s;
  margin-bottom: 2px;
}

.session-item:hover {
  background: rgba(64, 158, 255, 0.06);
}

.session-item.active {
  background: rgba(64, 158, 255, 0.1);
}

.session-info {
  flex: 1;
  min-width: 0;
}

.session-title {
  font-size: 13px;
  font-weight: 500;
  color: var(--text-regular);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  margin-bottom: 2px;
}

.session-item.active .session-title {
  color: var(--primary-color);
}

.session-time {
  font-size: 11px;
  color: var(--text-muted);
}

.session-delete {
  flex-shrink: 0;
  color: var(--text-muted);
  opacity: 0;
  transition: opacity 0.15s;
  margin-left: 4px;
}

.session-item:hover .session-delete {
  opacity: 1;
}

.session-delete:hover {
  color: var(--danger-color);
}

/* ---- Chat ---- */
.chat-container {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.chat-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 13px 20px;
  background: var(--bg-card);
  border-bottom: 1px solid var(--border-light);
}

.chat-title {
  display: flex;
  align-items: center;
  gap: 10px;
}

.chat-ai-icon {
  width: 36px;
  height: 36px;
  border-radius: 10px;
  background: linear-gradient(135deg, #667eea, #764ba2);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  background: #f7f8fc;
}

.chat-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  color: var(--text-muted);
  gap: 16px;
}

.placeholder-icon { font-size: 56px; opacity: 0.6; }
.placeholder-text { font-size: 14px; }

.placeholder-hints {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  justify-content: center;
  margin-top: 8px;
}

.message-item {
  margin-bottom: 20px;
  display: flex;
  flex-direction: column;
  animation: msgSlideIn 0.3s ease;
}

.message-item.user {
  align-items: flex-end;
}

.message-item.user .message-bubble {
  background: linear-gradient(135deg, var(--primary-color), var(--primary-dark));
  color: #fff;
  border-bottom-right-radius: 4px;
}

.message-item.user .message-meta {
  flex-direction: row-reverse;
}

.message-item.assistant {
  align-items: flex-start;
}

.message-item.assistant .message-bubble {
  background: #fff;
  border: 1px solid var(--border-color);
  border-bottom-left-radius: 4px;
  box-shadow: var(--shadow-sm);
}

.message-meta {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 6px;
  font-size: 12px;
  color: var(--text-muted);
}

.message-avatar {
  width: 26px;
  height: 26px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
}

.message-bubble {
  max-width: 72%;
  padding: 12px 16px;
  border-radius: 16px;
  font-size: 14px;
  line-height: 1.65;
  white-space: pre-wrap;
  word-break: break-word;
}

.typing-indicator {
  display: flex;
  gap: 5px;
  padding: 14px 18px;
}

.typing-indicator span {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #c0c4cc;
  animation: typingBounce 1.4s ease infinite both;
}

.typing-indicator span:nth-child(1) { animation-delay: 0s; }
.typing-indicator span:nth-child(2) { animation-delay: 0.2s; }
.typing-indicator span:nth-child(3) { animation-delay: 0.4s; }

.chat-input-area {
  padding: 14px 20px;
  background: var(--bg-card);
  border-top: 1px solid var(--border-light);
  display: flex;
  gap: 12px;
  align-items: flex-end;
}

.suggestions-box {
  margin-top: 10px;
  margin-left: 34px;
  padding: 12px 14px;
  background: var(--bg-card);
  border: 1px solid var(--border-light);
  border-radius: 12px;
}

.suggest-label {
  font-size: 12px;
  color: var(--text-muted);
  margin-bottom: 8px;
}

.suggest-chips {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

@keyframes msgSlideIn {
  from { opacity: 0; transform: translateY(8px); }
  to { opacity: 1; transform: translateY(0); }
}

@keyframes typingBounce {
  0%, 60%, 100% { transform: translateY(0); }
  30% { transform: translateY(-8px); }
}
</style>
