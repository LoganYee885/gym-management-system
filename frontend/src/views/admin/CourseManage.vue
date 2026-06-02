<template>
  <div>
    <div class="page-header">
      <h3>课程管理</h3>
      <el-button type="primary" :icon="Plus" @click="openDialog()">新增课程</el-button>
    </div>
    <div class="search-bar">
      <el-input v-model="keyword" placeholder="搜索课程名称" style="width:240px" clearable
        @keyup.enter="loadData" :prefix-icon="Search" />
      <el-button type="primary" @click="loadData" :icon="Search">搜索</el-button>
    </div>
    <div class="table-wrapper">
      <el-table :data="tableData" stripe v-loading="loading" style="width:100%">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="name" label="课程名称" />
        <el-table-column prop="coachName" label="教练" />
        <el-table-column prop="time" label="上课时间" />
        <el-table-column prop="capacity" label="容量" width="80" />
        <el-table-column prop="price" label="价格" width="100" />
        <el-table-column prop="description" label="描述" show-overflow-tooltip />
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" link @click="openDialog(row)">编辑</el-button>
            <el-button type="danger" size="small" link @click="handleDelete(row.id)">删除</el-button>
          </template>
        </el-table-column>
        <template #empty>
          <el-empty description="暂无课程数据" />
        </template>
      </el-table>
    </div>
    <el-pagination
      v-if="total > 0"
      v-model:current-page="page" :page-size="pageSize" :total="total"
      layout="total, prev, pager, next" style="margin-top:16px;justify-content:flex-end"
      @current-change="loadData" />

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑课程' : '新增课程'" width="520px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="课程名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入课程名称" />
        </el-form-item>
        <el-form-item label="教练" prop="coachId">
          <el-select v-model="form.coachId" style="width:100%" placeholder="请选择教练">
            <el-option v-for="e in employees" :key="e.id" :label="e.name" :value="e.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="上课时间" prop="time">
          <el-input v-model="form.time" placeholder="如：每周一三五 18:00-19:00" />
        </el-form-item>
        <el-form-item label="课程容量" prop="capacity">
          <el-input-number v-model="form.capacity" :min="1" style="width:100%" />
        </el-form-item>
        <el-form-item label="价格" prop="price">
          <el-input-number v-model="form.price" :min="0" :precision="2" style="width:100%" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="课程描述" />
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
import { getCourses, addCourse, updateCourse, deleteCourse } from '@/api/admin'
import { getEmployees } from '@/api/admin'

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
const employees = ref<any[]>([])
const form = reactive({ name: '', coachId: null as number | null, time: '', capacity: 20, price: 0, description: '' })
const rules = {
  name: [{ required: true, message: '请输入课程名称', trigger: 'blur' }],
  time: [{ required: true, message: '请输入上课时间', trigger: 'blur' }],
}

async function loadData() {
  loading.value = true
  try {
    const res = await getCourses({ page: page.value, pageSize: pageSize.value, keyword: keyword.value })
    tableData.value = res.data.records
    total.value = res.data.total
  } catch { /* handled */ } finally { loading.value = false }
}

async function loadEmployees() {
  try {
    const res = await getEmployees({ page: 1, pageSize: 999 })
    employees.value = res.data.records || []
  } catch { /* handled */ }
}

function openDialog(row?: any) {
  if (row) {
    isEdit.value = true
    Object.assign(form, row)
  } else {
    isEdit.value = false
    Object.assign(form, { id: undefined, name: '', coachId: null, time: '', capacity: 20, price: 0, description: '' })
  }
  dialogVisible.value = true
}

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    if (isEdit.value) {
      await updateCourse({ ...form })
      ElMessage.success('更新成功')
    } else {
      await addCourse({ ...form })
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    loadData()
  } catch { /* handled */ } finally { submitting.value = false }
}

async function handleDelete(id: number) {
  await ElMessageBox.confirm('确定删除该课程吗？', '提示', { type: 'warning' })
  try {
    await deleteCourse(id)
    ElMessage.success('删除成功')
    loadData()
  } catch { /* handled */ }
}

onMounted(() => {
  loadData()
  loadEmployees()
})
</script>
