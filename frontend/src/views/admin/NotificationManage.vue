<template>
  <div>
    <div class="page-header">
      <h3>通知管理</h3>
      <el-button type="primary" @click="dialogVisible = true" :icon="Plus">发送通知</el-button>
    </div>

    <div class="table-wrapper">
      <el-table :data="tableData" stripe v-loading="loading" style="width:100%">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="title" label="标题" width="200" />
        <el-table-column prop="content" label="内容" show-overflow-tooltip />
        <el-table-column label="类型" width="90">
          <template #default="{ row }">
            <el-tag size="small" :type="typeTag(row.type)">{{ row.type }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="范围" width="100">
          <template #default="{ row }">{{ row.memberId ? '指定会员' : '所有会员' }}</template>
        </el-table-column>
        <el-table-column prop="createTime" label="发送时间" width="160" />
        <template #empty><el-empty description="暂无通知" /></template>
      </el-table>
    </div>
    <el-pagination v-if="total > 0" v-model:current-page="page" :page-size="pageSize" :total="total"
      layout="total, prev, pager, next" style="margin-top:16px;justify-content:flex-end" @current-change="loadData" />

    <el-dialog v-model="dialogVisible" title="发送通知" width="500px" :close-on-click-modal="false">
      <el-form :model="form" label-width="80px">
        <el-form-item label="标题">
          <el-input v-model="form.title" placeholder="通知标题" />
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="form.type" style="width:100%">
            <el-option label="系统通知" value="SYSTEM" />
            <el-option label="课程通知" value="COURSE" />
            <el-option label="活动通知" value="ACTIVITY" />
          </el-select>
        </el-form-item>
        <el-form-item label="目标会员">
          <el-input v-model="form.memberId" placeholder="会员ID，留空则发给所有会员" />
        </el-form-item>
        <el-form-item label="内容">
          <el-input v-model="form.content" type="textarea" :rows="4" placeholder="通知内容" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="sending" @click="handleSend">发送</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { sendNotification, getAdminNotifications } from '@/api/notification'

const tableData = ref<any[]>([])
const loading = ref(false)
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
const dialogVisible = ref(false)
const sending = ref(false)

const form = reactive({ title: '', content: '', type: 'SYSTEM', memberId: '' })

function typeTag(t: string) { return t === 'SYSTEM' ? '' : t === 'COURSE' ? 'success' : 'warning' }

async function handleSend() {
  if (!form.title) { ElMessage.warning('请输入标题'); return }
  if (!form.content) { ElMessage.warning('请输入内容'); return }
  sending.value = true
  try {
    const data: any = { title: form.title, content: form.content, type: form.type }
    if (form.memberId) data.memberId = form.memberId
    await sendNotification(data)
    ElMessage.success('发送成功')
    dialogVisible.value = false
    form.title = ''; form.content = ''; form.type = 'SYSTEM'; form.memberId = ''
    loadData()
  } catch { /* handled */ } finally { sending.value = false }
}

async function loadData() {
  loading.value = true
  try {
    const res = await getAdminNotifications({ page: page.value, pageSize: pageSize.value })
    tableData.value = res.data.records
    total.value = res.data.total
  } catch { /* handled */ } finally { loading.value = false }
}

onMounted(loadData)
</script>
