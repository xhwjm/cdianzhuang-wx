<template>
  <div class="user-page">
    <el-card class="page-card">
      <template #header>
        <div class="card-header">
          <div class="header-title">
            <el-icon size="20" color="#1890ff"><User /></el-icon>
            <span>用户管理</span>
          </div>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" stripe border class="custom-table">
        <el-table-column prop="nickname" label="昵称" min-width="140">
          <template #default="{ row }">
            <div class="user-cell">
              <div class="user-avatar-small">
                <el-icon><UserFilled /></el-icon>
              </div>
              <span class="nickname">{{ row.nickname }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="手机号" width="140">
          <template #default="{ row }">
            <span class="phone">{{ row.phone }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="balance" label="余额" width="120" align="right">
          <template #default="{ row }">
            <span class="balance">¥ {{ row.balance }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag
              :type="row.status === 1 ? 'success' : 'danger'"
              effect="light"
              class="status-tag"
            >
              <el-icon v-if="row.status === 1"><CircleCheck /></el-icon>
              <el-icon v-else><CircleClose /></el-icon>
              {{ row.status === 1 ? '正常' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="注册时间" min-width="170">
          <template #default="{ row }">
            <div class="time-cell">
              <el-icon color="#9ca3af"><Clock /></el-icon>
              <span>{{ row.createTime }}</span>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="page"
        v-model:page-size="size"
        :total="total"
        layout="total, prev, pager, next"
        @current-change="loadData"
        class="custom-pagination"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getUserList } from '@/api/user'
import { User, UserFilled, CircleCheck, CircleClose, Clock } from '@element-plus/icons-vue'

const loading = ref(false)
const tableData = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)

const loadData = async () => {
  loading.value = true
  try {
    const res = await getUserList({ page: page.value, size: size.value })
    tableData.value = res.data.records || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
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

.user-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.user-avatar-small {
  width: 32px;
  height: 32px;
  background: linear-gradient(135deg, #e0f2fe, #bae6fd);
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #1890ff;
}

.nickname {
  font-weight: 500;
  color: #374151;
}

.phone {
  font-family: 'Courier New', monospace;
  color: #6b7280;
  font-size: 13px;
}

.balance {
  color: #f97316;
  font-weight: 600;
  font-size: 15px;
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

.custom-pagination {
  margin-top: 24px;
}
</style>
