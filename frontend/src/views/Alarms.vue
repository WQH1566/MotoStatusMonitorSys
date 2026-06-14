<template>
  <div class="alarms-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">
          <span class="title-icon">⚠️</span>
          报警中心
        </h1>
        <p class="page-subtitle">监控车辆异常状态和报警信息</p>
      </div>
    </div>

    <!-- 统计卡片 -->
    <div class="stats-grid">
      <div class="stat-card critical">
        <div class="stat-icon">🚨</div>
        <div class="stat-info">
          <div class="stat-value">{{ criticalCount }}</div>
          <div class="stat-label">紧急报警</div>
        </div>
      </div>
      
      <div class="stat-card warning">
        <div class="stat-icon">⚠️</div>
        <div class="stat-info">
          <div class="stat-value">{{ warningCount }}</div>
          <div class="stat-label">警告</div>
        </div>
      </div>
      
      <div class="stat-card info">
        <div class="stat-icon">ℹ️</div>
        <div class="stat-info">
          <div class="stat-value">{{ infoCount }}</div>
          <div class="stat-label">信息</div>
        </div>
      </div>
      
      <div class="stat-card resolved">
        <div class="stat-icon">✅</div>
        <div class="stat-info">
          <div class="stat-value">{{ resolvedCount }}</div>
          <div class="stat-label">已解决</div>
        </div>
      </div>
    </div>

    <!-- 筛选按钮 -->
    <div class="filter-bar">
      <div class="filter-title">
        <span class="icon">🔍</span>
        状态筛选
      </div>
      <div class="filter-buttons">
        <button 
          class="filter-btn" 
          :class="{ active: !filterStatus }"
          @click="filterStatus = ''">
          全部
        </button>
        <button 
          class="filter-btn danger" 
          :class="{ active: filterStatus === 'ACTIVE' }"
          @click="filterStatus = 'ACTIVE'">
          未处理
        </button>
        <button 
          class="filter-btn success" 
          :class="{ active: filterStatus === 'RESOLVED' }"
          @click="filterStatus = 'RESOLVED'">
          已处理
        </button>
      </div>
    </div>

    <!-- 报警列表 -->
    <div class="alarms-list-card">
      <div class="card-header">
        <h3 class="card-title">
          <span class="icon">📋</span>
          报警记录
        </h3>
        <div class="list-info">共 {{ filteredAlarms.length }} 条记录</div>
      </div>
      
      <div class="card-body">
        <div class="alarms-list">
          <div 
            class="alarm-item" 
            v-for="alarm in filteredAlarms" 
            :key="alarm.id"
            :class="[alarm.level.toLowerCase(), { resolved: alarm.status === 'RESOLVED' }]"
          >
            <div class="alarm-icon">
              {{ getAlarmIcon(alarm.level) }}
            </div>
            
            <div class="alarm-content">
              <div class="alarm-header">
                <span class="alarm-type" :class="getTypeClass(alarm.type)">
                  {{ getTypeName(alarm.type) }}
                </span>
                <span class="alarm-level" :class="alarm.level.toLowerCase()">
                  {{ alarm.level }}
                </span>
                <span v-if="alarm.status === 'RESOLVED'" class="alarm-status resolved">
                  ✓ 已处理
                </span>
              </div>
              
              <div class="alarm-message">{{ alarm.message }}</div>
              
              <div class="alarm-footer">
                <span class="alarm-vehicle">{{ getVehicleInfo(alarm.vehicleId) }}</span>
                <span class="alarm-time">{{ formatTime(alarm.createdAt) }}</span>
              </div>
            </div>
            
            <div class="alarm-action">
              <button 
                v-if="alarm.status === 'ACTIVE'" 
                class="action-btn resolve-btn" 
                @click="resolveAlarm(alarm.id)">
                <span class="btn-icon">✓</span>
                确认处理
              </button>
              <div v-else class="resolved-badge">已处理</div>
            </div>
          </div>
          
          <div v-if="filteredAlarms.length === 0" class="empty-state">
            <span class="empty-icon">✅</span>
            <span>暂无报警信息</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getAlarms, getVehicles, resolveAlarm as apiResolveAlarm } from '../api/vehicle'

