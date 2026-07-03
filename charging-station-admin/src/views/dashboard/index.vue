<template>
  <div class="dashboard">
    <el-row :gutter="20">
      <el-col :span="6" v-for="(item, index) in statisticsCards" :key="item.title">
        <el-card class="stat-card" :style="{ '--card-index': index }">
          <div class="stat-icon-wrapper" :class="item.iconClass">
            <el-icon size="28"><component :is="item.icon" /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ item.value }}</div>
            <div class="stat-title">{{ item.title }}</div>
          </div>
          <div class="stat-trend" v-if="item.trend">
            <span :class="item.trend > 0 ? 'up' : 'down'">
              {{ item.trend > 0 ? '+' : '' }}{{ item.trend }}%
            </span>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 24px">
      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <div class="chart-header">
              <div class="chart-title">
                <el-icon><TrendCharts /></el-icon>
                <span>订单趋势</span>
              </div>
            </div>
          </template>
          <div ref="lineChartRef" style="height: 320px"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <div class="chart-header">
              <div class="chart-title">
                <el-icon><PieChart /></el-icon>
                <span>充电桩类型分布</span>
              </div>
            </div>
          </template>
          <div ref="pieChartRef" style="height: 320px"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import * as echarts from 'echarts'
import { getOrderStatistics } from '@/api/order'
import { User, Document, Money, Lightning, TrendCharts, PieChart } from '@element-plus/icons-vue'

const lineChartRef = ref()
const pieChartRef = ref()
let lineChart = null
let pieChart = null

const statisticsCards = ref([
  { title: '总用户数', value: 1234, icon: 'User', iconClass: 'icon-blue', trend: 12.5 },
  { title: '总订单数', value: 5678, icon: 'Document', iconClass: 'icon-green', trend: 8.3 },
  { title: '总营收(元)', value: '89,234.50', icon: 'Money', iconClass: 'icon-orange', trend: 15.2 },
  { title: '充电桩数', value: 156, icon: 'Lightning', iconClass: 'icon-purple', trend: -2.1 }
])

const initLineChart = () => {
  lineChart = echarts.init(lineChartRef.value)
  const option = {
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(255,255,255,0.95)',
      borderColor: '#e5e7eb',
      borderWidth: 1,
      textStyle: { color: '#374151' },
      axisPointer: {
        type: 'line',
        lineStyle: { color: '#1890ff', width: 2 }
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      top: '10%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: ['1月', '2月', '3月', '4月', '5月', '6月'],
      axisLine: { lineStyle: { color: '#e5e7eb' } },
      axisLabel: { color: '#6b7280' },
      axisTick: { show: false }
    },
    yAxis: {
      type: 'value',
      axisLine: { show: false },
      axisTick: { show: false },
      splitLine: { lineStyle: { color: '#f3f4f6', type: 'dashed' } },
      axisLabel: { color: '#6b7280' }
    },
    series: [{
      data: [120, 200, 150, 80, 70, 110],
      type: 'line',
      smooth: true,
      symbol: 'circle',
      symbolSize: 8,
      itemStyle: {
        color: '#1890ff',
        borderColor: '#fff',
        borderWidth: 2
      },
      lineStyle: {
        color: '#1890ff',
        width: 3
      },
      areaStyle: {
        color: {
          type: 'linear',
          x: 0, y: 0, x2: 0, y2: 1,
          colorStops: [
            { offset: 0, color: 'rgba(24,144,255,0.25)' },
            { offset: 1, color: 'rgba(24,144,255,0.02)' }
          ]
        }
      }
    }]
  }
  lineChart.setOption(option)
}

const initPieChart = () => {
  pieChart = echarts.init(pieChartRef.value)
  const option = {
    tooltip: {
      trigger: 'item',
      backgroundColor: 'rgba(255,255,255,0.95)',
      borderColor: '#e5e7eb',
      borderWidth: 1,
      textStyle: { color: '#374151' },
      formatter: '{b}: {c} ({d}%)'
    },
    legend: {
      bottom: '5%',
      itemWidth: 12,
      itemHeight: 12,
      textStyle: { color: '#6b7280' }
    },
    series: [{
      type: 'pie',
      radius: ['45%', '70%'],
      center: ['50%', '45%'],
      avoidLabelOverlap: false,
      itemStyle: {
        borderRadius: 8,
        borderColor: '#fff',
        borderWidth: 3
      },
      label: {
        show: false
      },
      emphasis: {
        label: {
          show: true,
          fontSize: 16,
          fontWeight: 'bold'
        },
        itemStyle: {
          shadowBlur: 10,
          shadowOffsetX: 0,
          shadowColor: 'rgba(0, 0, 0, 0.1)'
        }
      },
      data: [
        { value: 1048, name: '直流快充', itemStyle: { color: '#1890ff' } },
        { value: 735, name: '交流慢充', itemStyle: { color: '#36cfc9' } }
      ]
    }]
  }
  pieChart.setOption(option)
}

onMounted(() => {
  initLineChart()
  initPieChart()
  getOrderStatistics().then(res => {
    if (res.data) {
      statisticsCards.value[1].value = res.data.totalOrders || 5678
      statisticsCards.value[2].value = res.data.totalAmount || '89,234.50'
    }
  })
})

onUnmounted(() => {
  lineChart?.dispose()
  pieChart?.dispose()
})
</script>

<style scoped>
.dashboard {
  padding: 4px;
}

.stat-card {
  position: relative;
  overflow: hidden;
  border-radius: 16px;
  border: none;
  transition: all 0.3s ease;
  animation: slideUp 0.5s ease-out calc(var(--card-index) * 0.1s) both;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 40px rgba(0, 0, 0, 0.1);
}

.stat-card :deep(.el-card__body) {
  display: flex;
  align-items: center;
  padding: 24px;
  position: relative;
}

.stat-icon-wrapper {
  width: 56px;
  height: 56px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 16px;
  flex-shrink: 0;
}

.icon-blue {
  background: linear-gradient(135deg, #e0f2fe, #bae6fd);
  color: #1890ff;
}

.icon-green {
  background: linear-gradient(135deg, #dcfce7, #bbf7d0);
  color: #22c55e;
}

.icon-orange {
  background: linear-gradient(135deg, #ffedd5, #fed7aa);
  color: #f97316;
}

.icon-purple {
  background: linear-gradient(135deg, #f3e8ff, #e9d5ff);
  color: #a855f7;
}

.stat-content {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #1f2937;
  margin-bottom: 6px;
  line-height: 1;
}

.stat-title {
  font-size: 14px;
  color: #6b7280;
  font-weight: 500;
}

.stat-trend {
  position: absolute;
  top: 20px;
  right: 20px;
  font-size: 13px;
  font-weight: 600;
}

.stat-trend .up {
  color: #22c55e;
}

.stat-trend .down {
  color: #ef4444;
}

.chart-card {
  border-radius: 16px;
  border: none;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.05);
  transition: all 0.3s ease;
}

.chart-card:hover {
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.08);
}

.chart-card :deep(.el-card__header) {
  padding: 18px 24px;
  border-bottom: 1px solid #f3f4f6;
}

.chart-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.chart-title {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
}

.chart-title .el-icon {
  color: #1890ff;
}

@keyframes slideUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
</style>
