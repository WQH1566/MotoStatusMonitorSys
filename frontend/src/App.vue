<template>
  <div class="app-container">
    <!-- 导航栏 - 只在非登录/注册页面显示 -->
    <nav v-if="!isAuthPage" class="custom-navbar">
      <div class="navbar-inner">
        <!-- 品牌Logo -->
        <div class="navbar-brand">
          <span class="logo-icon">🏍️</span>
          <span class="brand-text">春风动力</span>
        </div>
        
        <!-- 导航菜单 -->
        <ul class="navbar-menu">
          <li class="menu-item">
            <router-link class="menu-link" :class="{ active: $route.path === '/' }" to="/">
              <span class="menu-icon">📊</span>
              <span>仪表盘</span>
            </router-link>
          </li>
          <li class="menu-item">
            <router-link class="menu-link" :class="{ active: $route.path === '/vehicles' }" to="/vehicles">
              <span class="menu-icon">🚲</span>
              <span>车辆管理</span>
            </router-link>
          </li>
          <li class="menu-item">
            <router-link class="menu-link" :class="{ active: $route.path === '/history' || $route.path.startsWith('/history/') }" to="/history/1">
              <span class="menu-icon">📜</span>
              <span>历史记录</span>
            </router-link>
          </li>
          <li class="menu-item">
            <router-link class="menu-link" :class="{ active: $route.path === '/alarms' }" to="/alarms">
              <span class="menu-icon">⚠️</span>
              <span>报警中心</span>
            </router-link>
          </li>
        </ul>
        
        <!-- 用户信息 -->
        <div class="navbar-right">
          <span class="user-name">{{ username }}</span>
          <button class="logout-button" @click="logout">登出</button>
        </div>
      </div>
    </nav>
    
    <!-- 主内容区 -->
    <main class="page-content">
      <router-view />
    </main>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'

const router = useRouter()
const route = useRoute()
const username = ref(localStorage.getItem('username') || '用户')

// 判断是否为登录/注册页面
const isAuthPage = computed(() => {
  return ['/login', '/register'].includes(route.path)
})

const logout = () => {
  localStorage.removeItem('token')
  localStorage.removeItem('username')
  localStorage.removeItem('email')
  username.value = '用户'
  router.push('/login')
}
</script>

<style scoped>
.app-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 50%, #e2e8f0 100%);
}

/* 导航栏 */
.custom-navbar {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 1000;
  background: linear-gradient(180deg, rgba(255, 255, 255, 0.98), rgba(255, 255, 255, 0.95));
  backdrop-filter: blur(20px);
  border-bottom: 1px solid rgba(0, 0, 0, 0.06);
  box-shadow: 0 4px 24px rgba(0, 0, 0, 0.04);
}

.navbar-inner {
  max-width: 1920px;
  margin: 0 auto;
  height: 70px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 32px;
}

.navbar-brand {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-shrink: 0;
}

.logo-icon {
  font-size: 30px;
}

.brand-text {
  font-size: 22px;
  font-weight: 700;
  background: linear-gradient(135deg, #1e293b 0%, #334155 50%, #475569 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  letter-spacing: 2px;
}

.navbar-menu {
  display: flex;
  list-style: none;
  margin: 0;
  padding: 0;
  gap: 8px;
}

.menu-item {
  margin: 0;
  padding: 0;
}

.menu-link {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 22px;
  border-radius: 12px;
  color: #64748b;
  text-decoration: none;
  font-size: 14px;
  font-weight: 500;
  transition: all 0.3s ease;
  position: relative;
}

.menu-link:hover {
  background: linear-gradient(135deg, rgba(59, 130, 246, 0.08), rgba(59, 130, 246, 0.04));
  color: #3b82f6;
  transform: translateY(-1px);
}

.menu-link.active {
  background: linear-gradient(135deg, rgba(59, 130, 246, 0.15), rgba(59, 130, 246, 0.08));
  color: #2563eb;
  box-shadow: 0 4px 16px rgba(59, 130, 246, 0.15);
}

.menu-icon {
  font-size: 16px;
}

.navbar-right {
  display: flex;
  align-items: center;
  gap: 20px;
  flex-shrink: 0;
}

.user-name {
  font-size: 14px;
  font-weight: 600;
  color: #475569;
}

.logout-button {
  padding: 11px 26px;
  background: linear-gradient(135deg, rgba(239, 68, 68, 0.1), rgba(239, 68, 68, 0.05));
  border: 1px solid rgba(239, 68, 68, 0.2);
  border-radius: 12px;
  color: #dc2626;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
}

.logout-button:hover {
  background: linear-gradient(135deg, rgba(239, 68, 68, 0.15), rgba(239, 68, 68, 0.1));
  border-color: rgba(239, 68, 68, 0.3);
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(239, 68, 68, 0.15);
}

/* 主内容区 */
.page-content {
  flex: 1;
  padding: 24px;
  padding-top: 94px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .navbar-inner {
    padding: 0 16px;
    height: 60px;
  }
  
  .brand-text {
    font-size: 18px;
  }
  
  .logo-icon {
    font-size: 24px;
  }
  
  .menu-link span:not(.menu-icon) {
    display: none;
  }
  
  .menu-link {
    padding: 8px 12px;
  }
  
  .menu-icon {
    font-size: 16px;
  }
  
  .user-name {
    display: none;
  }
  
  .logout-button {
    padding: 8px 16px;
    font-size: 12px;
  }
  
  .page-content {
    padding-top: 84px;
  }
}

@media (max-width: 480px) {
  .navbar-menu {
    gap: 4px;
  }
  
  .menu-link {
    padding: 6px 10px;
  }
  
  .logout-button {
    padding: 6px 12px;
  }
}
</style>

<style>
/* 全局样式 - 覆盖 Bootstrap 深色主题 */
.vehicle-detail {
  padding: 24px;
  max-width: 1400px;
  margin: 0 auto;
}

.vehicle-detail h2 {
  color: #1e293b;
  font-weight: 700;
}

.vehicle-detail .card {
  background: linear-gradient(145deg, rgba(255, 255, 255, 0.95), rgba(248, 250, 252, 0.95));
  border-radius: 20px;
  border: 1px solid rgba(0, 0, 0, 0.04);
  box-shadow: 0 4px 24px rgba(0, 0, 0, 0.04);
  margin-bottom: 24px;
}

.vehicle-detail .card-header {
  background: linear-gradient(180deg, rgba(255, 255, 255, 0.8), rgba(248, 250, 252, 0.6));
  border-bottom: 1px solid rgba(0, 0, 0, 0.05);
  padding: 18px 24px;
}

.vehicle-detail .card-header h3 {
  color: #1e293b;
  font-weight: 600;
  margin: 0;
}

.vehicle-detail .card-body {
  padding: 24px;
}

.vehicle-detail .card-body p {
  color: #334155;
  margin-bottom: 12px;
}

.vehicle-detail .card-body p strong {
  color: #475569;
}

.vehicle-detail .btn {
  padding: 12px 24px;
  border-radius: 12px;
  font-weight: 600;
  transition: all 0.35s ease;
  border: none;
}

.vehicle-detail .btn-primary {
  background: linear-gradient(135deg, rgba(59, 130, 246, 0.15), rgba(59, 130, 246, 0.08));
  color: #2563eb;
  border: 1px solid rgba(59, 130, 246, 0.25);
}

.vehicle-detail .btn-primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 18px rgba(59, 130, 246, 0.18);
}

