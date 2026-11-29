import { apiFetch } from './client'

export type PublicationStatus = 'DRAFT' | 'PUBLISHED'

export interface Translation {
  locale: string
  slug: string
  title: string
  summary: string | null
  bodyMarkdown: string
  status: PublicationStatus
  publishedAt: string | null
  updatedAt: string
}

export interface AdminPost {
  id: string
  defaultLocale: string
  tags: string[]
  translations: Translation[]
  createdAt: string
  updatedAt: string
}

export interface AdminPostSummary {
  id: string
  translations: { locale: string; title: string; status: PublicationStatus }[]
  updatedAt: string
}

export interface TranslationInput {
  title: string
  slug?: string
  summary?: string
  bodyMarkdown: string
  tags: string[]
}

const BASE = '/api/v1/content/admin/posts'

export const listAdminPosts = () => apiFetch<AdminPostSummary[]>(BASE)

export const getAdminPost = (id: string) => apiFetch<AdminPost>(`${BASE}/${id}`)

export const createPost = (locale: string, input: TranslationInput) =>
  apiFetch<AdminPost>(BASE, { method: 'POST', body: JSON.stringify({ locale, ...input }) })

export const saveTranslation = (id: string, locale: string, input: TranslationInput) =>
  apiFetch<AdminPost>(`${BASE}/${id}/translations/${locale}`, { method: 'PUT', body: JSON.stringify(input) })

export const publishTranslation = (id: string, locale: string) =>
  apiFetch<AdminPost>(`${BASE}/${id}/translations/${locale}/publish`, { method: 'POST' })

export const unpublishTranslation = (id: string, locale: string) =>
  apiFetch<AdminPost>(`${BASE}/${id}/translations/${locale}/unpublish`, { method: 'POST' })
