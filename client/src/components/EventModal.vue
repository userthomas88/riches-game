<script setup lang="ts">
import { useGameStore } from '../stores/gameStore'

const store = useGameStore()
</script>

<template>
  <div v-if="store.visibleEvent" class="overlay">
    <div class="pixel-panel overlay__card">
      <h2>随机事件</h2>
      <p style="line-height:2;font-size:13px">{{ store.visibleEvent }}</p>
      <button class="pixel-btn pixel-btn--gold pixel-btn--big" @click="store.dismissEvent()">知道了</button>
    </div>
  </div>
</template>
