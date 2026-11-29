import { fireEvent, screen, waitFor } from '@testing-library/react'
import { describe, expect, it } from 'vitest'
import { renderAt, stubApi } from '../../test/render'

const saved = {
  id: 'post-1',
  defaultLocale: 'vi',
  tags: ['kafka', 'outbox'],
  translations: [
    {
      locale: 'vi',
      slug: 'bai-dau-tien',
      title: 'Bài đầu tiên',
      summary: '',
      bodyMarkdown: 'Xin chào',
      status: 'DRAFT',
      publishedAt: null,
      updatedAt: '2026-11-29T08:00:00Z',
    },
  ],
  createdAt: '2026-11-29T08:00:00Z',
  updatedAt: '2026-11-29T08:00:00Z',
}

describe('post editor', () => {
  it('creates a post in Vietnamese and then offers to publish it', async () => {
    const calls = stubApi((url, init) => {
      if (url === '/api/v1/content/admin/posts' && init?.method === 'POST') return saved
      if (url === '/api/v1/content/admin/posts/post-1') return saved
      return new Response('{}', { status: 404 })
    })
    const router = renderAt('/admin/posts/new')

    fireEvent.change(screen.getByLabelText('Tiêu đề'), { target: { value: 'Bài đầu tiên' } })
    fireEvent.change(screen.getByLabelText('Tags (phân cách bằng dấu phẩy)'), { target: { value: 'kafka, outbox' } })
    fireEvent.change(screen.getByLabelText('Nội dung (Markdown)'), { target: { value: 'Xin chào' } })
    fireEvent.click(screen.getByRole('button', { name: 'Lưu' }))

    expect(await screen.findByRole('button', { name: 'Đăng bài' })).toBeInTheDocument()
    await waitFor(() => expect(router.state.location.pathname).toBe('/admin/posts/post-1/vi'))

    const create = calls.find((c) => c.init?.method === 'POST')!
    expect(JSON.parse(String(create.init!.body))).toEqual({
      locale: 'vi',
      title: 'Bài đầu tiên',
      summary: '',
      bodyMarkdown: 'Xin chào',
      tags: ['kafka', 'outbox'],
    })
  })

  it('shows the server error message when the slug is taken', async () => {
    stubApi(() =>
      new Response(JSON.stringify({ detail: "Slug 'trung' is already used in locale 'vi'" }), {
        status: 409,
        headers: { 'Content-Type': 'application/json' },
      }),
    )
    renderAt('/admin/posts/new')
    fireEvent.change(screen.getByLabelText('Tiêu đề'), { target: { value: 'Trùng' } })
    fireEvent.click(screen.getByRole('button', { name: 'Lưu' }))
    expect(await screen.findByText("Slug 'trung' is already used in locale 'vi'")).toBeInTheDocument()
  })
})
