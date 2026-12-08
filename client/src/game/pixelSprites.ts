// Hand-authored 16x16 pixel matrices. '.' = transparent, other chars map to
// palette keys. Two frames each for the idle animation; no binary assets.

export interface PixelSprite {
  frames: string[][]
  palette: Record<string, string>
}

const PLAYER_PALETTE: Record<string, string> = {
  k: '#0d0f1e', // outline
  s: '#f4b28a', // skin
  g: '#38b764', // green hat / hands
  d: '#257a47',
  b: '#41a6f6', // tunic
  y: '#ffcd75', // gold belt
  w: '#f4f4f4'
}

const AI_PALETTE: Record<string, string> = {
  k: '#0d0f1e', // outline
  m: '#94a0b8', // metal
  l: '#c6d0e0', // light metal
  r: '#ef5350', // red eye
  e: '#7a2f3a', // dim eye
  c: '#41a6f6', // cyan core
  p: '#a05cb0'  // antenna
}

export const PLAYER_SPRITE: PixelSprite = {
  palette: PLAYER_PALETTE,
  frames: [
    [
      '................',
      '.....gggggg.....',
      '....gggggggg....',
      '...gggggggggg...',
      '....kkkkkkkk....',
      '....ssssssss....',
      '..sssksssksss...',
      '..ssssssssssss..',
      '...ssssssssss...',
      '....bbbbbbbb....',
      '..g.bbbbbbbb.g..',
      '..ggbbbbbbbbgg..',
      '...bbbbbbbbbb...',
      '...bbbyybbbbb...',
      '....bbbbbbbb....',
      '....kkk..kkk....'
    ],
    [
      '................',
      '.....gggggg.....',
      '....gggggggg....',
      '...gggggggggg...',
      '....kkkkkkkk....',
      '....ssssssss....',
      '..sssksssksss...',
      '..ssssssssssss..',
      '...ssssssssss...',
      '....bbbbbbbb....',
      '...g.bbbbbb.g...',
      '..gg.bbbbbb.gg..',
      '...bbbbbbbbbb...',
      '...bbbyybbbbb...',
      '....bbbbbbbb....',
      '....kkk..kkk....'
    ]
  ]
}

export const AI_SPRITE: PixelSprite = {
  palette: AI_PALETTE,
  frames: [
    [
      '.......pp.......',
      '.......kk.......',
      '....kkkkkkkk....',
      '...kmmmmmmmmk...',
      '...kmrrrrrrmk...',
      '...kmmmmmmmmk...',
      '....kkkkkkkk....',
      '...kllllllllk...',
      '..kmmmmmmmmmmk..',
      '..kmmmmcmmmmk...',
      '..kmmmmmmmmmmk..',
      '...kmmmmmmmmk...',
      '....kkkkkkkk....',
      '...mmk....kmm...',
      '...mmk....kmm...',
      '...kkk....kkk...'
    ],
    [
      '.......pp.......',
      '.......kk.......',
      '....kkkkkkkk....',
      '...kmmmmmmmmk...',
      '...kmeeeeeemk...',
      '...kmmmmmmmmk...',
      '....kkkkkkkk....',
      '...kllllllllk...',
      '..kmmmmmmmmmmk..',
      '..kmmmmcmmmmk...',
      '..kmmmmmmmmmmk..',
      '...kmmmmmmmmk...',
      '....kkkkkkkk....',
      '...mmk....kmm...',
      '...mmk....kmm...',
      '...kkk....kkk...'
    ]
  ]
}
