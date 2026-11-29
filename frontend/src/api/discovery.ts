import { apiFetch } from './client'

export interface PublicPostSummary {
  postId: string
  locale: string
  slug: string
  title: string
  summary: string | null
  tags: string[]
  publishedAt: string
}

export interface PublicPostDetail extends PublicPostSummary {
  bodyMarkdown: string
}

export interface Page<T> {
  items: T[]
  page: number
  size: number
  total: number
}

export function listPublicPosts(params: { locale: string; q?: string; tag?: string; page?: number }) {
  const search = new URLSearchParams({ locale: params.locale, page: String(params.page ?? 0) })
  if (params.q) search.set('q', params.q)
  if (params.tag) search.set('tag', params.tag)
  return apiFetch<Page<PublicPostSummary>>(`/api/v1/discovery/posts?${search}`)
}

export function getPublicPost(locale: string, slug: string) {
  return apiFetch<PublicPostDetail>(`/api/v1/discovery/posts/${locale}/${encodeURIComponent(slug)}`)
}
