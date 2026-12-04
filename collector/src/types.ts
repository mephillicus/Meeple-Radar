import { z } from 'zod'

export const SOURCE_KINDS = ['shopify', 'woocommerce', 'wordpress', 'html', 'headless', 'gemini', 'news', 'roundups'] as const
export type SourceKind = (typeof SOURCE_KINDS)[number]

export const RawProductSchema = z.object({
  externalId: z.string().min(1),
  title: z.string().min(1),
  url: z.string().url(),
  priceRaw: z.string().optional(),
  currencyRaw: z.string().optional(),
  minorUnitRaw: z.number().optional(),
  availabilityRaw: z.string().optional(),
  descriptionRaw: z.string().optional(),
  imageUrl: z.string().optional(),
  publishedAtRaw: z.string().optional(),
  releaseDateRaw: z.string().optional(),
  gameId: z.number().optional(),
  // Citazione VERBATIM verificata dal testo dell'articolo news (solo percorso articoli).
  articleDescription: z.string().optional(),
  // Editore della sezione dell'articolo roundup (fonte houseofgames): write-once su product.publisher.
  publisher: z.string().trim().min(1).nullish(),
})

export type RawProduct = z.infer<typeof RawProductSchema>

export type GameMatch = {
  gameId: number | null
  price: number | null
  currency: string | null
  releaseDate: string | null
  imageUrl: string | null
}

export type GameFinder = (normalizedTitle: string, publisherHint?: string) => Promise<GameMatch | null>

export type Listing = {
  sourceId: string
  externalId: string
  title: string
  url: string
  price: number | null
  currency: string | null
  availability: string | null
  releaseDate: string | null
  reprintDate?: string | null
  description: string | null
  imageUrl: string | null
  gameId: number | null
  // Vera da una fonte a data autorevole (es. dvgiochi "DA DEFINIRE"): la data
  // precedente su listing/product va azzerata, non conservata.
  clearReleaseDate?: boolean
}

export type Source = {
  id: string
  name: string
  kind: SourceKind
  baseUrl: string
  enabled: boolean
  collection?: string
  defaultPublisher?: string
  // Query param Shopify per filtrare i prodotti in lingua inglese (es. 'filter.p.m.custom.lingua_testo=Inglese')
  englishFilterParam?: string
}

export type SourceMetrics = {
  discoveredCount: number
  extractedCount: number
  durationMs: number
  httpErrorsByStatus: Record<string, number>
}
