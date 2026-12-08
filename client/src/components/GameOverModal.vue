<script setup lang="ts">
import { computed } from 'vue'
import { useGameStore } from '../stores/gameStore'
import type { Difficulty } from '../game/types'

const store = useGameStore()
const state = computed(() => store.game)

const playerWon = computed(() => state.value?.winner === 'PLAYER')
const playerLands = computed(() => state.value?.continents.filter((c) => c.owner === 'PLAYER').length ?? 0)
const aiLands = computed(() => state.value?.continents.filter((c) => c.owner === 'AI').length ?? 0)

function restart(): void {
  const difficulty: Difficulty = state.value?.difficulty ?? 'NORMAL'
  void store.createGame(difficulty)
}
</script>

<template>
  <div v-if="store.isFinished && state" class="overlay">
    <div class="pixel-panel overlay__card">
      <h2 :style="{ color: playerWon ? 'var(--player)' : 'var(--ai)' }">
        {{ playerWon ? '胜利！世界因你而富' : '失败，AI 占了上风' }}
      </h2>
      <p class="muted">用时 {{ state.turn }} 回合 · 控制大洲 {{ playerLands }} : {{ aiLands }}</p>
      <p style="line-height:1.9;font-size:12px">
        全球繁荣度 {{ Math.round(state.continents.reduce((a, c) => a + (c.level - 1) * 20 + (c.owner !== 'NEUTRAL' ? 20 : 0) + c.prosperityBonus, 0) / state.continents.length) }}%
      </p>
      <button class="pixel-btn pixel-btn--gold pixel-btn--big" @click="restart">再来一局</button>
    </div>
  </div>
</template>
