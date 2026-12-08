<script setup lang="ts">
import { computed } from 'vue'
import { useGameStore } from '../stores/gameStore'
import { ELEMENT_META, ELEMENT_ORDER, OWNER_META, RULES } from '../game/constants'

const store = useGameStore()
const state = computed(() => store.game)
const c = computed(() => store.selectedContinent)

const upgradeCost = computed(() => (c.value ? RULES.upgradeCostBase * c.value.level : 0))
const canAct = computed(() => store.isPlayerTurn && !store.busy && (state.value?.playerAp ?? 0) > 0)

const prosperity = computed(() => {
  if (!c.value) {
    return 0
  }
  return (c.value.level - 1) * 20 + (c.value.owner !== 'NEUTRAL' ? 20 : 0) + c.value.prosperityBonus
})

function affordable(cost: number): boolean {
  return canAct.value && (state.value?.playerGold ?? 0) >= cost
}
</script>

<template>
  <aside v-if="c && state" class="pixel-panel continent-panel">
    <div class="panel-head">
      <h2>{{ c.nameCn }} <small class="muted">[{{ c.marker }}]</small></h2>
      <span class="owner-tag" :style="{ color: OWNER_META[c.owner].color }">
        {{ OWNER_META[c.owner].label }}
      </span>
    </div>

    <div class="stat-grid">
      <div><span>等级</span><b>Lv.{{ c.level }}/{{ RULES.maxLevel }}</b></div>
      <div><span>产金</span><b>{{ c.baseIncome * c.level }}/回合</b></div>
      <div><span>抵抗</span><b>{{ c.resistance }}</b></div>
      <div><span>繁荣</span><b>{{ prosperity }}</b></div>
    </div>

    <div class="influence-block">
      <div class="influence-row">
        <span>玩家影响力</span><b>{{ c.playerInfluence }}</b>
      </div>
      <div class="bar"><div class="bar__fill bar__fill--player" :style="{ width: `${c.playerInfluence}%` }"></div></div>
      <div class="influence-row">
        <span>AI 影响力</span><b>{{ c.aiInfluence }}</b>
      </div>
      <div class="bar"><div class="bar__fill bar__fill--ai" :style="{ width: `${c.aiInfluence}%` }"></div></div>
      <p class="muted">影响力满 100 且领先 20 即可易主，易主后重置为 30/0</p>
    </div>

    <div class="badges">
      <span v-if="c.shieldOwner" class="badge" :class="c.shieldOwner === 'PLAYER' ? 'badge--p' : 'badge--a'">
        水盾·{{ OWNER_META[c.shieldOwner].label }}
      </span>
      <span v-if="c.metalIncomeBuff" class="badge badge--gold">金系产金+20%</span>
      <span v-if="c.decayPlayer" class="badge badge--a">玩家火衰-{{ c.decayPlayer }}</span>
      <span v-if="c.decayAi" class="badge badge--p">AI火衰-{{ c.decayAi }}</span>
    </div>

    <div v-if="c.owner === 'PLAYER'" class="action-stack">
      <button
        class="pixel-btn pixel-btn--player"
        :disabled="!affordable(upgradeCost) || c.level >= RULES.maxLevel"
        @click="store.act('UPGRADE', c.code)"
      >
        升级大洲 Lv.{{ c.level }}→{{ c.level + 1 }}（{{ upgradeCost }} 金）
      </button>
      <button
        class="pixel-btn"
        :disabled="!affordable(RULES.fortifyCost)"
        @click="store.act('FORTIFY', c.code)"
      >
        加固防御（{{ RULES.fortifyCost }} 金：清对方15影响力）
      </button>
    </div>

    <div v-else class="action-stack">
      <h3>五行渗透</h3>
      <div class="element-grid">
        <button
          v-for="meta in ELEMENT_ORDER.map((k) => ELEMENT_META[k])"
          :key="meta.key"
          class="pixel-btn element-btn"
          :style="{ borderLeftColor: meta.color }"
          :disabled="!affordable(meta.cost)"
          :title="meta.hint"
          @click="store.act('INFILTRATE', c.code, meta.key)"
        >
          <span>{{ meta.label }} · {{ meta.action }}</span>
          <b>{{ meta.cost }} 金 / 力{{ meta.power }}</b>
          <small>{{ meta.hint }}</small>
        </button>
      </div>
      <p class="muted">相生连击 +20%，属性克制 AI 上回合 +25%，每个行动消耗 1 行动点</p>
    </div>
  </aside>
</template>

<style scoped>
.continent-panel {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.panel-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.owner-tag {
  font-size: 12px;
}

.stat-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 8px;
  font-size: 11px;
}

.stat-grid div {
  background: var(--panel-light);
  padding: 6px;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.influence-block {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.influence-row {
  display: flex;
  justify-content: space-between;
  font-size: 11px;
}

.action-stack {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.badges {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.badge {
  font-size: 9px;
  padding: 3px 6px;
  border: 2px solid var(--outline);
  background: var(--panel-light);
}

.badge--p {
  color: var(--player);
}

.badge--a {
  color: var(--ai);
}

.badge--gold {
  color: var(--gold);
}
</style>
