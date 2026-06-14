<template>
  <div class="history-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">
          <span class="title-icon">📜</span>
          历史记录
        </h1>
        <p class="page-subtitle">查看车辆行驶数据历史</p>
      </div>
      <button class="back-btn" @click="goBack">
        <span class="btn-icon">←</span>
        返回
      </button>
    </div>

    <!-- 筛选区域 -->
    <div class="filter-card">
      <div class="filter-header">
        <h3 class="filter-title">
          <span class="icon">🔍</span>
          时间筛选
        </h3>
      </div>
      <div class="filter-body">
        <div class="filter-row">
          <div class="filter-group">
            <label>开始时间</label>
            <input v-model="startTime" type="datetime-local" class="filter-input">
          </div>
          <div class="filter-group">
            <label>结束时间</label>
            <input v-model="endTime" type="datetime-local" class="filter-input">
          </div>
          <div class="filter-action">
            <button class="btn btn-primary" @click="loadHistoryData">
              <span class="btn-icon">🔄</span>
              查询
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- 图表区域 -->
    <div class="charts-grid">
      <div class="chart-card">
        <div class="card-header">
          <h3 class="card-title">
            <span class="icon">⚡</span>
            车速趋势
          </h3>
        </div>
        <div class="card-body">
          <Line :data="speedChartData" :options="chartOptions" />
        </div>
      </div>
      
      <div class="chart-card">
        <div class="card-header">
          <h3 class="card-title">
            <span class="icon">🔄</span>
            转速趋势
          </h3>
        </div>
        <div class="card-body">
          <Line :data="rpmChartData" :options="chartOptions" />
        </div>
      </div>
      
      <div class="chart-card">
        <div class="card-header">
          <h3 class="card-title">
            <span class="icon">🌡️</span>
            水温趋势
          </h3>
        </div>
        <div class="card-body">
          <Line :data="tempChartData" :options="chartOptions" />
        </div>
      </div>
      
      <div class="chart-card">
        <div class="card-header">
          <h3 class="card-title">
            <span class="icon">🔋</span>
            电量趋势
          </h3>
        </div>
        <div class="card-body">
          <Line :data="batteryChartData" :options="chartOptions" />
        </div>
      </div>
    </div>

    <!-- 数据列表 -->
    <div class="data-table-card">
      <div class="card-header">
        <h3 class="card-title">
          <span class="icon">📊</span>
          数据列表
        </h3>
        <div class="table-info">共 {{ historyData.length }} 条记录</div>
      </div>
      <div class="card-body">
        <div class="table-wrapper">
          <table class="data-table">
            <thead>
              <tr>
                <th>时间</th>
                <th>车速(km/h)</th>
                <th>转速(RPM)</th>
                <th>电量(%)</th>
                <th>水温(°C)</th>
                <th>油量(%)</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="data in historyData" :key="data.id">
                <td>{{ formatTime(data.timestamp) }}</td>
                <td>{{ data.speed }}</td>
                <td>{{ data.rpm }}</td>
                <td>{{ data.batteryLevel }}</td>
                <td>{{ data.waterTemperature }}</td>
                <td>{{ data.fuelLevel }}</td>
              </tr>
              <tr v-if="historyData.length === 0">
                <td colspan="6" class="empty-cell">
                  <span class="empty-icon">📭</span>
                  <span>暂无数据</span>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getAllHistoryData, getHistoryData } from '../api/vehicle'
import { Line } from 'vue-chartjs'
import {
  Chart as ChartJS,
  CategoryScale,
  LinearScale,
  PointElement,
  LineElement,
  Title,
  Tooltip,
  Legend,
  Filler
} from 'chart.js'

ChartJS.register(
  CategoryScale,
  LinearScale,
  PointElement,
  LineElement,
  Title,
  Tooltip,
  Legend,
  Filler
)

const route = useRoute()
const router = useRouter()

const vehicleId = ref(0)
const historyData = ref([])
const startTime = ref('')
const endTime = ref('')

