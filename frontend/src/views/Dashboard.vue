<template>
  <div class="dashboard">
    <!-- 顶部横幅 -->
    <div class="hero-section">
      <div class="hero-left">
        <div class="brand-badge">
          <span class="badge-icon">🏍️</span>
          <span class="badge-text">智能监控</span>
        </div>
        <h1 class="brand-title">
          <span class="brand-primary">春风动力</span>
          <span class="brand-secondary">智能摩托车监控系统</span>
        </h1>
        <p class="brand-desc">实时监控 · 智能预警 · 数据分析 · 远程管理</p>
        <div class="hero-meta">
          <div class="meta-item">
            <span class="meta-icon">📅</span>
            <span class="meta-value">{{ currentTime }}</span>
          </div>
        </div>
      </div>
      <div class="hero-right">
        <div class="hero-illustration">
          <div class="illustration-circle circle-1"></div>
          <div class="illustration-circle circle-2"></div>
          <div class="illustration-circle circle-3"></div>
          <div class="illustration-icon">🏍️</div>
        </div>
      </div>
    </div>

    <!-- 统计卡片 -->
    <div class="stats-grid">
      <div class="stat-card" v-for="stat in stats" :key="stat.label">
        <div class="stat-icon" :class="stat.colorClass">
          <span>{{ stat.icon }}</span>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ stat.value }}</div>
          <div class="stat-label">{{ stat.label }}</div>
        </div>
      </div>
    </div>

    <!-- 主要内容区 -->
    <div class="main-content">
      <!-- 车辆选择卡片 -->
      <div class="vehicle-select-card">
        <div class="card-header">
          <h2 class="card-title">
            <span class="icon">🚲</span>
            我的车辆
          </h2>
        </div>
        <div class="vehicle-grid">
          <div 
            class="vehicle-card" 
            :class="{ active: selectedVehicleId === vehicle.id }"
            @click="selectVehicle(vehicle)"
            v-for="vehicle in vehicles" 
            :key="vehicle.id"
          >
            <div class="vehicle-image-wrapper">
              <img 
                :src="vehicle.imageUrl" 
                :alt="vehicle.brand + ' ' + vehicle.model"
                class="vehicle-image"
                @error="handleImageError($event)"
              />
              <div class="status-indicator" :class="(vehicle.status || 'INACTIVE').toLowerCase()">
                {{ (vehicle.status || 'INACTIVE') === 'ACTIVE' ? '在线' : '离线' }}
              </div>
            </div>
            <div class="vehicle-info">
              <div class="vehicle-brand">{{ vehicle.brand }}</div>
              <div class="vehicle-model">{{ vehicle.model }}</div>
              <div class="vehicle-plate">{{ vehicle.plateNumber }}</div>
            </div>
          </div>
        </div>
      </div>

      <!-- 实时数据监控 -->
      <div class="data-monitor-card" v-if="selectedVehicle">
        <div class="card-header">
          <h2 class="card-title">
            <span class="icon">📊</span>
            实时监控
          </h2>
          <div class="vehicle-title">{{ selectedVehicle.brand }} {{ selectedVehicle.model }}</div>
        </div>
        
        <div class="data-display">
          <!-- 大型仪表盘 -->
          <div class="gauge-section">
            <div class="gauge-container">
              <div class="gauge">
                <div class="gauge-ring" :style="{ '--progress': (latestData.speed || 0) / 200 }"></div>
                <div class="gauge-center">
                  <div class="gauge-value">{{ latestData.speed || 0 }}</div>
                  <div class="gauge-unit">km/h</div>
                </div>
              </div>
              <div class="gauge-label">车速</div>
            </div>
            
            <div class="gauge-container">
              <div class="gauge">
                <div class="gauge-ring rpm" :style="{ '--progress': (latestData.rpm || 0) / 15000 }"></div>
                <div class="gauge-center">
                  <div class="gauge-value">{{ latestData.rpm || 0 }}</div>
                  <div class="gauge-unit">RPM</div>
                </div>
              </div>
              <div class="gauge-label">转速</div>
            </div>
          </div>

          <!-- 状态指示器 -->
          <div class="status-grid">
            <div class="status-item">
              <div class="status-icon battery" :class="getBatteryClass(latestData.batteryLevel)">
                🔋
              </div>
              <div class="status-info">
                <div class="status-value">{{ latestData.batteryLevel || 0 }}%</div>
                <div class="status-label">电量</div>
              </div>
              <div class="status-bar">
                <div class="status-bar-fill" :style="{ width: (latestData.batteryLevel || 0) + '%' }"></div>
              </div>
            </div>
            
            <div class="status-item">
              <div class="status-icon temperature" :class="getTempClass(latestData.waterTemperature)">
                🌡️
              </div>
              <div class="status-info">
                <div class="status-value">{{ latestData.waterTemperature || 0 }}°C</div>
                <div class="status-label">水温</div>
              </div>
              <div class="status-bar">
                <div class="status-bar-fill temp" :style="{ width: Math.min((latestData.waterTemperature || 0) / 120 * 100, 100) + '%' }"></div>
              </div>
            </div>
            
            <div class="status-item">
              <div class="status-icon fuel">
                ⛽
              </div>
              <div class="status-info">
                <div class="status-value">{{ latestData.fuelLevel || 0 }}%</div>
                <div class="status-label">油量</div>
              </div>
              <div class="status-bar">
                <div class="status-bar-fill fuel" :style="{ width: (latestData.fuelLevel || 0) + '%' }"></div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 警告和故障 -->
      <div class="alerts-section">
        <div class="alerts-card">
          <div class="card-header">
            <h2 class="card-title">
              <span class="icon">⚠️</span>
              近期报警
              <span class="badge badge-danger">{{ alarmCount }}</span>
            </h2>
          </div>
          <div class="alerts-list">
            <div 
              class="alert-item" 
              v-for="alarm in recentAlarms" 
              :key="alarm.id"
              :class="alarm.level.toLowerCase()"
            >
              <div class="alert-icon">{{ getAlarmIcon(alarm.level) }}</div>
              <div class="alert-content">
                <div class="alert-title">{{ alarm.type }}</div>
                <div class="alert-message">{{ alarm.message }}</div>
                <div class="alert-time">{{ formatTime(alarm.createdAt) }}</div>
              </div>
            </div>
            <div v-if="recentAlarms.length === 0" class="empty-state">
              <span class="empty-icon">✅</span>
              <span>暂无报警信息</span>
            </div>
          </div>
        </div>

        <div class="faults-card">
          <div class="card-header">
            <h2 class="card-title">
              <span class="icon">🔧</span>
              故障码
              <span class="badge badge-warning">{{ faultCount }}</span>
            </h2>
          </div>
          <div class="faults-list">
            <div 
              class="fault-item" 
              v-for="fault in recentFaults" 
              :key="fault.id"
            >
              <div class="fault-code">{{ fault.code }}</div>
              <div class="fault-info">
                <div class="fault-desc">{{ fault.description }}</div>
                <div class="fault-time">{{ formatTime(fault.createdAt) }}</div>
              </div>
            </div>
            <div v-if="recentFaults.length === 0" class="empty-state">
              <span class="empty-icon">✅</span>
              <span>暂无故障码</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch, onUnmounted, computed } from 'vue'
