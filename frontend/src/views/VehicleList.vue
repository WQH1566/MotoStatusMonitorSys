<template>
  <div class="vehicle-page">
    <div class="page-header">
      <h1>车辆管理</h1>
      <button class="btn-primary" @click="openAddModal">
        <span>+</span> 添加车辆
      </button>
    </div>

    <div v-if="loading" class="loading">加载中...</div>
    
    <div v-else-if="vehicles.length === 0" class="empty">
      <p>暂无车辆数据</p>
      <button class="btn-primary" @click="openAddModal">添加第一辆车</button>
    </div>

    <div v-else class="vehicle-grid">
      <div class="vehicle-card" v-for="vehicle in vehicles" :key="vehicle.id">
        <div class="card-image">
          <img :src="vehicle.imageUrl || defaultImage" @error="handleImageError" />
          <div class="status-tag" :class="vehicle.status">
            {{ vehicle.status === 'ACTIVE' ? '在线' : '离线' }}
          </div>
        </div>
        <div class="card-info">
          <h3>{{ vehicle.brand }} {{ vehicle.model }}</h3>
          <p class="plate">{{ vehicle.plateNumber }}</p>
          <p class="owner">车主: {{ vehicle.ownerName }}</p>
          <div class="card-actions">
            <button class="btn-icon" @click="viewDetail(vehicle.id)" title="查看">👁️</button>
            <button class="btn-icon" @click="editVehicle(vehicle)" title="编辑">✏️</button>
            <button class="btn-icon danger" @click="deleteVehicle(vehicle.id)" title="删除">🗑️</button>
          </div>
        </div>
      </div>
    </div>

    <Teleport to="body">
      <div v-show="showModal" id="vehicle-modal-overlay" style="position: fixed; top: 0; left: 0; width: 100%; height: 100%; background: rgba(0,0,0,0.8); z-index: 9999; display: flex; align-items: center; justify-content: center; padding: 20px;">
        <div id="vehicle-modal" style="background: #1e1e2e; border-radius: 16px; width: 100%; max-width: 600px; max-height: 90vh; overflow-y: auto; border: 1px solid rgba(255,255,255,0.1);">
          <div style="display: flex; justify-content: space-between; align-items: center; padding: 20px 24px; border-bottom: 1px solid rgba(255,255,255,0.1);">
            <h2 style="color: #fff; margin: 0; font-size: 20px;">{{ isEdit ? '编辑车辆' : '添加车辆' }}</h2>
            <button @click="closeModal" style="width: 32px; height: 32px; border: none; border-radius: 50%; background: rgba(255,255,255,0.1); color: #fff; cursor: pointer; font-size: 16px;">✕</button>
          </div>
          <form @submit.prevent="saveVehicle" style="padding: 24px;">
            <div style="margin-bottom: 16px;">
              <label style="display: block; color: rgba(255,255,255,0.8); font-size: 14px; margin-bottom: 6px;">VIN码 *</label>
              <input v-model="form.vin" type="text" required placeholder="请输入VIN码" style="width: 100%; padding: 10px 12px; border: 1px solid rgba(255,255,255,0.2); border-radius: 8px; background: rgba(255,255,255,0.05); color: #fff; font-size: 14px; box-sizing: border-box;" />
            </div>
            
            <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 16px; margin-bottom: 16px;">
              <div>
                <label style="display: block; color: rgba(255,255,255,0.8); font-size: 14px; margin-bottom: 6px;">车牌号</label>
                <input v-model="form.plateNumber" type="text" placeholder="如: 京A12345" style="width: 100%; padding: 10px 12px; border: 1px solid rgba(255,255,255,0.2); border-radius: 8px; background: rgba(255,255,255,0.05); color: #fff; font-size: 14px; box-sizing: border-box;" />
              </div>
              <div>
                <label style="display: block; color: rgba(255,255,255,0.8); font-size: 14px; margin-bottom: 6px;">品牌</label>
                <select v-model="form.brand" style="width: 100%; padding: 10px 12px; border: 1px solid rgba(255,255,255,0.2); border-radius: 8px; background: rgba(255,255,255,0.05); color: #fff; font-size: 14px; box-sizing: border-box;">
                  <option value="">选择品牌</option>
                  <option value="春风动力">春风动力</option>
                  <option value="Honda">Honda</option>
                  <option value="Yamaha">Yamaha</option>
                  <option value="Kawasaki">Kawasaki</option>
                  <option value="BMW">BMW</option>
                  <option value="其他">其他</option>
                </select>
              </div>
            </div>

            <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 16px; margin-bottom: 16px;">
              <div>
                <label style="display: block; color: rgba(255,255,255,0.8); font-size: 14px; margin-bottom: 6px;">型号</label>
                <input v-model="form.model" type="text" placeholder="如: 450SR" style="width: 100%; padding: 10px 12px; border: 1px solid rgba(255,255,255,0.2); border-radius: 8px; background: rgba(255,255,255,0.05); color: #fff; font-size: 14px; box-sizing: border-box;" />
              </div>
              <div>
                <label style="display: block; color: rgba(255,255,255,0.8); font-size: 14px; margin-bottom: 6px;">状态</label>
                <select v-model="form.status" style="width: 100%; padding: 10px 12px; border: 1px solid rgba(255,255,255,0.2); border-radius: 8px; background: rgba(255,255,255,0.05); color: #fff; font-size: 14px; box-sizing: border-box;">
                  <option value="ACTIVE">在线</option>
                  <option value="INACTIVE">离线</option>
                </select>
              </div>
            </div>

            <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 16px; margin-bottom: 16px;">
              <div>
                <label style="display: block; color: rgba(255,255,255,0.8); font-size: 14px; margin-bottom: 6px;">车主姓名</label>
                <input v-model="form.ownerName" type="text" placeholder="车主姓名" style="width: 100%; padding: 10px 12px; border: 1px solid rgba(255,255,255,0.2); border-radius: 8px; background: rgba(255,255,255,0.05); color: #fff; font-size: 14px; box-sizing: border-box;" />
              </div>
              <div>
                <label style="display: block; color: rgba(255,255,255,0.8); font-size: 14px; margin-bottom: 6px;">联系电话</label>
                <input v-model="form.ownerPhone" type="tel" placeholder="联系电话" style="width: 100%; padding: 10px 12px; border: 1px solid rgba(255,255,255,0.2); border-radius: 8px; background: rgba(255,255,255,0.05); color: #fff; font-size: 14px; box-sizing: border-box;" />
              </div>
            </div>

            <div style="margin-bottom: 16px;">
              <label style="display: block; color: rgba(255,255,255,0.8); font-size: 14px; margin-bottom: 6px;">车辆图片</label>
              <div style="display: flex; flex-direction: column; gap: 12px;">
                <div v-if="imagePreview" style="position: relative; width: 100%; height: 200px; border-radius: 8px; overflow: hidden;">
                  <img :src="imagePreview" style="width: 100%; height: 100%; object-fit: cover;" />
                  <button type="button" @click="removeImage" style="position: absolute; top: 8px; right: 8px; width: 28px; height: 28px; border: none; border-radius: 50%; background: rgba(255,71,87,0.9); color: #fff; cursor: pointer; font-size: 14px;">✕</button>
                </div>
                <div style="display: flex; flex-direction: column; gap: 8px;">
                  <input ref="fileInput" type="file" accept="image/*" @change="handleImageSelect" hidden />
                  <button type="button" @click="$refs.fileInput.click()" style="padding: 10px 16px; background: linear-gradient(135deg, #667eea, #764ba2); border: none; border-radius: 8px; color: #fff; cursor: pointer; font-size: 14px;">📁 选择图片</button>
                  <input v-model="form.imageUrl" type="text" placeholder="或输入图片URL" style="width: 100%; padding: 10px 12px; border: 1px solid rgba(255,255,255,0.2); border-radius: 8px; background: rgba(255,255,255,0.05); color: #fff; font-size: 14px; box-sizing: border-box;" />
                </div>
              </div>
            </div>

            <div style="display: flex; justify-content: flex-end; gap: 12px; margin-top: 24px; padding-top: 16px; border-top: 1px solid rgba(255,255,255,0.1);">
              <button type="button" @click="closeModal" style="padding: 10px 20px; background: rgba(255,255,255,0.1); border: none; border-radius: 8px; color: #fff; cursor: pointer; font-size: 14px;">取消</button>
              <button type="submit" style="padding: 10px 20px; background: linear-gradient(135deg, #ff4757, #ff6b81); border: none; border-radius: 8px; color: #fff; cursor: pointer; font-size: 14px;">{{ isEdit ? '保存修改' : '添加' }}</button>
            </div>
          </form>
        </div>
      </div>
    </Teleport>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getVehicles, createVehicle, updateVehicle, deleteVehicle as deleteVehicleApi } from '../api/vehicle'

