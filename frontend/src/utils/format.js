import dayjs from 'dayjs'

export const formatDate = (date, format = 'YYYY-MM-DD HH:mm:ss') => {
  if (!date) return '-'
  return dayjs(date).format(format)
}

export const formatBytes = (bytes, decimals = 2) => {
  if (!bytes || bytes === 0) return '0 B'
  const k = 1024
  const sizes = ['B', 'KB', 'MB', 'GB', 'TB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  return parseFloat((bytes / Math.pow(k, i)).toFixed(decimals)) + ' ' + sizes[i]
}

export const formatPercent = (value, decimals = 1) => {
  if (value === null || value === undefined) return '-'
  return value.toFixed(decimals) + '%'
}

export const formatNumber = (num) => {
  if (num === null || num === undefined) return '-'
  return num.toLocaleString()
}

export const getStatusType = (status) => {
  const statusMap = {
    RUNNING: 'success',
    HEALTHY: 'success',
    STOPPED: 'danger',
    UNHEALTHY: 'danger',
    WARNING: 'warning',
    ACTIVE: 'danger',
    RESOLVED: 'info'
  }
  return statusMap[status] || 'info'
}

export const getStatusText = (status) => {
  const textMap = {
    RUNNING: '运行中',
    HEALTHY: '健康',
    STOPPED: '已停止',
    UNHEALTHY: '异常',
    WARNING: '警告',
    ACTIVE: '活跃',
    RESOLVED: '已解决'
  }
  return textMap[status] || status
}

export const getAlertLevelType = (level) => {
  const levelMap = {
    CRITICAL: 'danger',
    WARNING: 'warning',
    INFO: 'info'
  }
  return levelMap[level] || 'info'
}

export const getAlertLevelText = (level) => {
  const textMap = {
    CRITICAL: '严重',
    WARNING: '警告',
    INFO: '提示'
  }
  return textMap[level] || level
}
