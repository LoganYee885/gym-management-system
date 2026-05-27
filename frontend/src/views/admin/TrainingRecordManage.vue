<template>
  <div>
    <div class="page-header">
      <h3>训练记录管理</h3>
    </div>
    <div class="search-bar">
      <el-input v-model="memberIdFilter" placeholder="会员ID" clearable style="width:140px" @keyup.enter="loadData" />
      <el-button @click="loadData" :icon="Search">查询</el-button>
    </div>
    <div class="table-wrapper">
      <el-table :data="tableData" stripe v-loading="loading" style="width:100%">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="memberName" label="会员" width="100" />
        <el-table-column prop="exercise" label="训练项目" width="140" />
        <el-table-column label="组数" width="70">
          <template #default="{ row }">{{ row.sets || '-' }}</template>
        </el-table-column>
        <el-table-column label="次数" width="70">
          <template #default="{ row }">{{ row.reps || '-' }}</template>
        </el-table-column>
        <el-table-column label="重量(kg)" width="90">
          <template #default="{ row }">{{ row.weight || '-' }}</template>
        </el-table-column>
        <el-table-column label="时长(分)" width="80">
          <template #default="{ row }">{{ row.durationMinutes || '-' }}</template>
        </el-table-column>
        <el-table-column prop="notes" label="备注" show-overflow-tooltip />
        <el-table-column prop="recordDate" label="训练日期" width="110" />
        <el-table-column prop="createTime" label="记录时间" width="160" />
        <template #empty>
          <el-empty description="暂无训练记录" />
        </template>
      </el-table>
    </div>
    <el-pagination v-if="total > 0" v-model:current-page="page" :page-size="pageSize" :total="total"
      layout="total, prev, pager, next" style="margin-top:16px;justify-content:flex-end" @current-change="loadData" />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { Search } from '@element-plus/icons-vue'
import { getAdminTrainingRecords } from '@/api/trainingrecord'

const tableData = ref<any[]>([])
const loading = ref(false)
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
const memberIdFilter = ref('')

async function loadData() {
  loading.value = true
  try {
    const params: any = { page: page.value, pageSize: pageSize.value }
    if (memberIdFilter.value) params.memberId = memberIdFilter.value
    const res = await getAdminTrainingRecords(params)
    tableData.value = res.data.records
    total.value = res.data.total
  } catch { /* handled */ } finally { loading.value = false }
}

onMounted(loadData)
</script>
