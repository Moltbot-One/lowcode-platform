import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useAppStore = defineStore('app', () => {
  const sidebar = ref({
    opened: true,
  })
  const collapse = ref(false)
  const theme = ref('light')
  const device = ref<'desktop' | 'mobile'>('desktop')

  function toggleSidebar() {
    collapse.value = !collapse.value
    sidebar.value.opened = !collapse.value
  }

  function setDevice(val: 'desktop' | 'mobile') {
    device.value = val
  }

  function setTheme(val: string) {
    theme.value = val
  }

  return {
    sidebar,
    collapse,
    theme,
    device,
    toggleSidebar,
    setDevice,
    setTheme,
  }
})
