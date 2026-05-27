<template>
  <div>
    <div class="page-header">
      <h3>私教预约管理</h3>
    </div>
    <div class="search-bar">
      <el-select v-model="coachFilter" placeholder="教练" clearable style="width:140px" @change="loadData">
        <el-option v-for="c in coaches" :key="c.id" :label="c.name" :value="c.id" />
      </el-select>
      <el-date-picker v-model="dateFilter" type="date" placeholder="预约日期" value-format="YYYY-MM-DD" @change="loadData" style="width:180px" />
      <el-select v-model="statusFilter" placeholder="状态" clearable style="width:110px" @change="loadData">
        <el-option label="已预约" value="BOOKED" />
        <el-option label="已取消" value="CANCELLED" />
      </el-select>
      <el-button @click="loadData" :icon="Search">查询</el-button>
    </div>
    <div class="table-wrapper">
      <el-table :data="tableData" stripe v-loading="loading" style="width:100%">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="memberName" label="会员" width="100" />
        <el-table-column prop="coachName" label="教练" width="100" />
        <el-table-column prop="bookingDate" label="预约日期" width="110" />
        <el-table-column label="时间段" width="160">
          <template #default="{ row }">{{ timeSlotLabel(row.timeSlot) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 'BOOKED' ? 'success' : 'info'" size="small">
              {{ row.status === 'BOOKED' ? '已预约' : '已取消' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="notes" label="备注" show-overflow-tooltip />
        <el-table-column prop="createTime" label="创建时间" width="160" />
        <template #empty><el-empty description="暂无预约记录" /></template>
      </el-table>
    </div>
    <el-pagination v-if="total > 0" v-model:current-page="page" :page-size="pageSize" :total="total"
      layout="total, prev, pager, next" style="margin-top:16px;justify-content:flex-end" @current-change="loadData" />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { Search } from '@element-plus/icons-vue'
import { getAdminPtBookings } from '@/api/ptbooking'
import { getEmployees } from '@/api/admin'

const tableData = ref<any[]>([])
const loading = ref(false)
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
const coachFilter = ref('')
const dateFilter = ref('')
const statusFilter = ref('')
const coaches = ref<any[]>([])

function timeSlotLabel(s: string) {
  const m: Record<string, string> = { MORNING: '上午 09:00-12:00', AFTERNOON: '下午 14:00-17:00', EVENING: '晚上 18:00-21:00' }
  return m[s] || s
}

async function loadCoaches() {
  try {
    const res = await getEmployees({ page: 1, pageSize: 100 })
    coaches.value = res.data.records
  } catch { /* handled */ }
}

async function loadData() {
  loading.value = true
  try {
    const params: any = { page: page.value, pageSize: pageSize.value }
    if (coachFilter.value) params.coachId = coachFilter.value
    if (dateFilter.value) params.date = dateFilter.value
    if (statusFilter.value) params.status = statusFilter.value
    const res = await getAdminPtBookings(params)
    tableData.value = res.data.records
    total.value = res.data.total
  } catch { /* handled */ } finally { loading.value = false }
}

onMounted(() => { loadCoaches(); loadData() })
</script>
