<template>
  <div class="host-detail" v-loading="loading">
    <div class="page-header">
      <el-button text @click="$router.push('/hosts')">
        <el-icon><ArrowLeft /></el-icon> 返回列表
      </el-button>
      <h1>{{ host?.name }}</h1>
      <el-tag :type="getStatusType(host?.status)" v-if="host">
        {{ getStatusText(host?.status) }}
      </el-tag>
    </div>

    <div class="info-grid">
      <div class="card info-card">
        <h3>基本信息</h3>
        <div class="info-list">
          <div class="info-item">
            <span class="label">实例ID</span>
            <span class="value">{{ host?.instanceId }}</span>
          </div>
          <div class="info-item">
            <span class="label">公网IP</span>
            <span class="value">{{ host?.ipAddress }}</span>
          </div>
          <div class="info-item">
            <span class="label">内网IP</span>
            <span class="value">{{ host?.privateIp }}</span>
          </div>
          <div class="info-item">
            <span class="label">地域/可用区</span>
            <span class="value">{{ host?.region }} / {{ host?.availabilityZone }}</span>
          </div>
          <div class="info-item">
            <span class="label">规格</span>
            <span class="value">{{ host?.instanceType }}</span>
          </div>
          <div class="info-item">
            <span class="label">操作系统</span>
            <span class="value">{{ host?.osType }}</span>
          </div>
        </div>
      </div>

      <div class="card info-card">
        <h3>资源配置</h3>
        <div class="resource-stats">
          <div class="resource-item">
            <div class="resource-icon"><el-icon><Cpu /></el-icon></div>
            <div class="resource-info">
              <span class="resource-label">CPU</span>
              <span class="resource-value">{{ host?.cpuCores }} 核</span>
            </div>
          </div>
          <div class="resource-item">
            <div class="resource-icon"><el-icon><Memo /></el-icon></div>
            <div class="resource-info">
              <span class="resource-label">内存</span>
              <span class="resource-value">{{ host?.memoryGb }} GB</span>
            </div>
          </div>
          <div class="resource-item">
            <div class="resource-icon"><el-icon><FolderOpened /></el-icon></div>
            <div class="resource-info">
              <span class="resource-label">磁盘</span>
              <span class="resource-value">{{ host?.diskGb }} GB</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="metrics-grid">
      <div class="card metric-card">
        <h3>CPU使用率</h3>
        <div class="metric-value" :class="getUsageClass(host?.cpuUsage)">
          {{ formatPercent(host?.cpuUsage) }}
        </div>
        <el-progress
          :percentage="host?.cpuUsage || 0"
          :stroke-width="10"
          :color="getUsageColor(host?.cpuUsage)"
        />
      </div>
      <div class="card metric-card">
        <h3>内存使用率</h3>
        <div class="metric-value" :class="getUsageClass(host?.memoryUsage)">
          {{ formatPercent(host?.memoryUsage) }}
        </div>
        <el-progress
          :percentage="host?.memoryUsage || 0"
          :stroke-width="10"
          :color="getUsageColor(host?.memoryUsage)"
        />
      </div>
      <div class="card metric-card">
        <h3>磁盘使用率</h3>
        <div class="metric-value" :class="getUsageClass(host?.diskUsage)">
          {{ formatPercent(host?.diskUsage) }}
        </div>
        <el-progress
          :percentage="host?.diskUsage || 0"
          :stroke-width="10"
          :color="getUsageColor(host?.diskUsage)"
        />
      </div>
      <div class="card metric-card">
        <h3>网络流量</h3>
        <div class="network-stats">
          <div class="network-item">
            <el-icon><Download /></el-icon>
            <span>入: {{ formatBytes(host?.networkIn) }}</span>
          </div>
          <div class="network-item">
            <el-icon><Upload /></el-icon>
            <span>出: {{ formatBytes(host?.networkOut) }}</span>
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
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { LineChart } from 'echarts/charts'
import { GridComponent, TooltipComponent, LegendComponent } from 'echarts/components'
import VChart from 'vue-echarts'
import { hostApi } from '@/api'
import { formatPercent, formatBytes, getStatusType, getStatusText } from '@/utils/format'

use([CanvasRenderer, LineChart, GridComponent, TooltipComponent, LegendComponent])

const route = useRoute()
const loading = ref(false)
const host = ref(null)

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
  legend: { data: ['CPU', '内存', '磁盘'], textStyle: { color: '#94a3b8' } },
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
    { name: 'CPU', type: 'line', smooth: true, data: [], itemStyle: { color: '#667eea' } },
    { name: '内存', type: 'line', smooth: true, data: [], itemStyle: { color: '#10b981' } },
    { name: '磁盘', type: 'line', smooth: true, data: [], itemStyle: { color: '#f59e0b' } }
  ]
})

const fetchHost = async () => {
  loading.value = true
  try {
    const res = await hostApi.getById(route.params.id)
    if (res.success) {
      host.value = res.data
      generateMockMetrics()
    }
  } finally {
    loading.value = false
  }
}

const generateMockMetrics = () => {
  const baseValue = host.value
  chartOption.value.series[0].data = Array.from({ length: 24 },
    () => Math.max(0, Math.min(100, (baseValue?.cpuUsage || 50) + (Math.random() - 0.5) * 20)))
  chartOption.value.series[1].data = Array.from({ length: 24 },
    () => Math.max(0, Math.min(100, (baseValue?.memoryUsage || 60) + (Math.random() - 0.5) * 15)))
  chartOption.value.series[2].data = Array.from({ length: 24 },
    () => Math.max(0, Math.min(100, (baseValue?.diskUsage || 30) + (Math.random() - 0.5) * 5)))
}

onMounted(fetchHost)
</script>

<style scoped lang="scss">
.host-detail {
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

.info-card {
  h3 {
    font-size: 16px;
    font-weight: 600;
    margin-bottom: 16px;
    color: var(--text-primary);
  }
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

.resource-stats {
  display: flex;
  gap: 24px;
}

.resource-item {
  display: flex;
  align-items: center;
  gap: 12px;

  .resource-icon {
    width: 48px;
    height: 48px;
    background: rgba(102, 126, 234, 0.15);
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    color: var(--primary-color);
    font-size: 20px;
  }

  .resource-label {
    display: block;
    font-size: 13px;
    color: var(--text-secondary);
  }

  .resource-value {
    font-size: 18px;
    font-weight: 600;
    color: var(--text-primary);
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
}

.network-stats {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-top: 8px;

  .network-item {
    display: flex;
    align-items: center;
    gap: 8px;
    color: var(--text-secondary);

    .el-icon {
      color: var(--primary-color);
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
}
</style>
