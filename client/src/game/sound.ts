// Tiny WebAudio square-wave synth: retro SFX with zero binary assets.
let ctx: AudioContext | null = null
let muted = false

function audio(): AudioContext | null {
  if (muted) {
    return null
  }
  if (!ctx) {
    const Ctor = window.AudioContext ?? (window as unknown as { webkitAudioContext: typeof AudioContext }).webkitAudioContext
    if (!Ctor) {
      return null
    }
    ctx = new Ctor()
  }
  if (ctx.state === 'suspended') {
    void ctx.resume()
  }
  return ctx
}

function beep(freq: number, duration: number, type: OscillatorType = 'square', gainValue = 0.05, delay = 0): void {
  const ac = audio()
  if (!ac) {
    return
  }
  const osc = ac.createOscillator()
  const gain = ac.createGain()
  osc.type = type
  osc.frequency.value = freq
  gain.gain.setValueAtTime(gainValue, ac.currentTime + delay)
  gain.gain.exponentialRampToValueAtTime(0.0001, ac.currentTime + delay + duration)
  osc.connect(gain).connect(ac.destination)
  osc.start(ac.currentTime + delay)
  osc.stop(ac.currentTime + delay + duration)
}

export const sfx = {
  setMuted(value: boolean): void {
    muted = value
  },
  isMuted(): boolean {
    return muted
  },
  click(): void {
    beep(660, 0.06)
  },
  coin(): void {
    beep(880, 0.07)
    beep(1320, 0.1, 'square', 0.05, 0.07)
  },
  upgrade(): void {
    beep(523, 0.09)
    beep(659, 0.09, 'square', 0.05, 0.09)
    beep(784, 0.14, 'square', 0.05, 0.18)
  },
  error(): void {
    beep(180, 0.18, 'sawtooth', 0.04)
  },
  win(): void {
    ;[523, 659, 784, 1047].forEach((f, i) => beep(f, 0.16, 'square', 0.05, i * 0.13))
  }
}
