<template>
  <div class="notice-page">
    <el-card class="page-card">
      <template #header>
        <div class="card-header">
          <div class="header-title">
            <el-icon size="20" color="#1890ff"><Bell /></el-icon>
            <span>公告管理</span>
          </div>
          <el-button type="primary" @click="handleAdd" class="action-btn">
            <el-icon><Plus /></el-icon>
            发布公告
          </el-button>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" stripe border class="custom-table">
        <el-table-column prop="title" label="标题" min-width="200">
          <template #default="{ row }">
            <div class="title-cell">
              <el-icon color="#1890ff"><Notification /></el-icon>
              <span class="notice-title">{{ row.title }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="content" label="内容" min-width="300" show-overflow-tooltip>
          <template #default="{ row }">
            <span class="notice-content">{{ row.content }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="publishTime" label="发布时间" width="170">
          <template #default="{ row }">
            <div class="time-cell">
              <el-icon color="#9ca3af"><Clock /></el-icon>
              <span>{{ row.publishTime }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right" align="center">
          <template #default="{ row }">
            <el-button type="danger" link @click="handleDelete(row)" class="action-link">
              <el-icon><Delete /></el-icon>
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" title="发布公告" width="500px" class="custom-dialog">
      <el-form :model="form" label-width="60px" class="dialog-form">
        <el-form-item label="标题">
          <el-input v-model="form.title" placeholder="请输入公告标题" />
        </el-form-item>
        <el-form-item label="内容">
          <el-input
            v-model="form.content"
            type="textarea"
            :rows="5"
            placeholder="请输入公告内容..."
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">
          <el-icon><Promotion /></el-icon>
          发布
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getNoticeList, addNotice, deleteNotice } from '@/api/notice'
import { Bell, Plus, Notification, Clock, Delete, Promotion } from '@element-plus/icons-vue'

const loading = ref(false)
const tableData = ref([])
const dialogVisible = ref(false)
const form = reactive({ title: '', content: '' })

const loadData = async () => {
  loading.value = true
  try {
    const res = await getNoticeList({ page: 1, size: 100 })
    tableData.value = res.data.records || []
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  form.title = ''
  form.content = ''
  dialogVisible.value = true
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确认删除该公告？', '提示', { type: 'warning' })
    await deleteNotice(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch {}
}

const handleSubmit = async () => {
  await addNotice(form)
  ElMessage.success('发布成功')
  dialogVisible.value = false
  loadData()
}

onMounted(loadData)
</script>

<style scoped>
.page-card {
  border-radius: 16px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-title {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
}

.action-btn {
  display: flex;
  align-items: center;
  gap: 6px;
}

.title-cell {
  display: flex;
  align-items: center;
  gap: 8px;
}

.notice-title {
  font-weight: 500;
  color: #374151;
}

.notice-content {
  color: #6b7280;
  font-size: 13px;
}

.time-cell {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #6b7280;
  font-size: 13px;
}

.action-link {
  display: inline-flex;
  align-items: center;
  gap: 4px;
}

.dialog-form :deep(.el-form-item__label) {
  font-weight: 500;
  color: #374151;
}

.dialog-form :deep(.el-textarea__inner) {
  border-radius: 12px;
  padding: 12px 16px;
}
</style>