const alarms = ref([])
const vehicles = ref([])
const filterStatus = ref('')

const criticalCount = computed(() => alarms.value.filter(a => a.level === 'CRITICAL').length)
const warningCount = computed(() => alarms.value.filter(a => a.level === 'WARNING').length)
const infoCount = computed(() => alarms.value.filter(a => a.level === 'INFO').length)
const resolvedCount = computed(() => alarms.value.filter(a => a.status === 'RESOLVED').length)

const filteredAlarms = computed(() => {
  if (!filterStatus.value) {
    return alarms.value
  }
  return alarms.value.filter(a => a.status === filterStatus.value)
})

const loadAlarms = async () => {
  try {
    const res = await getAlarms()
    alarms.value = res.data.sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt))
  } catch (e) {
    console.error('加载报警失败', e)
    alert('加载报警失败: ' + (e.response?.data?.message || e.message))
  }
}

const loadVehicles = async () => {
  try {
    const res = await getVehicles()
    vehicles.value = res.data
  } catch (e) {
    console.error('加载车辆失败', e)
  }
}

const resolveAlarm = async (id) => {
  try {
    await apiResolveAlarm(id)
    loadAlarms()
    alert('报警已处理')
  } catch (e) {
    console.error('处理报警失败', e)
    alert('处理报警失败: ' + (e.response?.data?.message || e.message))
  }
}

const getVehicleInfo = (vehicleId) => {
  const vehicle = vehicles.value.find(v => v.id === vehicleId)
  return vehicle ? `${vehicle.brand} ${vehicle.model}` : '未知车辆'
}

const getTypeClass = (type) => {
  const classes = {
    'OVERSPEED': 'type-danger',
    'HIGH_TEMPERATURE': 'type-danger',
    'LOW_BATTERY': 'type-warning',
    'LOW_FUEL': 'type-warning'
  }
  return classes[type] || 'type-default'
}

const getTypeName = (type) => {
  const names = {
    'SPEED_EXCEED': '超速',
    'OVERSPEED': '超速',
    'HIGH_TEMPERATURE': '高温',
    'LOW_BATTERY': '低电量',
    'LOW_FUEL': '低油量',
    'OVER_RPM': '高转速',
    'FAULT_CODE': '故障码'
  }
  return names[type] || type
}

const getAlarmIcon = (level) => {
  const icons = {
    'CRITICAL': '🚨',
    'WARNING': '⚠️',
    'INFO': 'ℹ️'
  }
  return icons[level] || '📌'
}

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  return date.toLocaleString('zh-CN', {
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

onMounted(() => {
  loadAlarms()
  loadVehicles()
})
</script>

<style scoped>
.alarms-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 50%, #e2e8f0 100%);
  padding: 24px;
  font-family: 'PingFang SC', 'Microsoft YaHei', sans-serif;
}

.page-header {
  margin-bottom: 28px;
}

.header-content {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.page-title {
  font-size: 32px;
  font-weight: 700;
  color: #1e293b;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 14px;
}

.title-icon {
  font-size: 30px;
}

.page-subtitle {
  font-size: 15px;
  color: #64748b;
  margin: 0;
}

/* 统计卡片 */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 28px;
}

.stat-card {
  background: linear-gradient(145deg, #ffffff, #fafafa);
  border-radius: 20px;
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 20px;
  transition: all 0.35s ease;
  border: 1px solid rgba(0, 0, 0, 0.04);
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.03);
}

.stat-card:hover {
  transform: translateY(-6px);
  box-shadow: 0 8px 28px rgba(0, 0, 0, 0.08);
}

.stat-card.critical {
  border-left: 4px solid #dc2626;
}

.stat-card.warning {
  border-left: 4px solid #d97706;
}

.stat-card.info {
  border-left: 4px solid #3b82f6;
}

.stat-card.resolved {
  border-left: 4px solid #059669;
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 26px;
}

.stat-card.critical .stat-icon {
  background: linear-gradient(135deg, rgba(239, 68, 68, 0.15), rgba(239, 68, 68, 0.08));
}

.stat-card.warning .stat-icon {
  background: linear-gradient(135deg, rgba(245, 158, 11, 0.15), rgba(245, 158, 11, 0.08));
}

.stat-card.info .stat-icon {
  background: linear-gradient(135deg, rgba(59, 130, 246, 0.15), rgba(59, 130, 246, 0.08));
}

.stat-card.resolved .stat-icon {
  background: linear-gradient(135deg, rgba(16, 185, 129, 0.15), rgba(16, 185, 129, 0.08));
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 32px;
  font-weight: 700;
  color: #1e293b;
  line-height: 1.2;
}

.stat-label {
  font-size: 13px;
  color: #64748b;
  margin-top: 4px;
  font-weight: 500;
}

/* 筛选栏 */
.filter-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: linear-gradient(145deg, rgba(255, 255, 255, 0.95), rgba(248, 250, 252, 0.95));
  border-radius: 20px;
  padding: 18px 24px;
  margin-bottom: 28px;
  border: 1px solid rgba(0, 0, 0, 0.04);
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.03);
}

