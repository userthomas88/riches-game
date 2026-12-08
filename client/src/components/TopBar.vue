<script setup lang="ts">
import { computed } from 'vue'
import { useGameStore } from '../stores/gameStore'
import { AI_SPRITE, PLAYER_SPRITE } from '../game/pixelSprites'
import { PIXEL_TEXTURE, RULES } from '../game/constants'
import PixelSprite from './PixelSprite.vue'

const store = useGameStore()
const state = computed(() => store.game!)

const prosperity = computed(() => {
  const continents = state.value.continents
  const sum = continents.reduce((acc, c) => {
    const base = (c.level - 1) * 20 + (c.owner !== 'NEUTRAL' ? 20 : 0) + c.prosperityBonus
    return acc + base
  }, 0)
  return continents.length ? Math.round(sum / continents.length) : 0
})

const playerLands = computed(() => state.value.continents.filter((c) => c.owner === 'PLAYER').length)
const aiLands = computed(() => state.value.continents.filter((c) => c.owner === 'AI').length)
const apPips = computed(() => Array.from({ length: RULES.apMax }, (_, i) => i < state.value.playerAp))
</script>

<template>
  <header class="pixel-panel topbar texture-frame" :style="{ '--texture-url': `url('${PIXEL_TEXTURE}')` }">
    <div class="topbar__identity">
      <div class="sprite-bounce"><PixelSprite :sprite="PLAYER_SPRITE" :scale="3" /></div>
      <div class="topbar__stat"><span>金币</span><b>{{ state.playerGold }}</b></div>
      <div class="topbar__stat">
        <span>行动点</span>
        <span>
          <i v-for="(on, i) in apPips" :key="i" class="ap-pip" :class="{ 'ap-pip--on': on }"></i>
        </span>
      </div>
    </div>

    <div class="topbar__center">
      <div class="topbar__stat">
        <span>回合</span><b>{{ state.turn }}/{{ RULES.maxTurns }}</b>
        <span class="muted">{{ state.phase === 'AI_TURN' ? 'AI 行动中…' : state.phase === 'FINISHED' ? '已结束' : '你的回合' }}</span>
      </div>
      <div class="topbar__stat" style="flex:1;min-width:160px">
        <span>全球繁荣</span>
        <div class="bar" style="flex:1">
          <div class="bar__fill bar__fill--gold" :style="{ width: `${prosperity}%` }"></div>
        </div>
        <b>{{ prosperity }}%</b>
      </div>
      <div class="topbar__stat">
        <span>大洲</span><b style="color:var(--player)">{{ playerLands }}</b>
        <span>:</span>
        <b style="color:var(--ai)">{{ aiLands }}</b>
      </div>
    </div>

    <div class="topbar__identity">
      <div class="topbar__stat"><span>AI 金币</span><b style="color:var(--ai)">{{ state.aiGold }}</b></div>
      <div class="sprite-bounce"><PixelSprite :sprite="AI_SPRITE" :scale="3" /></div>
      <button class="pixel-btn" @click="store.toggleMute()">{{ store.muted ? '音效关' : '音效开' }}</button>
      <button
        class="pixel-btn pixel-btn--gold pixel-btn--big"
        :disabled="!store.isPlayerTurn || store.busy"
        @click="store.endTurn()"
      >
        结束回合
      </button>
    </div>
  </header>
</template>

<style scoped>
.topbar__identity,
.topbar__center {
  display: flex;
  align-items: center;
  gap: 14px;
  flex-wrap: wrap;
}

.topbar__center {
  flex: 1;
}
</style>
