<script setup lang="ts">
import { ref, reactive, onMounted, onBeforeUnmount, watch, nextTick } from 'vue'
import * as echarts from 'echarts'
import { ElMessage } from 'element-plus'
import { Plus, Edit, Delete, View } from '@element-plus/icons-vue'
import { generateId } from '@/utils'

interface ChartItem {
  id: string
  name: string
  type: 'bar' | 'line' | 'pie' | 'radar' | 'scatter' | 'gauge' | 'funnel'
  config: Record<string, unknown>
}

const dashboards = ref([
  { id: '1', name: '销售数据看板', charts: [] as string[] },
  { id: '2', name: '运营分析看板', charts: [] as string[] },
])

const selectedDashboard = ref('1')
const charts = ref<ChartItem[]>([
  { id: generateId(), name: '月度销售额', type: 'bar', config: {} },
  { id: generateId(), name: '用户增长趋势', type: 'line', config: {} },
  { id: generateId(), name: '产品分布', type: 'pie', config: {} },
])

const chartDialogVisible = ref(false)
const chartForm = reactive<Partial<ChartItem>>({
  id: '',
  name: '',
  type: 'bar',
})

const chartTypeOptions = [
  { label: '柱状图', value: 'bar' },
  { label: '折线图', value: 'line' },
  { label: '饼图', value: 'pie' },
  { label: '雷达图', value: 'radar' },
  { label: '散点图', value: 'scatter' },
  { label: '仪表盘', value: 'gauge' },
  { label: '漏斗图', value: 'funnel' },
]

const previewChartRef = ref<HTMLDivElement>()
let previewChart: echarts.ECharts | null = null
const previewVisible = ref(false)
const previewType = ref<ChartItem['type']>('bar')

function getChartOption(type: ChartItem['type']) {
  const months = ['1月', '2月', '3月', '4月', '5月', '6月']
  const data = [120, 200, 150, 80, 70, 110]

  switch (type) {
    case 'bar':
      return {
        tooltip: { trigger: 'axis' },
        xAxis: { type: 'category', data: months },
        yAxis: { type: 'value' },
        series: [{ type: 'bar', data, itemStyle: { color: '#409eff', borderRadius: [4, 4, 0, 0] } }],
      }
    case 'line':
      return {
        tooltip: { trigger: 'axis' },
        xAxis: { type: 'category', data: months },
        yAxis: { type: 'value' },
        series: [{
          type: 'line', data, smooth: true,
          lineStyle: { color: '#67c23a', width: 3 },
          itemStyle: { color: '#67c23a' },
          areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: 'rgba(103,194,58,0.3)' }, { offset: 1, color: 'rgba(103,194,58,0.02)' }]) },
        }],
      }
    case 'pie':
      return {
        tooltip: { trigger: 'item' },
        series: [{
          type: 'pie', radius: ['40%', '70%'],
          data: [
            { value: 35, name: '产品A', itemStyle: { color: '#409eff' } },
            { value: 25, name: '产品B', itemStyle: { color: '#67c23a' } },
            { value: 20, name: '产品C', itemStyle: { color: '#e6a23c' } },
            { value: 20, name: '产品D', itemStyle: { color: '#f56c6c' } },
          ],
          itemStyle: { borderRadius: 8, borderColor: '#fff', borderWidth: 2 },
        }],
      }
    case 'radar':
      return {
        tooltip: {},
        radar: { indicator: [{ name: '销售', max: 200 }, { name: '管理', max: 200 }, { name: '技术', max: 200 }, { name: '客服', max: 200 }, { name: '研发', max: 200 }, { name: '市场', max: 200 }] },
        series: [{ type: 'radar', data: [{ value: [120, 100, 150, 80, 170, 110], name: '预算' }] }],
      }
    case 'scatter':
      return {
        tooltip: {},
        xAxis: { type: 'value' },
        yAxis: { type: 'value' },
        series: [{ type: 'scatter', data: Array.from({ length: 30 }, () => [Math.random() * 100, Math.random() * 100]), itemStyle: { color: '#409eff' } }],
      }
    case 'gauge':
      return {
        series: [{ type: 'gauge', detail: { formatter: '{value}%' }, data: [{ value: 72, name: '完成率' }], axisLine: { lineStyle: { color: [[0.3, '#67c23a'], [0.7, '#e6a23c'], [1, '#f56c6c']] } } }],
      }
    case 'funnel':
      return {
        tooltip: { trigger: 'item' },
        series: [{ type: 'funnel', data: [{ value: 100, name: '展示' }, { value: 80, name: '访问' }, { value: 60, name: '咨询' }, { value: 40, name: '订单' }, { value: 20, name: '成交' }], left: '10%', width: '80%' }],
      }
    default:
      return {}
  }
}

function handleCreateChart() {
  Object.assign(chartForm, { id: '', name: '', type: 'bar' })
  chartDialogVisible.value = true
}

function handleEditChart(chart: ChartItem) {
  Object.assign(chartForm, { ...chart })
  chartDialogVisible.value = true
}

