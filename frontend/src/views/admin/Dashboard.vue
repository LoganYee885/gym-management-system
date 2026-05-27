<template>
  <div>
    <div class="welcome-banner">
      <div class="banner-text">
        <h2>欢迎回来 👋</h2>
        <p>以下是健身房今日运营概览</p>
      </div>
      <div class="banner-date">{{ today }}</div>
    </div>

    <div class="dashboard-stats">
      <el-card class="stat-card" v-for="stat in stats" :key="stat.label" shadow="hover">
        <div class="stat-content">
          <div class="stat-icon" :style="{ background: stat.bg }">
            <el-icon :size="24"><component :is="stat.icon" /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stat.value }}</div>
            <div class="stat-label">{{ stat.label }}</div>
          </div>
        </div>
      </el-card>
    </div>

    <div class="chart-grid" v-loading="chartLoading">
      <el-card shadow="hover" class="chart-card">
        <template #header><span class="chart-title">会员增长趋势（近12月）</span></template>
        <v-chart :option="memberGrowthOption" autoresize style="height:300px" v-if="!chartLoading" />
      </el-card>
      <el-card shadow="hover" class="chart-card">
        <template #header><span class="chart-title">会员卡类型分布</span></template>
        <v-chart :option="cardDistOption" autoresize style="height:300px" v-if="!chartLoading" />
      </el-card>
      <el-card shadow="hover" class="chart-card chart-card-full">
        <template #header><span class="chart-title">课程报名统计</span></template>
        <v-chart :option="courseEnrollOption" autoresize style="height:300px" v-if="!chartLoading" />
      </el-card>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { LineChart, BarChart, PieChart } from 'echarts/charts'
import { GridComponent, TooltipComponent, LegendComponent } from 'echarts/components'
import VChart from 'vue-echarts'
import { User, UserFilled, Avatar, ShoppingCart, Reading } from '@element-plus/icons-vue'
import { getDashboardStats, getDashboardCharts } from '@/api/admin'

use([CanvasRenderer, LineChart, BarChart, PieChart, GridComponent, TooltipComponent, LegendComponent])

interface StatItem { label: string; value: number; icon: any; bg: string }

const stats = ref<StatItem[]>([])
const chartLoading = ref(true)

const today = computed(() => {
  const d = new Date()
  return d.toLocaleDateString('zh-CN', { year: 'numeric', month: 'long', day: 'numeric', weekday: 'long' })
})

const chartData = ref<any>({ memberGrowth: [], cardDistribution: [], courseEnrollment: [] })

const memberGrowthOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
  xAxis: { type: 'category', data: chartData.value.memberGrowth.map((d: any) => d.name), axisLabel: { rotate: 30, fontSize: 11 } },
  yAxis: { type: 'value', minInterval: 1 },
  series: [{
    data: chartData.value.memberGrowth.map((d: any) => d.value),
    type: 'line',
    smooth: true,
    lineStyle: { color: '#409eff', width: 3 },
    itemStyle: { color: '#409eff' },
    areaStyle: { color: { type: 'linear', x: 0, y: 0, x2: 0, y2: 1,
      colorStops: [{ offset: 0, color: 'rgba(64,158,255,0.25)' }, { offset: 1, color: 'rgba(64,158,255,0.02)' }] } },
  }],
}))

const cardDistOption = computed(() => ({
  tooltip: { trigger: 'item' },
  legend: { bottom: 0 },
  series: [{
    type: 'pie',
    radius: ['45%', '75%'],
    center: ['50%', '48%'],
    itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 3 },
    label: { show: true, formatter: '{b}\n{d}%' },
    data: chartData.value.cardDistribution.map((d: any) => ({ name: d.name, value: d.value })),
  }],
  color: ['#409eff', '#67c23a', '#e6a23c', '#909399'],
}))

const courseEnrollOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
  xAxis: { type: 'category', data: chartData.value.courseEnrollment.map((d: any) => d.name), axisLabel: { rotate: 30, fontSize: 11 } },
  yAxis: { type: 'value', minInterval: 1 },
  series: [{
    data: chartData.value.courseEnrollment.map((d: any) => d.value),
    type: 'bar',
    barWidth: '40%',
    itemStyle: { borderRadius: [4, 4, 0, 0],
      color: { type: 'linear', x: 0, y: 0, x2: 0, y2: 1,
        colorStops: [{ offset: 0, color: '#667eea' }, { offset: 1, color: '#409eff' }] } },
  }],
}))

const iconMap: Record<string, any> = {
  '会员总数': UserFilled, '活跃会员（有效期内）': User, '员工总数': Avatar, '器材总数': ShoppingCart, '课程总数': Reading,
}
const bgMap: Record<string, string> = {
  '会员总数': 'linear-gradient(135deg, #667eea, #764ba2)',
  '活跃会员（有效期内）': 'linear-gradient(135deg, #43e97b, #38f9d7)',
  '员工总数': 'linear-gradient(135deg, #f093fb, #f5576c)',
  '器材总数': 'linear-gradient(135deg, #4facfe, #00f2fe)',
  '课程总数': 'linear-gradient(135deg, #fa709a, #fee140)',
}

async function loadStats() {
  try {
    const res = await getDashboardStats()
    const d = res.data
    stats.value = [
      { label: '会员总数', value: d.totalMembers ?? 0, icon: iconMap['会员总数'], bg: bgMap['会员总数'] },
      { label: '活跃会员（有效期内）', value: d.activeMembers ?? 0, icon: iconMap['活跃会员（有效期内）'], bg: bgMap['活跃会员（有效期内）'] },
      { label: '员工总数', value: d.totalEmployees ?? 0, icon: iconMap['员工总数'], bg: bgMap['员工总数'] },
      { label: '器材总数', value: d.totalEquipments ?? 0, icon: iconMap['器材总数'], bg: bgMap['器材总数'] },
      { label: '课程总数', value: d.totalCourses ?? 0, icon: iconMap['课程总数'], bg: bgMap['课程总数'] },
    ]
  } catch { /* handled */ }
}

async function loadCharts() {
  chartLoading.value = true
  try {
    const res = await getDashboardCharts()
    chartData.value = res.data
  } catch { /* handled */ } finally { chartLoading.value = false }
}

onMounted(() => {
  loadStats()
  loadCharts()
})
</script>

<style scoped>
.welcome-banner {
  display: flex; justify-content: space-between; align-items: center;
  background: linear-gradient(135deg, #fff 0%, #f8f9ff 100%);
  border: 1px solid #e8ecf3; border-radius: var(--radius-lg);
  padding: 24px 28px; margin-bottom: 22px;
}
.banner-text h2 { font-size: 22px; font-weight: 700; color: var(--text-primary); margin-bottom: 4px; }
.banner-text p { font-size: 13px; color: var(--text-muted); }
.banner-date { font-size: 13px; color: var(--text-secondary); background: #f5f7fa; padding: 6px 14px; border-radius: 20px; }

.chart-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 18px;
}
.chart-card-full { grid-column: 1 / -1; }
.chart-title { font-size: 15px; font-weight: 600; color: var(--text-primary); }
@media (max-width: 900px) { .chart-grid { grid-template-columns: 1fr; } .chart-card-full { grid-column: 1; } }
</style>
