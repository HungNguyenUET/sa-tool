import { useTranslation } from 'react-i18next'
import { NavLink, Outlet } from 'react-router'
import { DEFAULT_LOCALE } from '../../i18n'

export function AdminLayout() {
  const { t } = useTranslation()
  return (
    <div className="layout layout-wide">
      <header className="header">
        <NavLink to="/admin" end className="brand">
          {t('app.name')} · {t('admin.title')}
        </NavLink>
        <NavLink to={`/${DEFAULT_LOCALE}`} className="lang">
          {t('admin.viewSite')}
        </NavLink>
      </header>
      <p className="notice">{t('admin.noAuthNotice')}</p>
      <main>
        <Outlet />
      </main>
    </div>
  )
}
