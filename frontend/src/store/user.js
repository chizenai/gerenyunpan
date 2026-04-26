import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login, register, getCurrentUser } from '@/api/auth'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || 'null'))

  const isLoggedIn = computed(() => !!token.value)
  const username = computed(() => userInfo.value?.username || '')

  async function handleLogin(loginData) {
    try {
      const response = await login(loginData)
      token.value = response.data.token
      userInfo.value = response.data.user
      localStorage.setItem('token', response.data.token)
      localStorage.setItem('userInfo', JSON.stringify(response.data.user))
      return response
    } catch (error) {
      throw error
    }
  }

  async function handleRegister(registerData) {
    try {
      const response = await register(registerData)
      token.value = response.data.token
      userInfo.value = response.data.user
      localStorage.setItem('token', response.data.token)
      localStorage.setItem('userInfo', JSON.stringify(response.data.user))
      return response
    } catch (error) {
      throw error
    }
  }

  async function fetchCurrentUser() {
    try {
      const response = await getCurrentUser()
      userInfo.value = response.data
      localStorage.setItem('userInfo', JSON.stringify(response.data))
      return response
    } catch (error) {
      throw error
    }
  }

  function logout() {
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
  }

  return {
    token,
    userInfo,
    isLoggedIn,
    username,
    handleLogin,
    handleRegister,
    fetchCurrentUser,
    logout
  }
})