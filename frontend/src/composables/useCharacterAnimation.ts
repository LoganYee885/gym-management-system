import { ref, onMounted, onUnmounted, watch, type Ref } from 'vue'

// ============================================================
// useCharacterAnimation.ts
// 1:1 翻译自 katavii/animated-login 原版 AnimatedCharacters 组件
// 原版使用 GSAP，这里用 CSS transition + rAF + setTimeout 等价替换
// 所有数值、逻辑均与原版严格一致
// ============================================================

export interface CharacterAnimationProps {
  isTyping: Ref<boolean>
  showPassword: Ref<boolean>
  passwordLength: Ref<number>
}

export function useCharacterAnimation(props: CharacterAnimationProps) {
  // ---- 容器 ref（模板绑定） ----
  const containerRef = ref<HTMLElement | null>(null)

  // ---- 角色身体 ref（模板绑定） ----
  const purpleRef = ref<HTMLElement | null>(null)
  const blackRef = ref<HTMLElement | null>(null)
  const orangeRef = ref<HTMLElement | null>(null)
  const yellowRef = ref<HTMLElement | null>(null)

  // ---- 角色脸部 ref（模板绑定） ----
  const purpleFaceRef = ref<HTMLElement | null>(null)
  const blackFaceRef = ref<HTMLElement | null>(null)
  const orangeFaceRef = ref<HTMLElement | null>(null)
  const yellowFaceRef = ref<HTMLElement | null>(null)

  // ---- 黄人口部 ref（模板绑定） ----
  const yellowMouthRef = ref<HTMLElement | null>(null)

  // ---- 内部状态（等价原版 useRef / stateRef） ----
  const mouseRef = { x: 0, y: 0 }
  const isLooking = ref(false)
  let rafId = 0

  // 计时器
  let purpleBlinkTimer: ReturnType<typeof setTimeout> | undefined
  let blackBlinkTimer: ReturnType<typeof setTimeout> | undefined
  let purplePeekTimer: ReturnType<typeof setTimeout> | undefined
  let lookingTimer: ReturnType<typeof setTimeout> | undefined

  // ---- 工具函数：计算角色 face/body 偏移（等价原版 calcPos） ----
  function calcPos(el: HTMLElement) {
    const rect = el.getBoundingClientRect()
    const cx = rect.left + rect.width / 2
    const cy = rect.top + rect.height / 3
    const dx = mouseRef.x - cx
    const dy = mouseRef.y - cy
    return {
      faceX: Math.max(-15, Math.min(15, dx / 20)),
      faceY: Math.max(-10, Math.min(10, dy / 30)),
      bodySkew: Math.max(-6, Math.min(6, -dx / 120)),
    }
  }

  // ---- 工具函数：计算瞳孔偏移（等价原版 calcEyePos） ----
  function calcEyePos(el: HTMLElement, maxDist: number) {
    const r = el.getBoundingClientRect()
    const cx = r.left + r.width / 2
    const cy = r.top + r.height / 2
    const dx = mouseRef.x - cx
    const dy = mouseRef.y - cy
    const dist = Math.min(Math.sqrt(dx ** 2 + dy ** 2), maxDist)
    const angle = Math.atan2(dy, dx)
    return { x: Math.cos(angle) * dist, y: Math.sin(angle) * dist }
  }

  // ---- 样式写入辅助（仅值变化才写入，等价 GSAP quickTo 的去重行为） ----
  function setBodyStyle(el: HTMLElement, skewDeg: number, translateX: number) {
    const v = `skewX(${skewDeg}deg) translateX(${translateX}px)`
    if (el.style.transform !== v) el.style.transform = v
  }

  function setHeight(el: HTMLElement, h: number) {
    const v = `${h}px`
    if (el.style.height !== v) el.style.height = v
  }

  function setLeft(el: HTMLElement, v: number) {
    const s = `${v}px`
    if (el.style.left !== s) el.style.left = s
  }

  function setTop(el: HTMLElement, v: number) {
    const s = `${v}px`
    if (el.style.top !== s) el.style.top = s
  }

  function setTranslate(el: HTMLElement, x: number, y: number) {
    const v = `translate(${x}px, ${y}px)`
    if (el.style.transform !== v) el.style.transform = v
  }

  // ---- rAF tick 循环（等价原版 tick） ----
  function tick() {
    const container = containerRef.value
    if (!container) {
      rafId = requestAnimationFrame(tick)
      return
    }

    const typing = props.isTyping.value
    const hiding = props.passwordLength.value > 0 && !props.showPassword.value
    const showing = props.passwordLength.value > 0 && props.showPassword.value
    const looking = isLooking.value

    // 紫色小人
    if (purpleRef.value && !showing) {
      const pp = calcPos(purpleRef.value)
      if (typing || hiding) {
        setBodyStyle(purpleRef.value, pp.bodySkew - 12, 40)
        setHeight(purpleRef.value, 440)
      } else {
        setBodyStyle(purpleRef.value, pp.bodySkew, 0)
        setHeight(purpleRef.value, 400)
      }
    }

    // 黑色小人
    if (blackRef.value && !showing) {
      const bp = calcPos(blackRef.value)
      if (looking) {
        setBodyStyle(blackRef.value, bp.bodySkew * 1.5 + 10, 20)
      } else if (typing || hiding) {
        setBodyStyle(blackRef.value, bp.bodySkew * 1.5, 0)
      } else {
        setBodyStyle(blackRef.value, bp.bodySkew, 0)
      }
    }

    // 橙色小人
    if (orangeRef.value && !showing) {
      const op = calcPos(orangeRef.value)
      setBodyStyle(orangeRef.value, op.bodySkew, 0)
    }

    // 黄色小人
    if (yellowRef.value && !showing) {
      const yp = calcPos(yellowRef.value)
      setBodyStyle(yellowRef.value, yp.bodySkew, 0)
    }

    // 紫色脸部
    if (purpleRef.value && !showing && !looking) {
      const pp = calcPos(purpleRef.value)
      const faceX = pp.faceX >= 0 ? Math.min(25, pp.faceX * 1.5) : pp.faceX
      setLeft(purpleFaceRef.value!, 45 + faceX)
      setTop(purpleFaceRef.value!, 40 + pp.faceY)
    }

    // 黑色脸部
    if (blackRef.value && !showing && !looking) {
      const bp = calcPos(blackRef.value)
      setLeft(blackFaceRef.value!, 26 + bp.faceX)
      setTop(blackFaceRef.value!, 32 + bp.faceY)
    }

    // 橙色脸部
    if (orangeRef.value && !showing) {
      const op = calcPos(orangeRef.value)
      setTranslate(orangeFaceRef.value!, op.faceX, op.faceY)
    }

    // 黄色脸部
    if (yellowRef.value && !showing) {
      const yp = calcPos(yellowRef.value)
      setTranslate(yellowFaceRef.value!, yp.faceX, yp.faceY)
    }

    // 黄人嘴部
    if (yellowRef.value && !showing) {
      const yp = calcPos(yellowRef.value)
      setTranslate(yellowMouthRef.value!, yp.faceX, yp.faceY)
    }

    // 瞳孔追踪 —— .pupil（等价原版 gsap.set on .pupil）
    if (!showing) {
      const allPupils = container.querySelectorAll('.pupil')
      allPupils.forEach((p) => {
        const el = p as HTMLElement
        const maxDist = Number(el.dataset.maxDistance) || 5
        const ePos = calcEyePos(el, maxDist)
        setTranslate(el, ePos.x, ePos.y)
      })

      // 非 looking 状态才更新 eyeball 内 pupil
      if (!looking) {
        const allEyeballs = container.querySelectorAll('.eyeball')
        allEyeballs.forEach((eb) => {
          const el = eb as HTMLElement
          const maxDist = Number(el.dataset.maxDistance) || 10
          const pupil = el.querySelector('.eyeball-pupil') as HTMLElement
          if (!pupil) return
          const ePos = calcEyePos(el, maxDist)
          setTranslate(pupil, ePos.x, ePos.y)
        })
      }
    }

    rafId = requestAnimationFrame(tick)
  }

  // ---- 鼠标移动（等价原版 onMove） ----
  function onMouseMove(e: MouseEvent) {
    mouseRef.x = e.clientX
    mouseRef.y = e.clientY
  }

  // ---- 紫色随机眨眼（等价原版 scheduleBlink for purple） ----
  function schedulePurpleBlink() {
    const eyeballs = purpleRef.value?.querySelectorAll('.eyeball') as NodeListOf<HTMLElement> | undefined
    if (!eyeballs?.length) return

    purpleBlinkTimer = setTimeout(
      () => {
        eyeballs.forEach((el) => {
          el.style.height = '2px' // 闭眼: height→2, CSS transition 0.08s 驱动
        })
        setTimeout(() => {
          eyeballs.forEach((el) => {
            const size = Number(el.style.width.replace('px', '')) || 18
            el.style.height = `${size}px` // 睁眼: 恢复原高度
          })
          schedulePurpleBlink()
        }, 150)
      },
      Math.random() * 4000 + 3000,
    )
  }

  // ---- 黑色随机眨眼（等价原版 scheduleBlink for black） ----
  function scheduleBlackBlink() {
    const eyeballs = blackRef.value?.querySelectorAll('.eyeball') as NodeListOf<HTMLElement> | undefined
    if (!eyeballs?.length) return

    blackBlinkTimer = setTimeout(
      () => {
        eyeballs.forEach((el) => {
          el.style.height = '2px'
        })
        setTimeout(() => {
          eyeballs.forEach((el) => {
            const size = Number(el.style.width.replace('px', '')) || 16
            el.style.height = `${size}px`
          })
          scheduleBlackBlink()
        }, 150)
      },
      Math.random() * 4000 + 3000,
    )
  }

  // ---- 互相对视（等价原版 applyLookAtEachOther） ----
  function applyLookAtEachOther() {
    if (purpleFaceRef.value) {
      setLeft(purpleFaceRef.value, 55)
      setTop(purpleFaceRef.value, 65)
    }
    if (blackFaceRef.value) {
      setLeft(blackFaceRef.value, 32)
      setTop(blackFaceRef.value, 12)
    }
    purpleRef.value?.querySelectorAll('.eyeball-pupil').forEach((p) => {
      setTranslate(p as HTMLElement, 3, 4)
    })
    blackRef.value?.querySelectorAll('.eyeball-pupil').forEach((p) => {
      setTranslate(p as HTMLElement, 0, -4)
    })
  }

  // ---- 隐藏密码（等价原版 applyHidingPassword） ----
  function applyHidingPassword() {
    if (purpleFaceRef.value) {
      setLeft(purpleFaceRef.value, 55)
      setTop(purpleFaceRef.value, 65)
    }
  }

  // ---- 显示密码（等价原版 applyShowPassword） ----
  function applyShowPassword() {
    // 身体复位
    if (purpleRef.value) { setBodyStyle(purpleRef.value, 0, 0); setHeight(purpleRef.value, 400) }
    if (blackRef.value) { setBodyStyle(blackRef.value, 0, 0) }
    if (orangeRef.value) { setBodyStyle(orangeRef.value, 0, 0) }
    if (yellowRef.value) { setBodyStyle(yellowRef.value, 0, 0) }

    // 脸部复位
    if (purpleFaceRef.value) { setLeft(purpleFaceRef.value, 20); setTop(purpleFaceRef.value, 35) }
    if (blackFaceRef.value) { setLeft(blackFaceRef.value, 10); setTop(blackFaceRef.value, 28) }
    if (orangeFaceRef.value) { setTranslate(orangeFaceRef.value, 50 - 82, 85 - 90) }
    if (yellowFaceRef.value) { setTranslate(yellowFaceRef.value, 20 - 52, 35 - 40) }
    if (yellowMouthRef.value) { setTranslate(yellowMouthRef.value, 10 - 40, 0) }

    // 瞳孔向外看
    purpleRef.value?.querySelectorAll('.eyeball-pupil').forEach((p) => {
      setTranslate(p as HTMLElement, -4, -4)
    })
    blackRef.value?.querySelectorAll('.eyeball-pupil').forEach((p) => {
      setTranslate(p as HTMLElement, -4, -4)
    })
    orangeRef.value?.querySelectorAll('.pupil').forEach((p) => {
      setTranslate(p as HTMLElement, -5, -4)
    })
    yellowRef.value?.querySelectorAll('.pupil').forEach((p) => {
      setTranslate(p as HTMLElement, -5, -4)
    })
  }

  // ---- 紫色偷看循环（等价原版 schedulePeek） ----
  function schedulePurplePeek() {
    const pupils = purpleRef.value?.querySelectorAll('.eyeball-pupil') as NodeListOf<HTMLElement> | undefined
    if (!pupils?.length) return

    purplePeekTimer = setTimeout(
      () => {
        pupils.forEach((p) => {
          setTranslate(p, 4, 5) // 偷看
        })
        if (purpleFaceRef.value) {
          setLeft(purpleFaceRef.value, 20)
          setTop(purpleFaceRef.value, 35)
        }

        setTimeout(() => {
          pupils.forEach((p) => {
            setTranslate(p, -4, -4) // 缩回去
          })
          schedulePurplePeek()
        }, 800)
      },
      Math.random() * 3000 + 2000,
    )
  }

  // ---- Vue 生命周期 ----
  onMounted(() => {
    window.addEventListener('mousemove', onMouseMove, { passive: true })
    rafId = requestAnimationFrame(tick)
    schedulePurpleBlink()
    scheduleBlackBlink()
  })

  onUnmounted(() => {
    window.removeEventListener('mousemove', onMouseMove)
    cancelAnimationFrame(rafId)
    clearTimeout(purpleBlinkTimer)
    clearTimeout(blackBlinkTimer)
    clearTimeout(purplePeekTimer)
    clearTimeout(lookingTimer)
  })

  // ---- 等价原版 useEffect: 输入框聚焦 -> 对视 800ms ----
  watch(
    [props.isTyping, props.showPassword],
    ([typing, showPw]) => {
      if (typing && !showPw) {
        isLooking.value = true
        applyLookAtEachOther()
        clearTimeout(lookingTimer)
        lookingTimer = setTimeout(() => {
          isLooking.value = false
          // 清除 purple eyeball-pupil 的固定位置，恢复 rAF 驱动
          purpleRef.value?.querySelectorAll('.eyeball-pupil').forEach((p) => {
            ;(p as HTMLElement).style.transform = ''
          })
        }, 800)
      } else {
        clearTimeout(lookingTimer)
        isLooking.value = false
      }
    },
  )

  // ---- 等价原版 useEffect: 密码可见/不可见 ----
  watch(
    [props.passwordLength, props.showPassword],
    ([len, show]) => {
      const showing = len > 0 && show
      const hiding = len > 0 && !show

      if (showing) {
        applyShowPassword()
        clearTimeout(purplePeekTimer)
        schedulePurplePeek()
      } else {
        clearTimeout(purplePeekTimer)
      }

      if (hiding) {
        applyHidingPassword()
      }
    },
    { immediate: true },
  )

  // ---- 对外暴露 ref 供模板绑定 ----
  return {
    containerRef,
    purpleRef,
    blackRef,
    orangeRef,
    yellowRef,
    purpleFaceRef,
    blackFaceRef,
    orangeFaceRef,
    yellowFaceRef,
    yellowMouthRef,
  }
}
