import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login, getUserInfo as apiGetUserInfo } from '@/api/auth'
import { ElMessage } from 'element-plus'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(null)
  
  const isLoggedIn = computed(() => !!token.value)
  
  async function loginAction(loginData) {
    try {
      const res = await login(loginData)
      if (res.code === 200) {
        token.value = res.data.token
        userInfo.value = res.data
        localStorage.setItem('token', res.data.token)
        ElMessage.success('登录成功')
        return true
      } else {
        ElMessage.error(res.message || '登录失败')
        return false
      }
    } catch (error) {
      ElMessage.error('登录失败：' + error.message)
      return false
    }
  }
  
  async function getUserInfo() {
    try {
      const res = await apiGetUserInfo()
      if (res.code === 200) {
        userInfo.value = res.data
        return true
      }
    } catch (error) {
      console.error('获取用户信息失败', error)
    }
    return false
  }
  
  function logout() {
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('token')
    ElMessage.success('已退出登录')
  }
  
  return {
    token,
    userInfo,
    isLoggedIn,
    loginAction,
    getUserInfo,
    logout
  }
})
