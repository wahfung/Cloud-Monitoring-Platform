<template>
  <div class="database-detail" v-loading="loading">
    <div class="page-header">
      <el-button text @click="$router.push('/databases')">
        <el-icon><ArrowLeft /></el-icon> 返回列表
      </el-button>
      <h1>{{ database?.name }}</h1>
      <el-tag :type="getStatusType(database?.status)" v-if="database">
        {{ getStatusText(database?.status) }}
      </el-tag>
    </div>

    <div class="info-grid">
      <div class="card info-card">
        <h3>基本信息</h3>
        <div class="info-list">
          <div class="info-item">
            <span class="label">实例ID</span>
            <span class="value">{{ database?.instanceId }}</span>
          </div>
          <div class="info-item">
            <span class="label">数据库类型</span>
            <span class="value">{{ database?.dbType }} {{ database?.version }}</span>
          </div>
          <div class="info-item">
            <span class="label">连接地址</span>
            <span class="value">{{ database?.host }}:{{ database?.port }}</span>
          </div>
          <div class="info-item">
            <span class="label">地域</span>
            <span class="value">{{ database?.region }}</span>
          </div>
          <div class="info-item">
            <span class="label">最近备份</span>
            <span class="value">{{ formatDate(database?.lastBackup) }}</span>
          </div>
          <div class="info-item">
            <span class="label">存储容量</span>
            <span class="value">{{ database?.storageGb }} GB</span>
          </div>
        </div>
      </div>

      <div class="card info-card">
        <h3>性能指标</h3>
        <div class="perf-grid">
          <div class="perf-item">
            <span class="perf-value">{{ formatNumber(database?.qps) }}</span>
            <span class="perf-label">QPS</span>
          </div>
          <div class="perf-item">
            <span class="perf-value">{{ formatNumber(database?.tps) }}</span>
            <span class="perf-label">TPS</span>
          </div>
          <div class="perf-item">
            <span class="perf-value">{{ database?.activeConnections }}</span>
            <span class="perf-label">活跃连接</span>
          </div>
          <div class="perf-item">
            <span class="perf-value">{{ database?.slowQueries }}</span>
            <span class="perf-label">慢查询</span>
          </div>
        </div>
      </div>
    </div>

    <div class="metrics-grid">
      <div class="card metric-card">
        <h3>CPU使用率</h3>
        <div class="metric-value" :class="getUsageClass(database?.cpuUsage)">
          {{ formatPercent(database?.cpuUsage) }}
        </div>
        <el-progress
          :percentage="database?.cpuUsage || 0"
          :stroke-width="10"
          :color="getUsageColor(database?.cpuUsage)"
        />
      </div>
      <div class="card metric-card">
        <h3>内存使用率</h3>
        <div class="metric-value" :class="getUsageClass(database?.memoryUsage)">
          {{ formatPercent(database?.memoryUsage) }}
        </div>
        <el-progress
          :percentage="database?.memoryUsage || 0"
          :stroke-width="10"
          :color="getUsageColor(database?.memoryUsage)"
        />
      </div>
      <div class="card metric-card">
        <h3>存储使用</h3>
        <div class="metric-value" :class="getUsageClass(storagePercent)">
          {{ formatPercent(storagePercent) }}
        </div>
        <el-progress
          :percentage="storagePercent || 0"
          :stroke-width="10"
          :color="getUsageColor(storagePercent)"
        />
        <div class="metric-detail">{{ database?.storageUsedGb?.toFixed(1) }} / {{ database?.storageGb }} GB</div>
      </div>
      <div class="card metric-card">
        <h3>IOPS</h3>
        <div class="iops-stats">
          <div class="iops-item">
            <span class="iops-label">读取</span>
            <span class="iops-value">{{ formatNumber(database?.iopsRead) }}</span>
          </div>
          <div class="iops-item">
            <span class="iops-label">写入</span>
            <span class="iops-value">{{ formatNumber(database?.iopsWrite) }}</span>
          </div>
        </div>
      </div>
    </div>

    <div class="card chart-card">
      <h3>监控趋势 (近24小时)</h3>
      <v-chart :option="chartOption" autoresize class="chart" />
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { LineChart } from 'echarts/charts'
import { GridComponent, TooltipComponent, LegendComponent } from 'echarts/components'
import VChart from 'vue-echarts'
import { databaseApi } from '@/api'
import { formatDate, formatPercent, formatNumber, getStatusType, getStatusText } from '@/utils/format'

use([CanvasRenderer, LineChart, GridComponent, TooltipComponent, LegendComponent])

const route = useRoute()
const loading = ref(false)
const database = ref(null)

const storagePercent = computed(() => {
  if (!database.value) return 0
  return (database.value.storageUsedGb / database.value.storageGb) * 100
})

const getUsageColor = (usage) => {
  if (!usage) return '#10b981'
  if (usage >= 80) return '#ef4444'
  if (usage >= 60) return '#f59e0b'
  return '#10b981'
}

