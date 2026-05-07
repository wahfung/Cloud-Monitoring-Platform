<template>
  <div class="dashboard">
    <div class="page-header">
      <h1>监控概览</h1>
      <p class="sub-title">实时查看云资源运行状态</p>
    </div>

    <div class="stats-grid" v-loading="loading">
      <div class="stat-card">
        <div class="stat-icon primary">
          <el-icon><Monitor /></el-icon>
        </div>
        <div class="stat-value">{{ stats.totalHosts }}</div>
        <div class="stat-label">主机总数</div>
        <div class="stat-detail">
          <span class="success">{{ stats.runningHosts }} 运行中</span>
          <span class="danger">{{ stats.stoppedHosts }} 已停止</span>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon success">
          <el-icon><Coin /></el-icon>
        </div>
        <div class="stat-value">{{ stats.totalDatabases }}</div>
        <div class="stat-label">数据库实例</div>
        <div class="stat-detail">
          <span class="success">{{ stats.healthyDatabases }} 健康</span>
          <span class="danger">{{ stats.unhealthyDatabases }} 异常</span>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon warning">
          <el-icon><Bell /></el-icon>
        </div>
        <div class="stat-value">{{ stats.activeAlerts }}</div>
        <div class="stat-label">活跃告警</div>
        <div class="stat-detail">
          <span class="danger">{{ stats.criticalAlerts }} 严重</span>
          <span class="warning">{{ stats.warningAlerts }} 警告</span>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon danger">
          <el-icon><Cpu /></el-icon>
        </div>
        <div class="stat-value">{{ formatPercent(stats.avgCpuUsage) }}</div>
        <div class="stat-label">平均CPU使用率</div>
        <div class="stat-detail">
          <span>内存: {{ formatPercent(stats.avgMemoryUsage) }}</span>
        </div>
      </div>
    </div>

    <div class="charts-row">
      <div class="card chart-card">
        <h3>资源使用趋势</h3>
        <v-chart :option="cpuChartOption" autoresize class="chart" />
      </div>
      <div class="card chart-card">
        <h3>数据库连接数</h3>
        <v-chart :option="connectionChartOption" autoresize class="chart" />
      </div>
    </div>

    <div class="card alerts-card">
      <div class="card-header">
        <h3>最近告警</h3>
        <el-button type="primary" text @click="$router.push('/alerts')">
          查看全部 <el-icon><ArrowRight /></el-icon>
        </el-button>
      </div>
      <el-table :data="recentAlerts" stripe>
        <el-table-column prop="title" label="告警标题" min-width="200" />
        <el-table-column prop="level" label="级别" width="100">
          <template #default="{ row }">
            <el-tag :type="getAlertLevelType(row.level)" size="small">
              {{ getAlertLevelText(row.level) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="resourceName" label="资源" width="150" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.createdAt) }}
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { LineChart, BarChart } from 'echarts/charts'
import { GridComponent, TooltipComponent, LegendComponent } from 'echarts/components'
import VChart from 'vue-echarts'
import { dashboardApi } from '@/api'
import { formatDate, formatPercent, getStatusType, getStatusText, getAlertLevelType, getAlertLevelText } from '@/utils/format'

use([CanvasRenderer, LineChart, BarChart, GridComponent, TooltipComponent, LegendComponent])

const loading = ref(false)
const stats = reactive({
  totalHosts: 0,
  runningHosts: 0,
  stoppedHosts: 0,
  totalDatabases: 0,
  healthyDatabases: 0,
  unhealthyDatabases: 0,
  activeAlerts: 0,
  criticalAlerts: 0,
  warningAlerts: 0,
  avgCpuUsage: 0,
  avgMemoryUsage: 0,
  totalConnections: 0
})
const recentAlerts = ref([])

const cpuChartOption = ref({
  backgroundColor: 'transparent',
  tooltip: { trigger: 'axis' },
  legend: { data: ['CPU使用率', '内存使用率'], textStyle: { color: '#94a3b8' } },
  grid: { left: 50, right: 20, top: 40, bottom: 30 },
  xAxis: {
    type: 'category',
    data: Array.from({ length: 24 }, (_, i) => `${i}:00`),
    axisLine: { lineStyle: { color: '#334155' } },
    axisLabel: { color: '#94a3b8' }
  },
  yAxis: {
    type: 'value',
    max: 100,
    axisLine: { lineStyle: { color: '#334155' } },
    axisLabel: { color: '#94a3b8', formatter: '{value}%' },
    splitLine: { lineStyle: { color: '#334155' } }
  },
  series: [
    {
      name: 'CPU使用率',
      type: 'line',
      smooth: true,
      data: Array.from({ length: 24 }, () => Math.floor(Math.random() * 30 + 40)),
      itemStyle: { color: '#667eea' },
      areaStyle: { color: 'rgba(102, 126, 234, 0.1)' }
    },
    {
      name: '内存使用率',
      type: 'line',
      smooth: true,
      data: Array.from({ length: 24 }, () => Math.floor(Math.random() * 20 + 55)),
      itemStyle: { color: '#10b981' },
      areaStyle: { color: 'rgba(16, 185, 129, 0.1)' }
    }
  ]
})

const connectionChartOption = ref({
  backgroundColor: 'transparent',
  tooltip: { trigger: 'axis' },
  grid: { left: 50, right: 20, top: 20, bottom: 30 },
  xAxis: {
    type: 'category',
    data: ['主库', '从库', '分析库', '日志库', '测试库'],
    axisLine: { lineStyle: { color: '#334155' } },
    axisLabel: { color: '#94a3b8' }
  },
  yAxis: {
    type: 'value',
    axisLine: { lineStyle: { color: '#334155' } },
    axisLabel: { color: '#94a3b8' },
    splitLine: { lineStyle: { color: '#334155' } }
  },
  series: [{
    type: 'bar',
    data: [245, 180, 85, 45, 12],
    itemStyle: {
      color: {
        type: 'linear',
        x: 0, y: 0, x2: 0, y2: 1,
        colorStops: [
          { offset: 0, color: '#667eea' },
          { offset: 1, color: '#764ba2' }
        ]
      },
      borderRadius: [6, 6, 0, 0]
    },
    barWidth: 40
  }]
})

const fetchData = async () => {
  loading.value = true
  try {
    const [statsRes, alertsRes] = await Promise.all([
      dashboardApi.getStats(),
      dashboardApi.getRecentAlerts()
    ])
    if (statsRes.success) {
      Object.assign(stats, statsRes.data)
    }
    if (alertsRes.success) {
      recentAlerts.value = alertsRes.data
    }
  } finally {
    loading.value = false
  }
}

onMounted(fetchData)
</script>

<style scoped lang="scss">
.dashboard {
  max-width: 1400px;
  margin: 0 auto;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 24px;
}

.stat-card {
  .stat-detail {
    margin-top: 12px;
    padding-top: 12px;
    border-top: 1px solid var(--border-color);
    font-size: 13px;

    span {
      margin-right: 12px;

      &.success { color: var(--success-color); }
      &.warning { color: var(--warning-color); }
      &.danger { color: var(--danger-color); }
    }
  }
}

.charts-row {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
  margin-bottom: 24px;
}

.chart-card {
  h3 {
    font-size: 16px;
    font-weight: 600;
    margin-bottom: 16px;
    color: var(--text-primary);
  }

  .chart {
    height: 280px;
  }
}

.alerts-card {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 16px;

    h3 {
      font-size: 16px;
      font-weight: 600;
      color: var(--text-primary);
    }
  }
}

@media (max-width: 1200px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .charts-row {
    grid-template-columns: 1fr;
  }
}
</style>
