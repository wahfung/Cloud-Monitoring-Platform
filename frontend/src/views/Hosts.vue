<template>
  <div class="hosts-page">
    <div class="page-header">
      <h1>主机管理</h1>
      <p class="sub-title">管理华为云ECS弹性云服务器</p>
    </div>

    <div class="card">
      <div class="toolbar">
        <el-input
          v-model="searchText"
          placeholder="搜索主机名称或IP"
          prefix-icon="Search"
          style="width: 280px"
          clearable
        />
        <el-select v-model="statusFilter" placeholder="状态筛选" clearable style="width: 140px">
          <el-option label="运行中" value="RUNNING" />
          <el-option label="已停止" value="STOPPED" />
        </el-select>
        <el-select v-model="regionFilter" placeholder="地域筛选" clearable style="width: 160px">
          <el-option label="华北-北京四" value="cn-north-4" />
          <el-option label="华东-上海一" value="cn-east-3" />
          <el-option label="华南-广州" value="cn-south-1" />
        </el-select>
      </div>

      <el-table :data="filteredHosts" v-loading="loading" stripe>
        <el-table-column prop="name" label="主机名称" min-width="160">
          <template #default="{ row }">
            <el-link type="primary" @click="$router.push(`/hosts/${row.id}`)">
              {{ row.name }}
            </el-link>
          </template>
        </el-table-column>
        <el-table-column prop="instanceId" label="实例ID" width="180" />
        <el-table-column prop="ipAddress" label="公网IP" width="130" />
        <el-table-column prop="privateIp" label="内网IP" width="130" />
        <el-table-column prop="region" label="地域" width="120">
          <template #default="{ row }">
            {{ getRegionName(row.region) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="cpuUsage" label="CPU" width="100">
          <template #default="{ row }">
            <div class="usage-cell">
              <el-progress
                :percentage="row.cpuUsage"
                :stroke-width="6"
                :color="getUsageColor(row.cpuUsage)"
                :show-text="false"
              />
              <span>{{ formatPercent(row.cpuUsage) }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="memoryUsage" label="内存" width="100">
          <template #default="{ row }">
            <div class="usage-cell">
              <el-progress
                :percentage="row.memoryUsage"
                :stroke-width="6"
                :color="getUsageColor(row.memoryUsage)"
                :show-text="false"
              />
              <span>{{ formatPercent(row.memoryUsage) }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" text size="small" @click="$router.push(`/hosts/${row.id}`)">
              详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { hostApi } from '@/api'
import { formatPercent, getStatusType, getStatusText } from '@/utils/format'

const loading = ref(false)
const hosts = ref([])
const searchText = ref('')
const statusFilter = ref('')
const regionFilter = ref('')

const regionMap = {
  'cn-north-4': '华北-北京四',
  'cn-east-3': '华东-上海一',
  'cn-south-1': '华南-广州'
}

const getRegionName = (region) => regionMap[region] || region

const getUsageColor = (usage) => {
  if (usage >= 80) return '#ef4444'
  if (usage >= 60) return '#f59e0b'
  return '#10b981'
}

const filteredHosts = computed(() => {
  return hosts.value.filter(host => {
    const matchSearch = !searchText.value ||
      host.name.toLowerCase().includes(searchText.value.toLowerCase()) ||
      host.ipAddress?.includes(searchText.value) ||
      host.privateIp?.includes(searchText.value)
    const matchStatus = !statusFilter.value || host.status === statusFilter.value
    const matchRegion = !regionFilter.value || host.region === regionFilter.value
    return matchSearch && matchStatus && matchRegion
  })
})

const fetchHosts = async () => {
  loading.value = true
  try {
    const res = await hostApi.getAll()
    if (res.success) {
      hosts.value = res.data
    }
  } finally {
    loading.value = false
  }
}

onMounted(fetchHosts)
</script>

<style scoped lang="scss">
.hosts-page {
  max-width: 1400px;
  margin: 0 auto;
}

.toolbar {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
}

.usage-cell {
  display: flex;
  flex-direction: column;
  gap: 4px;

  span {
    font-size: 12px;
    color: var(--text-secondary);
  }
}
</style>
