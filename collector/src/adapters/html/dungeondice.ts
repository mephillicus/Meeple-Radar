import * as cheerio from 'cheerio'
import type { DiscoveredProduct, HtmlSourceSpec } from './crawl.js'
import { collectLinks } from './links.js'
import type { TextFetcher } from '../http.js'

// dungeondice.it è dietro Cloudflare: il fetch di Node riceve 403 ("Just a moment…"),
// quindi la fonte è `headless` (fetchText dal fetcher dedicato: curl → reader Jina AI).
const SEEDS = [
  'https://www.dungeondice.it/445-ultime-novita',
  'https://www.dungeondice.it/445-ultime-novita?page=2',
  'https://www.dungeondice.it/445-ultime-novita?page=3',
  'https://www.dungeondice.it/445-ultime-novita?page=4',
]

export const GSNT_CATEGORY_URL =
  'https://www.giochisulnostrotavolo.it/category/generale/novita-editoriali/'

const MAX_GSNT_ARTICLES = 2
const PRODUCT_URL = /^https:\/\/www\.dungeondice\.it\/(?:[^/?#]+\/)?\d+-[^/?#]+\.html$/
const GSNT_NIU_ARTICLE_RE =
  /^https:\/\/www\.giochisulnostrotavolo\.it\/\d{4}\/\d{2}\/\d{2}\/niu-[^/?#]+\/?$/i

function cleanDungeonDiceUrl(rawHref: string): string | null {
  try {
    const u = new URL(rawHref)
    const clean = `${u.origin}${u.pathname}`
    return PRODUCT_URL.test(clean) ? clean : null
  } catch {
    return null
  }
}

export async function collectGsntDungeonDiceLinks(
  fetchText: TextFetcher,
  maxArticles: number = MAX_GSNT_ARTICLES,
): Promise<DiscoveredProduct[]> {
  let categoryHtml: string | null = null
  try {
    categoryHtml = await fetchText(GSNT_CATEGORY_URL)
  } catch {
    return []
  }
  if (!categoryHtml) return []

  const $cat = cheerio.load(categoryHtml)
  const articleUrls: string[] = []
  const seenArticles = new Set<string>()
  for (const el of $cat('a[href]').toArray()) {
    const href = $cat(el).attr('href')
    if (!href) continue
    let cleanArticle: string
    try {
      const u = new URL(href, GSNT_CATEGORY_URL)
      cleanArticle = `${u.origin}${u.pathname}`
    } catch {
      continue
    }
    if (!GSNT_NIU_ARTICLE_RE.test(cleanArticle)) continue
    if (seenArticles.has(cleanArticle)) continue
    seenArticles.add(cleanArticle)
    articleUrls.push(cleanArticle)
    if (articleUrls.length >= maxArticles) break
  }

  const out = new Map<string, DiscoveredProduct>()
  for (const articleUrl of articleUrls) {
    let articleHtml: string | null = null
    try {
      articleHtml = await fetchText(articleUrl)
    } catch {
      continue
    }
    if (!articleHtml) continue

    const $ = cheerio.load(articleHtml)
    for (const el of $('a[href*="dungeondice.it"]').toArray()) {
      const href = $(el).attr('href')
      if (!href) continue
      const cleanUrl = cleanDungeonDiceUrl(href)
      if (!cleanUrl) continue

      const linkText = $(el).text().trim()
      const isPreorder = /preordin/i.test(linkText) || $(el).closest('.niu-tile').length > 0
      const existing = out.get(cleanUrl)
      if (!existing) {
        out.set(cleanUrl, isPreorder ? { url: cleanUrl, availability: 'preordine' } : { url: cleanUrl })
      } else if (isPreorder && !existing.availability) {
        existing.availability = 'preordine'
      }
    }
  }
  return [...out.values()]
}

export const dungeondiceSpec: HtmlSourceSpec = {
  discover: async (fetchText) => {
    const directUrls = await collectLinks(fetchText, SEEDS, (url) => PRODUCT_URL.test(url))
    const merged = new Map<string, DiscoveredProduct>()
    for (const url of directUrls) {
      merged.set(url, { url })
    }

    const gsntItems = await collectGsntDungeonDiceLinks(fetchText)
    for (const item of gsntItems) {
      const existing = merged.get(item.url)
      if (!existing) {
        merged.set(item.url, item)
      } else if (item.availability && !existing.availability) {
        existing.availability = item.availability
      }
    }
    return [...merged.values()]
  },
}
