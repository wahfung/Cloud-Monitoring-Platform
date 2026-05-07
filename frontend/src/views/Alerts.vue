<template>
  <div class="alerts-page">
    <div class="page-header">
      <h1>告警中心</h1>
      <p class="sub-title">查看和处理系统告警信息</p>
    </div>

    <div class="stats-row">
      <div class="stat-item danger">
        <el-icon><Warning /></el-icon>
        <span class="stat-value">{{ criticalCount }}</span>
        <span class="stat-label">严重告警</span>
      </div>
      <div class="stat-item warning">
        <el-icon><Bell /></el-icon>
        <span class="stat-value">{{ warningCount }}</span>
        <span class="stat-label">警告</span>
      </div>
      <div class="stat-item info">
        <el-icon><InfoFilled /></el-icon>
        <span class="stat-value">{{ infoCount }}</span>
        <span class="stat-label">提示</span>
      </div>
      <div class="stat-item success">
        <el-icon><CircleCheck /></el-icon>
        <span class="stat-value">{{ resolvedCount }}</span>
        <span class="stat-label">已解决</span>
      </div>
    </div>

    <div class="card">
      <div class="toolbar">
        <el-radio-group v-model="statusFilter" @change="fetchAlerts">
          <el-radio-button label="">全部</el-radio-button>
          <el-radio-button label="ACTIVE">活跃</el-radio-button>
          <el-radio-button label="RESOLVED">已解决</el-radio-button>
        </el-radio-group>
        <el-select v-model="levelFilter" placeholder="级别筛选" clearable style="width: 120px">
          <el-option label="严重" value="CRITICAL" />
          <el-option label="警告" value="WARNING" />
          <el-option label="提示" value="INFO" />
        </el-select>
      </div>

      <el-table :data="filteredAlerts" v-loading="loading" stripe>
        <el-table-column prop="level" label="级别" width="90">
          <template #default="{ row }">
            <el-tag :type="getAlertLevelType(row.level)" size="small">
              {{ getAlertLevelText(row.level) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="title" label="告警标题" min-width="200" />
        <el-table-column prop="content" label="告警内容" min-width="280" show-overflow-tooltip />
        <el-table-column prop="resourceName" label="资源" width="160" />
        <el-table-column prop="resourceType" label="类型" width="100">
          <template #default="{ row }">
            {{ row.resourceType === 'HOST' ? '主机' : '数据库' }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'ACTIVE' ? 'danger' : 'success'" size="small">
              {{ row.status === 'ACTIVE' ? '活跃' : '已解决' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="告警时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 'ACTIVE'"
              type="primary"
              text
              size="small"
              @click="handleResolve(row)"
            >
              处理
            </el-button>
            <span v-else class="resolved-by">
              {{ row.resolvedBy }}
            </span>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination
          v-model:current-page="currentPage"
          :page-size="pageSize"
          :total="total"
          layout="total, prev, pager, next"
          @current-change="fetchAlerts"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { alertApi } from '@/api'
import { formatDate, getAlertLevelType, getAlertLevelText } from '@/utils/format'

const loading = ref(false)
const alerts = ref([])
const statusFilter = ref('')
const levelFilter = ref('')
const currentPage = ref(1)
const pageSize = ref(20)
const total = ref(0)

const criticalCount = computed(() => alerts.value.filter(a => a.level === 'CRITICAL' && a.status === 'ACTIVE').length)
const warningCount = computed(() => alerts.value.filter(a => a.level === 'WARNING' && a.status === 'ACTIVE').length)
const infoCount = computed(() => alerts.value.filter(a => a.level === 'INFO' && a.status === 'ACTIVE').length)
const resolvedCount = computed(() => alerts.value.filter(a => a.status === 'RESOLVED').length)

const filteredAlerts = computed(() => {
  return alerts.value.filter(alert => {
    const matchStatus = !statusFilter.value || alert.status === statusFilter.value
    const matchLevel = !levelFilter.value || alert.level === levelFilter.value
    return matchStatus && matchLevel
  })
})

const fetchAlerts = async () => {
  loading.value = true
  try {
    const res = await alertApi.getAll()
    if (res.success) {
      alerts.value = res.data
      total.value = res.data.length
    }
  } finally {
    loading.value = false
  }
}

const handleResolve = async (alert) => {
  try {
    await ElMessageBox.confirm(
      `确定要将告警 "${alert.title}" 标记为已处理吗？`,
      '确认处理',
      { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
    )
    const res = await alertApi.resolve(alert.id)
    if (res.success) {
      ElMessage.success('告警已处理')
      fetchAlerts()
    }
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

onMounted(fetchAlerts)
</script>

<style scoped lang="scss">
.alerts-page {
  max-width: 1400px;
  margin: 0 auto;
}

.stats-row {
  display: flex;
  gap: 16px;
  margin-bottom: 24px;
}

.stat-item {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px 20px;
  background: var(--bg-card);
  border-radius: 12px;
  border: 1px solid var(--border-color);

  .el-icon {
    font-size: 24px;
  }

  .stat-value {
    font-size: 24px;
    font-weight: 700;
  }

  .stat-label {
    font-size: 13px;
    color: var(--text-secondary);
  }

  &.danger {
    border-color: rgba(239, 68, 68, 0.3);
    background: rgba(239, 68, 68, 0.1);
    .el-icon, .stat-value { color: var(--danger-color); }
  }

  &.warning {
    border-color: rgba(245, 158, 11, 0.3);
    background: rgba(245, 158, 11, 0.1);
    .el-icon, .stat-value { color: var(--warning-color); }
  }

  &.info {
    border-color: rgba(59, 130, 246, 0.3);
    background: rgba(59, 130, 246, 0.1);
    .el-icon, .stat-value { color: var(--info-color); }
  }

  &.success {
    border-color: rgba(16, 185, 129, 0.3);
    background: rgba(16, 185, 129, 0.1);
    .el-icon, .stat-value { color: var(--success-color); }
  }
}

.toolbar {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
}

.resolved-by {
  font-size: 12px;
  color: var(--text-secondary);
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
