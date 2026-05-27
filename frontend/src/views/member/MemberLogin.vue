<template>
  <div class="login-container">
    <!-- 左侧：原版动画角色面板 -->
    <div class="login-left-panel">
      <div class="login-left-top">
        <div class="login-brand-mark">
          <svg width="28" height="28" viewBox="0 0 28 28" fill="none">
            <rect width="28" height="28" rx="7" fill="white" fill-opacity="0.15" />
            <path d="M7 14L12 9L17 14L12 19L7 14Z" fill="white" fill-opacity="0.9" />
            <path d="M13 14L18 9L21 12V16L18 19L13 14Z" fill="white" fill-opacity="0.5" />
          </svg>
        </div>
        <span class="login-brand-name">GymPro</span>
      </div>

      <div class="login-characters-area">
        <LoginCharacters
          :is-typing="isTyping"
          :show-password="showPassword"
          :password-length="form.password.length"
        />
      </div>

      <div class="login-left-footer">
        <a href="javascript:void(0)" @click="$router.push('/admin/login')">管理员登录</a>
        <a href="#">帮助中心</a>
      </div>

      <div class="login-decor-blur1" />
      <div class="login-decor-blur2" />
      <div class="login-decor-grid" />
    </div>

    <!-- 右侧：登录表单 -->
    <div class="login-form-side">
      <div class="login-card">
        <div class="login-logo">
          <div class="logo-icon">&#x1F3CB;&#xFE0F;</div>
          <h2>会员登录</h2>
          <p class="login-subtitle">健身房会员中心 · 欢迎回来</p>
        </div>
        <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
          <el-form-item label="账号" prop="username">
            <el-input
              v-model="form.username"
              placeholder="请输入会员账号"
              size="large"
              :prefix-icon="User"
              @focus="onUsernameFocus"
              @blur="onUsernameBlur"
            />
          </el-form-item>
          <el-form-item label="密码" prop="password">
            <el-input
              v-model="form.password"
              :type="showPassword ? 'text' : 'password'"
              placeholder="请输入密码"
              size="large"
              @keyup.enter="handleLogin"
              :prefix-icon="Lock"
            >
              <template #suffix>
                <span class="login-eye-toggle" @click="togglePassword">
                  <el-icon v-if="showPassword"><View /></el-icon>
                  <el-icon v-else><Hide /></el-icon>
                </span>
              </template>
            </el-input>
          </el-form-item>
          <div class="login-extra">
            <el-checkbox v-model="rememberMe" size="small">记住我</el-checkbox>
            <a class="forgot-link" href="javascript:void(0)" @click="handleForgotPassword">忘记密码</a>
          </div>
          <el-form-item>
            <el-button type="primary" size="large" style="width: 100%; height: 44px; font-size: 15px; letter-spacing: 4px;"
              :loading="loading" @click="handleLogin">
              登 录
            </el-button>
          </el-form-item>
        </el-form>
        <div class="login-link">
          <router-link to="/admin/login">转到管理员登录 &rarr;</router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, View, Hide } from '@element-plus/icons-vue'
import LoginCharacters from '@/components/LoginCharacters.vue'
import { loginApi } from '@/api/public'
import { useAuthStore } from '@/store/auth'

const router = useRouter()
const authStore = useAuthStore()
const loading = ref(false)
const rememberMe = ref(false)
const formRef = ref()

const isTyping = ref(false)
const showPassword = ref(false)

function onUsernameFocus() {
  isTyping.value = true
}
function onUsernameBlur() {
  isTyping.value = false
}
function togglePassword() {
  showPassword.value = !showPassword.value
}

const form = reactive({
  username: 'member1',
  password: '123456',
})

const rules = {
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
}

async function handleLogin() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    const res = await loginApi({ ...form, role: 'MEMBER' })
    authStore.setAuth(res.data.token, res.data.role, String(res.data.userId), res.data.name)
    ElMessage.success('登录成功')
    router.push('/member/profile')
  } catch {
    // error handled by interceptor
  } finally {
    loading.value = false
  }
}

function handleForgotPassword() {
  ElMessage.info('请联系前台管理员重置密码')
}
</script>
