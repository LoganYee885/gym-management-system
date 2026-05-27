<template>
  <div class="peepers-panel" @mousemove="onMouseMove" @mouseleave="onMouseLeave">
    <div class="peepers-scene" :data-expr="expression">
      <!--
        四个角色的视觉配置常量见 <script> 中的 CHAR_CONFIGS
        每个 Character 组件独立渲染，通过 props 接收实时状态
      -->
      <Character
        v-for="(cfg, i) in CHAR_CONFIGS"
        :key="i"
        :cfg="cfg"
        :closed="charClosed[i]"
        :eye-offset="eyes[i]"
        :looker-active="lookerActive"
        :is-looker="i === 1"
        :pupil-rx="getPupilRx(i)"
        :mouth-path="getMouthPath(i)"
        :show-arrow="arrowVisible"
        :delay="`${i * 0.4}s`"
      />
    </div>

    <p class="peepers-hint" v-if="pwFocused">
      <span class="hint-icon">&#128274;</span> 密码输入中 · 小人已闭眼
    </p>
  </div>
</template>

<script setup lang="ts">
import Character from '@/components/Character.vue'
import type { CharConfig } from '@/components/Character.vue'
import { useLoginCharacters } from '@/composables/useLoginCharacters'

// ============================================================
// LoginPeepers.vue — 登录页左侧插画面板
// 渲染 4 个 Character 组件，接入 useLoginCharacters 驱动交互
// ============================================================

/** 四个角色的精确视觉配置 */
const CHAR_CONFIGS: CharConfig[] = [
  // 0 — 橙色小人（120px，有帽子）
  {
    viewBox: '0 0 80 120', svgHeight: 120,
    bodyColor: '#FF9F43', hatColor: '#795548', shoeColor: '#795548', eyeColor: '#5D4037',
    bodyW: 60, bodyH: 70, bodyX: 10, bodyY: 40,
    headR: 25, headCY: 30,
    eyeR: 6, leftEyeX: 32, rightEyeX: 48, eyeY: 27,
    pupilMul: 2.5,
    leftArmX: 4, rightArmX: 76, armY: 60,
    legLX: 25, legRX: 55, legY: 113,
  },
  // 1 — 紫色小人（120px，有帽子，"偷看者"）
  {
    viewBox: '0 0 80 120', svgHeight: 120,
    bodyColor: '#A78BFA', hatColor: '#6D28D9', shoeColor: '#6D28D9', eyeColor: '#4C1D95',
    bodyW: 60, bodyH: 70, bodyX: 10, bodyY: 40,
    headR: 25, headCY: 30,
    eyeR: 6, leftEyeX: 32, rightEyeX: 48, eyeY: 27,
    pupilMul: 2.5,
    leftArmX: 4, rightArmX: 76, armY: 60,
    legLX: 25, legRX: 55, legY: 113,
  },
  // 2 — 黑色小人（120px，有帽子，"隐私卫士"）
  {
    viewBox: '0 0 80 120', svgHeight: 120,
    bodyColor: '#4B5563', hatColor: '#1F2937', shoeColor: '#1F2937', eyeColor: '#111827',
    bodyW: 60, bodyH: 70, bodyX: 10, bodyY: 40,
    headR: 25, headCY: 30,
    eyeR: 6, leftEyeX: 32, rightEyeX: 48, eyeY: 27,
    pupilMul: 2.5,
    leftArmX: 4, rightArmX: 76, armY: 60,
    legLX: 25, legRX: 55, legY: 113,
  },
  // 3 — 黄色小人（90px，无帽子）
  {
    viewBox: '0 0 80 95', svgHeight: 90,
    bodyColor: '#FBBF24', hatColor: null, shoeColor: '#795548', eyeColor: '#5D4037',
    bodyW: 65, bodyH: 55, bodyX: 7.5, bodyY: 38,
    headR: 22.5, headCY: 28,
    eyeR: 5, leftEyeX: 33, rightEyeX: 47, eyeY: 26,
    pupilMul: 2,
    leftArmX: 1.5, rightArmX: 78.5, armY: 58,
    legLX: 25, legRX: 55, legY: 88,
  },
]

const {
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
} = useLoginCharacters()

defineExpose({
  notifyLoginClick,
  notifyLoginSuccess,
  notifyLoginFailed,
})
</script>

<style scoped>
.peepers-panel {
  width: 50%;
  min-height: 100vh;
  background: linear-gradient(180deg, #fdf2f8 0%, #f5f3ff 30%, #f0f9ff 70%, #fefce8 100%);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
  border-right: 1px solid #f0e6f0;
}

.peepers-scene {
  display: flex;
  align-items: flex-end;
  justify-content: center;
  gap: 80px;
  padding: 0 30px;
  position: relative;
}

/* ---- 密码提示 ---- */
.peepers-hint {
  margin-top: 28px;
  font-size: 13px;
  color: #8b5cf6;
  background: rgba(139, 92, 246, 0.08);
  padding: 8px 18px;
  border-radius: 20px;
  animation: hintFade 1.5s ease-in-out infinite;
}

.hint-icon { font-size: 16px; }

@keyframes hintFade {
  0%, 100% { opacity: 0.6; }
  50% { opacity: 1; }
}

@media (max-width: 768px) {
  .peepers-panel { display: none; }
}
</style>