function handleChartSubmit() {
  if (!chartForm.name || !chartForm.type) {
    ElMessage.warning('请填写完整信息')
    return
  }
  if (chartForm.id) {
    const idx = charts.value.findIndex((c) => c.id === chartForm.id)
    if (idx > -1) charts.value[idx] = { ...chartForm } as ChartItem
    ElMessage.success('更新成功')
  } else {
    charts.value.push({ id: generateId(), name: chartForm.name!, type: chartForm.type!, config: {} })
    ElMessage.success('创建成功')
  }
  chartDialogVisible.value = false
}

function handleDeleteChart(chart: ChartItem) {
  const idx = charts.value.findIndex((c) => c.id === chart.id)
  if (idx > -1) charts.value.splice(idx, 1)
  ElMessage.success('删除成功')
}

function handlePreview(chart: ChartItem) {
  previewVisible.value = true
  previewType.value = chart.type
  nextTick(() => {
    initPreviewChart()
  })
}

function initPreviewChart() {
  if (!previewChartRef.value) return
  if (previewChart) previewChart.dispose()
  previewChart = echarts.init(previewChartRef.value)
  previewChart.setOption(getChartOption(previewType.value))
}

function handleResize() {
  previewChart?.resize()
}

onMounted(() => {
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  previewChart?.dispose()
})
</script>

<template>
  <div class="page-container report-container">
    <div class="report-left">
      <div class="panel-header">
        <span class="panel-title">看板列表</span>
        <el-button type="primary" :icon="Plus" size="small">新建</el-button>
      </div>
      <div class="dashboard-list">
        <div
          v-for="db in dashboards"
          :key="db.id"
          class="dashboard-item"
          :class="{ active: selectedDashboard === db.id }"
          @click="selectedDashboard = db.id"
        >
          <el-icon><DataAnalysis /></el-icon>
          <span>{{ db.name }}</span>
        </div>
      </div>
    </div>

    <div class="report-right">
      <div class="panel-header">
        <span class="panel-title">图表配置</span>
        <el-button type="primary" :icon="Plus" @click="handleCreateChart">新建图表</el-button>
      </div>

      <div class="charts-grid">
        <el-card v-for="chart in charts" :key="chart.id" class="chart-card" shadow="hover">
          <div class="chart-header">
            <span class="chart-name">{{ chart.name }}</span>
            <el-tag size="small">{{ chartTypeOptions.find(t => t.value === chart.type)?.label }}</el-tag>
          </div>
          <div class="chart-preview-mini">
            <el-icon :size="48" color="#c0c4cc"><DataAnalysis /></el-icon>
          </div>
          <div class="chart-actions">
            <el-button type="primary" :icon="View" size="small" text @click="handlePreview(chart)">预览</el-button>
            <el-button :icon="Edit" size="small" text @click="handleEditChart(chart)">编辑</el-button>
            <el-button type="danger" :icon="Delete" size="small" text @click="handleDeleteChart(chart)">删除</el-button>
          </div>
        </el-card>
      </div>
    </div>

    <el-dialog v-model="chartDialogVisible" :title="chartForm.id ? '编辑图表' : '新建图表'" width="480px" destroy-on-close>
      <el-form :model="chartForm" label-width="80px">
        <el-form-item label="图表名称">
          <el-input v-model="chartForm.name" placeholder="请输入图表名称" />
        </el-form-item>
        <el-form-item label="图表类型">
          <el-select v-model="chartForm.type" placeholder="请选择图表类型" style="width: 100%">
            <el-option v-for="t in chartTypeOptions" :key="t.value" :label="t.label" :value="t.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="数据源">
          <el-input v-model="chartForm.config!.dataSource" placeholder="请输入数据源" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="chartDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleChartSubmit">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="previewVisible" :title="`图表预览 - ${chartTypeOptions.find(t => t.value === previewType)?.label}`" width="700px" destroy-on-close>
      <div ref="previewChartRef" style="height: 400px"></div>
    </el-dialog>
  </div>
</template>

<style lang="scss" scoped>
.report-container {
  display: flex;
  gap: 20px;
  min-height: calc(100vh - 152px);
}

.report-left {
  width: 240px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.04);
  flex-shrink: 0;
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  border-bottom: 1px solid #f0f2f5;

  .panel-title {
    font-size: 15px;
    font-weight: 600;
    color: #303133;
  }
}

.dashboard-list {
  padding: 8px;
}

.dashboard-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.2s;
  font-size: 14px;
  color: #606266;

  &:hover {
    background: #f5f7fa;
  }

  &.active {
    background: #ecf5ff;
    color: #409eff;
    border-left: 3px solid #409eff;
  }
}

.report-right {
  flex: 1;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.04);
}

.charts-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 16px;
  padding: 16px;
}

.chart-card {
  .chart-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 12px;

    .chart-name {
      font-size: 15px;
      font-weight: 500;
      color: #303133;
    }
  }

  .chart-preview-mini {
    height: 120px;
    display: flex;
    align-items: center;
    justify-content: center;
    background: #f5f7fa;
    border-radius: 6px;
    margin-bottom: 12px;
  }

  .chart-actions {
    display: flex;
    justify-content: center;
    gap: 8px;
    border-top: 1px solid #f0f2f5;
    padding-top: 12px;
  }
}
</style>
