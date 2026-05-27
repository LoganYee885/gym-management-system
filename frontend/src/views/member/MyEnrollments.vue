<template>
  <div>
    <div class="page-header">
      <h3>我的报名</h3>
    </div>
    <div class="table-wrapper" v-if="!loading || enrollments.length > 0">
      <el-table :data="enrollments" stripe v-loading="loading" style="width:100%">
        <el-table-column prop="courseName" label="课程名称" />
        <el-table-column prop="enrollTime" label="报名时间" width="160" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'ENROLLED' ? 'success' : row.status === 'CANCELLED' ? 'danger' : 'info'">
              {{ enrollmentStatusMap[row.status] || row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <template #empty>
          <el-empty description="暂无报名记录" />
        </template>
      </el-table>
    </div>
    <el-empty v-if="!loading && enrollments.length === 0" description="暂无报名记录，快去报名课程吧！" />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getMyEnrollments } from '@/api/member'
import { enrollmentStatusMap } from '@/utils'

const enrollments = ref<any[]>([])
const loading = ref(false)

async function loadEnrollments() {
  loading.value = true
  try {
    const res = await getMyEnrollments()
    enrollments.value = res.data
  } catch { /* handled */ } finally { loading.value = false }
}

onMounted(loadEnrollments)
</script>