const getUsageClass = (usage) => {
  if (!usage) return 'success'
  if (usage >= 80) return 'danger'
  if (usage >= 60) return 'warning'
  return 'success'
}

const chartOption = ref({
  backgroundColor: 'transparent',
  tooltip: { trigger: 'axis' },
  legend: { data: ['CPU', '内存', 'QPS', '连接数'], textStyle: { color: '#94a3b8' } },
  grid: { left: 60, right: 60, top: 40, bottom: 30 },
  xAxis: {
    type: 'category',
    data: Array.from({ length: 24 }, (_, i) => `${i}:00`),
    axisLine: { lineStyle: { color: '#334155' } },
    axisLabel: { color: '#94a3b8' }
  },
  yAxis: [
    {
      type: 'value',
      name: '使用率(%)',
      max: 100,
      axisLine: { lineStyle: { color: '#334155' } },
      axisLabel: { color: '#94a3b8' },
      splitLine: { lineStyle: { color: '#334155' } }
    },
    {
      type: 'value',
      name: '数量',
      axisLine: { lineStyle: { color: '#334155' } },
      axisLabel: { color: '#94a3b8' },
      splitLine: { show: false }
    }
  ],
  series: [
    { name: 'CPU', type: 'line', smooth: true, data: [], itemStyle: { color: '#667eea' } },
    { name: '内存', type: 'line', smooth: true, data: [], itemStyle: { color: '#10b981' } },
    { name: 'QPS', type: 'line', smooth: true, yAxisIndex: 1, data: [], itemStyle: { color: '#f59e0b' } },
    { name: '连接数', type: 'line', smooth: true, yAxisIndex: 1, data: [], itemStyle: { color: '#ec4899' } }
  ]
})

const fetchDatabase = async () => {
  loading.value = true
  try {
    const res = await databaseApi.getById(route.params.id)
    if (res.success) {
      database.value = res.data
      generateMockMetrics()
    }
  } finally {
    loading.value = false
  }
}

const generateMockMetrics = () => {
  const db = database.value
  chartOption.value.series[0].data = Array.from({ length: 24 },
    () => Math.max(0, Math.min(100, (db?.cpuUsage || 50) + (Math.random() - 0.5) * 20)))
  chartOption.value.series[1].data = Array.from({ length: 24 },
    () => Math.max(0, Math.min(100, (db?.memoryUsage || 60) + (Math.random() - 0.5) * 15)))
  chartOption.value.series[2].data = Array.from({ length: 24 },
    () => Math.max(0, (db?.qps || 1000) + (Math.random() - 0.5) * 500))
  chartOption.value.series[3].data = Array.from({ length: 24 },
    () => Math.max(0, (db?.activeConnections || 100) + (Math.random() - 0.5) * 50))
}

onMounted(fetchDatabase)
</script>

<style scoped lang="scss">
.database-detail {
  max-width: 1400px;
  margin: 0 auto;
}

.page-header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 24px;

  h1 {
    font-size: 24px;
    margin: 0;
  }
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
  margin-bottom: 24px;
}

.info-card h3 {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 16px;
  color: var(--text-primary);
}

.info-list {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.info-item {
  .label {
    display: block;
    font-size: 13px;
    color: var(--text-secondary);
    margin-bottom: 4px;
  }
  .value {
    font-size: 14px;
    color: var(--text-primary);
  }
}

.perf-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.perf-item {
  text-align: center;
  padding: 16px;
  background: rgba(102, 126, 234, 0.1);
  border-radius: 12px;

  .perf-value {
    display: block;
    font-size: 24px;
    font-weight: 700;
    color: var(--primary-color);
    margin-bottom: 4px;
  }

  .perf-label {
    font-size: 13px;
    color: var(--text-secondary);
  }
}

.metrics-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 24px;
}

.metric-card {
  text-align: center;

  h3 {
    font-size: 14px;
    color: var(--text-secondary);
    margin-bottom: 12px;
  }

  .metric-value {
    font-size: 32px;
    font-weight: 700;
    margin-bottom: 12px;

    &.success { color: var(--success-color); }
    &.warning { color: var(--warning-color); }
    &.danger { color: var(--danger-color); }
  }

  .metric-detail {
    margin-top: 8px;
    font-size: 12px;
    color: var(--text-secondary);
  }
}

.iops-stats {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-top: 16px;

  .iops-item {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 8px 12px;
    background: rgba(102, 126, 234, 0.1);
    border-radius: 8px;

    .iops-label {
      color: var(--text-secondary);
      font-size: 13px;
    }

    .iops-value {
      color: var(--primary-color);
      font-weight: 600;
    }
  }
}

.chart-card {
  h3 {
    font-size: 16px;
    font-weight: 600;
    margin-bottom: 16px;
    color: var(--text-primary);
  }

  .chart {
    height: 300px;
  }
}

@media (max-width: 1200px) {
  .info-grid, .metrics-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  .perf-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
