import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../store/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue')
  },
  {
    path: '/',
    component: () => import('../views/Layout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('../views/Dashboard.vue'),
        meta: { title: '工作台' }
      },
      {
        path: 'patients',
        name: 'Patients',
        component: () => import('../views/PatientList.vue'),
        meta: { title: '患者档案', roles: ['RECEPTIONIST', 'DOCTOR', 'ADMIN', 'NURSE'] }
      },
      {
        path: 'appointments',
        name: 'Appointments',
        component: () => import('../views/AppointmentList.vue'),
        meta: { title: '预约调度', roles: ['RECEPTIONIST', 'DOCTOR', 'NURSE', 'ADMIN'] }
      },
      {
        path: 'medical-records',
        name: 'MedicalRecords',
        component: () => import('../views/MedicalRecordList.vue'),
        meta: { title: '医疗记录', roles: ['DOCTOR', 'NURSE', 'ADMIN'] }
      },
      {
        path: 'prescriptions',
        name: 'Prescriptions',
        component: () => import('../views/PrescriptionList.vue'),
        meta: { title: '药物管理', roles: ['DOCTOR', 'PHARMACIST', 'NURSE', 'ADMIN'] }
      },
      {
        path: 'inventory',
        name: 'Inventory',
        component: () => import('../views/InventoryList.vue'),
        meta: { title: '库存管理', roles: ['PHARMACIST', 'ADMIN'] }
      },
      {
        path: 'bills',
        name: 'Bills',
        component: () => import('../views/BillList.vue'),
        meta: { title: '财务管理', roles: ['FINANCE', 'ADMIN'] }
      },
      {
        path: 'reports',
        name: 'Reports',
        component: () => import('../views/ReportPage.vue'),
        meta: { title: '统计报表', roles: ['ADMIN', 'MANAGER'] }
      },
      {
        path: 'users',
        name: 'Users',
        component: () => import('../views/UserList.vue'),
        meta: { title: '用户管理', roles: ['ADMIN'] }
      },
      {
        path: 'logs',
        name: 'Logs',
        component: () => import('../views/LogList.vue'),
        meta: { title: '操作日志', roles: ['ADMIN'] }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  if (to.path === '/login') {
    if (userStore.isLoggedIn) return next('/')
    return next()
  }
  if (!userStore.isLoggedIn) {
    return next('/login')
  }
  if (to.meta.roles && !to.meta.roles.includes(userStore.role)) {
    return next('/dashboard')
  }
  next()
})

export default router
