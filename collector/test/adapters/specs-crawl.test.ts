import { expect, test } from 'vitest'
import { collectHtmlProducts } from '../../src/adapters/html/crawl.js'
import { dungeondiceSpec, GSNT_CATEGORY_URL } from '../../src/adapters/html/dungeondice.js'
import { collectLinks } from '../../src/adapters/html/links.js'

test('dungeondice collects product links (with or without category prefix) from its new-arrivals pages', async () => {
  const pages: Record<string, string> = {
    'https://www.dungeondice.it/445-ultime-novita': `<html><body>
      <a href="https://www.dungeondice.it/44937-barchette-papere-e-saponette.html">X</a>
      <a href="https://www.dungeondice.it/giochi-da-tavolo/44938-catan.html">Catan</a>
      <a href="https://www.dungeondice.it/445-ultime-novita?page=2">2</a>
      <a href="https://www.dungeondice.it/253-giochi-da-tavolo">Cat</a></body></html>`,
    'https://www.dungeondice.it/445-ultime-novita?page=2': `<html><body></body></html>`,
    'https://www.dungeondice.it/445-ultime-novita?page=3': `<html><body></body></html>`,
    'https://www.dungeondice.it/445-ultime-novita?page=4': `<html><body></body></html>`,
  }
  const urls = await dungeondiceSpec.discover(async (u) => pages[u] ?? null)
  expect(urls).toEqual([
    { url: 'https://www.dungeondice.it/44937-barchette-papere-e-saponette.html' },
    { url: 'https://www.dungeondice.it/giochi-da-tavolo/44938-catan.html' },
  ])
})

test('collectLinks retries a failed seed page once before skipping', async () => {
  const attempts: Record<string, number> = {}
  const fetchText = async (url: string) => {
    attempts[url] = (attempts[url] ?? 0) + 1
    if (url.endsWith('page=2') && attempts[url] === 1) return null
    return '<a href="https://www.dungeondice.it/123-gioco.html">G</a>'
  }
  const urls = await collectLinks(
    fetchText,
    ['https://www.dungeondice.it/445-ultime-novita?page=2'],
    (u) => u.endsWith('.html'),
    { retryDelayMs: 0 },
  )
  expect(attempts['https://www.dungeondice.it/445-ultime-novita?page=2']).toBe(2)
  expect(urls).toEqual(['https://www.dungeondice.it/123-gioco.html'])
})

test('dungeondice merges GSNT NIU monthly articles, strips ?dda query, and marks .niu-tile/Preordina as preordine', async () => {
  const pages: Record<string, string> = {
    'https://www.dungeondice.it/445-ultime-novita': `<html><body>
      <a href="https://www.dungeondice.it/44568-5-minute-one-piece.html">5 Minute</a>
    </body></html>`,
    'https://www.dungeondice.it/445-ultime-novita?page=2': '<html><body></body></html>',
    'https://www.dungeondice.it/445-ultime-novita?page=3': '<html><body></body></html>',
    'https://www.dungeondice.it/445-ultime-novita?page=4': '<html><body></body></html>',
    [GSNT_CATEGORY_URL]: `<html><body>
      <a href="https://www.giochisulnostrotavolo.it/2026/11/28/niu-novita-in-uscita-a-dicembre-2026/">Dicembre 2026</a>
      <a href="https://www.giochisulnostrotavolo.it/2026/10/31/niu-novita-in-uscita-a-novembre-2026/">Novembre 2026</a>
      <a href="https://www.giochisulnostrotavolo.it/2026/09/26/niu-novita-in-uscita-a-ottobre-2026/">Ottobre 2026</a>
    </body></html>`,
    'https://www.giochisulnostrotavolo.it/2026/11/28/niu-novita-in-uscita-a-dicembre-2026/': `<html><body>
      <article class="niu-game">
        <a class="niu-buy" href="https://www.dungeondice.it/44568-5-minute-one-piece.html?dda=Y26231">Acquista su DungeonDice</a>
        <a class="niu-buy" href="https://www.dungeondice.it/45921-7th-seal.html?dda=Y26231">Acquista su DungeonDice</a>
      </article>
      <article class="niu-tile">
        <a class="niu-buy" href="https://www.dungeondice.it/40051-acuarella.html?dda=Y26231">Preordina</a>
      </article>
    </body></html>`,
    'https://www.giochisulnostrotavolo.it/2026/10/31/niu-novita-in-uscita-a-novembre-2026/': `<html><body>
      <a class="niu-buy" href="https://www.dungeondice.it/44937-barchette-papere-e-saponette.html?dda=Y26231">Acquista</a>
    </body></html>`,
    'https://www.giochisulnostrotavolo.it/2026/09/26/niu-novita-in-uscita-a-ottobre-2026/': `<html><body>
      <a class="niu-buy" href="https://www.dungeondice.it/99999-troppo-vecchio.html?dda=Y26231">Acquista</a>
    </body></html>`,
  }

  const items = await dungeondiceSpec.discover(async (u) => pages[u] ?? null)
  expect(items).toEqual([
    { url: 'https://www.dungeondice.it/44568-5-minute-one-piece.html' },
    { url: 'https://www.dungeondice.it/45921-7th-seal.html' },
    { url: 'https://www.dungeondice.it/40051-acuarella.html', availability: 'preordine' },
    { url: 'https://www.dungeondice.it/44937-barchette-papere-e-saponette.html' },
  ])
})

test('collectHtmlProducts applies preordine discovery hint over generic schema.org/InStock', async () => {
  const pages: Record<string, string> = {
    'https://www.dungeondice.it/40051-acuarella.html': `<html><head>
      <script type="application/ld+json">{
        "@context":"https://schema.org","@type":"Product","name":"Acuarella","sku":"DD-40051",
        "offers":{"@type":"Offer","price":"29.90","priceCurrency":"EUR","availability":"https://schema.org/InStock"}
      }</script>
    </head><body></body></html>`,
  }

  const out = await collectHtmlProducts({
    spec: {
      discover: async () => [
        { url: 'https://www.dungeondice.it/40051-acuarella.html', availability: 'preordine' },
      ],
    },
    fetchText: async (u) => pages[u] ?? null,
    delayMs: 0,
  })
  expect(out).toHaveLength(1)
  expect(out[0]?.availabilityRaw).toBe('preordine')
})
