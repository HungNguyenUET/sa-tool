import { Navigate, type RouteObject } from 'react-router'
import { DEFAULT_LOCALE } from './i18n'
import { HomePage } from './pages/HomePage'
import { LocaleLayout } from './pages/LocaleLayout'

export const routes: RouteObject[] = [
  { path: '/', element: <Navigate to={`/${DEFAULT_LOCALE}`} replace /> },
  {
    path: '/:locale',
    element: <LocaleLayout />,
    children: [{ index: true, element: <HomePage /> }],
  },
]
