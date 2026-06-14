<template>
  <div class="register-container">
    <div class="register-wrapper">
      <div class="register-card">
        <div class="register-header">
          <div class="brand-logo">
            <span class="logo-icon">🏍️</span>
            <span class="brand-name">春风动力</span>
          </div>
          <p class="register-subtitle">摩托车智能监控系统</p>
        </div>
        
        <div class="register-body">
          <form @submit.prevent="register" class="register-form">
            <div class="form-group">
              <label class="form-label">用户名</label>
              <div class="input-wrapper">
                <span class="input-icon">👤</span>
                <input 
                  v-model="username" 
                  type="text" 
                  class="form-input" 
                  placeholder="请输入用户名"
                  required
                  autofocus
                >
              </div>
            </div>
            
            <div class="form-group">
              <label class="form-label">邮箱</label>
              <div class="input-wrapper">
                <span class="input-icon">📧</span>
                <input 
                  v-model="email" 
                  type="email" 
                  class="form-input" 
                  placeholder="请输入邮箱"
                  required
                >
              </div>
            </div>
            
            <div class="form-group">
              <label class="form-label">密码</label>
              <div class="input-wrapper">
                <span class="input-icon">🔐</span>
                <input 
                  v-model="password" 
                  type="password" 
                  class="form-input" 
                  placeholder="请输入密码"
                  required
                >
              </div>
            </div>
            
            <div class="form-group">
              <label class="form-label">确认密码</label>
              <div class="input-wrapper">
                <span class="input-icon">🔑</span>
                <input 
                  v-model="confirmPassword" 
                  type="password" 
                  class="form-input" 
                  placeholder="请确认密码"
                  required
                >
              </div>
            </div>
            
            <button type="submit" class="register-btn" :disabled="isLoading">
              <span v-if="isLoading" class="loading-spinner">⏳</span>
              {{ isLoading ? '注册中...' : '注 册' }}
            </button>
          </form>
          
          <div v-if="error" class="error-message">
            <span class="error-icon">❌</span>
            {{ error }}
          </div>
          
          <div v-if="success" class="success-message">
            <span class="success-icon">✅</span>
            {{ success }}
          </div>
          
          <div class="login-link">
            <span>已有账号？</span>
            <router-link to="/login">立即登录</router-link>
          </div>
        </div>
      </div>
      
      <div class="register-decoration">
        <div class="decoration-circle circle-1"></div>
        <div class="decoration-circle circle-2"></div>
        <div class="decoration-circle circle-3"></div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import axios from '../api/axios'

const router = useRouter()
const username = ref('')
const email = ref('')
const password = ref('')
const confirmPassword = ref('')
const error = ref('')
const success = ref('')
const isLoading = ref(false)

const register = async () => {
  error.value = ''
  success.value = ''
  
  if (!username.value || !email.value || !password.value) {
    error.value = '请填写所有必填字段'
    return
  }
  
  if (password.value !== confirmPassword.value) {
    error.value = '两次输入的密码不一致'
    return
  }
  
  isLoading.value = true
  
  try {
    const response = await axios.post('/auth/register', {
      username: username.value,
      email: email.value,
      password: password.value
    })
    
    success.value = response.data.message || '注册成功，即将跳转登录...'
    setTimeout(() => {
      router.push('/login')
    }, 2000)
  } catch (e) {
    error.value = e.response?.data?.message || '注册失败，请重试'
  } finally {
    isLoading.value = false
  }
}
</script>

<style scoped>
.register-container {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 50%, #e2e8f0 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 9999;
  overflow: hidden;
}

.register-wrapper {
  position: relative;
  width: 100%;
  max-width: 440px;
  padding: 24px;
}

.register-card {
  background: linear-gradient(145deg, rgba(255, 255, 255, 0.98), rgba(255, 255, 255, 0.95));
  border-radius: 28px;
  padding: 48px;
  box-shadow: 0 12px 48px rgba(0, 0, 0, 0.08);
  border: 1px solid rgba(255, 255, 255, 0.8);
  backdrop-filter: blur(20px);
  position: relative;
  z-index: 10;
}

.register-header {
  text-align: center;
  margin-bottom: 32px;
}

.brand-logo {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  margin-bottom: 8px;
}

.logo-icon {
  font-size: 36px;
}

.brand-name {
  font-size: 30px;
  font-weight: 700;
  background: linear-gradient(135deg, #1e293b, #334155);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.register-subtitle {
  font-size: 15px;
  color: #94a3b8;
  margin: 0;
}

.register-body {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.register-form {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.form-label {
  font-size: 14px;
  font-weight: 500;
  color: #475569;
}

.input-wrapper {
  position: relative;
}

.input-icon {
  position: absolute;
  left: 16px;
  top: 50%;
  transform: translateY(-50%);
  font-size: 16px;
  color: #94a3b8;
}

.form-input {
  width: 100%;
  padding: 15px 15px 15px 46px;
  border: 1px solid rgba(0, 0, 0, 0.08);
  border-radius: 14px;
  background: linear-gradient(145deg, rgba(255, 255, 255, 0.8), rgba(248, 250, 252, 0.8));
  color: #1e293b;
  font-size: 15px;
  transition: all 0.3s;
}

.form-input:focus {
  outline: none;
  border-color: #3b82f6;
  box-shadow: 0 0 20px rgba(59, 130, 246, 0.15);
}

.form-input::placeholder {
  color: #94a3b8;
}

.register-btn {
  width: 100%;
  padding: 15px;
  background: linear-gradient(135deg, #3b82f6, #2563eb);
  border: none;
  border-radius: 14px;
  color: #fff;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
  box-shadow: 0 4px 16px rgba(59, 130, 246, 0.3);
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.register-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 6px 22px rgba(59, 130, 246, 0.4);
}

.register-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.loading-spinner {
  animation: spin 1s linear infinite;
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.error-message {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 14px 18px;
  background: linear-gradient(135deg, rgba(239, 68, 68, 0.1), rgba(239, 68, 68, 0.05));
  border-radius: 12px;
  color: #dc2626;
  font-size: 14px;
}

.error-icon {
  font-size: 16px;
}

.success-message {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 14px 18px;
  background: linear-gradient(135deg, rgba(16, 185, 129, 0.1), rgba(16, 185, 129, 0.05));
  border-radius: 12px;
  color: #059669;
  font-size: 14px;
}

.success-icon {
  font-size: 16px;
}

.login-link {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  font-size: 14px;
  color: #64748b;
}

.login-link a {
  color: #3b82f6;
  text-decoration: none;
  font-weight: 500;
}

.login-link a:hover {
  text-decoration: underline;
}

.register-decoration {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  overflow: hidden;
}

.decoration-circle {
  position: absolute;
  border-radius: 50%;
  opacity: 0.1;
}

.circle-1 {
  width: 300px;
  height: 300px;
  background: linear-gradient(135deg, #ff4757, #ff6b81);
  top: -150px;
  right: -100px;
}

.circle-2 {
  width: 200px;
  height: 200px;
  background: linear-gradient(135deg, #667eea, #764ba2);
  bottom: -100px;
  left: -50px;
}

.circle-3 {
  width: 150px;
  height: 150px;
  background: linear-gradient(135deg, #2ed573, #7bed9f);
  top: 50%;
  right: 20%;
  transform: translateY(-50%);
}

/* 响应式设计 */
@media (max-width: 480px) {
  .register-card {
    padding: 24px;
  }
  
  .brand-name {
    font-size: 24px;
  }
}
</style>
