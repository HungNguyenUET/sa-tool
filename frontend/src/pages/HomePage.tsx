import { useTranslation } from 'react-i18next'

export function HomePage() {
  const { t } = useTranslation()
  return (
    <section>
      <h1>{t('home.title')}</h1>
      <p className="muted">{t('home.subtitle')}</p>
      <p>{t('home.empty')}</p>
    </section>
  )
}
