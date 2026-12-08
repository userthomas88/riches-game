<script setup lang="ts">
import { computed } from 'vue'
import { useGameStore } from '../stores/gameStore'

const store = useGameStore()
const entries = computed(() => (store.game ? [...store.game.logs].reverse() : []))
</script>

<template>
  <section class="pixel-panel">
    <h3>战报日志</h3>
    <div class="log-panel">
      <p v-for="(log, i) in entries" :key="`${log.turn}-${i}`" :class="`log-line--${log.actor}`">
        [T{{ log.turn }}] {{ log.text }}
      </p>
      <p v-if="entries.length === 0" class="muted">暂无行动记录</p>
    </div>
  </section>
</template>
