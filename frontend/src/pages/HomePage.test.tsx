import { render, screen } from '@testing-library/react'
import { createMemoryRouter, RouterProvider } from 'react-router'
import { describe, expect, it } from 'vitest'
import '../i18n'
import { routes } from '../routes'

function renderAt(path: string) {
  const router = createMemoryRouter(routes, { initialEntries: [path] })
  render(<RouterProvider router={router} />)
}

describe('locale routing', () => {
  it('redirects / to the default Vietnamese locale', async () => {
    renderAt('/')
    expect(await screen.findByRole('heading', { name: 'Chia sẻ thiết kế kiến trúc hệ thống' })).toBeInTheDocument()
  })

  it('renders English content under /en', async () => {
    renderAt('/en')
    expect(await screen.findByRole('heading', { name: 'Sharing system architecture designs' })).toBeInTheDocument()
  })

  it('redirects an unsupported locale to /vi', async () => {
    renderAt('/fr')
    expect(await screen.findByRole('heading', { name: 'Chia sẻ thiết kế kiến trúc hệ thống' })).toBeInTheDocument()
  })
})