.filter-title {
  font-size: 14px;
  color: #475569;
  display: flex;
  align-items: center;
  gap: 10px;
  font-weight: 500;
}

.filter-title .icon {
  font-size: 16px;
}

.filter-buttons {
  display: flex;
  gap: 12px;
}

.filter-btn {
  padding: 10px 24px;
  border-radius: 22px;
  border: 1px solid rgba(0, 0, 0, 0.08);
  background: rgba(0, 0, 0, 0.02);
  color: #64748b;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s;
  font-weight: 500;
}

.filter-btn:hover {
  background: rgba(59, 130, 246, 0.08);
  border-color: rgba(59, 130, 246, 0.2);
}

.filter-btn.active {
  background: linear-gradient(135deg, rgba(59, 130, 246, 0.15), rgba(59, 130, 246, 0.08));
  color: #2563eb;
  border-color: rgba(59, 130, 246, 0.3);
}

.filter-btn.danger.active {
  background: linear-gradient(135deg, rgba(239, 68, 68, 0.15), rgba(239, 68, 68, 0.08));
  color: #dc2626;
  border-color: rgba(239, 68, 68, 0.3);
}

.filter-btn.success.active {
  background: linear-gradient(135deg, rgba(16, 185, 129, 0.15), rgba(16, 185, 129, 0.08));
  color: #059669;
  border-color: rgba(16, 185, 129, 0.3);
}

/* 报警列表卡片 */
.alarms-list-card {
  background: linear-gradient(145deg, rgba(255, 255, 255, 0.95), rgba(248, 250, 252, 0.95));
  border-radius: 24px;
  overflow: hidden;
  border: 1px solid rgba(0, 0, 0, 0.04);
  box-shadow: 0 4px 24px rgba(0, 0, 0, 0.04);
}

.card-header {
  padding: 22px 28px;
  border-bottom: 1px solid rgba(0, 0, 0, 0.05);
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: linear-gradient(180deg, rgba(255, 255, 255, 0.8), rgba(248, 250, 252, 0.6));
}

.card-title {
  font-size: 18px;
  font-weight: 600;
  color: #1e293b;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 10px;
}

.card-title .icon {
  font-size: 20px;
}

.list-info {
  font-size: 13px;
  color: #64748b;
}

.card-body {
  padding: 24px;
}

.alarms-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.alarm-item {
  display: flex;
  gap: 20px;
  padding: 22px;
  background: linear-gradient(145deg, rgba(255, 255, 255, 0.9), rgba(248, 250, 252, 0.9));
  border-radius: 18px;
  border-left: 4px solid transparent;
  transition: all 0.35s ease;
  border: 1px solid rgba(0, 0, 0, 0.03);
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.02);
}

