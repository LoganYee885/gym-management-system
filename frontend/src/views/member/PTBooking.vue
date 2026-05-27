<template>
  <div>
    <div class="page-header">
      <h3>私教预约</h3>
    </div>

    <div class="pt-grid">
      <div class="pt-form-col">
        <el-card shadow="hover">
          <template #header><span class="card-title">预约私教课</span></template>
          <el-form :model="form" label-width="80px">
            <el-form-item label="选择教练">
              <el-select v-model="form.coachId" style="width:100%" placeholder="请选择教练">
                <el-option v-for="c in coaches" :key="c.id" :label="c.name" :value="c.id" />
              </el-select>
            </el-form-item>
            <el-form-item label="预约日期">
              <el-date-picker v-model="form.bookingDate" type="date" value-format="YYYY-MM-DD"
                :disabled-date="disabledDate" placeholder="选择日期" style="width:100%" />
            </el-form-item>
            <el-form-item label="时间段">
              <el-select v-model="form.timeSlot" style="width:100%" placeholder="选择时间段">
                <el-option label="上午 09:00-12:00" value="MORNING" />
                <el-option label="下午 14:00-17:00" value="AFTERNOON" />
                <el-option label="晚上 18:00-21:00" value="EVENING" />
              </el-select>
            </el-form-item>
            <el-form-item label="备注">
              <el-input v-model="form.notes" type="textarea" :rows="2" placeholder="训练目标、注意事项等" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="submitting" @click="handleBook" style="width:100%">
                确认预约
              </el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </div>

      <div class="pt-list-col">
        <el-card shadow="hover" v-loading="loading">
          <template #header><span class="card-title">我的预约</span></template>
          <div v-if="tableData.length === 0">
            <el-empty description="暂无预约记录" />
          </div>
          <div v-else class="booking-list">
            <div v-for="item in tableData" :key="item.id" class="booking-item">
              <div class="booking-main">
                <div class="booking-header">
                  <span class="booking-coach">{{ item.coachName || '-' }}</span>
                  <el-tag :type="item.status === 'BOOKED' ? 'success' : 'info'" size="small">
                    {{ item.status === 'BOOKED' ? '已预约' : '已取消' }}
                  </el-tag>
                </div>
                <div class="booking-time">
                  {{ item.bookingDate }} &nbsp; {{ timeSlotLabel(item.timeSlot) }}
                </div>
                <div v-if="item.notes" class="booking-notes">{{ item.notes }}</div>
              </div>
              <el-button v-if="item.status === 'BOOKED'" type="danger" link size="small" @click="handleCancel(item.id)">
                取消
              </el-button>
            </div>
          </div>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { bookPt, getMyPtBookings, cancelPtBooking } from '@/api/ptbooking'
import { getEmployees } from '@/api/admin'

const loading = ref(false)
const submitting = ref(false)
const tableData = ref<any[]>([])
const coaches = ref<any[]>([])

const form = reactive<any>({ coachId: null, bookingDate: '', timeSlot: '', notes: '' })

function disabledDate(date: Date) { return date < new Date(new Date().setHours(0, 0, 0, 0) - 86400000) }

function timeSlotLabel(s: string) {
  const m: Record<string, string> = { MORNING: '上午 09:00-12:00', AFTERNOON: '下午 14:00-17:00', EVENING: '晚上 18:00-21:00' }
  return m[s] || s
}

async function handleBook() {
  if (!form.coachId) { ElMessage.warning('请选择教练'); return }
  if (!form.bookingDate) { ElMessage.warning('请选择日期'); return }
  if (!form.timeSlot) { ElMessage.warning('请选择时间段'); return }
  submitting.value = true
  try {
    await bookPt({ coachId: form.coachId, bookingDate: form.bookingDate, timeSlot: form.timeSlot, notes: form.notes })
    ElMessage.success('预约成功')
    form.notes = ''
    loadData()
  } catch { /* handled */ } finally { submitting.value = false }
}

async function handleCancel(id: number) {
  try {
    await ElMessageBox.confirm('确认取消此预约？', '提示', { type: 'warning' })
    await cancelPtBooking(id)
    ElMessage.success('已取消')
    loadData()
  } catch { /* cancelled */ }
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
    const res = await getMyPtBookings()
    tableData.value = res.data
  } catch { /* handled */ } finally { loading.value = false }
}

onMounted(() => { loadCoaches(); loadData() })
</script>

<style scoped>
.pt-grid {
  display: grid;
  grid-template-columns: 380px 1fr;
  gap: 20px;
  align-items: start;
}
@media (max-width: 860px) { .pt-grid { grid-template-columns: 1fr; } }
.card-title { font-size: 15px; font-weight: 600; color: var(--text-primary); }
.booking-item {
  display: flex; justify-content: space-between; align-items: flex-start;
  padding: 14px 0; border-bottom: 1px solid var(--border-light);
}
.booking-item:last-child { border-bottom: none; }
.booking-header { display: flex; justify-content: space-between; gap: 12px; margin-bottom: 4px; }
.booking-coach { font-weight: 600; color: var(--text-primary); font-size: 14px; }
.booking-time { font-size: 13px; color: var(--text-secondary); }
.booking-notes { margin-top: 4px; font-size: 12px; color: var(--text-muted); font-style: italic; }
</style>
