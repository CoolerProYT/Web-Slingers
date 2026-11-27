// Pulls wiki data straight from the mod so the docs never drift from the game:
// datagen output (recipes, lang), the mod's item textures and a few gameplay numbers from the source.
// Run `./gradlew :neoforge:runData` first when the mod's data changes.
import { copyFileSync, existsSync, mkdirSync, readdirSync, readFileSync, writeFileSync } from 'node:fs'
import { basename, dirname, join } from 'node:path'
import { fileURLToPath } from 'node:url'

const docs = join(dirname(fileURLToPath(import.meta.url)), '..')
const root = join(docs, '..')
const generated = join(root, 'common/src/generated/resources')
const assets = join(root, 'common/src/main/resources/assets/webslinger')
const data = join(generated, 'data/webslinger')
const java = join(root, 'common/src/main/java/com/coolerpromc/webslinger')

if (!existsSync(generated)) {
  console.error(`No datagen output at ${generated}. Run ./gradlew :neoforge:runData first.`)
  process.exit(1)
}

const readJson = (file) => JSON.parse(readFileSync(file, 'utf8'))
const jsonFiles = (dir) => (existsSync(dir) ? readdirSync(dir).filter((f) => f.endsWith('.json')).sort() : [])

const lang = readJson(join(generated, 'assets/webslinger/lang/en_us.json'))

const names = {}
for (const [key, value] of Object.entries(lang)) {
  const match = key.match(/^(item|block)\.webslinger\.([a-z0-9_]+)$/)
  if (match) names[`webslinger:${match[2]}`] = value
}

// Mod item textures are served from public/items/.
const textures = {}
const itemTextures = join(assets, 'textures/item')
mkdirSync(join(docs, 'public/items'), { recursive: true })
for (const file of readdirSync(itemTextures).filter((f) => f.endsWith('.png'))) {
  copyFileSync(join(itemTextures, file), join(docs, 'public/items', file))
  textures[`webslinger:${basename(file, '.png')}`] = `/items/${file}`
}

const ingredient = (value) => {
  if (typeof value === 'string') return value
  if (Array.isArray(value)) return ingredient(value[0])
  if (value?.item) return value.item
  if (value?.tag) return `#${value.tag}`
  return '?'
}

const recipes = jsonFiles(join(data, 'recipe')).map((file) => {
  const json = readJson(join(data, 'recipe', file))
  const recipe = { id: `webslinger:${basename(file, '.json')}`, type: json.type, result: { id: json.result?.id, count: json.result?.count ?? 1 } }
  if (json.type === 'minecraft:crafting_shaped') {
    recipe.pattern = json.pattern
    recipe.key = Object.fromEntries(Object.entries(json.key).map(([symbol, value]) => [symbol, ingredient(value)]))
  } else if (json.type === 'minecraft:crafting_shapeless') {
    recipe.ingredients = json.ingredients.map(ingredient)
  }
  return recipe
})

// Gameplay numbers, read from the constants in the source.
const constant = (file, name) => {
  const match = readFileSync(join(java, file), 'utf8').match(new RegExp(`\\b${name}\\s*=\\s*([0-9.]+)`))
  if (!match) {
    console.error(`Could not find ${name} in ${file}.`)
    process.exit(1)
  }
  return Number(match[1])
}

const stats = {
  webRange: constant('swing/WebSwing.java', 'WEB_RANGE'),
  costSwing: constant('swing/WebSwing.java', 'COST_SWING'),
  costZip: constant('swing/WebSwing.java', 'COST_ZIP'),
  zipLandDrop: constant('swing/WebSwing.java', 'ZIP_LAND_DROP'),
  maxFluid: constant('component/ModDataComponents.java', 'MAX_FLUID'),
  reloadCooldown: constant('item/custom/WebShooterItem.java', 'RELOAD_COOLDOWN'),
}

mkdirSync(join(docs, '.vitepress/data'), { recursive: true })
writeFileSync(join(docs, '.vitepress/data/data.json'), JSON.stringify({ names, textures, recipes, stats }, null, 2))
console.log(`Synced ${recipes.length} recipes, ${Object.keys(textures).length} textures, ${Object.keys(stats).length} stats.`)
