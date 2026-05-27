<template>
  <div>
    <div class="page-header">
      <h3>报名管理</h3>
    </div>
    <div class="table-wrapper">
      <el-table :data="tableData" stripe v-loading="loading" style="width:100%">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="memberName" label="会员" />
        <el-table-column prop="courseName" label="课程" />
        <el-table-column prop="enrollTime" label="报名时间" width="160" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'ENROLLED' ? 'success' : row.status === 'CANCELLED' ? 'danger' : 'info'">
              {{ enrollmentStatusMap[row.status] || row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === 'ENROLLED'" type="warning" size="small" @click="updateStatus(row.id, 'CANCELLED')">取消</el-button>
            <el-button v-if="row.status === 'ENROLLED'" type="success" size="small" @click="updateStatus(row.id, 'COMPLETED')">完成</el-button>
          </template>
        </el-table-column>
        <template #empty>
          <el-empty description="暂无报名数据" />
        </template>
      </el-table>
    </div>
    <el-pagination
      v-if="total > 0"
      v-model:current-page="page" :page-size="pageSize" :total="total"
      layout="total, prev, pager, next" style="margin-top:16px;justify-content:flex-end"
      @current-change="loadData" />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getEnrollments, updateEnrollmentStatus } from '@/api/admin'
import { enrollmentStatusMap } from '@/utils'

const tableData = ref<any[]>([])
const loading = ref(false)
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)

async function loadData() {
  loading.value = true
  try {
    const res = await getEnrollments({ page: page.value, pageSize: pageSize.value })
    tableData.value = res.data.records
    total.value = res.data.total
  } catch { /* handled */ } finally { loading.value = false }
}

async function updateStatus(id: number, status: string) {
  try {
    await updateEnrollmentStatus(id, status)
    ElMessage.success('状态更新成功')
    loadData()
  } catch { /* handled */ }
}

onMounted(loadData)
</script>
