<template>
  <div>
    <div class="page-header">
      <h3>签到管理</h3>
    </div>
    <div class="search-bar">
      <el-input v-model="keyword" placeholder="搜索会员" clearable style="width:200px" @keyup.enter="loadData" />
      <el-date-picker v-model="dateFilter" type="date" placeholder="选择日期" value-format="YYYY-MM-DD" @change="loadData" style="width:180px" />
      <el-button @click="loadData" :icon="Search">查询</el-button>
    </div>
    <div class="table-wrapper">
      <el-table :data="tableData" stripe v-loading="loading" style="width:100%">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="memberName" label="会员姓名" width="120" />
        <el-table-column prop="checkInDate" label="签到日期" width="120" />
        <el-table-column prop="checkInTime" label="签到时间" width="120" />
        <el-table-column prop="createTime" label="记录时间" width="160" />
        <template #empty>
          <el-empty description="暂无签到记录" />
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
import { getAdminCheckIns } from '@/api/checkin'

const tableData = ref<any[]>([])
const loading = ref(false)
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
const keyword = ref('')
const dateFilter = ref('')

async function loadData() {
  loading.value = true
  try {
    const params: any = { page: page.value, pageSize: pageSize.value }
    if (keyword.value) params.keyword = keyword.value
    if (dateFilter.value) params.date = dateFilter.value
    const res = await getAdminCheckIns(params)
    tableData.value = res.data.records
    total.value = res.data.total
  } catch { /* handled */ } finally { loading.value = false }
}

onMounted(loadData)
</script>
