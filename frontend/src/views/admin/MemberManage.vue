<template>
  <div>
    <div class="page-header">
      <h3>会员管理</h3>
      <el-button type="primary" :icon="Plus" @click="openDialog()">新增会员</el-button>
    </div>
    <div class="search-bar">
      <el-input v-model="keyword" placeholder="搜索姓名/账号" style="width: 260px" clearable
        @keyup.enter="loadData" :prefix-icon="Search" />
      <el-button type="primary" @click="loadData" :icon="Search">搜索</el-button>
    </div>
    <div class="table-wrapper">
      <el-table :data="tableData" stripe v-loading="loading" style="width:100%">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="username" label="账号" />
        <el-table-column prop="name" label="姓名" />
        <el-table-column prop="phone" label="电话" />
        <el-table-column prop="age" label="年龄" width="60" />
        <el-table-column label="性别" width="60">
          <template #default="{ row }">{{ genderMap[row.gender] || '-' }}</template>
        </el-table-column>
        <el-table-column label="卡类型" width="80">
          <template #default="{ row }">
            <el-tag :type="cardTypeTag(row.cardType)" size="small">{{ cardTypeMap[row.cardType] || row.cardType }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="cardExpire" label="有效期" width="110" />
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" link @click="openDialog(row)">编辑</el-button>
            <el-button type="danger" size="small" link @click="handleDelete(row.id)">删除</el-button>
          </template>
        </el-table-column>
        <template #empty>
          <el-empty description="暂无会员数据" />
        </template>
      </el-table>
    </div>
    <el-pagination
      v-if="total > 0"
      v-model:current-page="page" :page-size="pageSize" :total="total"
      layout="total, prev, pager, next" style="margin-top:16px;justify-content:flex-end"
      @current-change="loadData" />

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑会员' : '新增会员'" width="520px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="账号" prop="username">
          <el-input v-model="form.username" :disabled="isEdit" placeholder="请输入账号" />
        </el-form-item>
        <el-form-item label="密码" :prop="isEdit ? '' : 'password'">
          <el-input v-model="form.password" type="password" show-password :placeholder="isEdit ? '留空不修改' : '请输入密码'" />
        </el-form-item>
        <el-form-item label="姓名" prop="name">
          <el-input v-model="form.name" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="电话" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入电话" />
        </el-form-item>
        <el-form-item label="年龄" prop="age">
          <el-input-number v-model="form.age" :min="1" :max="120" style="width:100%" />
        </el-form-item>
        <el-form-item label="性别" prop="gender">
          <el-select v-model="form.gender" style="width:100%">
            <el-option label="男" value="MALE" />
            <el-option label="女" value="FEMALE" />
          </el-select>
        </el-form-item>
        <el-form-item label="卡类型" prop="cardType">
          <el-select v-model="form.cardType" style="width:100%">
            <el-option label="月卡" value="MONTH" />
            <el-option label="季卡" value="QUARTER" />
            <el-option label="年卡" value="YEAR" />
            <el-option label="次卡" value="TIME" />
          </el-select>
        </el-form-item>
        <el-form-item label="有效期" prop="cardExpire">
          <el-date-picker v-model="form.cardExpire" type="date" value-format="YYYY-MM-DD"
            placeholder="选择日期" style="width:100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search } from '@element-plus/icons-vue'
import { getMembers, addMember, updateMember, deleteMember } from '@/api/admin'
import { cardTypeMap, genderMap } from '@/utils'

const tableData = ref<any[]>([])
const loading = ref(false)
const keyword = ref('')
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
const dialogVisible = ref(false)
const isEdit = ref(false)
const submitting = ref(false)
const formRef = ref()
const form = reactive<any>({
  username: '', password: '', name: '', phone: '',
  age: null, gender: '', cardType: 'TIME', cardExpire: '',
})

const rules = {
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
}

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

function openDialog(row?: any) {
  if (row) {
    isEdit.value = true
    Object.assign(form, row, { password: '' })
  } else {
    isEdit.value = false
    Object.assign(form, { id: undefined, username: '', password: '', name: '', phone: '', age: null, gender: '', cardType: 'TIME', cardExpire: '' })
  }
  dialogVisible.value = true
}

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    if (isEdit.value) {
      await updateMember({ ...form })
      ElMessage.success('更新成功')
    } else {
      await addMember({ ...form })
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    loadData()
  } catch { /* handled */ } finally { submitting.value = false }
}

async function handleDelete(id: number) {
  await ElMessageBox.confirm('确定删除该会员吗？', '提示', { type: 'warning' })
  try {
    await deleteMember(id)
    ElMessage.success('删除成功')
    loadData()
  } catch { /* handled */ }
}

onMounted(loadData)
</script>
