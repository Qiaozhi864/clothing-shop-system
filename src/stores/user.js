import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useUserStore = defineStore('user', () => {
  const user = ref(JSON.parse(localStorage.getItem('user') || 'null'))

  const isLoggedIn = computed(() => user.value !== null)
  const role = computed(() => user.value?.role || '')
  const userId = computed(() => user.value?.id || null)

  function setUser(data) {
    user.value = data
    localStorage.setItem('user', JSON.stringify(data))
  }

  function clearUser() {
    user.value = null
    localStorage.removeItem('user')
    localStorage.removeItem('productFilter')
  }

  return { user, isLoggedIn, role, userId, setUser, clearUser }
})
