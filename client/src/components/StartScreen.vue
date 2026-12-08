<script setup lang="ts">
import { ref } from 'vue'
import { useGameStore } from '../stores/gameStore'
import { TITLE_IMAGE } from '../game/constants'
import type { Difficulty } from '../game/types'

const store = useGameStore()
const difficulty = ref<Difficulty>('NORMAL')

function start(): void {
  void store.createGame(difficulty.value)
}
</script>

<template>
  <div class="title-screen" :style="{ backgroundImage: `url('${TITLE_IMAGE}')` }">
    <div class="pixel-panel title-card">
      <h1>像素致富：六洲渗透</h1>
      <p class="muted">
        你掌控亚洲，AI 掌控北美洲。用<strong style="color:var(--gold)">金·木·水·火·土</strong>
        五种非暴力渗透——投资、法治、文化、公益、治理——让六大洲共同富裕，赢取影响力。
      </p>
      <ul class="muted" style="text-align:left;line-height:2">
        <li>每回合 3 行动点（可囤积至 6），升级己方大洲提升产金</li>
        <li>影响力满 100 且领先 20 即可让大洲易主</li>
        <li>先占 4 洲获胜，或在 30 回合内冲刺全球繁荣度 80%</li>
      </ul>
      <div class="difficulty-row">
        <label>
          <input type="radio" value="NORMAL" v-model="difficulty" />
          普通（AI 收入 +10%）
        </label>
        <label>
          <input type="radio" value="HARD" v-model="difficulty" />
          困难（AI 收入 +25%，会五行反制）
        </label>
      </div>
      <button class="pixel-btn pixel-btn--gold pixel-btn--big" :disabled="store.busy" @click="start">
        {{ store.busy ? '创建中…' : '开始游戏' }}
      </button>
      <p v-if="store.errorMessage" class="error-banner">{{ store.errorMessage }}</p>
    </div>
  </div>
</template>

<style scoped>
.title-card {
  display: flex;
  flex-direction: column;
  gap: 12px;
  align-items: center;
  padding: 24px;
}

.difficulty-row {
  display: flex;
  gap: 18px;
  flex-wrap: wrap;
  justify-content: center;
  font-size: 11px;
}

.difficulty-row label {
  display: flex;
  align-items: center;
  gap: 6px;
}

ul {
  margin: 0;
  padding-left: 18px;
}
</style>
