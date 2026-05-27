<template>
  <!--
    LoginCharacters.vue
    1:1 翻译自 katavii/animated-login 原版 AnimatedCharacters 组件
    每个 div / style / 布局数值均与原版严格一致，不增不减
  -->
  <div ref="containerRef" class="login-characters-container">
    <!-- ====== 紫色小人（z-index:1） ====== -->
    <div ref="purpleRef" class="character-body purple-body">
      <div ref="purpleFaceRef" class="purple-face">
        <div class="eyeball" data-max-distance="5" style="width:18px;height:18px;border-radius:50%;background:#fff;display:flex;align-items:center;justify-content:center;overflow:hidden;will-change:height">
          <div class="eyeball-pupil" style="width:7px;height:7px;border-radius:50%;background:#2D2D2D;will-change:transform" />
        </div>
        <div class="eyeball" data-max-distance="5" style="width:18px;height:18px;border-radius:50%;background:#fff;display:flex;align-items:center;justify-content:center;overflow:hidden;will-change:height">
          <div class="eyeball-pupil" style="width:7px;height:7px;border-radius:50%;background:#2D2D2D;will-change:transform" />
        </div>
      </div>
    </div>

    <!-- ====== 黑色小人（z-index:2） ====== -->
    <div ref="blackRef" class="character-body black-body">
      <div ref="blackFaceRef" class="black-face">
        <div class="eyeball" data-max-distance="4" style="width:16px;height:16px;border-radius:50%;background:#fff;display:flex;align-items:center;justify-content:center;overflow:hidden;will-change:height">
          <div class="eyeball-pupil" style="width:6px;height:6px;border-radius:50%;background:#2D2D2D;will-change:transform" />
        </div>
        <div class="eyeball" data-max-distance="4" style="width:16px;height:16px;border-radius:50%;background:#fff;display:flex;align-items:center;justify-content:center;overflow:hidden;will-change:height">
          <div class="eyeball-pupil" style="width:6px;height:6px;border-radius:50%;background:#2D2D2D;will-change:transform" />
        </div>
      </div>
    </div>

    <!-- ====== 橙色小人（z-index:3, 半圆底） ====== -->
    <div ref="orangeRef" class="character-body orange-body">
      <div ref="orangeFaceRef" class="orange-face">
        <div class="pupil" data-max-distance="5" style="width:12px;height:12px;border-radius:50%;background:#2D2D2D;will-change:transform" />
        <div class="pupil" data-max-distance="5" style="width:12px;height:12px;border-radius:50%;background:#2D2D2D;will-change:transform" />
      </div>
    </div>

    <!-- ====== 黄色小人（z-index:4, 半圆底, 有嘴） ====== -->
    <div ref="yellowRef" class="character-body yellow-body">
      <div ref="yellowFaceRef" class="yellow-face">
        <div class="pupil" data-max-distance="5" style="width:12px;height:12px;border-radius:50%;background:#2D2D2D;will-change:transform" />
        <div class="pupil" data-max-distance="5" style="width:12px;height:12px;border-radius:50%;background:#2D2D2D;will-change:transform" />
      </div>
      <div ref="yellowMouthRef" class="yellow-mouth" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { toRef } from 'vue'
import { useCharacterAnimation } from '@/composables/useCharacterAnimation'
import type { CharacterAnimationProps } from '@/composables/useCharacterAnimation'

// ============================================================
// Props —— 等价原版 AnimatedCharactersProps
// ============================================================
const props = withDefaults(defineProps<{
  isTyping?: boolean
  showPassword?: boolean
  passwordLength?: number
}>(), {
  isTyping: false,
  showPassword: false,
  passwordLength: 0,
})

// 将 props 转为 Ref 类型传递给 composable
const animationProps: CharacterAnimationProps = {
  isTyping: toRef(props, 'isTyping') as CharacterAnimationProps['isTyping'],
  showPassword: toRef(props, 'showPassword') as CharacterAnimationProps['showPassword'],
  passwordLength: toRef(props, 'passwordLength') as CharacterAnimationProps['passwordLength'],
}

// composable 内部处理所有动画逻辑 + watcher（等价原版所有 useEffect）
const {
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
} = useCharacterAnimation(animationProps)
</script>

<style scoped>
/* ============================================================
   原版 React 内联 style → CSS class
   所有数值与原版 AnimatedCharacters/index.tsx 完全一致
   ============================================================ */

.login-characters-container {
  position: relative;
  width: 550px;
  height: 400px;
}

/* 角色身体共有样式 */
.character-body {
  position: absolute;
  bottom: 0;
  transform-origin: bottom center;
  will-change: transform;
  /* skewX + translateX 平滑 = 等价 GSAP quickTo 0.3s ease power2.out */
  transition: transform 0.3s ease-out, height 0.3s ease-out;
}

/* ---- 紫色 ---- */
.purple-body {
  left: 70px;
  width: 180px;
  height: 400px;
  background-color: #6C3FF5;
  border-radius: 10px 10px 0 0;
  z-index: 1;
}

.purple-face {
  position: absolute;
  display: flex;
  gap: 32px;
  left: 45px;
  top: 40px;
  transition: left 0.3s ease-out, top 0.3s ease-out;
}

/* ---- 黑色 ---- */
.black-body {
  left: 240px;
  width: 120px;
  height: 310px;
  background-color: #2D2D2D;
  border-radius: 8px 8px 0 0;
  z-index: 2;
}

.black-face {
  position: absolute;
  display: flex;
  gap: 24px;
  left: 26px;
  top: 32px;
  transition: left 0.3s ease-out, top 0.3s ease-out;
}

/* ---- 橙色 ---- */
.orange-body {
  left: 0;
  width: 240px;
  height: 200px;
  background-color: #FF9B6B;
  border-radius: 120px 120px 0 0;
  z-index: 3;
}

.orange-face {
  position: absolute;
  display: flex;
  gap: 32px;
  left: 82px;
  top: 90px;
  transition: transform 0.2s ease-out;
}

/* ---- 黄色 ---- */
.yellow-body {
  left: 310px;
  width: 140px;
  height: 230px;
  background-color: #E8D754;
  border-radius: 70px 70px 0 0;
  z-index: 4;
}

.yellow-face {
  position: absolute;
  display: flex;
  gap: 24px;
  left: 52px;
  top: 40px;
  transition: transform 0.2s ease-out;
}

/* 黄人嘴部 */
.yellow-mouth {
  position: absolute;
  width: 80px;
  height: 4px;
  background-color: #2D2D2D;
  border-radius: 9999px;
  left: 40px;
  top: 88px;
  transition: transform 0.2s ease-out;
}

/* 瞳孔即时跟随鼠标 —— 无 transition，等价原版 gsap.set */
.pupil,
.eyeball-pupil {
  transition: none;
}

/* 眼白 blink 动画（等价原版 gsap.to height） */
.eyeball {
  transition: height 0.08s ease-in-out;
}
</style>
