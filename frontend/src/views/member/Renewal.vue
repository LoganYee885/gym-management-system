<template>
  <div>
    <div class="page-header">
      <h3>会员续费</h3>
    </div>

    <div class="renewal-grid">
      <div class="renewal-form-col">
        <el-card shadow="hover">
          <template #header><span class="card-title">提交续费申请</span></template>
          <el-form :model="form" label-width="80px">
            <el-form-item label="当前卡种">
              <el-tag>{{ cardTypeMap[form.oldCardType] || '未激活' }}</el-tag>
            </el-form-item>
            <el-form-item label="新卡种">
              <el-select v-model="form.newCardType" style="width:100%" @change="calcAmount">
                <el-option v-for="(label, value) in cardTypeMap" :key="value" :label="label" :value="value" />
              </el-select>
            </el-form-item>
            <el-form-item label="续费时长">
              <el-select v-model="form.renewDuration" style="width:100%" @change="calcAmount">
                <el-option label="1 个月" :value="1" />
                <el-option label="3 个月" :value="3" />
                <el-option label="6 个月" :value="6" />
                <el-option label="12 个月" :value="12" />
              </el-select>
            </el-form-item>
            <el-form-item label="应付金额">
              <span class="amount-display">¥{{ form.amount }}</span>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="submitting" @click="handleSubmit" style="width:100%">
                提交申请
              </el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </div>

      <div class="renewal-list-col">
        <el-card shadow="hover" v-loading="loading">
          <template #header><span class="card-title">续费记录</span></template>
          <div v-if="tableData.length === 0">
            <el-empty description="暂无续费记录" />
          </div>
          <el-table v-else :data="tableData" stripe style="width:100%">
            <el-table-column label="旧卡种" width="80">
              <template #default="{ row }">{{ cardTypeMap[row.oldCardType] || '-' }}</template>
            </el-table-column>
            <el-table-column label="新卡种" width="80">
              <template #default="{ row }">{{ cardTypeMap[row.newCardType] || '-' }}</template>
            </el-table-column>
            <el-table-column prop="renewDuration" label="时长(月)" width="80" />
            <el-table-column prop="amount" label="金额" width="80" />
            <el-table-column label="状态" width="90">
              <template #default="{ row }">
                <el-tag :type="statusTag(row.status)" size="small">{{ statusLabel(row.status) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="申请时间" width="160" />
            <template #empty><el-empty description="暂无续费记录" /></template>
          </el-table>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { submitRenewal, getMyRenewals } from '@/api/renewal'
import { getProfile } from '@/api/member'
import { cardTypeMap } from '@/utils'

const loading = ref(false)
const submitting = ref(false)
const tableData = ref<any[]>([])

const form = reactive<any>({
  oldCardType: '', newCardType: 'YEAR', renewDuration: 12, amount: 0,
})

const priceMap: Record<string, number> = { MONTH: 300, QUARTER: 800, YEAR: 2800, TIME: 500 }

function calcAmount() {
  if (form.newCardType === 'TIME') {
    form.amount = priceMap.TIME
  } else {
    form.amount = priceMap[form.newCardType] * form.renewDuration
  }
}

function statusTag(s: string) { return s === 'APPROVED' ? 'success' : s === 'REJECTED' ? 'danger' : 'warning' }
function statusLabel(s: string) { return s === 'APPROVED' ? '已批准' : s === 'REJECTED' ? '已拒绝' : '待审核' }

async function handleSubmit() {
  if (!form.newCardType) { ElMessage.warning('请选择新卡种'); return }
  if (!form.renewDuration) { ElMessage.warning('请选择续费时长'); return }
  submitting.value = true
  try {
    await submitRenewal({ newCardType: form.newCardType, renewDuration: form.renewDuration, amount: form.amount })
    ElMessage.success('续费申请已提交，请等待管理员审核')
    loadData()
  } catch { /* handled */ } finally { submitting.value = false }
}

async function loadProfile() {
  try {
    const res = await getProfile()
    form.oldCardType = res.data.cardType
    calcAmount()
  } catch { /* handled */ }
}

async function loadData() {
  loading.value = true
  try {
    const res = await getMyRenewals()
    tableData.value = res.data
  } catch { /* handled */ } finally { loading.value = false }
}

onMounted(() => { loadProfile(); loadData() })
</script>

<style scoped>
.renewal-grid {
  display: grid;
  grid-template-columns: 380px 1fr;
  gap: 20px;
  align-items: start;
}
@media (max-width: 860px) { .renewal-grid { grid-template-columns: 1fr; } }
.card-title { font-size: 15px; font-weight: 600; color: var(--text-primary); }
.amount-display { font-size: 28px; font-weight: 700; color: var(--primary-color); }
</style>
