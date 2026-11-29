import { useEffect } from 'react'
import { Navigate, NavLink, Outlet, useParams } from 'react-router'
import { useTranslation } from 'react-i18next'
import { DEFAULT_LOCALE, SUPPORTED_LOCALES, isSupportedLocale } from '../i18n'

export function LocaleLayout() {
  const { locale } = useParams()
  const { t, i18n } = useTranslation()

  useEffect(() => {
    if (isSupportedLocale(locale) && i18n.language !== locale) {
      void i18n.changeLanguage(locale)
    }
  }, [locale, i18n])

  if (!isSupportedLocale(locale)) {
    return <Navigate to={`/${DEFAULT_LOCALE}`} replace />
  }

  return (
    <div className="layout">
      <header className="header">
        <NavLink to={`/${locale}`} className="brand">
          {t('app.name')}
        </NavLink>
        <nav aria-label="language">
          {SUPPORTED_LOCALES.map((l) => (
            <NavLink key={l} to={`/${l}`} className="lang">
              {l.toUpperCase()}
            </NavLink>
          ))}
        </nav>
      </header>
      <main>
        <Outlet />
      </main>
    </div>
  )
}
