<script setup lang="ts">
import { onBeforeUnmount, onMounted, ref, watch } from 'vue'
import type { PixelSprite } from '../game/pixelSprites'

const props = withDefaults(defineProps<{
  sprite: PixelSprite
  scale?: number
  animate?: boolean
}>(), {
  scale: 4,
  animate: true
})

const canvas = ref<HTMLCanvasElement | null>(null)
let frame = 0
let timer: number | null = null

function draw(): void {
  const el = canvas.value
  if (!el) {
    return
  }
  const matrix = props.sprite.frames[frame % props.sprite.frames.length]
  const size = 16 * props.scale
  el.width = size
  el.height = size
  const ctx = el.getContext('2d')
  if (!ctx) {
    return
  }
  ctx.imageSmoothingEnabled = false
  ctx.clearRect(0, 0, size, size)
  matrix.forEach((row, y) => {
    for (let x = 0; x < row.length; x++) {
      const ch = row[x]
      if (ch === '.') {
        continue
      }
      ctx.fillStyle = props.sprite.palette[ch] ?? '#ff00ff'
      ctx.fillRect(x * props.scale, y * props.scale, props.scale, props.scale)
    }
  })
}

function start(): void {
  stop()
  if (props.animate && props.sprite.frames.length > 1) {
    timer = window.setInterval(() => {
      frame += 1
      draw()
    }, 480)
  }
}

function stop(): void {
  if (timer !== null) {
    window.clearInterval(timer)
    timer = null
  }
}

onMounted(() => {
  draw()
  start()
})

watch(() => props.sprite, () => {
  frame = 0
  draw()
})

onBeforeUnmount(stop)
</script>

<template>
  <canvas ref="canvas" class="pixel-sprite" role="img" aria-label="pixel sprite"></canvas>
</template>

<style scoped>
.pixel-sprite {
  image-rendering: pixelated;
  display: block;
}
</style>