import { 
  getVehicles, 
  getLatestData, 
  getAlarms, 
  getAllActiveFaultCodes 
} from '../api/vehicle'

const vehicles = ref([])
const selectedVehicleId = ref('')
const selectedVehicle = ref(null)
const latestData = ref({})
const alarms = ref([])
const faults = ref([])

let updateInterval = null
let timeInterval = null

const vehicleCount = ref(0)
const activeCount = ref(0)
const alarmCount = ref(0)
const faultCount = ref(0)
const currentTime = ref('')

const stats = computed(() => [
  { label: '车辆总数', value: vehicleCount.value, icon: '🚲', colorClass: 'stat-primary' },
  { label: '在线车辆', value: activeCount.value, icon: '🟢', colorClass: 'stat-success' },
  { label: '活跃报警', value: alarmCount.value, icon: '⚠️', colorClass: 'stat-danger' },
  { label: '故障码', value: faultCount.value, icon: '🔧', colorClass: 'stat-warning' }
])

const recentAlarms = computed(() => alarms.value.slice(0, 5))
const recentFaults = computed(() => faults.value.slice(0, 5))

const loadVehicles = async () => {
  try {
    const res = await getVehicles()
    vehicles.value = res.data
    vehicleCount.value = res.data.length
    activeCount.value = res.data.filter(v => v.status === 'ACTIVE').length
    if (vehicles.value.length > 0 && !selectedVehicleId.value) {
      selectedVehicleId.value = vehicles.value[0].id
    }
  } catch (e) {
    console.error('加载车辆失败', e)
  }
}

