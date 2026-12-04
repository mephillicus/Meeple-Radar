import type { GameFinder, SourceKind } from '../types.js'
import type { Adapter } from '../run.js'
import { textFetcher, type HttpClient } from './http.js'
import { fetchShopifyProducts } from './shopify.js'
import { fetchGeminiProducts } from './gemini.js'
import { fetchNewsProducts } from './google-news.js'
import { fetchWooCommerceProducts } from './woocommerce.js'
import { fetchWordPressProducts } from './wordpress.js'
import { fetchRoundupProducts } from './roundups.js'
import { collectHtmlProducts } from './html/crawl.js'
import { HTML_SPECS } from './html/specs.js'
import { HEADLESS_SPECS } from './headless/specs.js'
import { getSharedFetcher } from './headless/fetch.js'

export function buildRegistry(http?: HttpClient, gameFinder?: GameFinder): Record<SourceKind, Adapter> {
  return {
    shopify: (source) =>
      fetchShopifyProducts(source.baseUrl, http, source.collection, undefined, {
        englishFilterParam: source.englishFilterParam,
      }),
    woocommerce: (source) => fetchWooCommerceProducts(source.baseUrl, 'EUR', http),
    wordpress: (source) => fetchWordPressProducts(source.baseUrl, http),
    html: async (source) => {
      const spec = HTML_SPECS[source.id]
      if (!spec) throw new Error(`nessuno spec HTML per la fonte "${source.id}"`)
      return collectHtmlProducts({ spec, fetchText: textFetcher(http) })
    },
    headless: async (source) => {
      const spec = HEADLESS_SPECS[source.id]
      if (!spec) throw new Error(`nessuno spec headless per la fonte "${source.id}"`)
      return collectHtmlProducts({ spec, fetchText: getSharedFetcher() })
    },
    gemini: (source) => fetchGeminiProducts(source, gameFinder),
    // Titoli da Google News RSS, poi estrazione dei giochi con Gemini senza ricerca web.
    news: (source) => fetchNewsProducts(source, gameFinder),
    // Roundup mensili houseofgames: scoperta da sitemap, parsing HTML deterministico.
    roundups: (source) => fetchRoundupProducts(source, gameFinder),
  }
}
