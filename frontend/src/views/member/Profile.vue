<template>
  <div class="profile-container">
    <div class="page-header">
      <h3>个人中心</h3>
    </div>

    <div class="profile-grid">
      <div class="profile-form-card">
        <el-card shadow="hover" v-loading="loading">
          <template #header>
            <span class="card-title">个人资料</span>
          </template>
          <el-form :model="form" label-width="80px">
            <el-form-item label="头像">
              <div class="avatar-upload">
                <el-avatar :size="72" :src="avatarPreview || undefined">
                  <span style="font-size:24px">{{ form.name?.[0] || '?' }}</span>
                </el-avatar>
                <label class="avatar-upload-btn">
                  <input type="file" accept="image/*" @change="handleAvatarChange" hidden />
                  <span>更换头像</span>
                </label>
                <span class="avatar-reset-btn" @click="handleResetAvatar">重置</span>
              </div>
            </el-form-item>
            <el-form-item label="会员账号">
              <el-input v-model="form.username" disabled />
            </el-form-item>
            <el-form-item label="姓名">
              <el-input v-model="form.name" placeholder="请输入姓名" />
            </el-form-item>
            <el-form-item label="电话">
              <el-input v-model="form.phone" placeholder="请输入电话" />
            </el-form-item>
            <el-form-item label="年龄">
              <el-input-number v-model="form.age" :min="1" :max="120" style="width:100%" />
            </el-form-item>
            <el-form-item label="性别">
              <el-select v-model="form.gender" style="width:100%">
                <el-option label="男" value="MALE" />
                <el-option label="女" value="FEMALE" />
              </el-select>
            </el-form-item>
            <el-form-item label="新密码">
              <el-input v-model="form.password" type="password" show-password placeholder="留空不修改密码" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="submitting" @click="handleSave" style="width:100%">
                保存修改
              </el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </div>

      <div class="profile-card-column">
        <div class="membership-card">
          <div class="card-header">
            <span class="card-brand">Gym Membership</span>
            <span class="card-type" :class="cardTypeClass">{{ cardTypeMap[form.cardType] || '未激活' }}</span>
          </div>
          <div class="card-body">
            <div class="card-member-name">{{ form.name || '--' }}</div>
            <div class="card-member-id">@{{ form.username || '--' }}</div>
            <div style="display:flex;gap:24px;margin-top:6px">
              <div>
                <div style="font-size:10px;opacity:0.5">性别</div>
                <div style="font-size:14px;font-weight:500">{{ form.gender === 'MALE' ? '男' : form.gender === 'FEMALE' ? '女' : '--' }}</div>
              </div>
              <div>
                <div style="font-size:10px;opacity:0.5">电话</div>
                <div style="font-size:14px;font-weight:500">{{ form.phone || '--' }}</div>
              </div>
            </div>
          </div>
          <div class="card-footer">
            <div class="card-expiry">
              <div class="expiry-label">有效期至</div>
              <div class="expiry-date">{{ form.cardExpire || '--' }}</div>
            </div>
            <div style="font-size:24px;opacity:0.2">💪</div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getProfile, updateProfile, uploadAvatar, resetAvatar } from '@/api/member'
import { cardTypeMap } from '@/utils'

const loading = ref(false)
const submitting = ref(false)
const avatarPreview = ref('')
const form = reactive<any>({
  username: '', name: '', phone: '', age: null, gender: '', cardType: '', cardExpire: '', password: '', avatar: '',
})

const cardTypeClass = computed(() => {
  const map: Record<string, string> = {
    '年卡': 'type-year', '季卡': 'type-season', '月卡': 'type-month', '次卡': 'type-time',
    'YEAR': 'type-year', 'SEASON': 'type-season', 'MONTH': 'type-month', 'TIME': 'type-time',
  }
  return map[form.cardType] || 'type-time'
})

async function loadProfile() {
  loading.value = true
  try {
    const res = await getProfile()
    Object.assign(form, res.data, { password: '' })
    avatarPreview.value = res.data.avatar || ''
  } catch { /* handled */ } finally { loading.value = false }
}

function handleAvatarChange(e: Event) {
  const file = (e.target as HTMLInputElement).files?.[0]
  if (!file) return
  if (file.size > 5 * 1024 * 1024) {
    ElMessage.warning('图片不能超过 5MB')
    return
  }
  const img = new Image()
  img.onload = async () => {
    const canvas = document.createElement('canvas')
    const max = 200
    let w = img.width, h = img.height
    if (w > h) { w = max; h = Math.round(img.height * max / img.width) }
    else { h = max; w = Math.round(img.width * max / img.height) }
    canvas.width = w; canvas.height = h
    canvas.getContext('2d')!.drawImage(img, 0, 0, w, h)
    const base64 = canvas.toDataURL('image/jpeg', 0.8)
    avatarPreview.value = base64
    try {
      await uploadAvatar(base64)
      ElMessage.success('头像已更新')
    } catch { /* handled */ }
  }
  img.src = URL.createObjectURL(file)
}

async function handleResetAvatar() {
  try {
    await ElMessageBox.confirm('确定要重置头像吗？', '提示', { type: 'warning' })
    await resetAvatar()
    avatarPreview.value = ''
    ElMessage.success('头像已重置')
  } catch { /* cancelled */ }
}

async function handleSave() {
  submitting.value = true
  try {
    await updateProfile({
      name: form.name,
      phone: form.phone,
      age: form.age,
      gender: form.gender,
      password: form.password || undefined,
    })
    ElMessage.success('保存成功')
    form.password = ''
    loadProfile()
  } catch { /* handled */ } finally { submitting.value = false }
}

onMounted(loadProfile)
</script>

<style scoped>
.profile-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 24px;
  align-items: start;
}

@media (max-width: 860px) {
  .profile-grid {
    grid-template-columns: 1fr;
  }
}

.profile-form-card :deep(.el-card__header) {
  padding: 14px 20px;
  border-bottom: 1px solid var(--border-light);
}

.card-title {
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary);
}

.profile-card-column {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.avatar-upload {
  display: flex;
  align-items: center;
  gap: 16px;
}

.avatar-upload-btn {
  font-size: 13px;
  color: var(--primary-color);
  cursor: pointer;
  transition: opacity 0.15s;
}

.avatar-upload-btn:hover { opacity: 0.7; }
.avatar-reset-btn {
  font-size: 12px;
  color: var(--text-muted);
  cursor: pointer;
  margin-left: 8px;
}
.avatar-reset-btn:hover { color: var(--el-color-danger); }
</style>