const loadLatestData = async () => {
  if (!selectedVehicleId.value) return
  try {
    const res = await getLatestData(selectedVehicleId.value)
    latestData.value = res.data
  } catch (e) {
    console.error('加载最新数据失败', e)
  }
}

const loadAlarms = async () => {
  try {
    const res = await getAlarms()
    alarms.value = res.data
    alarmCount.value = res.data.length
  } catch (e) {
    console.error('加载报警失败', e)
  }
}

const loadFaults = async () => {
  try {
    const res = await getAllActiveFaultCodes()
    faults.value = res.data
    faultCount.value = res.data.length
  } catch (e) {
    console.error('加载故障码失败', e)
  }
}

const selectVehicle = (vehicle) => {
  selectedVehicleId.value = vehicle.id
}

watch(selectedVehicleId, (newVal) => {
  if (newVal) {
    selectedVehicle.value = vehicles.value.find(v => v.id === parseInt(newVal))
    loadLatestData()
  }
})

const getBatteryClass = (level) => {
  if (!level) return 'low'
  if (level < 20) return 'low'
  if (level < 50) return 'medium'
  return 'high'
}

const getTempClass = (temp) => {
  if (!temp) return 'normal'
  if (temp > 100) return 'high'
  if (temp > 85) return 'medium'
  return 'normal'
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

const updateTime = () => {
  const now = new Date()
  currentTime.value = now.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    weekday: 'short',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit'
  })
}

const handleImageError = (event) => {
  event.target.src = 'https://neeko-copilot.bytedance.net/api/text_to_image?prompt=modern%20motorcycle%20silhouette%20icon%20minimalist%20design&image_size=square'
}

onMounted(() => {
  updateTime()
  timeInterval = setInterval(updateTime, 1000)
  
  loadVehicles()
  loadAlarms()
  loadFaults()
  
  updateInterval = setInterval(() => {
    loadLatestData()
    loadAlarms()
  }, 3000)
})

onUnmounted(() => {
  if (updateInterval) clearInterval(updateInterval)
  if (timeInterval) clearInterval(timeInterval)
})
</script>

<style scoped>
.dashboard {
  min-height: 100vh;
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 50%, #e2e8f0 100%);
  padding: 20px;
  font-family: 'PingFang SC', 'Microsoft YaHei', sans-serif;
}

/* 英雄区域 */
.hero-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: linear-gradient(135deg, #ffffff 0%, #f8fafc 100%);
  border-radius: 28px;
  padding: 52px 56px;
  margin-bottom: 28px;
  overflow: hidden;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.06);
  border: 1px solid rgba(255, 255, 255, 0.8);
}

.hero-left {
  flex: 1;
  position: relative;
  z-index: 2;
}

.brand-badge {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  background: linear-gradient(135deg, rgba(59, 130, 246, 0.12), rgba(59, 130, 246, 0.06));
  border: 1px solid rgba(59, 130, 246, 0.18);
  border-radius: 50px;
  padding: 10px 22px;
  margin-bottom: 24px;
}

.badge-icon {
  font-size: 20px;
}

.badge-text {
  font-size: 14px;
  font-weight: 600;
  color: #2563eb;
  letter-spacing: 1px;
}

.brand-title {
  display: flex;
  flex-direction: column;
  margin: 0 0 18px 0;
  line-height: 1.2;
}

.brand-primary {
  font-size: 44px;
  font-weight: 800;
  background: linear-gradient(135deg, #1e293b 0%, #334155 50%, #475569 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  letter-spacing: -1px;
}

.brand-secondary {
  font-size: 26px;
  font-weight: 600;
  color: #64748b;
  margin-top: 8px;
  letter-spacing: 2px;
}

.brand-desc {
  font-size: 16px;
  color: #94a3b8;
  margin: 0 0 24px 0;
  letter-spacing: 1px;
}

.hero-meta {
  display: flex;
  gap: 24px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 20px;
  background: linear-gradient(145deg, rgba(255, 255, 255, 0.9), rgba(248, 250, 252, 0.9));
  border-radius: 14px;
  border: 1px solid rgba(0, 0, 0, 0.04);
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.02);
}

