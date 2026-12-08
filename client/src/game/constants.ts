import type { Element, Owner } from './types'

// ---- Resurrect-64 inspired retro palette -----------------------------------
export const PALETTE = {
  bg: '#14162b',
  panel: '#222544',
  panelLight: '#2e325c',
  ink: '#f4f4f4',
  muted: '#94a0b8',
  player: '#38b764',
  playerDark: '#257a47',
  ai: '#b13e53',
  aiDark: '#7a2f3a',
  gold: '#ffcd75',
  ap: '#41a6f6',
  outline: '#0d0f1e',
  wood: '#63c74d',
  fire: '#ef7d57',
  earth: '#d9a066',
  metal: '#ffcd75',
  water: '#41a6f6'
} as const

export const OWNER_META: Record<Owner, { label: string; color: string }> = {
  PLAYER: { label: '玩家', color: PALETTE.player },
  AI: { label: 'AI', color: PALETTE.ai },
  NEUTRAL: { label: '中立', color: PALETTE.muted }
}

export interface ElementMeta {
  key: Element
  label: string
  action: string
  cost: number
  power: number
  color: string
  hint: string
}

// Values duplicated from the backend Element enum (single API source of truth
// for enforcement; these drive button labels and disabled states).
export const ELEMENT_META: Record<Element, ElementMeta> = {
  METAL: {
    key: 'METAL', label: '金', action: '投资建厂', cost: 60, power: 18, color: PALETTE.metal,
    hint: '影响力+18，繁荣+8，本洲本回合产金+20%'
  },
  WOOD: {
    key: 'WOOD', label: '木', action: '法治共建', cost: 35, power: 12, color: PALETTE.wood,
    hint: '影响力+12，目标抵抗-8（下限5）'
  },
  FIRE: {
    key: 'FIRE', label: '火', action: '文化传播', cost: 25, power: 22, color: PALETTE.fire,
    hint: '影响力+22 速效，下回合衰减6'
  },
  EARTH: {
    key: 'EARTH', label: '土', action: '公益援助', cost: 45, power: 14, color: PALETTE.earth,
    hint: '影响力+14 不衰减，繁荣+12'
  },
  WATER: {
    key: 'WATER', label: '水', action: '治理交流', cost: 50, power: 10, color: PALETTE.water,
    hint: '影响力+10，对方下回合在该洲效果-30%'
  }
}

export const ELEMENT_ORDER: Element[] = ['METAL', 'WOOD', 'FIRE', 'EARTH', 'WATER']

export const RULES = {
  upgradeCostBase: 60,
  maxLevel: 5,
  fortifyCost: 40,
  apPerTurn: 3,
  apMax: 6,
  flipThreshold: 100,
  flipLead: 20,
  prosperityGoal: 80,
  winContinents: 4,
  maxTurns: 30
} as const

// ---- Generated bitmap assets (text_to_image endpoint, prompts recorded) ----
const imageUrl = (prompt: string, size: string): string =>
  `https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=${encodeURIComponent(prompt)}&image_size=${size}`

// Title key art: rival merchants, world map, five elements, retro palette.
export const TITLE_IMAGE = imageUrl(
  'retro 16-bit pixel art game title screen, two rival merchant characters facing off across a stylized world map, floating gold coins and five glowing element symbols wood fire earth metal water, deep navy night palette, crisp detailed pixels, key art',
  'landscape_16_9'
)

// Repeating pixel texture fused over panels and the map frame.
export const PIXEL_TEXTURE = imageUrl(
  'seamless retro pixel art texture, dark navy blue background with tiny gold coins stars and subtle dithering, 16-bit game UI panel pattern, crisp pixels, no text',
  'square'
)

// The base map is the project-provided 55map.png, pixelated at runtime.
export const MAP_IMAGE = '/assets/55map.png'
