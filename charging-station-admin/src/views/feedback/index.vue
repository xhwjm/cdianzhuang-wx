<template>
  <div class="feedback-page">
    <el-card class="page-card">
      <template #header>
        <div class="card-header">
          <div class="header-title">
            <el-icon size="20" color="#1890ff"><Warning /></el-icon>
            <span>故障反馈</span>
          </div>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" stripe border class="custom-table">
        <el-table-column prop="type" label="类型" width="120" align="center">
          <template #default="{ row }">
            <el-tag :type="getTypeTag(row.type)" effect="light" class="type-tag">
              {{ row.type }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="content" label="内容" min-width="250" show-overflow-tooltip>
          <template #default="{ row }">
            <div class="content-cell">
              <el-icon color="#9ca3af"><ChatDotRound /></el-icon>
              <span>{{ row.content }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="110" align="center">
          <template #default="{ row }">
            <el-tag
              :type="row.status === 0 ? 'warning' : 'success'"
              effect="light"
              class="status-tag"
            >
              <el-icon v-if="row.status === 0"><Timer /></el-icon>
              <el-icon v-else><CircleCheck /></el-icon>
              {{ row.status === 0 ? '待处理' : '已处理' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="提交时间" min-width="170">
          <template #default="{ row }">
            <div class="time-cell">
              <el-icon color="#9ca3af"><Clock /></el-icon>
              <span>{{ row.createTime }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right" align="center">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleReply(row)" class="action-link">
              <el-icon><ChatLineRound /></el-icon>
              回复
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" title="回复反馈" width="500px" class="custom-dialog">
      <div class="reply-info" v-if="currentFeedback">
        <div class="reply-label">反馈内容：</div>
        <div class="reply-content">{{ currentFeedback.content }}</div>
      </div>
      <el-input
        v-model="replyContent"
        type="textarea"
        :rows="4"
        placeholder="请输入回复内容..."
        class="reply-input"
      />
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">
          <el-icon><Promotion /></el-icon>
          发送回复
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getFeedbackList, replyFeedback } from '@/api/feedback'
import { Warning, ChatDotRound, Timer, CircleCheck, Clock, ChatLineRound, Promotion } from '@element-plus/icons-vue'

const loading = ref(false)
const tableData = ref([])
const dialogVisible = ref(false)
const replyContent = ref('')
const currentId = ref(null)
const currentFeedback = ref(null)

const getTypeTag = (type) => {
  const typeMap = {
    '设备故障': 'danger',
    '充电桩问题': 'warning',
    '支付问题': 'primary',
    '其他': 'info'
  }
  return typeMap[type] || 'info'
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getFeedbackList({ page: 1, size: 100 })
    tableData.value = res.data.records || []
  } finally {
    loading.value = false
  }
}

const handleReply = (row) => {
  currentId.value = row.id
  currentFeedback.value = row
  replyContent.value = row.reply || ''
  dialogVisible.value = true
}

const handleSubmit = async () => {
  await replyFeedback(currentId.value, { reply: replyContent.value })
  ElMessage.success('回复成功')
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

.type-tag {
  font-weight: 500;
}

.content-cell {
  display: flex;
  align-items: center;
  gap: 8px;
}

.status-tag {
  display: inline-flex;
  align-items: center;
  gap: 4px;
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

.reply-info {
  margin-bottom: 20px;
  padding: 16px;
  background: #f8fafc;
  border-radius: 12px;
}

.reply-label {
  font-size: 13px;
  color: #6b7280;
  margin-bottom: 8px;
}

.reply-content {
  color: #374151;
  font-size: 14px;
  line-height: 1.6;
}

.reply-input :deep(.el-textarea__inner) {
  border-radius: 12px;
  padding: 12px 16px;
}
</style>
