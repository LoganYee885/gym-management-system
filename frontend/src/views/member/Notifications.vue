<template>
  <div>
    <div class="page-header">
      <h3>消息通知</h3>
      <el-button v-if="hasUnread" type="primary" text @click="handleMarkAll">全部标记已读</el-button>
    </div>
    <div v-loading="loading">
      <div v-if="tableData.length === 0">
        <el-empty description="暂无通知" />
      </div>
      <div v-else class="notif-list">
        <div
          v-for="item in tableData"
          :key="item.id"
          class="notif-item"
          :class="{ 'notif-unread': !item.isRead }"
          @click="handleRead(item)"
        >
          <div class="notif-dot" v-if="!item.isRead" />
          <div class="notif-content">
            <div class="notif-title">
              {{ item.title }}
              <el-tag size="small" :type="typeTag(item.type)">{{ item.type }}</el-tag>
            </div>
            <div class="notif-body">{{ item.content }}</div>
            <div class="notif-time">{{ item.createTime }}</div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getMyNotifications, markAsRead, markAllAsRead } from '@/api/notification'

const loading = ref(false)
const tableData = ref<any[]>([])

const hasUnread = computed(() => tableData.value.some(n => !n.isRead))

function typeTag(t: string) { return t === 'SYSTEM' ? '' : t === 'COURSE' ? 'success' : 'warning' }

async function handleRead(item: any) {
  if (!item.isRead) {
    try {
      await markAsRead(item.id)
      item.isRead = true
    } catch { /* handled */ }
  }
}

async function handleMarkAll() {
  try {
    await markAllAsRead()
    tableData.value.forEach(n => n.isRead = true)
    ElMessage.success('已全部标记为已读')
  } catch { /* handled */ }
}

async function loadData() {
  loading.value = true
  try {
    const res = await getMyNotifications()
    tableData.value = res.data
  } catch { /* handled */ } finally { loading.value = false }
}

onMounted(loadData)
</script>

<style scoped>
.notif-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 16px 20px;
  background: #fff;
  border-radius: var(--radius-md);
  margin-bottom: 8px;
  cursor: pointer;
  transition: all 0.15s;
  border-left: 3px solid transparent;
}
.notif-item:hover { box-shadow: var(--shadow-sm); }
.notif-unread { border-left-color: var(--primary-color); background: #fafbff; }
.notif-dot {
  width: 8px; height: 8px;
  background: var(--primary-color);
  border-radius: 50%;
  margin-top: 6px;
  flex-shrink: 0;
}
.notif-content { flex: 1; min-width: 0; }
.notif-title { font-size: 14px; font-weight: 600; color: var(--text-primary); display: flex; align-items: center; gap: 8px; margin-bottom: 4px; }
.notif-body { font-size: 13px; color: var(--text-secondary); margin-bottom: 4px; }
.notif-time { font-size: 11px; color: var(--text-muted); }
</style>