const router = useRouter()
const vehicles = ref([])
const loading = ref(false)
const showModal = ref(false)
const isEdit = ref(false)
const editingId = ref(null)
const fileInput = ref(null)
const imagePreview = ref('')
const defaultImage = 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iMjAwIiBoZWlnaHQ9IjIwMCIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj48cmVjdCB3aWR0aD0iMjAwIiBoZWlnaHQ9IjIwMCIgZmlsbD0iIzJlMmUzZSIvPjx0ZXh0IHg9IjUwJSIgeT0iNTAlIiBmb250LWZhbWlseT0iQXJpYWwiIGZvbnQtc2l6ZT0iMTYiIGZpbGw9IiM5OTkiIHRleHQtYW5jaG9yPSJtaWRkbGUiIGR5PSIuM2VtIj7op4blvZU8L3RleHQ+PC9zdmc+'

const form = ref({
  vin: '',
  plateNumber: '',
  brand: '',
  model: '',
  ownerName: '',
  ownerPhone: '',
  imageUrl: '',
  status: 'ACTIVE'
})

const loadVehicles = async () => {
  try {
    loading.value = true
    const res = await getVehicles()
    vehicles.value = res.data
  } catch (error) {
    console.error('加载失败:', error)
    alert('加载车辆列表失败')
  } finally {
    loading.value = false
  }
}

