import { RawProductSchema, type RawProduct } from '../types.js'
import { defaultFetch, textFetcher, type HttpClient, type TextFetcher } from './http.js'
import { createMinIntervalLimiter } from './relay.js'
import { extractReleaseDate } from '../normalize.js'
import { htmlToText } from '../text.js'
import * as cheerio from 'cheerio'

const PREORDER_AVAILABILITY = 'preordine'
export const DEFAULT_HTML_DELAY_MS = 250
export const PREORDER_SIGNAL_RE = /pre-?order|preordin|uscita|day[\s-]?one|arrivo/i

const NON_BOARDGAME_PRODUCT_TYPE_RE =
  /\b(?:sleeves?|bustin[ae]|playmats?|gift\s*cards?|buon[oi]\s*regalo|accessori(?:o)?|manga|fumett[io]|dadi|cancelleria)\b/i

const HTML_DATE_CONTAINERS = [
  '.bh-preordine-avviso',
  '.product-single',
  '.product-info',
  '.product',
  'main',
  '#MainContent',
]

type ShopifyProduct = {
  id: number | string
  title?: string
  handle?: string
  product_type?: string
  body_html?: string
  tags?: string[] | string
  published_at?: string
  images?: { src?: string }[]
  variants?: { price?: string; available?: boolean }[]
}

export type ShopifyFetchOptions = {
  htmlDelayMs?: number
  sleep?: (ms: number) => Promise<void>
  maxRetries?: number
  baseDelayMs?: number
  englishFilterParam?: string
}

const PAGE_SIZE = 250
const MAX_ENGLISH_FILTER_PAGES = 100
const USCITA_TAG_RE = /^uscita\s*:\s*(\d{1,4})([-\/])(\d{1,2})\2(\d{1,4})$/i
const PRODUCT_GRID_LINK_SELECTOR =
  '#main-collection-product-grid a[href*="/products/"], #product-grid a[href*="/products/"], .productListing a[href*="/products/"]'