.meta-icon {
  font-size: 18px;
}

.meta-value {
  font-size: 14px;
  color: #475569;
  font-family: 'SF Mono', 'Courier New', monospace;
  font-weight: 500;
}

.hero-right {
  position: relative;
  width: 320px;
  height: 280px;
  flex-shrink: 0;
}

.hero-illustration {
  position: relative;
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.illustration-circle {
  position: absolute;
  border-radius: 50%;
  background: linear-gradient(135deg, rgba(59, 130, 246, 0.12), rgba(168, 85, 247, 0.08));
  border: 1px solid rgba(59, 130, 246, 0.1);
}

.illustration-circle.circle-1 {
  width: 220px;
  height: 220px;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
}

.illustration-circle.circle-2 {
  width: 160px;
  height: 160px;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  animation: pulse 3s infinite;
}

.illustration-circle.circle-3 {
  width: 100px;
  height: 100px;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  animation: pulse 2s infinite 1s;
}

.illustration-icon {
  position: relative;
  z-index: 2;
  font-size: 80px;
  animation: float 4s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% { transform: translate(-50%, -50%) scale(1); opacity: 0.5; }
  50% { transform: translate(-50%, -50%) scale(1.1); opacity: 0.8; }
}

@keyframes float {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-15px); }
}

/* 统计卡片 */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 28px;
}

.stat-card {
  background: linear-gradient(145deg, #ffffff 0%, #fafafa 100%);
  border-radius: 20px;
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 20px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.04);
  border: 1px solid rgba(255, 255, 255, 0.6);
  transition: all 0.3s ease;
}