const openAddModal = () => {
  isEdit.value = false
  editingId.value = null
  imagePreview.value = ''
  form.value = {
    vin: '',
    plateNumber: '',
    brand: '',
    model: '',
    ownerName: '',
    ownerPhone: '',
    imageUrl: '',
    status: 'ACTIVE'
  }
  showModal.value = true
}

const editVehicle = (vehicle) => {
  isEdit.value = true
  editingId.value = vehicle.id
  imagePreview.value = vehicle.imageUrl || ''
  form.value = {
    vin: vehicle.vin,
    plateNumber: vehicle.plateNumber,
    brand: vehicle.brand,
    model: vehicle.model,
    ownerName: vehicle.ownerName,
    ownerPhone: vehicle.ownerPhone,
    imageUrl: vehicle.imageUrl || '',
    status: vehicle.status || 'ACTIVE'
  }
  showModal.value = true
}

const closeModal = () => {
  showModal.value = false
  isEdit.value = false
  editingId.value = null
  imagePreview.value = ''
}

const handleImageSelect = (event) => {
  const file = event.target.files[0]
  if (file) {
    if (file.size > 5 * 1024 * 1024) {
      alert('图片大小不能超过5MB')
      return
    }
    const reader = new FileReader()
    reader.onload = (e) => {
      imagePreview.value = e.target.result
      form.value.imageUrl = e.target.result
    }
    reader.readAsDataURL(file)
  }
}

const removeImage = () => {
  imagePreview.value = ''
  form.value.imageUrl = ''
  if (fileInput.value) {
    fileInput.value.value = ''
  }
}

const saveVehicle = async () => {
  try {
    if (!form.value.vin.trim()) {
      alert('请输入VIN码')
      return
    }

    const data = { ...form.value }
    
    if (isEdit.value) {
      await updateVehicle(editingId.value, data)
      alert('修改成功！')
    } else {
      await createVehicle(data)
      alert('添加成功！')
    }
    
    closeModal()
    await loadVehicles()
  } catch (error) {
    console.error('保存失败:', error)
    const msg = error.response?.data?.message || error.message || '保存失败'
    alert(`保存失败: ${msg}`)
  }
}

const deleteVehicle = async (id) => {
  if (!confirm('确定要删除这辆车吗？')) return
  
  try {
    await deleteVehicleApi(id)
    await loadVehicles()
    alert('删除成功！')
  } catch (error) {
    console.error('删除失败:', error)
    alert('删除失败')
  }
}

const viewDetail = (id) => {
  router.push(`/vehicle/${id}`)
}

const handleImageError = (e) => {
  e.target.src = defaultImage
}

onMounted(() => {
  loadVehicles()
})
</script>

<style scoped>
.vehicle-page {
  padding: 28px;
  max-width: 1400px;
  margin: 0 auto;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 36px;
}

.page-header h1 {
  font-size: 28px;
  color: #1e293b;
  margin: 0;
}

.btn-primary {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 13px 26px;
  background: linear-gradient(135deg, rgba(59, 130, 246, 0.15), rgba(59, 130, 246, 0.08));
  border: 1px solid rgba(59, 130, 246, 0.25);
  border-radius: 12px;
  color: #2563eb;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.35s ease;
}

.btn-primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 18px rgba(59, 130, 246, 0.18);
}

.loading, .empty {
  text-align: center;
  padding: 60px 20px;
  color: #64748b;
  font-size: 16px;
}

.empty button {
  margin-top: 20px;
}

.vehicle-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 28px;
}

.vehicle-card {
  background: linear-gradient(145deg, rgba(255, 255, 255, 0.95), rgba(248, 250, 252, 0.95));
  border-radius: 20px;
  overflow: hidden;
  transition: all 0.35s ease;
  border: 1px solid rgba(0, 0, 0, 0.04);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.04);
}

