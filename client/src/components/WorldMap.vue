<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useGameStore } from '../stores/gameStore'
import { MAP_IMAGE, OWNER_META, PALETTE, PIXEL_TEXTURE } from '../game/constants'
import type { Continent } from '../game/types'

const store = useGameStore()
const canvas = ref<HTMLCanvasElement | null>(null)

// Downsample width: lower = chunkier pixels. Height follows the source ratio.
const PIXEL_WIDTH = 192

onMounted(() => {
  const img = new Image()
  img.src = MAP_IMAGE
  img.onload = () => {
    const el = canvas.value
    if (!el) {
      return
    }
    const ratio = img.naturalHeight / img.naturalWidth
    el.width = PIXEL_WIDTH
    el.height = Math.round(PIXEL_WIDTH * ratio)
    const ctx = el.getContext('2d')
    if (!ctx) {
      return
    }
    ctx.imageSmoothingEnabled = false
    ctx.drawImage(img, 0, 0, el.width, el.height)
  }
})

function flagColor(c: Continent): string {
  if (c.owner === 'PLAYER') {
    return PALETTE.player
  }
  if (c.owner === 'AI') {
    return PALETTE.ai
  }
  return PALETTE.muted
}
</script>

<template>
  <div class="map-box texture-frame" :style="{ '--texture-url': `url('${PIXEL_TEXTURE}')` }">
    <canvas ref="canvas" alt="像素化世界地图"></canvas>

    <button
      v-for="c in store.game?.continents ?? []"
      :key="c.code"
      class="hotspot"
      :class="{ 'hotspot--selected': store.selectedCode === c.code }"
      :style="{ left: `${c.x}%`, top: `${c.y}%`, borderLeftColor: flagColor(c) }"
      @click="store.selectContinent(c.code)"
    >
      <span class="hotspot__flag" :style="{ background: flagColor(c) }"></span>
      <span class="hotspot__name">{{ c.nameCn }} <small class="hotspot__meta">[{{ c.marker }}]</small></span>
      <span class="hotspot__meta">Lv.{{ c.level }} · {{ OWNER_META[c.owner].label }} · 抗{{ c.resistance }}</span>
      <span class="mini-bar">
        <span class="mini-bar__p" :style="{ width: `${c.playerInfluence}%` }"></span>
        <span class="mini-bar__a" :style="{ width: `${c.aiInfluence}%` }"></span>
      </span>
    </button>
  </div>
</template>
