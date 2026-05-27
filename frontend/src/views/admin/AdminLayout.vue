<template>
  <el-container class="admin-layout">
    <el-aside class="admin-sidebar" width="220px">
      <div class="sidebar-brand">
        <div class="brand-icon">💪</div>
        <div class="brand-text">
          <span class="brand-title">健身房管理</span>
          <span class="brand-sub">Management System</span>
        </div>
      </div>
      <el-menu
        :default-active="route.path"
        background-color="transparent"
        text-color="#a8b5c8"
        active-text-color="#fff"
        router
      >
        <el-menu-item index="/admin/dashboard">
          <el-icon><DataAnalysis /></el-icon>
          <span>管理员主页</span>
        </el-menu-item>
        <el-menu-item index="/admin/member-card">
          <el-icon><CreditCard /></el-icon>
          <span>会员卡查询</span>
        </el-menu-item>
        <el-menu-item index="/admin/members">
          <el-icon><User /></el-icon>
          <span>会员管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/employees">
          <el-icon><Avatar /></el-icon>
          <span>员工管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/equipment">
          <el-icon><ShoppingCart /></el-icon>
          <span>器材管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/courses">
          <el-icon><Reading /></el-icon>
          <span>课程管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/enrollments">
          <el-icon><List /></el-icon>
          <span>报名管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/operation-logs">
          <el-icon><Tickets /></el-icon>
          <span>操作日志</span>
        </el-menu-item>
        <el-menu-item index="/admin/checkins">
          <el-icon><Calendar /></el-icon>
          <span>签到管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/training-records">
          <el-icon><Notebook /></el-icon>
          <span>训练记录</span>
        </el-menu-item>
        <el-menu-item index="/admin/renewals">
          <el-icon><Wallet /></el-icon>
          <span>续费管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/pt-bookings">
          <el-icon><Timer /></el-icon>
          <span>私教预约</span>
        </el-menu-item>
        <el-menu-item index="/admin/notifications">
          <el-icon><Bell /></el-icon>
          <span>通知管理</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container class="admin-main">
      <el-header class="admin-header">
        <div class="header-left">
          <el-icon><Fold /></el-icon>
        </div>
        <div class="header-right">
          <el-icon :size="20" style="cursor:pointer" @click="toggleDark">
            <Sunny v-if="isDark" />
            <Moon v-else />
          </el-icon>
          <div class="user-info">
            <el-avatar :size="32" :icon="UserFilled" />
            <span class="user-name">{{ authStore.name }}</span>
          </div>
          <el-button type="danger" text @click="handleLogout">退出登录</el-button>
        </div>
      </el-header>
      <el-main class="admin-content">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/store/auth'
import { Sunny, Moon } from '@element-plus/icons-vue'
import { useDarkMode } from '@/composables/useDarkMode'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()
const { isDark, toggle: toggleDark } = useDarkMode()

function handleLogout() {
  authStore.logout()
  router.push('/admin/login')
}
</script>

<style scoped>
.admin-layout {
  height: 100vh;
}

.admin-sidebar {
  background: linear-gradient(180deg, #1a2436 0%, #1e2d42 100%);
  overflow-y: auto;
  overflow-x: hidden;
  border-right: 1px solid rgba(255, 255, 255, 0.05);
}

.sidebar-brand {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 20px 18px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);
  margin-bottom: 4px;
}

.brand-icon {
  width: 38px;
  height: 38px;
  background: linear-gradient(135deg, var(--primary-color), #6c63ff);
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  flex-shrink: 0;
}

.brand-text {
  display: flex;
  flex-direction: column;
}

.brand-title {
  color: #fff;
  font-size: 15px;
  font-weight: 700;
  letter-spacing: 0.5px;
}

.brand-sub {
  color: #5a6d86;
  font-size: 10px;
  letter-spacing: 0.8px;
  text-transform: uppercase;
}

.admin-sidebar :deep(.el-menu) {
  border-right: none;
  background: transparent;
}

.admin-sidebar :deep(.el-menu-item) {
  margin: 2px 8px;
  border-radius: 8px;
  height: 44px;
  line-height: 44px;
  font-size: 14px;
  transition: all 0.2s ease;
}

.admin-sidebar :deep(.el-menu-item:hover) {
  background: rgba(255, 255, 255, 0.06);
  color: #dfe6f0;
}

.admin-sidebar :deep(.el-menu-item.is-active) {
  background: linear-gradient(135deg, var(--primary-color), #5b8def);
  color: #fff;
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.3);
}

.admin-main {
  flex-direction: column;
}

.admin-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1px solid var(--border-light);
  background: #fff;
  padding: 0 24px;
  height: 56px;
  box-shadow: var(--shadow-sm);
  z-index: 10;
}

.header-left {
  display: flex;
  align-items: center;
  color: var(--text-secondary);
  font-size: 18px;
  cursor: pointer;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
}

.user-name {
  font-size: 14px;
  color: var(--text-regular);
  font-weight: 500;
}

.admin-content {
  background: var(--bg-page);
  overflow-y: auto;
  padding: 20px 24px;
}
</style>
