<template>
  <div class="peepers-character" :class="{ 'char-purple': isLooker }">
    <!-- 像素箭头 —— 仅紫色小人显示 -->
    <svg
      v-if="isLooker && showArrow"
      class="pixel-arrow"
      viewBox="0 0 40 50"
      width="40"
      height="50"
    >
      <rect x="18" y="0" width="4" height="20" fill="#facc15" />
      <polygon points="20,50 10,30 30,30" fill="#facc15" />
      <rect x="16" y="20" width="8" height="18" fill="#facc15" />
    </svg>

    <svg
      class="character"
      :class="{ looker: isLooker && lookerActive }"
      :viewBox="cfg.viewBox"
      width="80"
      :height="cfg.svgHeight"
    >
      <!-- 半圆形帽子（黄色小人无帽子） -->
      <path
        v-if="cfg.hatColor"
        d="M15 10 A25 10 0 0 1 65 10 Z"
        :fill="cfg.hatColor"
      />

      <!-- 身体（圆角矩形） -->
      <rect
        :x="cfg.bodyX" :y="cfg.bodyY"
        :width="cfg.bodyW" :height="cfg.bodyH"
        rx="15" ry="15"
        :fill="cfg.bodyColor"
      />

      <!-- 手臂（圆形） -->
      <circle :cx="cfg.leftArmX" :cy="cfg.armY" r="6" :fill="cfg.bodyColor" />
      <circle :cx="cfg.rightArmX" :cy="cfg.armY" r="6" :fill="cfg.bodyColor" />

      <!-- 腿 / 鞋子（圆形） -->
      <circle :cx="cfg.legLX" :cy="cfg.legY" r="7" :fill="cfg.shoeColor" />
      <circle :cx="cfg.legRX" :cy="cfg.legY" r="7" :fill="cfg.shoeColor" />

      <!-- 头部（圆形，在身体上方） -->
      <circle cx="40" :cy="cfg.headCY" :r="cfg.headR" fill="#FFE0B2" />

      <!-- 眼白 -->
      <circle :cx="cfg.leftEyeX" :cy="cfg.eyeY" :r="cfg.eyeR" fill="#fff" />
      <circle :cx="cfg.rightEyeX" :cy="cfg.eyeY" :r="cfg.eyeR" fill="#fff" />

      <!-- 瞳孔（睁开时）—— 使用 transform 实现平滑追踪 -->
      <g v-if="!closed" class="pupil-group">
        <circle
          :cx="cfg.leftEyeX" :cy="cfg.eyeY"
          :r="pupilRx" :fill="cfg.eyeColor"
          :style="pupilStyle(cfg.leftEyeX, cfg.eyeY)"
        />
        <circle
          :cx="cfg.rightEyeX" :cy="cfg.eyeY"
          :r="pupilRx" :fill="cfg.eyeColor"
          :style="pupilStyle(cfg.rightEyeX, cfg.eyeY)"
        />
      </g>

      <!-- 闭眼线条 -->
      <template v-else>
        <line
          :x1="cfg.leftEyeX - cfg.eyeR" :y1="cfg.eyeY"
          :x2="cfg.leftEyeX + cfg.eyeR" :y2="cfg.eyeY"
          :stroke="cfg.eyeColor" stroke-width="2.5" stroke-linecap="round"
        />
        <line
          :x1="cfg.rightEyeX - cfg.eyeR" :y1="cfg.eyeY"
          :x2="cfg.rightEyeX + cfg.eyeR" :y2="cfg.eyeY"
          :stroke="cfg.eyeColor" stroke-width="2.5" stroke-linecap="round"
        />
      </template>

      <!-- 嘴巴 -->
      <path
        :d="mouthPath"
        :stroke="cfg.eyeColor"
        stroke-width="2" fill="none" stroke-linecap="round"
      />
    </svg>
  </div>
</template>

<script setup lang="ts">
import type { EyeOffset } from '@/composables/useLoginCharacters'

// ============================================================
// Character.vue — 单个卡通小人 SVG 组件
// 通过 cfg 配置颜色/尺寸，外部传入状态驱动动画
// ============================================================

/** 单个角色的视觉配置 */
export interface CharConfig {
  viewBox: string
  svgHeight: number
  bodyColor: string
  hatColor: string | null  // null = 无帽子
  shoeColor: string
  eyeColor: string
  bodyW: number
  bodyH: number
  bodyX: number
  bodyY: number
  headR: number
  headCY: number
  eyeR: number
  leftEyeX: number
  rightEyeX: number
  eyeY: number
  pupilMul: number      // 瞳孔追踪偏移倍率
  leftArmX: number
  rightArmX: number
  armY: number
  legLX: number
  legRX: number
  legY: number
}

const props = defineProps<{
  cfg: CharConfig
  closed: boolean
  eyeOffset: EyeOffset
  lookerActive: boolean
  isLooker: boolean        // 仅紫色角色为 true
  pupilRx: number
  mouthPath: string
  showArrow: boolean
  delay: string            // 呼吸动画延迟，如 '0.4s'
}>()

/** 瞳孔偏移 —— 紫色角色在偷看时额外向上偏移 5px */
function pupilStyle(_cx: number, _cy: number) {
  const yOff = (props.isLooker && props.lookerActive ? -5 : 0) + props.eyeOffset.ly * props.cfg.pupilMul
  const xOff = props.eyeOffset.lx * props.cfg.pupilMul
  return { transform: `translate(${xOff}px, ${yOff}px)` }
}
</script>

<style scoped>
/* ---- 呼吸动画 ---- */
.peepers-character {
  flex-shrink: 0;
  animation: breathe 3s ease-in-out infinite;
  animation-delay: v-bind(delay);
}

@keyframes breathe {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-2px); }
}

/* 箭头定位锚点 */
.char-purple {
  position: relative;
}

/* 角色平滑过渡 */
.character {
  transition: transform 0.3s ease;
  flex-shrink: 0;
}

/* 紫色小人"偷看"效果 */
.character.looker {
  transform: translateY(-16px);
}

/* 瞳孔平滑追踪 */
.pupil-group circle {
  transition: transform 0.15s ease-out;
}

/* 像素箭头 */
.pixel-arrow {
  position: absolute;
  bottom: calc(100% + 8px);
  left: 50%;
  transform: translateX(-50%);
  z-index: 2;
  animation: arrowBob 0.8s ease-in-out infinite;
  image-rendering: pixelated;
}

@keyframes arrowBob {
  0%, 100% { transform: translateX(-50%) translateY(0); }
  50% { transform: translateX(-50%) translateY(-6px); }
}
</style>