const chartOptions = {
  responsive: true,
  maintainAspectRatio: false,
  plugins: {
    legend: {
      labels: {
        color: '#475569'
      }
    },
    tooltip: {
      backgroundColor: 'rgba(255, 255, 255, 0.95)',
      titleColor: '#1e293b',
      bodyColor: '#334155',
      borderColor: 'rgba(0, 0, 0, 0.08)',
      borderWidth: 1
    }
  },
  scales: {
    x: {
      display: true,
      title: {
        display: true,
        text: '时间',
        color: '#475569'
      },
      ticks: {
        color: '#64748b'
      },
      grid: {
        color: 'rgba(0, 0, 0, 0.05)'
      }
    },
    y: {
      display: true,
      title: {
        display: true,
        color: '#475569'
      },
      ticks: {
        color: '#64748b'
      },
      grid: {
        color: 'rgba(0, 0, 0, 0.05)'
      }
    }
  }
}

const speedChartData = computed(() => ({
  labels: historyData.value.map(d => formatTime(d.timestamp)),
  datasets: [{
    label: '车速 (km/h)',
    data: historyData.value.map(d => parseFloat(d.speed)),
    borderColor: 'rgb(102, 126, 234)',
    backgroundColor: 'rgba(102, 126, 234, 0.2)',
    fill: true,
    tension: 0.4
  }]
}))

const rpmChartData = computed(() => ({
  labels: historyData.value.map(d => formatTime(d.timestamp)),
  datasets: [{
    label: '转速 (RPM)',
    data: historyData.value.map(d => d.rpm),
    borderColor: 'rgb(255, 165, 2)',
    backgroundColor: 'rgba(255, 165, 2, 0.2)',
    fill: true,
    tension: 0.4
  }]
}))

const tempChartData = computed(() => ({
  labels: historyData.value.map(d => formatTime(d.timestamp)),
  datasets: [{
    label: '水温 (°C)',
    data: historyData.value.map(d => parseFloat(d.waterTemperature)),
    borderColor: 'rgb(255, 71, 87)',
    backgroundColor: 'rgba(255, 71, 87, 0.2)',
    fill: true,
    tension: 0.4
  }]
}))

const batteryChartData = computed(() => ({
  labels: historyData.value.map(d => formatTime(d.timestamp)),
  datasets: [{
    label: '电量 (%)',
    data: historyData.value.map(d => parseFloat(d.batteryLevel)),
    borderColor: 'rgb(46, 213, 115)',
    backgroundColor: 'rgba(46, 213, 115, 0.2)',
    fill: true,
    tension: 0.4
  }]
}))

const loadHistoryData = async () => {
  try {
    if (startTime.value && endTime.value) {
      const res = await getHistoryData(vehicleId.value, startTime.value, endTime.value)
      historyData.value = res.data.reverse()
    } else {
      const res = await getAllHistoryData(vehicleId.value)
      historyData.value = res.data.reverse()
    }
  } catch (e) {
    console.error('加载历史数据失败', e)
    alert('加载历史数据失败: ' + (e.response?.data?.message || e.message))
  }
}

const goBack = () => {
  router.push(`/vehicle/${vehicleId.value}`)
}

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  return date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit', second: '2-digit' })
}

onMounted(() => {
  const id = parseInt(route.params.vehicleId)
  if (!isNaN(id) && id > 0) {
    vehicleId.value = id
    loadHistoryData()
  } else {
    alert('无效的车辆ID')
    router.push('/vehicles')
  }
})
</script>

<style scoped>
.history-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 50%, #e2e8f0 100%);
  padding: 28px;
  font-family: 'PingFang SC', 'Microsoft YaHei', sans-serif;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 32px;
}

.header-content {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.page-title {
  font-size: 30px;
  font-weight: 700;
  color: #1e293b;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 12px;
}

.title-icon {
  font-size: 28px;
}

.page-subtitle {
  font-size: 15px;
  color: #64748b;
  margin: 0;
}

.back-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 22px;
  background: linear-gradient(135deg, rgba(59, 130, 246, 0.15), rgba(59, 130, 246, 0.08));
  border: 1px solid rgba(59, 130, 246, 0.25);
  border-radius: 12px;
  color: #2563eb;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.35s ease;
}

.back-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 18px rgba(59, 130, 246, 0.18);
}

