<script setup lang="ts">
import { useGameStore } from './stores/gameStore'
import StartScreen from './components/StartScreen.vue'
import TopBar from './components/TopBar.vue'
import WorldMap from './components/WorldMap.vue'
import ContinentPanel from './components/ContinentPanel.vue'
import ActionLog from './components/ActionLog.vue'
import EventModal from './components/EventModal.vue'
import GameOverModal from './components/GameOverModal.vue'

const store = useGameStore()
</script>

<template>
  <StartScreen v-if="!store.game" />

  <div v-else class="shell">
    <TopBar />

    <p v-if="store.errorMessage" class="error-banner">
      {{ store.errorMessage }}
      <button class="pixel-btn" style="margin-left:8px;padding:2px 8px" @click="store.clearError()">×</button>
    </p>

    <main class="game-grid">
      <WorldMap />
      <div style="display:flex;flex-direction:column;gap:12px">
        <ContinentPanel />
        <ActionLog />
      </div>
    </main>

    <footer class="muted" style="text-align:center">
      点击地图热点选择大洲 · 五行相生：木→火→土→金→水→木 · 相克：金克木·木克土·土克水·水克火·火克金
    </footer>

    <EventModal />
    <GameOverModal />
  </div>
</template>
