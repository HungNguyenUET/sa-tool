import { screen } from '@testing-library/react'
import { beforeEach, describe, expect, it } from 'vitest'
import { renderAt, stubApi } from '../test/render'

const post = {
  postId: 'p1',
  locale: 'vi',
  slug: 'thiet-ke-outbox',
  title: 'Thiết kế outbox',
  summary: 'Tóm tắt',
  tags: ['kafka'],
  publishedAt: '2026-11-29T08:00:00Z',
}

describe('public pages', () => {
  let calls: ReturnType<typeof stubApi>

  beforeEach(() => {
    calls = stubApi((url) => {
      if (url.startsWith('/api/v1/discovery/posts?')) return { items: [post], page: 0, size: 20, total: 1 }
      if (url === '/api/v1/discovery/posts/vi/thiet-ke-outbox') return { ...post, bodyMarkdown: '## Phần một\n\nNội dung' }
      return new Response('{}', { status: 404 })
    })
  })

  it('redirects / to /vi and lists published posts', async () => {
    renderAt('/')
    expect(await screen.findByRole('link', { name: 'Thiết kế outbox' })).toHaveAttribute('href', '/vi/posts/thiet-ke-outbox')
    expect(calls[0].url).toContain('locale=vi')
  })

  it('passes the search query to the API', async () => {
    renderAt('/vi?q=outbox')
    await screen.findByRole('link', { name: 'Thiết kế outbox' })
    expect(calls[0].url).toContain('q=outbox')
  })

  it('renders a post body as Markdown', async () => {
    renderAt('/vi/posts/thiet-ke-outbox')
    expect(await screen.findByRole('heading', { name: 'Phần một' })).toBeInTheDocument()
    expect(screen.getByRole('heading', { level: 1, name: 'Thiết kế outbox' })).toBeInTheDocument()
  })

  it('shows not found for an unknown slug', async () => {
    renderAt('/vi/posts/khong-co')
    expect(await screen.findByText('Không tìm thấy bài viết.')).toBeInTheDocument()
  })

  it('renders English UI under /en', async () => {
    renderAt('/en')
    expect(await screen.findByRole('heading', { name: 'Sharing system architecture designs' })).toBeInTheDocument()
  })
})
