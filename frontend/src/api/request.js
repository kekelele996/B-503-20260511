import axios from 'axios'
import { ElMessage } from 'element-plus'

const request = axios.create({
  baseURL: '/api',
  timeout: 30000
})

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

const handleUnauthorized = () => {
  localStorage.removeItem('token')
  localStorage.removeItem('user')
  window.location.href = '/#/login'
}

request.interceptors.response.use(
  response => {
    const res = response.data
    
    if (res.code !== 200) {
      if (res.code === 401) {
        const isLoginRequest = response.config.url.includes('/auth/login')
        if (!isLoginRequest) {
          ElMessage.error(res.message || '登录已过期，请重新登录')
          handleUnauthorized()
        }
      } else if (res.code === 403) {
        ElMessage.error(res.message || '无权限执行此操作')
      } else {
        ElMessage.error(res.message || '请求失败')
      }
      
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    
    return res
  },
  error => {
    console.error('响应错误:', error)
    
    if (error.response) {
      const status = error.response.status
      const data = error.response.data
      
      if (status === 401) {
        ElMessage.error(data?.message || '登录已过期，请重新登录')
        handleUnauthorized()
      } else if (status === 403) {
        ElMessage.error(data?.message || '无权限执行此操作')
      } else if (status >= 500) {
        ElMessage.error('服务器错误，请稍后重试')
      } else {
        ElMessage.error(data?.message || error.message || '请求失败')
      }
    } else if (error.request) {
      ElMessage.error('网络错误，请检查网络连接')
    } else {
      ElMessage.error(error.message || '请求失败')
    }
    
    return Promise.reject(error)
  }
)

export default request
