import { ref, reactive, onMounted, onUnmounted } from 'vue'

// ============================================================
// useLoginCharacters — 登录页互动小人动画逻辑
// 包含：瞳孔追踪、焦点检测、密码可见性响应、随机眨眼、表情管理
// ============================================================

export interface EyeOffset {
  lx: number
  ly: number
}

export type Expression = 'normal' | 'excited' | 'happy' | 'sad'

/** 每个角色的嘴部 SVG 路径（0=橙 1=紫 2=黑 3=黄） */
const MOUTH_PATHS: Record<Expression, string[]> = {
  normal: [
    'M33 34 Q40 40 47 34',
    'M33 34 Q40 40 47 34',
    'M33 34 Q40 40 47 34',
    'M35 31 Q40 36 45 31',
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

export function useLoginCharacters() {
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
  let focusTimer: ReturnType<typeof setInterval> | null = null
  let blinkTimer: ReturnType<typeof setTimeout> | null = null
  let lastMouseUpdate = 0
  const THROTTLE_MS = 16 // ~60fps

  // ==================== 鼠标追踪 ====================

  /** 鼠标移动 — 16ms 节流，保证 60fps */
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

  /** 鼠标离开面板 — 瞳孔归位 */
  function onMouseLeave() {
    mouseInPanel = false
    for (let i = 0; i < 4; i++) {
      eyes[i].lx = 0
      eyes[i].ly = 0
    }
  }

  /** 计算瞳孔相对于眼眶的偏移量 */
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
      // 归一化鼠标坐标 → 面板内绝对像素坐标
      const mouseAbsX = panelRect.left + mouseX * panelRect.width
      const mouseAbsY = panelRect.top + mouseY * panelRect.height
      const dx = mouseAbsX - charCenterX
      const dy = mouseAbsY - charCenterY
      const dist = Math.sqrt(dx * dx + dy * dy) || 1
      const clamp = Math.min(dist, 50) / 50
      eyes[i].lx = (dx / dist) * clamp
      eyes[i].ly = (dy / dist) * clamp
    }
  }

  // ==================== 焦点检测 ====================

  /**
   * 轮询检测 document.activeElement（200ms）
   * - 账号输入框聚焦 → 紫色小人抬头 + 箭头
   * - 密码输入框聚焦 + type=password → 黑色小人闭眼（隐私保护）
   * - 密码输入框聚焦 + type=text    → 黑色小人睁眼（用户主动显示密码）
   * - 无输入框聚焦 → 全部睁眼
   */
  function checkFocus() {
    const active = document.activeElement
    if (!active || active.tagName !== 'INPUT') {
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
      // 密码输入框聚焦
      arrowVisible.value = false
      lookerActive.value = false
      pwFocused.value = true
      charClosed[0] = false
      charClosed[1] = false
      charClosed[3] = false
      // ★ 核心：根据密码可见性决定黑色小人是否闭眼
      if (el.type === 'password') {
        charClosed[2] = true  // 密码隐藏 → 闭眼（不偷看）
      } else {
        charClosed[2] = false // 密码明文 → 睁眼（用户主动显示）
      }
    } else if (isTextInput && !isPwField) {
      // 账号输入框聚焦 → 紫色小人抬头
      arrowVisible.value = true
      lookerActive.value = true
      pwFocused.value = false
      for (let i = 0; i < 4; i++) charClosed[i] = false
    }

    updateEyes()
  }

  // ==================== 随机眨眼 ====================

  /**
   * 随机眨眼定时器（递归 setTimeout）
   * 间隔 2-6 秒随机触发，持续 100-200ms
   * 黑色小人（index 2）在隐私模式下不眨眼
   */
  function scheduleBlink() {
    const delay = 2000 + Math.random() * 4000
    blinkTimer = setTimeout(() => {
      // 筛选可眨眼的角色：未闭眼且非隐私模式下的黑色小人
      const available = [0, 1, 3].filter(i => !charClosed[i])
      if (available.length > 0) {
        const idx = available[Math.floor(Math.random() * available.length)]
        charClosed[idx] = true
        setTimeout(() => {
          charClosed[idx] = false
        }, 100 + Math.random() * 100)
      }
      scheduleBlink()
    }, delay)
  }

  // ==================== 表情触发 ====================

  function notifyLoginClick() {
    expression.value = 'excited'
  }

  function notifyLoginSuccess() {
    expression.value = 'happy'
    setTimeout(() => {
      expression.value = 'normal'
    }, 2000)
  }

  function notifyLoginFailed() {
    expression.value = 'sad'
    setTimeout(() => {
      expression.value = 'normal'
    }, 2000)
  }

  // ==================== 模板辅助 ====================

  function getMouthPath(charIndex: number): string {
    return MOUTH_PATHS[expression.value]?.[charIndex] ?? MOUTH_PATHS.normal[charIndex]
  }

  /** 瞳孔半径：黄色(3)略小，兴奋时瞳孔放大 */
  function getPupilRx(charIndex: number): number {
    const base = charIndex === 3 ? 2.5 : 3
    return expression.value === 'excited' ? base + 0.5 : base
  }

  // ==================== 生命周期 ====================

  onMounted(() => {
    focusTimer = setInterval(checkFocus, 200)
    scheduleBlink()
  })

  onUnmounted(() => {
    if (focusTimer) clearInterval(focusTimer)
    if (blinkTimer) clearTimeout(blinkTimer)
  })

  return {
    arrowVisible,
    lookerActive,
    pwFocused,
    charClosed,
    expression,
    eyes,
    onMouseMove,
    onMouseLeave,
    notifyLoginClick,
    notifyLoginSuccess,
    notifyLoginFailed,
    getMouthPath,
    getPupilRx,
  }
}
