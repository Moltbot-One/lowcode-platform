<script setup lang="ts">
import { ref, onMounted, onBeforeUnmount } from 'vue'
import * as echarts from 'echarts'
import { useRouter } from 'vue-router'
import {
  Grid,
  User,
  Coin,
  Share,
  Plus,
  Edit,
  DataAnalysis,
} from '@element-plus/icons-vue'

const router = useRouter()

const statsCards = ref([
  { title: '应用总数', value: 128, icon: Grid, color: '#409eff', bg: '#ecf5ff', trend: '+12%' },
  { title: '活跃用户', value: 2560, icon: User, color: '#67c23a', bg: '#f0f9eb', trend: '+8%' },
  { title: '数据模型', value: 356, icon: Coin, color: '#e6a23c', bg: '#fdf6ec', trend: '+5%' },
  { title: '流程实例', value: 1024, icon: Share, color: '#f56c6c', bg: '#fef0f0', trend: '+15%' },
])

const trendChartRef = ref<HTMLDivElement>()
const pieChartRef = ref<HTMLDivElement>()
let trendChart: echarts.ECharts | null = null
let pieChart: echarts.ECharts | null = null

const recentActivities = ref([
  { user: '张三', action: '创建了应用', target: '客户管理系统', time: '10分钟前' },
  { user: '李四', action: '发布了数据模型', target: '订单模型 v2.0', time: '30分钟前' },
  { user: '王五', action: '修改了表单', target: '请假申请表', time: '1小时前' },
  { user: '赵六', action: '部署了流程', target: '审批流程', time: '2小时前' },
  { user: '钱七', action: '创建了报表', target: '销售月报', time: '3小时前' },
  { user: '孙八', action: '更新了应用', target: '库存管理系统', time: '4小时前' },
])

function initTrendChart() {
  if (!trendChartRef.value) return
  trendChart = echarts.init(trendChartRef.value)
  trendChart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: ['新增应用', '活跃应用'], top: 0 },
    grid: { left: '3%', right: '4%', bottom: '3%', top: 40, containLabel: true },
    xAxis: {
      type: 'category',
      data: ['1月', '2月', '3月', '4月', '5月', '6月', '7月', '8月', '9月', '10月', '11月', '12月'],
      axisLine: { lineStyle: { color: '#e4e7ed' } },
      axisLabel: { color: '#909399' },
    },
    yAxis: {
      type: 'value',
      axisLine: { show: false },
      axisTick: { show: false },
      splitLine: { lineStyle: { color: '#f0f2f5' } },
      axisLabel: { color: '#909399' },
    },
    series: [
      {
        name: '新增应用',
        type: 'line',
        smooth: true,
        data: [12, 18, 15, 22, 28, 25, 32, 35, 30, 38, 42, 45],
        lineStyle: { width: 3, color: '#409eff' },
        itemStyle: { color: '#409eff' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(64,158,255,0.3)' },
            { offset: 1, color: 'rgba(64,158,255,0.02)' },
          ]),
        },
      },
      {
        name: '活跃应用',
        type: 'line',
        smooth: true,
        data: [8, 12, 10, 16, 20, 18, 24, 28, 22, 30, 35, 38],
        lineStyle: { width: 3, color: '#67c23a' },
        itemStyle: { color: '#67c23a' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(103,194,58,0.3)' },
            { offset: 1, color: 'rgba(103,194,58,0.02)' },
          ]),
        },
      },
    ],
  })
}

function initPieChart() {
  if (!pieChartRef.value) return
  pieChart = echarts.init(pieChartRef.value)
  pieChart.setOption({
    tooltip: { trigger: 'item' },
    legend: { orient: 'vertical', right: 10, top: 'center' },
    series: [
      {
        name: '数据分布',
        type: 'pie',
        radius: ['40%', '70%'],
        center: ['35%', '50%'],
        avoidLabelOverlap: false,
        itemStyle: { borderRadius: 8, borderColor: '#fff', borderWidth: 2 },
        label: { show: false },
        emphasis: {
          label: { show: true, fontSize: 14, fontWeight: 'bold' },
        },
        data: [
          { value: 35, name: '客户管理', itemStyle: { color: '#409eff' } },
          { value: 25, name: '订单管理', itemStyle: { color: '#67c23a' } },
          { value: 20, name: '库存管理', itemStyle: { color: '#e6a23c' } },
          { value: 15, name: '审批流程', itemStyle: { color: '#f56c6c' } },
          { value: 5, name: '其他', itemStyle: { color: '#909399' } },
        ],
      },
    ],
  })
}

