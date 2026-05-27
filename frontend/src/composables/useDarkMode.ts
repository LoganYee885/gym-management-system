import { ref, watch } from 'vue'

const isDark = ref(localStorage.getItem('theme') === 'dark')

function apply() {
  if (isDark.value) {
    document.documentElement.classList.add('dark')
  } else {
    document.documentElement.classList.remove('dark')
  }
}

apply()

watch(isDark, () => {
  localStorage.setItem('theme', isDark.value ? 'dark' : 'light')
  apply()
})

export function useDarkMode() {
  function toggle() {
    isDark.value = !isDark.value
  }
  return { isDark, toggle }
}
