import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useAppStore = defineStore('app', () => {
  const sidebarCollapsed = ref(false)
  const currentRoute = ref('')
  const loading = ref(false)
  const theme = ref(localStorage.getItem('admin_theme') || 'light')

  const isDark = computed(() => theme.value === 'dark')

  function toggleSidebar() {
    sidebarCollapsed.value = !sidebarCollapsed.value
  }

  function setSidebarCollapsed(collapsed) {
    sidebarCollapsed.value = collapsed
  }

  function setCurrentRoute(route) {
    currentRoute.value = route
  }

  function setLoading(isLoading) {
    loading.value = isLoading
  }

  function setTheme(newTheme) {
    theme.value = newTheme
    localStorage.setItem('admin_theme', newTheme)
    document.documentElement.setAttribute('data-theme', newTheme)
  }

  function toggleTheme() {
    const newTheme = theme.value === 'light' ? 'dark' : 'light'
    setTheme(newTheme)
  }

  return {
    sidebarCollapsed,
    currentRoute,
    loading,
    theme,
    isDark,
    toggleSidebar,
    setSidebarCollapsed,
    setCurrentRoute,
    setLoading,
    setTheme,
    toggleTheme,
  }
})