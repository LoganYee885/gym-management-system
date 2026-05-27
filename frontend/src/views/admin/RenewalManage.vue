<template>
  <div>
    <div class="page-header">
      <h3>续费管理</h3>
    </div>
    <div class="search-bar">
      <el-select v-model="statusFilter" placeholder="状态" clearable style="width:120px" @change="loadData">
        <el-option label="待审核" value="PENDING" />
        <el-option label="已批准" value="APPROVED" />
        <el-option label="已拒绝" value="REJECTED" />
      </el-select>
      <el-button @click="loadData" :icon="Search">查询</el-button>
    </div>
    <div class="table-wrapper">
      <el-table :data="tableData" stripe v-loading="loading" style="width:100%">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="memberName" label="会员" width="100" />
        <el-table-column label="旧卡种" width="80">
          <template #default="{ row }">{{ cardTypeMap[row.oldCardType] || '-' }}</template>
        </el-table-column>
        <el-table-column label="新卡种" width="80">
          <template #default="{ row }">{{ cardTypeMap[row.newCardType] || '-' }}</template>
        </el-table-column>
        <el-table-column prop="renewDuration" label="时长(月)" width="80" />
        <el-table-column prop="amount" label="金额" width="80" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="statusTag(row.status)" size="small">{{ statusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" v-if="hasPending">
          <template #default="{ row }">
            <el-button v-if="row.status === 'PENDING'" type="success" link size="small" @click="handleApprove(row.id)">批准</el-button>
            <el-button v-if="row.status === 'PENDING'" type="danger" link size="small" @click="handleReject(row.id)">拒绝</el-button>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="申请时间" width="160" />
        <template #empty><el-empty description="暂无续费申请" /></template>
      </el-table>
    </div>
    <el-pagination v-if="total > 0" v-model:current-page="page" :page-size="pageSize" :total="total"
      layout="total, prev, pager, next" style="margin-top:16px;justify-content:flex-end" @current-change="loadData" />
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { getAdminRenewals, approveRenewal, rejectRenewal } from '@/api/renewal'
import { cardTypeMap } from '@/utils'

const tableData = ref<any[]>([])
const loading = ref(false)
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
const statusFilter = ref('')

const hasPending = computed(() => tableData.value.some(r => r.status === 'PENDING'))

function statusTag(s: string) { return s === 'APPROVED' ? 'success' : s === 'REJECTED' ? 'danger' : 'warning' }
function statusLabel(s: string) { return s === 'APPROVED' ? '已批准' : s === 'REJECTED' ? '已拒绝' : '待审核' }

async function handleApprove(id: number) {
  try {
    await ElMessageBox.confirm('确认批准此续费申请？会员卡有效期将自动延长。', '确认', { type: 'info' })
    await approveRenewal(id)
    ElMessage.success('已批准')
    loadData()
  } catch { /* cancelled */ }
}

async function handleReject(id: number) {
  try {
    await ElMessageBox.confirm('确认拒绝此续费申请？', '确认', { type: 'warning' })
    await rejectRenewal(id, '管理员拒绝')
    ElMessage.success('已拒绝')
    loadData()
  } catch { /* cancelled */ }
}

async function loadData() {
  loading.value = true
  try {
    const params: any = { page: page.value, pageSize: pageSize.value }
    if (statusFilter.value) params.status = statusFilter.value
    const res = await getAdminRenewals(params)
    tableData.value = res.data.records
    total.value = res.data.total
  } catch { /* handled */ } finally { loading.value = false }
}

onMounted(loadData)
</script>
