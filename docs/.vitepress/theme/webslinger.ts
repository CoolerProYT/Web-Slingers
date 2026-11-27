// @ts-ignore
import raw from '../data/data.json'
import { withBase } from 'vitepress'

export interface Recipe {
  id: string
  type: string
  result: { id: string; count: number }
  pattern?: string[]
  key?: Record<string, string>
  ingredients?: string[]
  ingredient?: string
  cookingTime?: number
  template?: string
  base?: string
  addition?: string
}

export interface Stats {
  webRange: number
  costSwing: number
  costZip: number
  zipLandDrop: number
  maxFluid: number
  reloadCooldown: number
}

export const data = raw as unknown as {
  names: Record<string, string>
  textures: Record<string, string>
  recipes: Recipe[]
  stats: Stats
}

export function itemName(id: string): string {
  if (data.names[id]) return data.names[id]
  const path = id.replace(/^#/, '').split(':').pop() ?? id
  return path
    .split('_') // @ts-ignore
    .map((word) => (['of', 'the'].includes(word) ? word : word.charAt(0).toUpperCase() + word.slice(1)))
    .join(' ')
}

const VANILLA_ICONS = 'https://storage.googleapis.com/coolerpromc/textures'

export function itemIcon(id: string): string | null {
  if (data.textures[id]) return withBase(data.textures[id])
  // @ts-ignore
  const [namespace, path] = id.includes(':') ? id.split(':') : ['minecraft', id]
  if (namespace !== 'minecraft') return null
  return `${VANILLA_ICONS}/${namespace}/${path}.png`
}

export function seconds(ticks: number): string {
  const value = ticks / 20
  // @ts-ignore
  return Number.isInteger(value) ? `${value}` : value.toFixed(1)
}
