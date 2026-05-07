<template>
  <div class="databases-page">
    <div class="page-header">
      <h1>数据库管理</h1>
      <p class="sub-title">管理华为云RDS PostgreSQL数据库实例</p>
    </div>

    <div class="card">
      <div class="toolbar">
        <el-input
          v-model="searchText"
          placeholder="搜索数据库名称"
          prefix-icon="Search"
          style="width: 280px"
          clearable
        />
        <el-select v-model="statusFilter" placeholder="状态筛选" clearable style="width: 140px">
          <el-option label="健康" value="HEALTHY" />
          <el-option label="警告" value="WARNING" />
          <el-option label="异常" value="UNHEALTHY" />
        </el-select>
      </div>

      <el-table :data="filteredDatabases" v-loading="loading" stripe>
        <el-table-column prop="name" label="实例名称" min-width="160">
          <template #default="{ row }">
            <el-link type="primary" @click="$router.push(`/databases/${row.id}`)">
              {{ row.name }}
            </el-link>
          </template>
        </el-table-column>
        <el-table-column prop="instanceId" label="实例ID" width="140" />
        <el-table-column prop="dbType" label="类型" width="120">
          <template #default="{ row }">
            <el-tag type="info" size="small" class="db-type-tag">{{ row.dbType }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="version" label="版本" width="80" />
        <el-table-column prop="region" label="地域" width="120">
          <template #default="{ row }">
            {{ getRegionName(row.region) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="activeConnections" label="连接数" width="100">
          <template #default="{ row }">
            {{ row.activeConnections }} / {{ row.maxConnections }}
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
        <el-table-column prop="storageUsedGb" label="存储" width="120">
          <template #default="{ row }">
            <div class="usage-cell">
              <el-progress
                :percentage="(row.storageUsedGb / row.storageGb) * 100"
                :stroke-width="6"
                :color="getUsageColor((row.storageUsedGb / row.storageGb) * 100)"
                :show-text="false"
              />
              <span>{{ row.storageUsedGb.toFixed(1) }} / {{ row.storageGb }} GB</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" text size="small" @click="$router.push(`/databases/${row.id}`)">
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
import { databaseApi } from '@/api'
import { formatPercent, getStatusType, getStatusText } from '@/utils/format'

const loading = ref(false)
const databases = ref([])
const searchText = ref('')
const statusFilter = ref('')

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

const filteredDatabases = computed(() => {
  return databases.value.filter(db => {
    const matchSearch = !searchText.value ||
      db.name.toLowerCase().includes(searchText.value.toLowerCase())
    const matchStatus = !statusFilter.value || db.status === statusFilter.value
    return matchSearch && matchStatus
  })
})

const fetchDatabases = async () => {
  loading.value = true
  try {
    const res = await databaseApi.getAll()
    if (res.success) {
      databases.value = res.data
    }
  } finally {
    loading.value = false
  }
}

onMounted(fetchDatabases)
</script>

<style scoped lang="scss">
.databases-page {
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

:deep(.db-type-tag) {
  max-width: none !important;
  overflow: visible !important;
  text-overflow: clip !important;
  white-space: nowrap !important;
}
</style>
