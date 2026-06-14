import { createRouter, createWebHistory } from 'vue-router'
import Dashboard from '../views/Dashboard.vue'
import VehicleList from '../views/VehicleList.vue'
import VehicleDetail from '../views/VehicleDetail.vue'
import HistoryRecords from '../views/HistoryRecords.vue'
import Alarms from '../views/Alarms.vue'
import Login from '../views/Login.vue'
import Register from '../views/Register.vue'

const routes = [
  { path: '/login', name: 'Login', component: Login },
  { path: '/register', name: 'Register', component: Register },
  { path: '/', name: 'Dashboard', component: Dashboard, meta: { requiresAuth: true } },
  { path: '/vehicles', name: 'VehicleList', component: VehicleList, meta: { requiresAuth: true } },
  { path: '/vehicle/:id', name: 'VehicleDetail', component: VehicleDetail, meta: { requiresAuth: true } },
  { path: '/history/:vehicleId', name: 'HistoryRecords', component: HistoryRecords, meta: { requiresAuth: true } },
  { path: '/alarms', name: 'Alarms', component: Alarms, meta: { requiresAuth: true } }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const isAuthenticated = localStorage.getItem('token') !== null
  
  if (to.meta.requiresAuth && !isAuthenticated) {
    next('/login')
  } else if ((to.path === '/login' || to.path === '/register') && isAuthenticated) {
    next('/')
  } else {
    next()
  }
})

export default router
