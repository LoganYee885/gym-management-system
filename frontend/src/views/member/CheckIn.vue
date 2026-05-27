<template>
  <div>
    <div class="page-header">
      <h3>签到打卡</h3>
    </div>

    <div class="checkin-grid">
      <div class="checkin-action">
        <el-card shadow="hover" class="checkin-card">
          <div class="checkin-date">{{ todayStr }}</div>
          <el-button
            type="primary"
            size="large"
            :icon="Checked"
            :loading="checking"
            :disabled="checkedIn"
            class="checkin-btn"
            @click="handleCheckIn"
          >
            {{ checkedIn ? '今日已签到' : '签到打卡' }}
          </el-button>
          <p class="checkin-tip">{{ checkedIn ? '记得坚持锻炼，明天继续加油！' : '点击打卡，记录今天的努力' }}</p>
          <div class="checkin-streak">
            <div class="streak-item">
              <span class="streak-num">{{ checkInDates.length }}</span>
              <span class="streak-label">本月打卡</span>
            </div>
            <div class="streak-divider" />
            <div class="streak-item">
              <span class="streak-num">{{ streak }}</span>
              <span class="streak-label">连续打卡</span>
            </div>
          </div>
        </el-card>
      </div>

      <div class="checkin-calendar">
        <el-card shadow="hover">
          <template #header>
            <div class="calendar-header">
              <span class="card-title">打卡日历</span>
              <div class="month-switcher">
                <el-button text :icon="ArrowLeft" @click="prevMonth" />
                <span class="month-label">{{ currentMonth }}</span>
                <el-button text :icon="ArrowRight" @click="nextMonth" />
              </div>
            </div>
          </template>
          <div class="calendar-grid">
            <div class="weekday" v-for="d in weekdays" :key="d">{{ d }}</div>
            <div
              v-for="(day, idx) in calendarDays"
              :key="idx"
              class="day-cell"
              :class="{
                'day-empty': !day,
                'day-checked': day && day.isChecked,
                'day-today': day && day.isToday,
              }"
            >
              <span v-if="day">{{ day.date }}</span>
              <el-icon v-if="day && day.isChecked" class="day-dot"><Check /></el-icon>
            </div>
          </div>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Checked, ArrowLeft, ArrowRight, Check } from '@element-plus/icons-vue'
import { checkIn, getMyCheckIns, hasCheckedInToday } from '@/api/checkin'

const checking = ref(false)
const checkedIn = ref(false)
const checkInDates = ref<string[]>([])
const currentYear = ref(new Date().getFullYear())
const currentMonthVal = ref(new Date().getMonth() + 1)
const weekdays = ['日', '一', '二', '三', '四', '五', '六']

const todayStr = computed(() => {
  const d = new Date()
  return d.toLocaleDateString('zh-CN', { year: 'numeric', month: 'long', day: 'numeric', weekday: 'long' })
})

const currentMonth = computed(() => `${currentYear.value}年${currentMonthVal.value}月`)

const streak = computed(() => {
  if (checkInDates.value.length === 0) return 0
  const sorted = [...checkInDates.value].sort((a, b) => b.localeCompare(a))
  let count = 0
  const today = new Date()
  for (let i = 0; i < sorted.length; i++) {
    const expected = new Date(today)
    expected.setDate(expected.getDate() - i)
    if (sorted[i] === expected.toISOString().slice(0, 10)) {
      count++
    } else {
      break
    }
  }
  return count
})

const calendarDays = computed(() => {
  const year = currentYear.value
  const month = currentMonthVal.value
  const firstDay = new Date(year, month - 1, 1).getDay()
  const daysInMonth = new Date(year, month, 0).getDate()
  const today = new Date().toISOString().slice(0, 10)
  const cells: any[] = []
  for (let i = 0; i < firstDay; i++) cells.push(null)
  for (let d = 1; d <= daysInMonth; d++) {
    const dateStr = `${year}-${String(month).padStart(2, '0')}-${String(d).padStart(2, '0')}`
    cells.push({
      date: d,
      isChecked: checkInDates.value.includes(dateStr),
      isToday: dateStr === today,
    })
  }
  return cells
})

function prevMonth() {
  if (currentMonthVal.value === 1) {
    currentYear.value--
    currentMonthVal.value = 12
  } else {
    currentMonthVal.value--
  }
  loadCheckIns()
}

function nextMonth() {
  if (currentMonthVal.value === 12) {
    currentYear.value++
    currentMonthVal.value = 1
  } else {
    currentMonthVal.value++
  }
  loadCheckIns()
}

async function handleCheckIn() {
  checking.value = true
  try {
    await checkIn()
    ElMessage.success('签到成功！')
    checkedIn.value = true
    const today = new Date().toISOString().slice(0, 10)
    if (!checkInDates.value.includes(today)) checkInDates.value.push(today)
  } catch { /* handled */ } finally { checking.value = false }
}

async function loadCheckIns() {
  try {
    const month = `${currentYear.value}-${String(currentMonthVal.value).padStart(2, '0')}`
    const res = await getMyCheckIns(month)
    checkInDates.value = res.data.map((d: any) => d.checkInDate)
    const today = new Date().toISOString().slice(0, 10)
    try {
      const todayRes = await hasCheckedInToday()
      checkedIn.value = todayRes.data
    } catch { checkedIn.value = checkInDates.value.includes(today) }
  } catch { /* handled */ }
}

onMounted(loadCheckIns)
</script>

<style scoped>
.checkin-grid {
  display: grid;
  grid-template-columns: 360px 1fr;
  gap: 20px;
  align-items: start;
}
@media (max-width: 800px) {
  .checkin-grid { grid-template-columns: 1fr; }
}

.checkin-card {
  text-align: center;
}

.checkin-date {
  font-size: 14px;
  color: var(--text-secondary);
  margin-bottom: 20px;
}

.checkin-btn {
  width: 180px;
  height: 180px;
  border-radius: 50%;
  font-size: 20px;
  font-weight: 700;
  letter-spacing: 2px;
}

.checkin-tip {
  margin-top: 20px;
  font-size: 13px;
  color: var(--text-muted);
}

.checkin-streak {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 24px;
  margin-top: 20px;
  padding: 16px;
  background: var(--bg-page);
  border-radius: var(--radius-md);
}

.streak-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.streak-num {
  font-size: 28px;
  font-weight: 700;
  color: var(--primary-color);
}

.streak-label {
  font-size: 12px;
  color: var(--text-muted);
  margin-top: 2px;
}

.streak-divider {
  width: 1px;
  height: 36px;
  background: var(--border-light);
}

.calendar-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-title {
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary);
}

.month-switcher {
  display: flex;
  align-items: center;
  gap: 4px;
}

.month-label {
  font-size: 14px;
  color: var(--text-regular);
  font-weight: 500;
  min-width: 100px;
  text-align: center;
}

.calendar-grid {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  text-align: center;
}

.weekday {
  font-size: 12px;
  color: var(--text-muted);
  padding: 8px 0;
  font-weight: 500;
}

.day-cell {
  aspect-ratio: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  border-radius: 8px;
  font-size: 14px;
  color: var(--text-regular);
  transition: all 0.15s;
  cursor: default;
}

.day-empty { background: transparent; }

.day-checked {
  background: rgba(64, 158, 255, 0.12);
  color: var(--primary-color);
  font-weight: 600;
}

.day-today {
  box-shadow: inset 0 0 0 2px var(--primary-color);
}

.day-dot {
  font-size: 10px;
  color: var(--primary-color);
}
</style>
