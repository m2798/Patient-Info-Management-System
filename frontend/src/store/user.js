import { defineStore } from 'pinia'
import { login as loginApi, logout as logoutApi, changePassword as changePasswordApi } from '../api/auth'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    userId: localStorage.getItem('userId') || '',
    realName: localStorage.getItem('realName') || '',
    role: localStorage.getItem('role') || ''
  }),
  getters: {
    isLoggedIn: (state) => !!state.token,
    isAdmin: (state) => state.role === 'ADMIN',
    isDoctor: (state) => state.role === 'DOCTOR',
    isReceptionist: (state) => state.role === 'RECEPTIONIST',
    isPharmacist: (state) => state.role === 'PHARMACIST',
    isFinance: (state) => state.role === 'FINANCE',
    isManager: (state) => state.role === 'MANAGER'
  },
  actions: {
    async login(username, password) {
      const res = await loginApi({ username, password })
      const { userId, realName, role, token } = res.data
      this.token = token
      this.userId = userId
      this.realName = realName
      this.role = role
      localStorage.setItem('token', token)
      localStorage.setItem('userId', userId)
      localStorage.setItem('realName', realName)
      localStorage.setItem('role', role)
    },
    async logout() {
      try { await logoutApi() } catch (e) { /* ignore */ }
      this.token = ''
      this.userId = ''
      this.realName = ''
      this.role = ''
      localStorage.clear()
    },
    async changePassword(oldPassword, newPassword) {
      await changePasswordApi({ oldPassword, newPassword })
    }
  }
})