.vehicle-detail .btn-secondary {
  background: linear-gradient(135deg, rgba(148, 163, 184, 0.15), rgba(148, 163, 184, 0.08));
  color: #475569;
  border: 1px solid rgba(148, 163, 184, 0.25);
}

.vehicle-detail .btn-secondary:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 18px rgba(148, 163, 184, 0.18);
}

.vehicle-detail .btn-success {
  background: linear-gradient(135deg, rgba(16, 185, 129, 0.15), rgba(16, 185, 129, 0.08));
  color: #059669;
  border: 1px solid rgba(16, 185, 129, 0.25);
}

.vehicle-detail .btn-success:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 18px rgba(16, 185, 129, 0.18);
}

.vehicle-detail .badge {
  padding: 6px 14px;
  border-radius: 14px;
  font-weight: 600;
}

.vehicle-detail .badge.bg-success {
  background: linear-gradient(135deg, rgba(16, 185, 129, 0.15), rgba(16, 185, 129, 0.08)) !important;
  color: #059669 !important;
}

.vehicle-detail .badge.bg-secondary {
  background: linear-gradient(135deg, rgba(148, 163, 184, 0.15), rgba(148, 163, 184, 0.08)) !important;
  color: #475569 !important;
}

.vehicle-detail .badge.bg-warning {
  background: linear-gradient(135deg, rgba(245, 158, 11, 0.15), rgba(245, 158, 11, 0.08)) !important;
  color: #d97706 !important;
}

.vehicle-detail .badge.bg-danger {
  background: linear-gradient(135deg, rgba(239, 68, 68, 0.15), rgba(239, 68, 68, 0.08)) !important;
  color: #dc2626 !important;
}

.vehicle-detail .badge.bg-info {
  background: linear-gradient(135deg, rgba(59, 130, 246, 0.15), rgba(59, 130, 246, 0.08)) !important;
  color: #2563eb !important;
}

.vehicle-detail .list-group {
  border-radius: 16px;
  overflow: hidden;
}

.vehicle-detail .list-group-item {
  background: linear-gradient(145deg, rgba(255, 255, 255, 0.9), rgba(248, 250, 252, 0.9));
  border: 1px solid rgba(0, 0, 0, 0.04);
  color: #334155;
  padding: 16px 20px;
}

.vehicle-detail .list-group-item:hover {
  background: rgba(59, 130, 246, 0.04);
}

.vehicle-detail .text-muted {
  color: #94a3b8 !important;
}

.vehicle-detail .text-center {
  padding: 20px;
}

/* 实时数据卡片样式 */
.vehicle-detail .bg-info {
  background: linear-gradient(135deg, rgba(59, 130, 246, 0.15), rgba(59, 130, 246, 0.08)) !important;
  color: #2563eb !important;
}

.vehicle-detail .bg-warning {
  background: linear-gradient(135deg, rgba(245, 158, 11, 0.15), rgba(245, 158, 11, 0.08)) !important;
  color: #d97706 !important;
}

.vehicle-detail .bg-success {
  background: linear-gradient(135deg, rgba(16, 185, 129, 0.15), rgba(16, 185, 129, 0.08)) !important;
  color: #059669 !important;
}

.vehicle-detail .bg-danger {
  background: linear-gradient(135deg, rgba(239, 68, 68, 0.15), rgba(239, 68, 68, 0.08)) !important;
  color: #dc2626 !important;
}

.vehicle-detail .bg-primary {
  background: linear-gradient(135deg, rgba(99, 102, 241, 0.15), rgba(99, 102, 241, 0.08)) !important;
  color: #4f46e5 !important;
}

.vehicle-detail .rounded {
  border-radius: 16px !important;
}

.vehicle-detail .p-4 {
  padding: 20px !important;
}

.vehicle-detail .text-sm {
  font-size: 13px;
  opacity: 0.8;
}

.vehicle-detail .text-3xl {
  font-size: 28px;
  font-weight: 700;
}

.vehicle-detail .text-lg {
  font-size: 16px;
  opacity: 0.7;
}
</style>
