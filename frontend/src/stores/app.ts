import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useAppStore = defineStore('app', () => {
  const sidebarCollapsed = ref(false)
  const loading = ref(false)
  const breadcrumbs = ref<{ title: string; path?: string }[]>([])

  function toggleSidebar() {
    sidebarCollapsed.value = !sidebarCollapsed.value
  }

  function setBreadcrumbs(items: { title: string; path?: string }[]) {
    breadcrumbs.value = items
  }

  function setLoading(val: boolean) {
    loading.value = val
  }

  return {
    sidebarCollapsed,
    loading,
    breadcrumbs,
    toggleSidebar,
    setBreadcrumbs,
    setLoading,
  }
})
