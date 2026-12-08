import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import { api, newActionId } from '../api/client'
import { sfx } from '../game/sound'
import type { ActionType, Continent, Difficulty, Element, GameState } from '../game/types'

/**
 * Single state source. The store never mutates server state locally:
 * every action is POSTed and the returned snapshot replaces the state.
 */
export const useGameStore = defineStore('game', () => {
  const game = ref<GameState | null>(null)
  const selectedCode = ref<string | null>(null)
  const busy = ref(false)
  const errorMessage = ref<string | null>(null)
  const eventSeenTurn = ref(0)
  const muted = ref(false)

  const selectedContinent = computed<Continent | null>(() => {
    if (!game.value || !selectedCode.value) {
      return null
    }
    return game.value.continents.find((c) => c.code === selectedCode.value) ?? null
  })

  const isPlayerTurn = computed(() => game.value?.phase === 'PLAYER_TURN')
  const isFinished = computed(() => game.value?.phase === 'FINISHED')

  const visibleEvent = computed<string | null>(() => {
    const state = game.value
    if (!state || !state.lastEvent) {
      return null
    }
    return eventSeenTurn.value < state.turn || state.phase === 'FINISHED' ? state.lastEvent : null
  })

  async function createGame(difficulty: Difficulty): Promise<void> {
    busy.value = true
    errorMessage.value = null
    try {
      game.value = await api.createGame(difficulty)
      selectedCode.value = game.value.continents[0]?.code ?? null
      eventSeenTurn.value = 0
      sfx.coin()
    } catch (e) {
      reportError(e)
    } finally {
      busy.value = false
    }
  }

  async function act(type: ActionType, continentCode: string, element: Element | null = null): Promise<void> {
    const state = game.value
    if (!state || busy.value || !isPlayerTurn.value) {
      return
    }
    busy.value = true
    errorMessage.value = null
    try {
      const ack = await api.postAction(state.id, {
        actionId: newActionId(),
        type,
        continentCode,
        element
      })
      game.value = ack.state
      if (!ack.deduplicated) {
        if (type === 'UPGRADE') {
          sfx.upgrade()
        } else {
          sfx.coin()
        }
      }
    } catch (e) {
      reportError(e)
    } finally {
      busy.value = false
    }
  }

  async function endTurn(): Promise<void> {
    const state = game.value
    if (!state || busy.value || !isPlayerTurn.value) {
      return
    }
    busy.value = true
    errorMessage.value = null
    try {
      const ack = await api.endTurn(state.id, newActionId())
      game.value = ack.state
      sfx.click()
      if (game.value.winner) {
        sfx.win()
      }
    } catch (e) {
      reportError(e)
    } finally {
      busy.value = false
    }
  }

  function selectContinent(code: string): void {
    selectedCode.value = code
    sfx.click()
  }

  function dismissEvent(): void {
    if (game.value) {
      eventSeenTurn.value = game.value.turn
    }
  }

  function toggleMute(): void {
    muted.value = !muted.value
    sfx.setMuted(muted.value)
  }

  function clearError(): void {
    errorMessage.value = null
  }

  function reportError(e: unknown): void {
    errorMessage.value = e instanceof Error ? e.message : '未知错误'
    sfx.error()
  }

  return {
    game,
    selectedCode,
    selectedContinent,
    busy,
    errorMessage,
    muted,
    isPlayerTurn,
    isFinished,
    visibleEvent,
    createGame,
    act,
    endTurn,
    selectContinent,
    dismissEvent,
    toggleMute,
    clearError
  }
})
