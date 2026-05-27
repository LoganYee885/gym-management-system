import { ref, reactive, onMounted, onUnmounted } from 'vue'

export interface EyeOffset {
  lx: number
  ly: number
}

/** 角色表情类型 */
export type Expression = 'normal' | 'excited' | 'happy' | 'sad'

/** 每个角色的嘴部路径 —— 按 charIndex 索引（0=橙 1=紫 2=黑 3=黄） */
const MOUTH_PATHS: Record<Expression, string[]> = {
  normal: [
    'M33 34 Q40 40 47 34',   // 橙色
    'M33 34 Q40 40 47 34',   // 紫色
    'M33 34 Q40 40 47 34',   // 黑色
    'M35 31 Q40 36 45 31',   // 黄色
  ],
  excited: [
    'M36 34 Q40 37 44 34',
    'M36 34 Q40 37 44 34',
    'M36 34 Q40 37 44 34',
    'M37 31 Q40 34 43 31',
  ],
  happy: [
    'M33 32 Q40 24 47 32',
    'M33 32 Q40 24 47 32',
    'M33 32 Q40 24 47 32',
    'M35 29 Q40 22 45 29',
  ],
  sad: [
    'M33 37 Q40 33 47 37',
    'M33 37 Q40 33 47 37',
    'M33 37 Q40 33 47 37',
    'M35 34 Q40 30 45 34',
  ],
}

export function useLoginAnimation() {
  // ---- 响应式状态 ----
  const arrowVisible = ref(false)
  const lookerActive = ref(false)
  const pwFocused = ref(false)
  const charClosed = reactive([false, false, false, false])
  const expression = ref<Expression>('normal')
  const eyes = reactive<EyeOffset[]>([
    { lx: 0, ly: 0 },
    { lx: 0, ly: 0 },
    { lx: 0, ly: 0 },
    { lx: 0, ly: 0 },
  ])

  // ---- 内部变量 ----
  let mouseX = 0.5
  let mouseY = 0.5
  let mouseInPanel = false
  let checkTimer: ReturnType<typeof setInterval> | null = null
  let lastMouseUpdate = 0
  const THROTTLE_MS = 16 // ~60fps 节流

  // ---- 鼠标追踪（16ms 节流）----
  function onMouseMove(e: MouseEvent) {
    const now = performance.now()
    if (now - lastMouseUpdate < THROTTLE_MS) return
    lastMouseUpdate = now

    mouseInPanel = true
    const panel = e.currentTarget as HTMLElement
    const rect = panel.getBoundingClientRect()
    mouseX = (e.clientX - rect.left) / rect.width
    mouseY = (e.clientY - rect.top) / rect.height
    updateEyes()
  }

  /** 鼠标离开面板 —— 瞳孔归位 */
  function onMouseLeave() {
    mouseInPanel = false
    for (let i = 0; i < 4; i++) {
      eyes[i].lx = 0
      eyes[i].ly = 0
    }
  }

  /** 计算所有睁眼角色的瞳孔偏移 */
  function updateEyes() {
    if (!mouseInPanel) return
    const panel = document.querySelector('.peepers-panel') as HTMLElement | null
    if (!panel) return
    const panelRect = panel.getBoundingClientRect()

    for (let i = 0; i < 4; i++) {
      if (charClosed[i]) continue
      const chars = document.querySelectorAll('.peepers-character')
      if (!chars[i]) continue
      const r = chars[i].getBoundingClientRect()
      const charCenterX = r.left + r.width / 2
      const charCenterY = r.top + r.height * 0.4
      // 将归一化鼠标坐标（0-1）转为面板内的绝对像素坐标
      const mouseAbsX = panelRect.left + mouseX * panelRect.width
      const mouseAbsY = panelRect.top + mouseY * panelRect.height
      const dx = mouseAbsX - charCenterX
      const dy = mouseAbsY - charCenterY
      const dist = Math.sqrt(dx * dx + dy * dy) || 1
      const clamp = Math.min(dist, 50) / 50 // 限制最大偏移量
      eyes[i].lx = (dx / dist) * clamp
      eyes[i].ly = (dy / dist) * clamp
    }
  }

  // ---- 焦点轮询（200ms）----
  function checkFocus() {
    const active = document.activeElement
    if (!active || active.tagName !== 'INPUT') {
      // 无输入框聚焦 → 全部睁眼
      arrowVisible.value = false
      lookerActive.value = false
      pwFocused.value = false
      for (let i = 0; i < 4; i++) charClosed[i] = false
      updateEyes()
      return
    }

    const el = active as HTMLInputElement
    const isTextInput = el.type === 'password' || el.type === 'text'
    const placeholder = el.placeholder || ''
    const isPwField =
      placeholder.includes('密码') ||
      placeholder.includes('password') ||
      (el.closest('.el-form-item')?.textContent?.includes('密码') ?? false)

    if (isTextInput && isPwField) {
      // 密码输入框聚焦 → 黑色小人（index 2）闭眼
      arrowVisible.value = false
      lookerActive.value = false
      pwFocused.value = true
      charClosed[0] = false
      charClosed[1] = false
      charClosed[2] = true
      charClosed[3] = false
    } else if (isTextInput && !isPwField) {
      // 账号输入框聚焦 → 紫色小人（index 1）抬头 + 箭头
      arrowVisible.value = true
      lookerActive.value = true
      pwFocused.value = false
      for (let i = 0; i < 4; i++) charClosed[i] = false
    }

    updateEyes()
  }

  // ---- 登录按钮表情触发 ----
  /** 登录按钮点击 → 期待表情 */
  function notifyLoginClick() {
    expression.value = 'excited'
  }

  /** 登录成功 → 开心表情（2s 后恢复） */
  function notifyLoginSuccess() {
    expression.value = 'happy'
    setTimeout(() => {
      expression.value = 'normal'
    }, 2000)
  }

  /** 登录失败 → 难过表情（2s 后恢复） */
  function notifyLoginFailed() {
    expression.value = 'sad'
    setTimeout(() => {
      expression.value = 'normal'
    }, 2000)
  }

  // ---- 工具函数 ----
  function getMouthPath(charIndex: number): string {
    return MOUTH_PATHS[expression.value]?.[charIndex] ?? MOUTH_PATHS.normal[charIndex]
  }

  function getPupilRx(charIndex: number): number {
    const base = charIndex === 3 ? 2.5 : 3
    return expression.value === 'excited' ? base + 0.5 : base
  }

  function getPupilRy(charIndex: number): number {
    const base = charIndex === 3 ? 2.5 : 3
    return expression.value === 'excited' ? base + 0.5 : base
  }

  // ---- 生命周期 ----
  onMounted(() => {
    checkTimer = setInterval(checkFocus, 200)
  })

  onUnmounted(() => {
    if (checkTimer) clearInterval(checkTimer)
  })

  return {
    // 状态
    arrowVisible,
    lookerActive,
    pwFocused,
    charClosed,
    expression,
    eyes,
    // 事件处理
    onMouseMove,
    onMouseLeave,
    // 表情触发
    notifyLoginClick,
    notifyLoginSuccess,
    notifyLoginFailed,
    // 模板辅助
    getMouthPath,
    getPupilRx,
    getPupilRy,
  }
}
