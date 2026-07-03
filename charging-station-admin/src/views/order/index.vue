<template>
  <div class="order-page">
    <el-card class="page-card">
      <template #header>
        <div class="card-header">
          <div class="header-title">
            <el-icon size="20" color="#1890ff"><Document /></el-icon>
            <span>订单管理</span>
          </div>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" stripe border class="custom-table">
        <el-table-column prop="orderNo" label="订单号" min-width="180">
          <template #default="{ row }">
            <div class="order-cell">
              <el-icon color="#1890ff"><Document /></el-icon>
              <span class="order-no">{{ row.orderNo }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="110" align="center">
          <template #default="{ row }">
            <el-tag
              :type="row.status === 1 ? 'warning' : 'success'"
              effect="light"
              class="status-tag"
            >
              <el-icon v-if="row.status === 1"><Loading /></el-icon>
              <el-icon v-else><CircleCheck /></el-icon>
              {{ row.status === 1 ? '充电中' : '已完成' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="amount" label="金额(元)" width="120" align="right">
          <template #default="{ row }">
            <span class="amount">¥ {{ row.amount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="electricity" label="电量(度)" width="110" align="center">
          <template #default="{ row }">
            <span class="electricity">{{ row.electricity }} 度</span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" min-width="170">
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
import { getOrderList } from '@/api/order'
import { Document, Loading, CircleCheck, Clock } from '@element-plus/icons-vue'

const loading = ref(false)
const tableData = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)

const loadData = async () => {
  loading.value = true
  try {
    const res = await getOrderList({ page: page.value, size: size.value })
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

.order-cell {
  display: flex;
  align-items: center;
  gap: 8px;
}

.order-no {
  font-family: 'Courier New', monospace;
  font-weight: 500;
  color: #374151;
}

.status-tag {
  display: inline-flex;
  align-items: center;
  gap: 4px;
}

.amount {
  color: #f97316;
  font-weight: 600;
  font-size: 15px;
}

.electricity {
  color: #1890ff;
  font-weight: 500;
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