/* 筛选卡片 */
.filter-card {
  background: linear-gradient(145deg, rgba(255, 255, 255, 0.95), rgba(248, 250, 252, 0.95));
  border-radius: 24px;
  margin-bottom: 28px;
  overflow: hidden;
  border: 1px solid rgba(0, 0, 0, 0.04);
  box-shadow: 0 4px 24px rgba(0, 0, 0, 0.04);
}

.filter-header {
  padding: 20px 28px;
  border-bottom: 1px solid rgba(0, 0, 0, 0.05);
  background: linear-gradient(180deg, rgba(255, 255, 255, 0.8), rgba(248, 250, 252, 0.6));
}

.filter-title {
  font-size: 16px;
  font-weight: 600;
  color: #1e293b;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 10px;
}

.filter-title .icon {
  font-size: 18px;
}

.filter-body {
  padding: 24px 28px;
}

.filter-row {
  display: flex;
  gap: 24px;
  align-items: flex-end;
}

.filter-group {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.filter-group label {
  font-size: 14px;
  color: #475569;
  font-weight: 500;
}

.filter-input {
  padding: 13px 16px;
  border: 1px solid rgba(0, 0, 0, 0.08);
  border-radius: 12px;
  background: rgba(0, 0, 0, 0.02);
  color: #1e293b;
  font-size: 14px;
  transition: all 0.3s;
}

.filter-input:focus {
  outline: none;
  border-color: rgba(59, 130, 246, 0.4);
  box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.08);
}

.filter-action {
  flex-shrink: 0;
}

.btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 13px 26px;
  border-radius: 12px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  border: none;
  transition: all 0.35s ease;
}

.btn-primary {
  background: linear-gradient(135deg, rgba(59, 130, 246, 0.15), rgba(59, 130, 246, 0.08));
  color: #2563eb;
  border: 1px solid rgba(59, 130, 246, 0.25);
}

.btn-primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 18px rgba(59, 130, 246, 0.18);
}

.btn-icon {
  font-size: 15px;
}

/* 图表网格 */
.charts-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 24px;
  margin-bottom: 28px;
}

.chart-card {
  background: linear-gradient(145deg, rgba(255, 255, 255, 0.95), rgba(248, 250, 252, 0.95));
  border-radius: 24px;
  overflow: hidden;
  border: 1px solid rgba(0, 0, 0, 0.04);
  box-shadow: 0 4px 24px rgba(0, 0, 0, 0.04);
}

.card-header {
  padding: 20px 24px;
  border-bottom: 1px solid rgba(0, 0, 0, 0.05);
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: linear-gradient(180deg, rgba(255, 255, 255, 0.8), rgba(248, 250, 252, 0.6));
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #1e293b;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 10px;
}

.card-title .icon {
  font-size: 18px;
}

.card-body {
  padding: 24px;
  height: 260px;
}

/* 数据表格卡片 */
.data-table-card {
  background: linear-gradient(145deg, rgba(255, 255, 255, 0.95), rgba(248, 250, 252, 0.95));
  border-radius: 24px;
  overflow: hidden;
  border: 1px solid rgba(0, 0, 0, 0.04);
  box-shadow: 0 4px 24px rgba(0, 0, 0, 0.04);
}

.table-info {
  font-size: 13px;
  color: #64748b;
}

.table-wrapper {
  overflow-x: auto;
}

.data-table {
  width: 100%;
  border-collapse: collapse;
}

.data-table th,
.data-table td {
  padding: 16px 20px;
  text-align: left;
  border-bottom: 1px solid rgba(0, 0, 0, 0.05);
}

.data-table th {
  font-size: 13px;
  font-weight: 600;
  color: #475569;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.data-table td {
  font-size: 14px;
  color: #334155;
}

.data-table tbody tr:hover {
  background: rgba(59, 130, 246, 0.04);
}

.empty-cell {
  text-align: center;
  padding: 48px !important;
  color: #94a3b8;
}

.empty-icon {
  font-size: 36px;
  margin-right: 10px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .charts-grid {
    grid-template-columns: 1fr;
  }
  
  .filter-row {
    flex-direction: column;
    align-items: stretch;
  }
  
  .page-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
  }
}
</style>
