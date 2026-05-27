<template>
  <div>
    <div class="page-header">
      <h3>可报名课程</h3>
      <el-radio-group v-model="viewMode" size="small">
        <el-radio-button value="list">列表</el-radio-button>
        <el-radio-button value="calendar">日历</el-radio-button>
      </el-radio-group>
    </div>

    <!-- List View -->
    <div v-if="viewMode === 'list'" class="table-wrapper">
      <el-table :data="courses" stripe v-loading="loading" style="width:100%">
        <el-table-column prop="name" label="课程名称" />
        <el-table-column prop="coachName" label="教练" />
        <el-table-column prop="time" label="上课时间" />
        <el-table-column label="容量" width="120">
          <template #default="{ row }">
            <el-progress
              :percentage="Math.min(100, Math.round(((row.enrolledCount || 0) / row.capacity) * 100))"
              :color="(row.enrolledCount || 0) >= row.capacity ? '#f56c6c' : '#409eff'"
              :stroke-width="8"
            >
              <span style="font-size:12px">{{ row.enrolledCount || 0 }} / {{ row.capacity }}</span>
            </el-progress>
          </template>
        </el-table-column>
        <el-table-column prop="price" label="价格" width="100">
          <template #default="{ row }">¥{{ row.price }}</template>
        </el-table-column>
        <el-table-column prop="description" label="描述" show-overflow-tooltip />
        <el-table-column label="操作" width="110" fixed="right">
          <template #default="{ row }">
            <el-button
              type="primary"
              size="small"
              :disabled="(row.enrolledCount || 0) >= row.capacity"
              :loading="enrollingId === row.id"
              @click="handleEnroll(row)"
            >
              {{ (row.enrolledCount || 0) >= row.capacity ? '已满员' : '立即报名' }}
            </el-button>
          </template>
        </el-table-column>
        <template #empty>
          <el-empty description="暂无可用课程" />
        </template>
      </el-table>
    </div>

    <!-- Calendar View -->
    <div v-else v-loading="loading">
      <el-calendar>
        <template #date-cell="{ data }">
          <div class="cal-day">
            <div class="cal-date">{{ data.date.getDate() }}</div>
            <div v-for="c in getCoursesForDate(data.date)" :key="c.id" class="cal-course-chip">
              {{ c.name }}
            </div>
          </div>
        </template>
      </el-calendar>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getAvailableCourses, enrollCourse } from '@/api/member'

const courses = ref<any[]>([])
const loading = ref(false)
const enrollingId = ref<number | null>(null)
const viewMode = ref('list')

const weekdayMap: Record<number, string> = { 0: '日', 1: '一', 2: '二', 3: '三', 4: '四', 5: '五', 6: '六' }

function getCoursesForDate(date: Date) {
  const dayOfWeek = weekdayMap[date.getDay()]
  return courses.value.filter(c => {
    if (!c.time) return false
    return c.time.includes('周' + dayOfWeek) || c.time.includes('每天')
  })
}

async function loadCourses() {
  loading.value = true
  try {
    const res = await getAvailableCourses()
    courses.value = res.data
  } catch { /* handled */ } finally { loading.value = false }
}

async function handleEnroll(course: any) {
  enrollingId.value = course.id
  try {
    await enrollCourse(course.id)
    ElMessage.success('报名成功')
    loadCourses()
  } catch { /* handled */ } finally { enrollingId.value = null }
}

onMounted(loadCourses)
</script>

<style scoped>
.el-radio-group { flex-shrink: 0; }
.cal-day { min-height: 60px; padding: 4px; }
.cal-date { font-size: 13px; margin-bottom: 4px; }
.cal-course-chip {
  font-size: 11px;
  background: rgba(64, 158, 255, 0.12);
  color: var(--primary-color);
  padding: 1px 6px;
  border-radius: 3px;
  margin-bottom: 2px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
</style>
