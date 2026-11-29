import { Navigate, type RouteObject } from 'react-router'
import { DEFAULT_LOCALE } from './i18n'
import { HomePage } from './pages/HomePage'
import { LocaleLayout } from './pages/LocaleLayout'
import { PostPage } from './pages/PostPage'
import { AdminLayout } from './pages/admin/AdminLayout'
import { AdminPostsPage } from './pages/admin/AdminPostsPage'
import { PostEditorPage } from './pages/admin/PostEditorPage'

export const routes: RouteObject[] = [
  { path: '/', element: <Navigate to={`/${DEFAULT_LOCALE}`} replace /> },
  {
    path: '/admin',
    element: <AdminLayout />,
    children: [
      { index: true, element: <AdminPostsPage /> },
      { path: 'posts/new', element: <PostEditorPage /> },
      { path: 'posts/:id/:locale', element: <PostEditorPage /> },
    ],
  },
  {
    path: '/:locale',
    element: <LocaleLayout />,
    children: [
      { index: true, element: <HomePage /> },
      { path: 'posts/:slug', element: <PostPage /> },
    ],
  },
]
