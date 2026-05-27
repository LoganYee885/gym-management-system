<template>
  <div class="sakura-container" aria-hidden="true">
    <span
      v-for="p in petals"
      :key="p.id"
      class="sakura-petal"
      :style="p.style"
    ></span>
  </div>
</template>

<script setup lang="ts">
const count = 30
const petals = Array.from({ length: count }, (_, i) => {
  const left = Math.random() * 100
  const delay = Math.random() * 15
  const duration = 8 + Math.random() * 12
  const size = 10 + Math.random() * 16
  const sway = ((Math.random() - 0.5) * 150).toFixed(0)
  const petalOpacity = (0.3 + Math.random() * 0.4).toFixed(2)
  const rotation = Math.random() * 360

  return {
    id: i,
    style: {
      left: `${left}%`,
      animationDelay: `${delay.toFixed(1)}s`,
      animationDuration: `${duration.toFixed(1)}s`,
      width: `${size}px`,
      height: `${size}px`,
      '--petal-sway': `${sway}px`,
      '--petal-opacity': petalOpacity,
      transform: `rotate(${rotation}deg)`,
    },
  }
})
</script>

<style scoped>
.sakura-container {
  position: fixed;
  inset: 0;
  pointer-events: none;
  z-index: 0;
  overflow: hidden;
}

.sakura-petal {
  position: absolute;
  top: -30px;
  width: 14px;
  height: 14px;
  border-radius: 150% 0 150% 0;
  background: linear-gradient(135deg, #f8a5c2 0%, #fbc2d9 40%, #fad0dd 100%);
  animation: sakuraFall linear infinite;
}

@keyframes sakuraFall {
  0% {
    transform: translateY(-40px) translateX(0) rotate(0deg);
    opacity: 0;
  }
  3% {
    opacity: var(--petal-opacity, 0.6);
  }
  85% {
    opacity: var(--petal-opacity, 0.6);
  }
  100% {
    transform: translateY(calc(100vh + 60px)) translateX(var(--petal-sway, 40px)) rotate(720deg);
    opacity: 0;
  }
}
</style>