.alarm-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.06);
}

.alarm-item.critical {
  border-left-color: #dc2626;
}

.alarm-item.warning {
  border-left-color: #d97706;
}

.alarm-item.info {
  border-left-color: #3b82f6;
}

.alarm-item.resolved {
  opacity: 0.7;
}

.alarm-icon {
  font-size: 32px;
  flex-shrink: 0;
}

.alarm-content {
  flex: 1;
  min-width: 0;
}

.alarm-header {
  display: flex;
  gap: 10px;
  align-items: center;
  margin-bottom: 10px;
}

.alarm-type {
  padding: 6px 14px;
  border-radius: 14px;
  font-size: 12px;
  font-weight: 600;
}

.alarm-type.type-danger {
  background: linear-gradient(135deg, rgba(239, 68, 68, 0.15), rgba(239, 68, 68, 0.08));
  color: #dc2626;
}

.alarm-type.type-warning {
  background: linear-gradient(135deg, rgba(245, 158, 11, 0.15), rgba(245, 158, 11, 0.08));
  color: #d97706;
}

.alarm-type.type-default {
  background: linear-gradient(135deg, rgba(148, 163, 184, 0.15), rgba(148, 163, 184, 0.08));
  color: #64748b;
}

.alarm-level {
  padding: 5px 13px;
  border-radius: 14px;
  font-size: 12px;
  font-weight: 600;
}

.alarm-level.critical {
  background: linear-gradient(135deg, rgba(239, 68, 68, 0.15), rgba(239, 68, 68, 0.08));
  color: #dc2626;
}

.alarm-level.warning {
  background: linear-gradient(135deg, rgba(245, 158, 11, 0.15), rgba(245, 158, 11, 0.08));
  color: #d97706;
}

.alarm-level.info {
  background: linear-gradient(135deg, rgba(59, 130, 246, 0.15), rgba(59, 130, 246, 0.08));
  color: #3b82f6;
}

.alarm-status.resolved {
  padding: 5px 13px;
  border-radius: 14px;
  font-size: 12px;
  font-weight: 600;
  background: linear-gradient(135deg, rgba(16, 185, 129, 0.15), rgba(16, 185, 129, 0.08));
  color: #059669;
}

.alarm-message {
  font-size: 15px;
  color: #334155;
  margin-bottom: 12px;
}

.alarm-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.alarm-vehicle {
  font-size: 13px;
  color: #64748b;
}

.alarm-time {
  font-size: 13px;
  color: #94a3b8;
  font-family: 'SF Mono', 'Courier New', monospace;
}

.alarm-action {
  flex-shrink: 0;
}

.action-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 11px 22px;
  border-radius: 12px;
  border: none;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
}

.resolve-btn {
  background: linear-gradient(135deg, rgba(16, 185, 129, 0.15), rgba(16, 185, 129, 0.08));
  color: #059669;
  border: 1px solid rgba(16, 185, 129, 0.2);
}

.resolve-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 18px rgba(16, 185, 129, 0.18);
}

.btn-icon {
  font-size: 13px;
}

.resolved-badge {
  padding: 11px 22px;
  border-radius: 12px;
  background: linear-gradient(135deg, rgba(16, 185, 129, 0.15), rgba(16, 185, 129, 0.08));
  color: #059669;
  font-size: 13px;
  font-weight: 600;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px;
  color: #94a3b8;
}

.empty-icon {
  font-size: 56px;
  margin-bottom: 20px;
}

.empty-state span:last-child {
  font-size: 15px;
  color: #64748b;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .filter-bar {
    flex-direction: column;
    gap: 12px;
  }
  
  .alarm-item {
    flex-direction: column;
  }
  
  .alarm-footer {
    flex-direction: column;
    gap: 8px;
    align-items: flex-start;
  }
}
</style>
