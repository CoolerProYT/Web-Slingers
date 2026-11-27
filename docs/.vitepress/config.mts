import { defineConfig } from 'vitepress'

// GitHub Pages serves a project site from /<repository>/. For a custom domain or a user site, build with DOCS_BASE=/.
const base = process.env.DOCS_BASE ?? '/WebSlinger/'

export default defineConfig({
  title: 'Web Slinger',
  description: 'Web shooters for Minecraft 26.3: swing, zip and reel your way around.',
  base,
  cleanUrls: true,
  srcExclude: ['README.md', 'scripts/**'],
  head: [['link', { rel: 'icon', type: 'image/png', href: `${base}icon.png` }]],
  themeConfig: {
    logo: { src: '/icon.png', alt: '' },
    nav: [
      { text: 'Guide', link: '/guide/getting-started' },
      { text: 'Swinging', link: '/guide/swinging' },
      { text: 'FAQ', link: '/faq' },
    ],
    sidebar: [
      {
        text: 'Guide',
        items: [
          { text: 'Getting started', link: '/guide/getting-started' },
          { text: 'Web Shooter', link: '/guide/web-shooter' },
          { text: 'Swinging & zipping', link: '/guide/swinging' },
          { text: 'Web fluid', link: '/guide/web-fluid' },
          { text: 'Fall damage', link: '/guide/fall-damage' },
          { text: 'Curios & Trinkets', link: '/guide/compat' },
        ],
      },
      { text: 'FAQ', link: '/faq' },
    ],
    search: { provider: 'local' },
    outline: { level: [2, 3] },
    footer: { message: 'Released under the MIT License.' },
  },
})
