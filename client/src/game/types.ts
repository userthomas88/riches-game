// Mirrors the backend DTOs one-to-one. Only the API may replace these objects.
export type Owner = 'PLAYER' | 'AI' | 'NEUTRAL'
export type Phase = 'PLAYER_TURN' | 'AI_TURN' | 'FINISHED'
export type Element = 'METAL' | 'WOOD' | 'FIRE' | 'EARTH' | 'WATER'
export type ActionType = 'UPGRADE' | 'FORTIFY' | 'INFILTRATE'
export type Difficulty = 'NORMAL' | 'HARD'

export interface Continent {
  code: string
  nameCn: string
  marker: string
  x: number
  y: number
  baseIncome: number
  resistance: number
  level: number
  playerInfluence: number
  aiInfluence: number
  owner: Owner
  decayPlayer: number
  decayAi: number
  shieldOwner: Owner | null
  shieldExpiresTurn: number
  metalIncomeBuff: boolean
  prosperityBonus: number
}

export interface LogEntry {
  turn: number
  actor: Owner
  kind: string
  text: string
}

export interface GameState {
  id: string
  turn: number
  phase: Phase
  difficulty: Difficulty
  playerGold: number
  playerAp: number
  aiGold: number
  aiAp: number
  continents: Continent[]
  logs: LogEntry[]
  lastPlayerElement: Element | null
  lastAiElement: Element | null
  lastEvent: string | null
  winner: Owner | null
}

export interface ActionAck {
  state: GameState
  deduplicated: boolean
}

export interface ErrorResponse {
  code: string
  message: string
  retryable: boolean
  correlationId: string
}

export interface ActionRequest {
  actionId: string
  type: ActionType
  continentCode: string
  element?: Element | null
}
