import axios from 'axios'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../store/user'

const request = axios.create({
  baseURL: '/api/v1',
  timeout: 15000
})

request.interceptors.request.use(config => {
  const userStore = useUserStore()
  if (userStore.token) {
    config.headers.Authorization = `Bearer ${userStore.token}`
  }
  return config
}, error => Promise.reject(error))

request.interceptors.response.use(response => {
  const res = response.data
  if (res.code !== 200) {
    ElMessage.error(res.message || '请求失败')
    if (res.code === 401) {
      const userStore = useUserStore()
      userStore.logout()
    }
    return Promise.reject(new Error(res.message))
  }
  return res
}, error => {
  ElMessage.error('网络异常，请稍后重试')
  return Promise.reject(error)
})

export default request
