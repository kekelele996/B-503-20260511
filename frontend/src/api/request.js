import axios from 'axios'
import { ElMessage } from 'element-plus'

// 创建axios实例
const request = axios.create({
  baseURL: '/api',
  timeout: 30000
})

// 请求拦截器
request.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`
    }
    return config
  },
  error => {
    console.error('请求错误:', error)
    return Promise.reject(error)
  }
)

// 响应拦截器
request.interceptors.response.use(
  response => {
    const res = response.data
    
    if (res.code !== 200) {
      if (res.code === 401) {
        const isLoginRequest = response.config.url.includes('/auth/login')
        
        if (!isLoginRequest) {
          localStorage.removeItem('token')
          localStorage.removeItem('user')
          ElMessage.warning('登录已过期，请重新登录')
          window.location.href = '/#/login'
        }
      } else if (res.code === 403) {
        ElMessage.error(res.message || '权限不足，无法执行此操作')
      } else {
        ElMessage.error(res.message || '请求失败')
      }
      
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    
    return res
  },
  error => {
    console.error('响应错误:', error)
    ElMessage.error(error.message || '网络错误，请稍后重试')
    return Promise.reject(error)
  }
)

export default request
