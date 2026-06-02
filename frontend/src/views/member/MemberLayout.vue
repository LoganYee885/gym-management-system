<template>
  <el-container class="member-layout">
    <el-header class="member-header">
      <div class="header-left">
        <div class="brand">
          <span class="brand-icon">🏋️</span>
          <span class="brand-title">健身房会员中心</span>
        </div>
        <el-menu mode="horizontal" :default-active="route.path" router class="header-menu">
          <el-menu-item index="/member/profile">
            <el-icon><User /></el-icon>
            <span>个人中心</span>
          </el-menu-item>
          <el-menu-item index="/member/courses">
            <el-icon><Reading /></el-icon>
            <span>课程报名</span>
          </el-menu-item>
          <el-menu-item index="/member/my-enrollments">
            <el-icon><List /></el-icon>
            <span>我的报名</span>
          </el-menu-item>
          <el-menu-item index="/member/chat">
            <el-icon><ChatDotRound /></el-icon>
            <span>AI 助手</span>
          </el-menu-item>
          <el-menu-item index="/member/checkin">
            <el-icon><Calendar /></el-icon>
            <span>签到打卡</span>
          </el-menu-item>
          <el-menu-item index="/member/training">
            <el-icon><Notebook /></el-icon>
            <span>训练记录</span>
          </el-menu-item>
          <el-menu-item index="/member/renewal">
            <el-icon><Wallet /></el-icon>
            <span>会员续费</span>
          </el-menu-item>
          <el-menu-item index="/member/pt-booking">
            <el-icon><Timer /></el-icon>
            <span>私教预约</span>
          </el-menu-item>
        </el-menu>
      </div>
      <div class="header-right">
        <el-icon :size="20" style="cursor:pointer" @click="toggleDark">
          <Sunny v-if="isDark" />
          <Moon v-else />
        </el-icon>
        <el-badge :value="unreadCount" :hidden="unreadCount === 0" :max="99" class="notif-badge">
          <el-icon :size="20" style="cursor:pointer" @click="router.push('/member/notifications')"><Bell /></el-icon>
        </el-badge>
        <el-avatar :size="32" :icon="UserFilled" />
        <span class="user-name">{{ authStore.name }}</span>
        <el-divider direction="vertical" />
        <el-button type="danger" text @click="handleLogout">退出登录</el-button>
      </div>
    </el-header>
    <el-main class="member-content">
      <router-view v-slot="{ Component }">
        <transition name="fade" mode="out-in">
          <component :is="Component" />
        </transition>
      </router-view>
    </el-main>
  </el-container>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/store/auth'
import { Bell, Sunny, Moon } from '@element-plus/icons-vue'
import { getUnreadCount } from '@/api/notification'
import { useDarkMode } from '@/composables/useDarkMode'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()
const unreadCount = ref(0)
const { isDark, toggle: toggleDark } = useDarkMode()

async function loadUnread() {
  try {
    const res = await getUnreadCount()
    unreadCount.value = res.data
  } catch { /* handled */ }
}

function handleLogout() {
  authStore.logout()
  router.push('/member/login')
}

let unreadTimer: ReturnType<typeof setInterval> | null = null

onMounted(() => { loadUnread(); unreadTimer = setInterval(loadUnread, 30000) })
onUnmounted(() => { if (unreadTimer) clearInterval(unreadTimer) })
</script>

<style scoped>
.member-layout {
  height: 100vh;
  flex-direction: column;
}

.member-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1px solid var(--border-light);
  background: #fff;
  padding: 0 28px;
  height: 56px;
  box-shadow: var(--shadow-sm);
  z-index: 10;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 28px;
}

.brand {
  display: flex;
  align-items: center;
  gap: 8px;
}

.brand-icon {
  font-size: 22px;
}

.brand-title {
  font-size: 16px;
  font-weight: 700;
  color: var(--text-primary);
  letter-spacing: -0.3px;
}

.header-menu {
  border-bottom: none !important;
}

.header-menu :deep(.el-menu-item) {
  height: 56px;
  line-height: 56px;
  font-size: 14px;
  border-bottom: 2px solid transparent;
  transition: all 0.2s ease;
}

.header-menu :deep(.el-menu-item.is-active) {
  border-bottom-color: var(--primary-color);
  color: var(--primary-color);
  font-weight: 600;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 10px;
}

.user-name {
  font-size: 14px;
  color: var(--text-regular);
  font-weight: 500;
}

.member-content {
  background: var(--bg-page);
  overflow-y: auto;
  padding: 20px 28px;
}
</style>
