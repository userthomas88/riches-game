import type { ActionAck, ActionRequest, Difficulty, ErrorResponse, GameState } from '../game/types'

const BASE = '/api/v1'

async function request<T>(path: string, init?: RequestInit): Promise<T> {
  const response = await fetch(`${BASE}${path}`, {
    headers: { 'Content-Type': 'application/json' },
    ...init
  })
  if (!response.ok) {
    let body: ErrorResponse | null = null
    try {
      body = (await response.json()) as ErrorResponse
    } catch {
      body = null
    }
    throw new ApiError(
      body?.code ?? 'NETWORK_ERROR',
      body?.message ?? `请求失败（HTTP ${response.status}）`,
      body?.retryable ?? true,
      body?.correlationId ?? null
    )
  }
  return (await response.json()) as T
}

export class ApiError extends Error {
  constructor(
    readonly code: string,
    message: string,
    readonly retryable: boolean,
    readonly correlationId: string | null
  ) {
    super(message)
    this.name = 'ApiError'
  }
}

export const api = {
  createGame(difficulty: Difficulty): Promise<GameState> {
    return request<GameState>('/games', {
      method: 'POST',
      body: JSON.stringify({ difficulty })
    })
  },

  getGame(id: string): Promise<GameState> {
    return request<GameState>(`/games/${id}`)
  },

  postAction(id: string, action: ActionRequest): Promise<ActionAck> {
    return request<ActionAck>(`/games/${id}/actions`, {
      method: 'POST',
      body: JSON.stringify(action)
    })
  },

  endTurn(id: string, actionId: string): Promise<ActionAck> {
    return request<ActionAck>(`/games/${id}/end-turn`, {
      method: 'POST',
      body: JSON.stringify({ actionId })
    })
  }
}

export function newActionId(): string {
  if (typeof crypto !== 'undefined' && 'randomUUID' in crypto) {
    return crypto.randomUUID()
  }
  return `act-${Date.now()}-${Math.random().toString(16).slice(2)}`
}
