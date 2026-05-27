<template>
  <div>
    <div class="page-header">
      <h3>操作日志</h3>
    </div>
    <div class="search-bar">
      <el-select v-model="actionFilter" placeholder="操作类型" clearable style="width:140px" @change="loadData">
        <el-option label="创建" value="CREATE" />
        <el-option label="更新" value="UPDATE" />
        <el-option label="删除" value="DELETE" />
      </el-select>
      <el-date-picker v-model="dateRange" type="daterange" range-separator="至" start-placeholder="开始日期"
        end-placeholder="结束日期" value-format="YYYY-MM-DD" @change="loadData" style="width:260px" />
      <el-button @click="loadData" :icon="Search">查询</el-button>
    </div>
    <div class="table-wrapper">
      <el-table :data="tableData" stripe v-loading="loading" style="width:100%">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="adminName" label="操作人" width="100" />
        <el-table-column label="操作" width="90">
          <template #default="{ row }">
            <el-tag :type="actionTag(row.action)" size="small">{{ actionLabel(row.action) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="目标类型" width="100">
          <template #default="{ row }">{{ targetLabel(row.targetType) }}</template>
        </el-table-column>
        <el-table-column prop="detail" label="详情" show-overflow-tooltip />
        <el-table-column prop="createTime" label="时间" width="160" />
        <template #empty>
          <el-empty description="暂无操作日志" />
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
import { getOperationLogs } from '@/api/operationlog'

const tableData = ref<any[]>([])
const loading = ref(false)
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
const actionFilter = ref('')
const dateRange = ref<string[]>([])

function actionTag(a: string) { return a === 'CREATE' ? 'success' : a === 'DELETE' ? 'danger' : 'warning' }
function actionLabel(a: string) { return a === 'CREATE' ? '创建' : a === 'DELETE' ? '删除' : '更新' }
function targetLabel(t: string) {
  const m: Record<string, string> = { MEMBER: '会员', EMPLOYEE: '员工', EQUIPMENT: '器材', COURSE: '课程', ENROLLMENT: '报名' }
  return m[t] || t || '-'
}

async function loadData() {
  loading.value = true
  try {
    const params: any = { page: page.value, pageSize: pageSize.value }
    if (actionFilter.value) params.action = actionFilter.value
    if (dateRange.value && dateRange.value.length === 2) {
      params.startDate = dateRange.value[0]
      params.endDate = dateRange.value[1]
    }
    const res = await getOperationLogs(params)
    tableData.value = res.data.records
    total.value = res.data.total
  } catch { /* handled */ } finally { loading.value = false }
}

onMounted(loadData)
</script>
