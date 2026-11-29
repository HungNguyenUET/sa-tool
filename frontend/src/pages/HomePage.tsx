import { useQuery } from '@tanstack/react-query'
import { useState, type FormEvent } from 'react'
import { useTranslation } from 'react-i18next'
import { Link, useParams, useSearchParams } from 'react-router'
import { listPublicPosts } from '../api/discovery'

export function HomePage() {
  const { t } = useTranslation()
  const { locale = 'vi' } = useParams()
  const [params, setParams] = useSearchParams()
  const q = params.get('q') ?? undefined
  const tag = params.get('tag') ?? undefined
  const [draft, setDraft] = useState(q ?? '')

  const posts = useQuery({
    queryKey: ['public-posts', locale, q, tag],
    queryFn: () => listPublicPosts({ locale, q, tag }),
  })

  function onSearch(e: FormEvent) {
    e.preventDefault()
    const next = new URLSearchParams()
    if (draft.trim()) next.set('q', draft.trim())
    setParams(next)
  }

  return (
    <section>
      <h1>{t('home.title')}</h1>
      <p className="muted">{t('home.subtitle')}</p>

      <form onSubmit={onSearch} className="search" role="search">
        <input
          type="search"
          value={draft}
          onChange={(e) => setDraft(e.target.value)}
          placeholder={t('home.searchPlaceholder')}
          aria-label={t('home.searchPlaceholder')}
        />
        <button type="submit">{t('home.search')}</button>
      </form>
      {tag && (
        <p className="muted">
          {t('home.filteredByTag', { tag })} · <Link to={`/${locale}`}>{t('home.clearFilter')}</Link>
        </p>
      )}

      {posts.isPending && <p className="muted">{t('common.loading')}</p>}
      {posts.isError && <p className="error">{t('common.loadError')}</p>}
      {posts.data && posts.data.items.length === 0 && <p>{t('home.empty')}</p>}
      <ul className="post-list">
        {posts.data?.items.map((p) => (
          <li key={p.postId}>
            <Link to={`/${locale}/posts/${p.slug}`} className="post-title">
              {p.title}
            </Link>
            {p.summary && <p className="muted">{p.summary}</p>}
            <div className="meta">
              <time dateTime={p.publishedAt}>{new Date(p.publishedAt).toLocaleDateString(locale)}</time>
              {p.tags.map((tg) => (
                <Link key={tg} to={`/${locale}?tag=${encodeURIComponent(tg)}`} className="tag">
                  #{tg}
                </Link>
              ))}
            </div>
          </li>
        ))}
      </ul>
    </section>
  )
}