.stat-card:hover {
  transform: translateY(-6px);
  box-shadow: 0 12px 40px rgba(0, 0, 0, 0.08);
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 26px;
  background: linear-gradient(135deg, #f1f5f9, #e2e8f0);
}

.stat-primary {
  background: linear-gradient(135deg, #dbeafe, #bfdbfe);
  color: #2563eb;
}

.stat-success {
  background: linear-gradient(135deg, #d1fae5, #a7f3d0);
  color: #059669;
}

.stat-danger {
  background: linear-gradient(135deg, #fee2e2, #fecaca);
  color: #dc2626;
}

.stat-warning {
  background: linear-gradient(135deg, #fef3c7, #fde68a);
  color: #d97706;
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
  color: #94a3b8;
  margin-top: 4px;
  font-weight: 500;
}

/* 主内容区 */
.main-content {
  display: grid;
  grid-template-columns: 1fr 400px;
  gap: 28px;
}

/* 卡片通用样式 */
.vehicle-select-card,
.data-monitor-card,
.alerts-card,
.faults-card {
  background: linear-gradient(145deg, rgba(255, 255, 255, 0.95), rgba(248, 250, 252, 0.95));
  border-radius: 24px;
  overflow: hidden;
  box-shadow: 0 4px 24px rgba(0, 0, 0, 0.04);
  border: 1px solid rgba(255, 255, 255, 0.8);
  backdrop-filter: blur(10px);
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

.badge {
  padding: 6px 14px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
}

.badge-danger {
  background: linear-gradient(135deg, rgba(239, 68, 68, 0.1), rgba(239, 68, 68, 0.05));
  color: #dc2626;
}

.badge-warning {
  background: linear-gradient(135deg, rgba(245, 158, 11, 0.1), rgba(245, 158, 11, 0.05));
  color: #d97706;
}

/* 车辆选择卡片 */
.vehicle-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
  padding: 24px;
}

.vehicle-card {
  background: linear-gradient(145deg, #ffffff, #fafafa);
  border-radius: 20px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.35s ease;
  border: 2px solid transparent;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.03);
}

.vehicle-card:hover {
  transform: translateY(-6px);
  border-color: rgba(59, 130, 246, 0.3);
  box-shadow: 0 8px 28px rgba(0, 0, 0, 0.08);
}

.vehicle-card.active {
  border-color: #3b82f6;
  box-shadow: 0 0 24px rgba(59, 130, 246, 0.2);
}

.vehicle-image-wrapper {
  position: relative;
  height: 130px;
  overflow: hidden;
  background: linear-gradient(135deg, #f8fafc, #f1f5f9);
}

.vehicle-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.status-indicator {
  position: absolute;
  top: 10px;
  right: 10px;
  padding: 5px 12px;
  border-radius: 14px;
  font-size: 11px;
  font-weight: 600;
}

.status-indicator.active {
  background: linear-gradient(135deg, rgba(16, 185, 129, 0.15), rgba(16, 185, 129, 0.08));
  color: #059669;
}

.status-indicator.inactive {
  background: linear-gradient(135deg, rgba(148, 163, 184, 0.15), rgba(148, 163, 184, 0.08));
  color: #64748b;
}

.vehicle-info {
  padding: 16px;
}

.vehicle-brand {
  font-size: 11px;
  color: #94a3b8;
  margin-bottom: 4px;
  font-weight: 500;
}

.vehicle-model {
  font-size: 17px;
  font-weight: 600;
  color: #1e293b;
  margin-bottom: 6px;
}

.vehicle-plate {
  font-size: 13px;
  color: #64748b;
  font-family: 'SF Mono', 'Courier New', monospace;
}

/* 数据监控卡片 */
.data-monitor-card {
  grid-column: span 2;
}

.vehicle-title {
  font-size: 14px;
  color: #64748b;
  font-weight: 500;
}

.data-display {
  padding: 28px;
}

.gauge-section {
  display: flex;
  justify-content: center;
  gap: 100px;
  margin-bottom: 40px;
}

.gauge-container {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.gauge {
  position: relative;
  width: 170px;
  height: 170px;
}

.gauge-ring {
  position: absolute;
  width: 100%;
  height: 100%;
  border-radius: 50%;
  background: conic-gradient(
    #3b82f6 calc(var(--progress) * 360deg),
    rgba(226, 232, 240, 0.5) calc(var(--progress) * 360deg)
  );
  mask: radial-gradient(farthest-side, transparent calc(100% - 14px), #fff calc(100% - 14px));
  -webkit-mask: radial-gradient(farthest-side, transparent calc(100% - 14px), #fff calc(100% - 14px));
}

.gauge-ring.rpm {
  background: conic-gradient(
    #f59e0b calc(var(--progress) * 360deg),
    rgba(226, 232, 240, 0.5) calc(var(--progress) * 360deg)
  );
}

.gauge-center {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  text-align: center;
  background: linear-gradient(145deg, #ffffff, #f8fafc);
  width: 120px;
  height: 120px;
  border-radius: 50%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.06);
}

.gauge-value {
  font-size: 36px;
  font-weight: 700;
  color: #1e293b;
  font-family: 'SF Mono', 'Courier New', monospace;
  line-height: 1.1;
}

.gauge-unit {
  font-size: 13px;
  color: #64748b;
  font-weight: 500;
}

.gauge-label {
  margin-top: 16px;
  font-size: 15px;
  color: #475569;
  font-weight: 500;
}

.status-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}

.status-item {
  background: linear-gradient(145deg, rgba(255, 255, 255, 0.95), rgba(248, 250, 252, 0.95));
  border-radius: 20px;
  padding: 24px;
  border: 1px solid rgba(0, 0, 0, 0.04);
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.03);
}

.status-icon {
  font-size: 32px;
  margin-bottom: 14px;
}

.status-icon.battery.low {
  color: #dc2626;
}

.status-icon.battery.medium {
  color: #f59e0b;
}

.status-icon.battery.high {
  color: #059669;
}

.status-icon.temperature.high {
  color: #dc2626;
}

.status-icon.temperature.medium {
  color: #f59e0b;
}

.status-icon.temperature.normal {
  color: #059669;
}

.status-icon.fuel.low {
  color: #dc2626;
}

.status-icon.fuel.normal {
  color: #059669;
}

.status-info {
  margin-bottom: 14px;
}

.status-value {
  font-size: 28px;
  font-weight: 700;
  color: #1e293b;
  font-family: 'SF Mono', 'Courier New', monospace;
  line-height: 1.1;
}

.status-label {
  font-size: 13px;
  color: #64748b;
  margin-top: 4px;
}

.status-bar {
  height: 8px;
  background: rgba(0, 0, 0, 0.06);
  border-radius: 4px;
  overflow: hidden;
}

.status-bar-fill {
  height: 100%;
  background: linear-gradient(90deg, rgba(16, 185, 129, 0.8), rgba(34, 197, 94, 0.6));
  border-radius: 4px;
  transition: width 0.5s ease;
}

.status-bar-fill.temp {
  background: linear-gradient(90deg, rgba(245, 158, 11, 0.8), rgba(239, 68, 68, 0.6));
}

.status-bar-fill.fuel {
  background: linear-gradient(90deg, rgba(245, 158, 11, 0.8), rgba(234, 88, 12, 0.6));
}

/* 警告和故障区域 */
.alerts-section {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.alerts-list,
.faults-list {
  padding: 20px;
}

.alert-item {
  display: flex;
  gap: 16px;
  padding: 18px;
  background: linear-gradient(145deg, rgba(255, 255, 255, 0.95), rgba(248, 250, 252, 0.95));
  border-radius: 16px;
  margin-bottom: 14px;
  border-left: 4px solid transparent;
  border: 1px solid rgba(0, 0, 0, 0.03);
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.03);
}

.alert-item.critical {
  border-left-color: #dc2626;
}

.alert-item.warning {
  border-left-color: #d97706;
}

.alert-item.info {
  border-left-color: #3b82f6;
}

.alert-icon {
  font-size: 22px;
  flex-shrink: 0;
}

.alert-icon.critical {
  color: #dc2626;
}

.alert-icon.warning {
  color: #d97706;
}

.alert-icon.info {
  color: #3b82f6;
}

.alert-content {
  flex: 1;
  min-width: 0;
}

.alert-title {
  font-size: 15px;
  font-weight: 600;
  color: #1e293b;
  margin-bottom: 6px;
}

.alert-message {
  font-size: 13px;
  color: #64748b;
  margin-bottom: 6px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.alert-time {
  font-size: 12px;
  color: #94a3b8;
}

.fault-item {
  display: flex;
  gap: 16px;
  padding: 18px;
  background: linear-gradient(145deg, rgba(255, 255, 255, 0.95), rgba(248, 250, 252, 0.95));
  border-radius: 16px;
  margin-bottom: 14px;
  border: 1px solid rgba(0, 0, 0, 0.03);
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.03);
}

.fault-code {
  font-family: 'SF Mono', 'Courier New', monospace;
  font-size: 14px;
  font-weight: 600;
  color: #d97706;
  padding: 6px 12px;
  background: linear-gradient(135deg, rgba(245, 158, 11, 0.15), rgba(245, 158, 11, 0.08));
  border-radius: 8px;
  flex-shrink: 0;
}

.fault-info {
  flex: 1;
  min-width: 0;
}

.fault-desc {
  font-size: 14px;
  color: #334155;
  margin-bottom: 6px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.fault-time {
  font-size: 12px;
  color: #94a3b8;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px;
  color: #94a3b8;
}

.empty-icon {
  font-size: 40px;
  margin-bottom: 12px;
}

.empty-text {
  font-size: 14px;
  color: #94a3b8;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .main-content {
    grid-template-columns: 1fr;
  }
  
  .data-monitor-card {
    grid-column: span 1;
  }
  
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .hero-section {
    flex-direction: column;
    text-align: center;
    padding: 36px 28px;
  }
  
  .hero-left {
    margin-bottom: 32px;
  }
  
  .brand-badge {
    justify-content: center;
  }
  
  .brand-title {
    align-items: center;
  }
  
  .brand-primary {
    font-size: 32px;
  }
  
  .brand-secondary {
    font-size: 20px;
  }
  
  .brand-desc {
    font-size: 14px;
  }
  
  .hero-meta {
    justify-content: center;
  }
  
  .hero-right {
    width: 240px;
    height: 220px;
  }
  
  .illustration-circle.circle-1 {
    width: 180px;
    height: 180px;
  }
  
  .illustration-circle.circle-2 {
    width: 130px;
    height: 130px;
  }
  
  .illustration-circle.circle-3 {
    width: 80px;
    height: 80px;
  }
  
  .illustration-icon {
    font-size: 60px;
  }
  
  .stats-grid {
    grid-template-columns: 1fr;
  }
  
  .vehicle-grid {
    grid-template-columns: 1fr;
  }
  
  .gauge-section {
    gap: 40px;
  }
  
  .gauge {
    width: 120px;
    height: 120px;
  }
  
  .gauge-value {
    font-size: 24px;
  }
  
  .status-grid {
    grid-template-columns: 1fr;
  }
}
</style>