.vehicle-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.08);
}

.card-image {
  position: relative;
  height: 200px;
  overflow: hidden;
}

.card-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.status-tag {
  position: absolute;
  top: 14px;
  right: 14px;
  padding: 6px 14px;
  border-radius: 14px;
  font-size: 12px;
  font-weight: 600;
}

.status-tag.ACTIVE {
  background: linear-gradient(135deg, rgba(16, 185, 129, 0.9), rgba(16, 185, 129, 0.7));
  color: #fff;
}

.status-tag.INACTIVE {
  background: linear-gradient(135deg, rgba(148, 163, 184, 0.9), rgba(148, 163, 184, 0.7));
  color: #fff;
}

.card-info {
  padding: 20px;
}

.card-info h3 {
  font-size: 18px;
  color: #1e293b;
  margin: 0 0 10px 0;
}

.card-info .plate {
  color: #dc2626;
  font-weight: 600;
  margin: 6px 0;
}

.card-info .owner {
  color: #64748b;
  font-size: 14px;
  margin: 6px 0 16px 0;
}

.card-actions {
  display: flex;
  gap: 10px;
}

.btn-icon {
  width: 38px;
  height: 38px;
  border: none;
  border-radius: 10px;
  background: rgba(0, 0, 0, 0.04);
  cursor: pointer;
  font-size: 16px;
  transition: all 0.35s ease;
}

.btn-icon:hover {
  background: rgba(59, 130, 246, 0.1);
  transform: translateY(-2px);
}

.btn-icon.danger:hover {
  background: rgba(239, 68, 68, 0.15);
}

.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100% !important;
  height: 100% !important;
  background: rgba(0, 0, 0, 0.7) !important;
  display: flex !important;
  align-items: center;
  justify-content: center;
  z-index: 2000 !important;
  padding: 20px;
  opacity: 1 !important;
  visibility: visible !important;
}

.modal {
  background: linear-gradient(145deg, #1e1e2e, #252538);
  border-radius: 16px;
  width: 100%;
  max-width: 600px;
  max-height: 90vh;
  overflow-y: auto;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.modal-header h2 {
  color: #fff;
  margin: 0;
  font-size: 20px;
}

.close-btn {
  width: 32px;
  height: 32px;
  border: none;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.1);
  color: #fff;
  cursor: pointer;
  font-size: 16px;
}

.close-btn:hover {
  background: rgba(255, 71, 87, 0.3);
}

.modal-body {
  padding: 24px;
}

.form-group {
  margin-bottom: 16px;
}

.form-group label {
  display: block;
  color: rgba(255, 255, 255, 0.8);
  font-size: 14px;
  margin-bottom: 6px;
}

.form-group input,
.form-group select {
  width: 100%;
  padding: 10px 12px;
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.05);
  color: #fff;
  font-size: 14px;
  box-sizing: border-box;
  appearance: none;
}

.form-group select option {
  background: #1e1e2e;
  color: #fff;
}

.form-group select option:checked {
  background: #ff4757;
  color: #fff;
}

.form-group input:focus,
.form-group select:focus {
  outline: none;
  border-color: #ff4757;
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.image-upload {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.image-preview {
  position: relative;
  width: 100%;
  height: 200px;
  border-radius: 8px;
  overflow: hidden;
}

.image-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.remove-btn {
  position: absolute;
  top: 8px;
  right: 8px;
  width: 28px;
  height: 28px;
  border: none;
  border-radius: 50%;
  background: rgba(255, 71, 87, 0.9);
  color: #fff;
  cursor: pointer;
  font-size: 14px;
}

.upload-actions {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.btn-upload {
  padding: 10px 16px;
  background: linear-gradient(135deg, #667eea, #764ba2);
  border: none;
  border-radius: 8px;
  color: #fff;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s;
}

.btn-upload:hover {
  transform: translateY(-1px);
}

.url-input {
  padding: 10px 12px !important;
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 24px;
  padding-top: 16px;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
}

.btn-secondary {
  padding: 10px 20px;
  background: rgba(255, 255, 255, 0.1);
  border: none;
  border-radius: 8px;
  color: #fff;
  cursor: pointer;
  font-size: 14px;
}

.btn-secondary:hover {
  background: rgba(255, 255, 255, 0.15);
}

#vehicle-modal select option {
  background: #1e1e2e !important;
  color: #fff !important;
}

#vehicle-modal select option:checked {
  background: #ff4757 !important;
  color: #fff !important;
}

@media (max-width: 768px) {
  .form-row {
    grid-template-columns: 1fr;
  }
  
  .vehicle-grid {
    grid-template-columns: 1fr;
  }
}
</style>
