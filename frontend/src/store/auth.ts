import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useAuthStore = defineStore('auth', () => {
  const token = ref<string>(localStorage.getItem('token') || '')
  const role = ref<string>(localStorage.getItem('role') || '')
  const userId = ref<string>(localStorage.getItem('userId') || '')
  const name = ref<string>(localStorage.getItem('name') || '')

  const isLoggedIn = computed(() => !!token.value)
  const isAdmin = computed(() => role.value === 'ADMIN')
  const isMember = computed(() => role.value === 'MEMBER')

  function setAuth(t: string, r: string, uid: string, n: string) {
    token.value = t
    role.value = r
    userId.value = uid
    name.value = n
    localStorage.setItem('token', t)
    localStorage.setItem('role', r)
    localStorage.setItem('userId', uid)
    localStorage.setItem('name', n)
  }

  function logout() {
    token.value = ''
    role.value = ''
    userId.value = ''
    name.value = ''
    localStorage.removeItem('token')
    localStorage.removeItem('role')
    localStorage.removeItem('userId')
    localStorage.removeItem('name')
  }

  return { token, role, userId, name, isLoggedIn, isAdmin, isMember, setAuth, logout }
})
