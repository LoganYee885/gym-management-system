<template>
  <div>
    <div class="page-header">
      <h3>训练记录</h3>
    </div>

    <div class="training-grid">
      <div class="training-form-col">
        <el-card shadow="hover">
          <template #header>
            <span class="card-title">{{ editingId ? '编辑记录' : '添加训练记录' }}</span>
          </template>
          <el-form :model="form" label-width="80px">
            <el-form-item label="训练项目">
              <el-input v-model="form.exercise" placeholder="例如：卧推、深蹲、跑步" />
            </el-form-item>
            <el-row :gutter="12">
              <el-col :span="12">
                <el-form-item label="组数">
                  <el-input-number v-model="form.sets" :min="1" style="width:100%" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="次数">
                  <el-input-number v-model="form.reps" :min="1" style="width:100%" />
                </el-form-item>
              </el-col>
            </el-row>
            <el-row :gutter="12">
              <el-col :span="12">
                <el-form-item label="重量(kg)">
                  <el-input-number v-model="form.weight" :min="0" :precision="1" style="width:100%" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="时长(分)">
                  <el-input-number v-model="form.durationMinutes" :min="0" style="width:100%" />
                </el-form-item>
              </el-col>
            </el-row>
            <el-form-item label="日期">
              <el-date-picker v-model="form.recordDate" type="date" value-format="YYYY-MM-DD" placeholder="选择日期" style="width:100%" />
            </el-form-item>
            <el-form-item label="备注">
              <el-input v-model="form.notes" type="textarea" :rows="2" placeholder="训练感受、注意事项等" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="submitting" @click="handleSave" style="width:100%">
                {{ editingId ? '保存修改' : '添加记录' }}
              </el-button>
              <el-button v-if="editingId" @click="cancelEdit" style="width:100%;margin-left:0;margin-top:8px">取消</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </div>

      <div class="training-list-col">
        <el-card shadow="hover" v-loading="loading">
          <template #header>
            <span class="card-title">历史记录</span>
          </template>
          <div v-if="tableData.length === 0">
            <el-empty description="暂无训练记录" />
          </div>
          <div v-else class="record-list">
            <div v-for="item in tableData" :key="item.id" class="record-item">
              <div class="record-main">
                <div class="record-header">
                  <span class="record-exercise">{{ item.exercise }}</span>
                  <span class="record-date">{{ item.recordDate }}</span>
                </div>
                <div class="record-detail">
                  <span v-if="item.sets">{{ item.sets }} 组</span>
                  <span v-if="item.reps">{{ item.reps }} 次</span>
                  <span v-if="item.weight">{{ item.weight }} kg</span>
                  <span v-if="item.durationMinutes">{{ item.durationMinutes }} 分钟</span>
                </div>
                <div v-if="item.notes" class="record-notes">{{ item.notes }}</div>
              </div>
              <div class="record-actions">
                <el-button type="primary" link size="small" @click="startEdit(item)">编辑</el-button>
                <el-button type="danger" link size="small" @click="handleDelete(item.id)">删除</el-button>
              </div>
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
import { addTrainingRecord, getMyTrainingRecords, updateTrainingRecord, deleteTrainingRecord } from '@/api/trainingrecord'

const loading = ref(false)
const submitting = ref(false)
const editingId = ref<number | null>(null)
const tableData = ref<any[]>([])

const form = reactive<any>({
  exercise: '', sets: null, reps: null, weight: null, durationMinutes: null, notes: '', recordDate: '',
})

function resetForm() {
  form.exercise = ''
  form.sets = null
  form.reps = null
  form.weight = null
  form.durationMinutes = null
  form.notes = ''
  form.recordDate = ''
  editingId.value = null
}

function startEdit(item: any) {
  editingId.value = item.id
  form.exercise = item.exercise
  form.sets = item.sets
  form.reps = item.reps
  form.weight = item.weight
  form.durationMinutes = item.durationMinutes
  form.notes = item.notes
  form.recordDate = item.recordDate
}

function cancelEdit() { resetForm() }

async function handleSave() {
  if (!form.exercise) { ElMessage.warning('请输入训练项目'); return }
  submitting.value = true
  try {
    if (editingId.value) {
      await updateTrainingRecord(editingId.value, { ...form })
      ElMessage.success('修改成功')
    } else {
      await addTrainingRecord({ ...form })
      ElMessage.success('添加成功')
    }
    resetForm()
    loadData()
  } catch { /* handled */ } finally { submitting.value = false }
}

async function handleDelete(id: number) {
  try {
    await ElMessageBox.confirm('确定删除此训练记录？', '提示', { type: 'warning' })
    await deleteTrainingRecord(id)
    ElMessage.success('删除成功')
    loadData()
  } catch { /* cancelled */ }
}

async function loadData() {
  loading.value = true
  try {
    const res = await getMyTrainingRecords()
    tableData.value = res.data
  } catch { /* handled */ } finally { loading.value = false }
}

onMounted(loadData)
</script>

<style scoped>
.training-grid {
  display: grid;
  grid-template-columns: 380px 1fr;
  gap: 20px;
  align-items: start;
}
@media (max-width: 860px) {
  .training-grid { grid-template-columns: 1fr; }
}

.card-title {
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary);
}

.record-item {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  padding: 14px 0;
  border-bottom: 1px solid var(--border-light);
}
.record-item:last-child { border-bottom: none; }
.record-header { display: flex; justify-content: space-between; gap: 12px; margin-bottom: 6px; }
.record-exercise { font-weight: 600; color: var(--text-primary); font-size: 14px; }
.record-date { font-size: 12px; color: var(--text-muted); white-space: nowrap; }
.record-detail { display: flex; gap: 12px; font-size: 13px; color: var(--text-secondary); }
.record-notes { margin-top: 6px; font-size: 12px; color: var(--text-muted); font-style: italic; }
.record-actions { display: flex; flex-shrink: 0; gap: 4px; margin-left: 12px; }
</style>
