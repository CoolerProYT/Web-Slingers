import DefaultTheme from 'vitepress/theme'
import type { Theme } from 'vitepress'
import ItemSlot from './components/ItemSlot.vue'
import RecipeCard from './components/RecipeCard.vue'
import Stat from './components/Stat.vue'
import './style.css'

export default {
  extends: DefaultTheme,
  enhanceApp({ app }) {
    app.component('ItemSlot', ItemSlot)
    app.component('RecipeCard', RecipeCard)
    app.component('Stat', Stat)
  },
} satisfies Theme
