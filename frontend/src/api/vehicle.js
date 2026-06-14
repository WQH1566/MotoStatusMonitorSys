import axios from './axios'

export const getVehicles = () => axios.get('/vehicles')
export const getVehicle = (id) => axios.get(`/vehicles/${id}`)
export const createVehicle = (data) => axios.post('/vehicles', data)
export const updateVehicle = (id, data) => axios.put(`/vehicles/${id}`, data)
export const deleteVehicle = (id) => axios.delete(`/vehicles/${id}`)

export const getLatestData = (vehicleId) => axios.get(`/vehicle-data/${vehicleId}/latest`)
export const getHistoryData = (vehicleId, startTime, endTime) => 
  axios.get(`/vehicle-data/${vehicleId}/history`, {
    params: { startTime, endTime }
  })
export const getAllHistoryData = (vehicleId) => 
  axios.get(`/vehicle-data/${vehicleId}/history/all`)

export const getAlarms = () => axios.get('/alarms')
export const getVehicleAlarms = (vehicleId) => axios.get(`/alarms/vehicle/${vehicleId}`)
export const resolveAlarm = (alarmId) => axios.put(`/alarms/${alarmId}/resolve`)

export const getFaultCodes = (vehicleId) => axios.get(`/fault-codes/vehicle/${vehicleId}`)
export const getActiveFaultCodes = (vehicleId) => axios.get(`/fault-codes/vehicle/${vehicleId}/active`)
export const getAllActiveFaultCodes = () => axios.get('/fault-codes/active')
export const createFaultCode = (data) => axios.post('/fault-codes', data)
export const resolveFaultCode = (faultCodeId) => axios.put(`/fault-codes/${faultCodeId}/resolve`)
