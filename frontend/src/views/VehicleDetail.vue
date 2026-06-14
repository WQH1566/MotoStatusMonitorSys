<template>
  <div class="vehicle-detail">
    <div class="d-flex justify-content-between align-items-center mb-4">
      <button class="btn btn-secondary" @click="goBack">返回</button>
      <h2>{{ vehicle?.brand }} {{ vehicle?.model }}</h2>
      <button class="btn btn-primary" @click="goToHistory">历史记录</button>
    </div>

    <div class="row">
      <div class="col-md-6">
        <div class="card">
          <div class="card-header">
            <h3>车辆信息</h3>
          </div>
          <div class="card-body">
            <div class="row">
              <div class="col-6">
                <p><strong>车牌号:</strong> {{ vehicle?.plateNumber }}</p>
                <p><strong>VIN码:</strong> {{ vehicle?.vin }}</p>
                <p><strong>状态:</strong> 
                  <span :class="getStatusClass(vehicle?.status)" class="badge">
                    {{ vehicle?.status === 'ACTIVE' ? '在线' : '离线' }}
                  </span>
                </p>
              </div>
              <div class="col-6">
                <p><strong>车主:</strong> {{ vehicle?.ownerName }}</p>
                <p><strong>电话:</strong> {{ vehicle?.ownerPhone }}</p>
              </div>
            </div>
          </div>
        </div>

        <div class="card mt-4">
          <div class="card-header">
            <h3>实时数据</h3>
          </div>
          <div class="card-body">
            <div class="grid grid-cols-2 gap-4">
              <div class="bg-info text-white p-4 rounded">
                <div class="text-sm">车速</div>
                <div class="text-3xl">{{ latestData?.speed || 0 }} <span class="text-lg">km/h</span></div>
              </div>
              <div class="bg-warning text-white p-4 rounded">
                <div class="text-sm">转速</div>
                <div class="text-3xl">{{ latestData?.rpm || 0 }} <span class="text-lg">RPM</span></div>
              </div>
              <div class="bg-success text-white p-4 rounded">
                <div class="text-sm">电量</div>
                <div class="text-3xl">{{ latestData?.batteryLevel || 0 }} <span class="text-lg">%</span></div>
              </div>
              <div class="bg-danger text-white p-4 rounded">
                <div class="text-sm">水温</div>
                <div class="text-3xl">{{ latestData?.waterTemperature || 0 }} <span class="text-lg">°C</span></div>
              </div>
              <div class="bg-primary text-white p-4 rounded col-span-2">
                <div class="text-sm">油量</div>
                <div class="text-3xl">{{ latestData?.fuelLevel || 0 }} <span class="text-lg">%</span></div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="col-md-6">
        <div class="card">
          <div class="card-header">
            <h3>故障码</h3>
          </div>
          <div class="card-body">
            <div v-if="faultCodes.length === 0" class="text-center text-muted">
              暂无故障码
            </div>
            <ul class="list-group">
              <li v-for="fault in faultCodes" :key="fault.id" 
                  class="list-group-item d-flex justify-content-between align-items-center">
                <div>
                  <span class="badge bg-warning">{{ fault.code }}</span>
                  {{ fault.description }}
                </div>
                <button v-if="fault.status === 'ACTIVE'" 
                        class="btn btn-sm btn-success" 
                        @click="resolveFault(fault.id)">
                  解决
                </button>
              </li>
            </ul>
          </div>
        </div>

        <div class="card mt-4">
          <div class="card-header">
            <h3>报警记录</h3>
          </div>
          <div class="card-body">
            <div v-if="alarms.length === 0" class="text-center text-muted">
              暂无报警记录
            </div>
            <ul class="list-group">
              <li v-for="alarm in alarms" :key="alarm.id" 
                  class="list-group-item">
                <div class="d-flex justify-content-between">
                  <span :class="getAlarmClass(alarm.level)" class="badge">{{ alarm.type }}</span>
                  <small class="text-muted">{{ formatTime(alarm.createdAt) }}</small>
                </div>
                <p>{{ alarm.message }}</p>
                <button v-if="alarm.status === 'ACTIVE'" 
                        class="btn btn-sm btn-success" 
                        @click="resolveAlarm(alarm.id)">
                  确认
                </button>
              </li>
            </ul>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { 
  getVehicle, 
  getLatestData, 
  getFaultCodes, 
  getVehicleAlarms,
  resolveFaultCode,
  resolveAlarm as apiResolveAlarm
} from '../api/vehicle'

const route = useRoute()
const router = useRouter()

const vehicleId = ref(0)
const vehicle = ref(null)
const latestData = ref({})
const faultCodes = ref([])
const alarms = ref([])

let updateInterval = null

watch(() => route.params.id, (newId) => {
  if (newId) {
    vehicleId.value = parseInt(newId)
    loadVehicle()
  }
})

const loadVehicle = async () => {
  try {
    const res = await getVehicle(vehicleId.value)
    vehicle.value = res.data
  } catch (e) {
    console.error('加载车辆信息失败', e)
  }
}

const loadLatestData = async () => {
  try {
    const res = await getLatestData(vehicleId.value)
    latestData.value = res.data
  } catch (e) {
    console.error('加载最新数据失败', e)
  }
}

const loadFaultCodes = async () => {
  try {
    const res = await getFaultCodes(vehicleId.value)
    faultCodes.value = res.data
  } catch (e) {
    console.error('加载故障码失败', e)
  }
}

const loadAlarms = async () => {
  try {
    const res = await getVehicleAlarms(vehicleId.value)
    alarms.value = res.data
  } catch (e) {
    console.error('加载报警失败', e)
  }
}

const resolveFault = async (id) => {
  try {
    await resolveFaultCode(id)
    loadFaultCodes()
  } catch (e) {
    console.error('解决故障失败', e)
  }
}

const resolveAlarm = async (id) => {
  try {
    await apiResolveAlarm(id)
    loadAlarms()
  } catch (e) {
    console.error('确认报警失败', e)
  }
}

const goBack = () => {
  router.push('/vehicles')
}

const goToHistory = () => {
  router.push(`/history/${vehicleId.value}`)
}

const getStatusClass = (status) => {
  return status === 'ACTIVE' ? 'bg-success' : 'bg-secondary'
}

const getAlarmClass = (level) => {
  const classes = {
    'CRITICAL': 'bg-danger',
    'WARNING': 'bg-warning',
    'INFO': 'bg-info'
  }
  return classes[level] || 'bg-secondary'
}

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  return date.toLocaleString('zh-CN')
}

onMounted(() => {
  vehicleId.value = parseInt(route.params.id)
  loadVehicle()
  loadLatestData()
  loadFaultCodes()
  loadAlarms()
  
  updateInterval = setInterval(() => {
    loadLatestData()
  }, 2000)
})

onUnmounted(() => {
  if (updateInterval) {
    clearInterval(updateInterval)
  }
})
</script>