const PRODUCT_HANDLE_RE = /\/products\/([^/?#]+)/
const TITLE_ENGLISH_EDITION_RE = /\b(?:edizione\s+inglese|ed\.?\s*inglese|english|eng)\b/i
const ITALIAN_OR_NEUTRAL_LANG_RE = /italiano|italian|multilingu|indipendente/i
const ENGLISH_LANG_RE = /\b(?:inglese|english)\b/i

function toValidIsoDate(year: number, month: number, day: number): string | undefined {
  if (month < 1 || month > 12 || day < 1 || day > 31) return undefined
  const d = new Date(Date.UTC(year, month - 1, day))
  if (
    d.getUTCFullYear() !== year ||
    d.getUTCMonth() + 1 !== month ||
    d.getUTCDate() !== day
  ) {
    return undefined
  }
  return `${String(year).padStart(4, '0')}-${String(month).padStart(2, '0')}-${String(day).padStart(2, '0')}`
}

export function extractReleaseDateFromTags(tags?: string[] | string): string | undefined {
  if (!tags) return undefined
  const list = (Array.isArray(tags) ? tags : tags.split(','))
    .map((t) => t.trim())
    .filter(Boolean)

  for (const tag of list) {
    const m = USCITA_TAG_RE.exec(tag)
    if (!m) continue
    const [, p1, sep, p2, p3] = m
    if (p1.length === 4) {
      const iso = toValidIsoDate(Number(p1), Number(p2), Number(p3))
      if (iso) return iso
    } else if (p3.length === 4) {
      const a = Number(p1)
      const b = Number(p2)
      const year = Number(p3)
      const [month, day] =
        sep === '/'
          ? b > 12 && a <= 12
            ? [a, b]
            : [b, a]
          : a > 12 && b <= 12
            ? [b, a]
            : [a, b]
      const iso = toValidIsoDate(year, month, day)
      if (iso) return iso
    }
  }
  return undefined
}

function isFutureIso(iso: string, now: Date): boolean {
  const d = new Date(`${iso}T00:00:00Z`)
  return d > now
}

export function hasPreorderSignal(product: Pick<ShopifyProduct, 'title' | 'body_html' | 'tags'>): boolean {
  const tagsText = Array.isArray(product.tags) ? product.tags.join(' ') : (product.tags ?? '')
  return (
    PREORDER_SIGNAL_RE.test(product.title ?? '') ||
    PREORDER_SIGNAL_RE.test(htmlToText(product.body_html) ?? '') ||
    PREORDER_SIGNAL_RE.test(tagsText)
  )
}

export function applyEnglishEditionSuffix(title: string, isEnglish: boolean): string {
  const trimmed = title.trim()
  if (!isEnglish || !trimmed) return title
  if (TITLE_ENGLISH_EDITION_RE.test(trimmed)) return title
  return `${trimmed} (EDIZIONE INGLESE)`
}

export function detectEnglishFromProductHtml($: cheerio.CheerioAPI): boolean {
  let sawEnglish = false
  let sawItalianOrNeutral = false

  $('[data-tip]').each((_, el) => {
    const tip = $(el).attr('data-tip') ?? ''
    if (!/lingua/i.test(tip)) return
    if (ITALIAN_OR_NEUTRAL_LANG_RE.test(tip)) sawItalianOrNeutral = true
    if (ENGLISH_LANG_RE.test(tip)) sawEnglish = true
  })

  $('small').each((_, el) => {
    if ($(el).text().trim().toLowerCase() !== 'lingua') return
    const siblingText = $(el).parent().find('b, strong').text().trim()
    if (!siblingText) return
    if (ITALIAN_OR_NEUTRAL_LANG_RE.test(siblingText)) sawItalianOrNeutral = true
    if (ENGLISH_LANG_RE.test(siblingText)) sawEnglish = true
  })

  return sawEnglish && !sawItalianOrNeutral
}

export async function fetchEnglishHandlesFromFilter(
  base: string,
  collection: string | undefined,
  englishFilterParam: string,
  fetchText: TextFetcher,
  acquireHtmlSlot: () => Promise<void>,
): Promise<Set<string>> {
  const handles = new Set<string>()
  const collectionPath = collection
    ? `/collections/${encodeURIComponent(collection)}`
    : '/collections/all'
  const sep = englishFilterParam.includes('?') ? '&' : '?'

  for (let page = 1; page <= MAX_ENGLISH_FILTER_PAGES; page++) {
    try {
      await acquireHtmlSlot()
      const html = await fetchText(`${base}${collectionPath}${sep}${englishFilterParam}&page=${page}`)
      if (!html) break
      const $ = cheerio.load(html)
      const pageHandles = new Set<string>()
      $(PRODUCT_GRID_LINK_SELECTOR).each((_, el) => {
        const href = $(el).attr('href') ?? ''
        const m = PRODUCT_HANDLE_RE.exec(href)
        if (m?.[1]) pageHandles.add(m[1])
      })
      if (pageHandles.size === 0) break
      let added = 0
      for (const h of pageHandles) {
        if (!handles.has(h)) {
          handles.add(h)
          added++
        }
      }
      if (added === 0) break
    } catch {
      break
    }
  }
  return handles
}

async function extractHtmlDetails(
  url: string,
  fetchText: TextFetcher,
  acquireHtmlSlot: () => Promise<void>,
): Promise<{ releaseDate?: string; isEnglish: boolean }> {
  try {
    await acquireHtmlSlot()
    const html = await fetchText(url)
    if (!html) return { isEnglish: false }
    const $ = cheerio.load(html)
    const isEnglish = detectEnglishFromProductHtml($)
    $('script, style, noscript, header, nav, footer').remove()
    for (const selector of HTML_DATE_CONTAINERS) {
      const el = $(selector)
      if (el.length === 0) continue
      const date = extractReleaseDate(el.text())
      if (date) return { releaseDate: date, isEnglish }
    }
    const bodyText = $('body').length > 0 ? $('body').text() : $.text()
    return { releaseDate: extractReleaseDate(bodyText) ?? undefined, isEnglish }
  } catch {
    return { isEnglish: false }
  }
}

export async function extractDateFromHtml(
  url: string,
  fetchText: TextFetcher,
  acquireHtmlSlot: () => Promise<void>,
): Promise<string | undefined> {
  const { releaseDate } = await extractHtmlDetails(url, fetchText, acquireHtmlSlot)
  return releaseDate
}

export async function fetchShopifyProducts(
  baseUrl: string,
  http: HttpClient = defaultFetch,
  collection?: string,
  now: Date = new Date(),
  opts?: ShopifyFetchOptions,
): Promise<RawProduct[]> {
  const base = baseUrl.replace(/\/+$/, '')
  const isPreordini = collection === 'preordini'
  const path = collection
    ? `/collections/${encodeURIComponent(collection)}/products.json`
    : '/products.json'

  const retryOpts = {
    sleep: opts?.sleep,
    maxRetries: opts?.maxRetries,
    baseDelayMs: opts?.baseDelayMs,
  }
  const fetchHtmlText = textFetcher(http, retryOpts)
  const fetchJsonText = textFetcher(
    async (url, headers) => {
      const res = await http(url, headers)
      return {
        status: res.status,
        headers: res.headers,
        json: () => res.json(),
        text: async () => {
          if (typeof res.text === 'function') {
            const text = await res.text()
            if (text) return text
          }
          if (typeof res.json === 'function') {
            const json = await res.json()
            return json === undefined ? '' : JSON.stringify(json)
          }
          return ''
        },
      }
    },
    retryOpts,
  )
  const htmlDelayMs = opts?.htmlDelayMs ?? DEFAULT_HTML_DELAY_MS
  const acquireHtmlSlot = createMinIntervalLimiter({
    minIntervalMs: htmlDelayMs,
    sleep: opts?.sleep,
  })

  const englishHandles = opts?.englishFilterParam
    ? await fetchEnglishHandlesFromFilter(
        base,
        collection,
        opts.englishFilterParam,
        fetchHtmlText,
        acquireHtmlSlot,
      )
    : null

  const out: RawProduct[] = []
  for (let page = 1; ; page++) {
    const rawJson = await fetchJsonText(`${base}${path}?limit=${PAGE_SIZE}&page=${page}`)
    if (!rawJson) break
    let body: { products?: ShopifyProduct[] } | null = null
    try {
      body = JSON.parse(rawJson) as { products?: ShopifyProduct[] } | null
    } catch {
      break
    }
    const products = Array.isArray(body?.products) ? body!.products! : []
    if (products.length === 0) break
    for (const p of products) {
      if (p.product_type && NON_BOARDGAME_PRODUCT_TYPE_RE.test(p.product_type)) continue

      const variant = p.variants?.find((v) => v.available === true) ?? p.variants?.[0]
      const available = variant?.available
      const handle = p.handle ?? ''
      let isEnglish = Boolean(handle && englishHandles?.has(handle))

      let releaseDateRaw =
        extractReleaseDateFromTags(p.tags) ??
        extractReleaseDate(htmlToText(p.body_html) ?? undefined) ??
        undefined

      if (!releaseDateRaw && (isPreordini || (available !== false && hasPreorderSignal(p)))) {
        if (handle) {
          const htmlDetails = await extractHtmlDetails(
            `${base}/products/${handle}`,
            fetchHtmlText,
            acquireHtmlSlot,
          )
          if (htmlDetails.releaseDate) releaseDateRaw = htmlDetails.releaseDate
          if (htmlDetails.isEnglish) isEnglish = true
        }
      }

      let availabilityRaw: string | undefined
      if (available === false) {
        availabilityRaw = 'false'
      } else if (isPreordini || (releaseDateRaw && isFutureIso(releaseDateRaw, now))) {
        availabilityRaw = PREORDER_AVAILABILITY
      } else {
        availabilityRaw = available === undefined ? undefined : String(available)
      }

      const title = applyEnglishEditionSuffix(p.title ?? '', isEnglish)

      const parsed = RawProductSchema.safeParse({
        externalId: String(p.id),
        title,
        url: `${base}/products/${handle}`,
        priceRaw: variant?.price,
        currencyRaw: 'EUR',
        availabilityRaw,
        descriptionRaw: p.body_html,
        imageUrl: p.images?.[0]?.src,
        publishedAtRaw: p.published_at,
        releaseDateRaw,
      })
      if (parsed.success) out.push(parsed.data)
    }
    if (products.length < PAGE_SIZE) break
  }
  return out
}
