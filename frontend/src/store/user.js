import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { authApi } from '@/api'
import { safeAvatar } from '@/utils/avatar'

export const useUserStore = defineStore('user', () => {
  const rawUser = JSON.parse(localStorage.getItem('user') || 'null')
  // 初始化时就把头像 normalize 一遍，避免 dicebear 老 URL
  if (rawUser) rawUser.avatar = safeAvatar(rawUser.avatar, rawUser.username)

  const token = ref(localStorage.getItem('token') || '')
  const user = ref(rawUser)

  const isLoggedIn = computed(() => !!token.value)
  const userId = computed(() => user.value?.id || null)
  const username = computed(() => user.value?.username || '')
  const nickname = computed(() => user.value?.nickname || '')
  const avatar = computed(() => safeAvatar(user.value?.avatar, user.value?.username || 'user'))

  function setAuth(data) {
    token.value = data.token
    user.value = data.user
    localStorage.setItem('token', data.token)
    localStorage.setItem('user', JSON.stringify(data.user))
  }

  function clearAuth() {
    token.value = ''
    user.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('user')
  }

  async function login(payload) {
    const res = await authApi.login(payload)
    setAuth(res.data)
    return res.data
  }

  async function register(payload) {
    const res = await authApi.register(payload)
    setAuth(res.data)
    return res.data
  }

  async function fetchProfile() {
    if (!token.value) return null
    try {
      const res = await authApi.me()
      user.value = res.data
      localStorage.setItem('user', JSON.stringify(res.data))
      return res.data
    } catch (e) {
      clearAuth()
      return null
    }
  }

  async function logout() {
    try {
      await authApi.logout()
    } catch (e) {
      // ignore
    }
    clearAuth()
  }

  return {
    token,
    user,
    isLoggedIn,
    userId,
    username,
    nickname,
    avatar,
    setAuth,
    clearAuth,
    login,
    register,
    fetchProfile,
    logout
  }
})
