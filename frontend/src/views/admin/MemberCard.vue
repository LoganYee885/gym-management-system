<template>
  <div>
    <div class="page-header">
      <h3>会员卡查询</h3>
    </div>
    <div class="search-bar">
      <el-input v-model="keyword" placeholder="搜索姓名/账号" style="width: 260px" clearable
        @keyup.enter="loadData" :prefix-icon="Search" />
      <el-button type="primary" @click="loadData" :icon="Search">搜索</el-button>
    </div>
    <div class="table-wrapper">
      <el-table :data="tableData" stripe v-loading="loading" style="width:100%">
        <el-table-column prop="username" label="会员账号" />
        <el-table-column prop="name" label="姓名" />
        <el-table-column prop="phone" label="电话" />
        <el-table-column label="卡类型">
          <template #default="{ row }">
            <el-tag :type="cardTypeTag(row.cardType)" size="small">{{ cardTypeMap[row.cardType] || row.cardType }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="cardExpire" label="有效期" />
        <template #empty>
          <el-empty description="暂无会员数据" />
        </template>
      </el-table>
    </div>
    <el-pagination
      v-if="total > 0"
      v-model:current-page="page"
      :page-size="pageSize"
      :total="total"
      layout="total, prev, pager, next"
      style="margin-top:16px;justify-content:flex-end"
      @current-change="loadData"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { Search } from '@element-plus/icons-vue'
import { getMembers } from '@/api/admin'
import { cardTypeMap } from '@/utils'

const tableData = ref<any[]>([])
const loading = ref(false)
const keyword = ref('')
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)

function cardTypeTag(type: string) {
  const m: Record<string, string> = { YEAR: 'success', QUARTER: 'primary', MONTH: 'warning', TIME: 'info' }
  return m[type] || 'info'
}

async function loadData() {
  loading.value = true
  try {
    const res = await getMembers({ page: page.value, pageSize: pageSize.value, keyword: keyword.value })
    tableData.value = res.data.records
    total.value = res.data.total
  } catch { /* handled */ } finally { loading.value = false }
}

onMounted(loadData)
</script>