function handleResize() {
  trendChart?.resize()
  pieChart?.resize()
}

onMounted(() => {
  initTrendChart()
  initPieChart()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  trendChart?.dispose()
  pieChart?.dispose()
})
</script>

<template>
  <div class="dashboard-container">
    <div class="stats-row">
      <el-card
        v-for="stat in statsCards"
        :key="stat.title"
        class="stat-card"
        shadow="hover"
      >
        <div class="stat-content">
          <div class="stat-info">
            <div class="stat-title">{{ stat.title }}</div>
            <div class="stat-value">{{ stat.value.toLocaleString() }}</div>
            <div class="stat-trend" :style="{ color: stat.color }">
              {{ stat.trend }} 较上月
            </div>
          </div>
          <div class="stat-icon" :style="{ background: stat.bg }">
            <el-icon :size="28" :style="{ color: stat.color }">
              <component :is="stat.icon" />
            </el-icon>
          </div>
        </div>
      </el-card>
    </div>

    <div class="quick-actions">
      <el-card shadow="hover">
        <template #header>
          <span class="card-title">快捷操作</span>
        </template>
        <div class="action-buttons">
          <el-button type="primary" :icon="Plus" @click="router.push('/applications')">
            创建应用
          </el-button>
          <el-button type="success" :icon="Coin" @click="router.push('/data-models')">
            新建模型
          </el-button>
          <el-button type="warning" :icon="Edit" @click="router.push('/form-designer')">
            设计表单
          </el-button>
          <el-button type="danger" :icon="Share" @click="router.push('/process-designer')">
            设计流程
          </el-button>
          <el-button :icon="DataAnalysis" @click="router.push('/reports')">
            查看报表
          </el-button>
        </div>
      </el-card>
    </div>

    <el-row :gutter="20">
      <el-col :span="16">
        <el-card shadow="hover" class="chart-card">
          <template #header>
            <span class="card-title">应用趋势</span>
          </template>
          <div ref="trendChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover" class="chart-card">
          <template #header>
            <span class="card-title">数据分布</span>
          </template>
          <div ref="pieChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="hover" class="activity-card">
      <template #header>
        <span class="card-title">最近动态</span>
      </template>
      <el-table :data="recentActivities" stripe style="width: 100%">
        <el-table-column prop="user" label="用户" width="100" />
        <el-table-column prop="action" label="操作" width="150" />
        <el-table-column prop="target" label="目标" />
        <el-table-column prop="time" label="时间" width="150" />
      </el-table>
    </el-card>
  </div>
</template>

<style lang="scss" scoped>
.dashboard-container {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.stats-row {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.stat-card {
  :deep(.el-card__body) {
    padding: 20px;
  }

  .stat-content {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .stat-info {
    .stat-title {
      font-size: 14px;
      color: #909399;
      margin-bottom: 8px;
    }

    .stat-value {
      font-size: 28px;
      font-weight: 700;
      color: #303133;
      margin-bottom: 4px;
    }

    .stat-trend {
      font-size: 12px;
    }
  }

  .stat-icon {
    width: 56px;
    height: 56px;
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
  }
}

.quick-actions {
  .action-buttons {
    display: flex;
    gap: 12px;
    flex-wrap: wrap;
  }
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.chart-card {
  .chart-container {
    height: 320px;
  }
}

.activity-card {
  margin-top: 0;
}

@media (max-width: 1200px) {
  .stats-row {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .stats-row {
    grid-template-columns: 1fr;
  }
}
</style>
