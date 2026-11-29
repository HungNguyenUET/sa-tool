import { useQuery } from '@tanstack/react-query'
import { useTranslation } from 'react-i18next'
import { Link, useParams } from 'react-router'
import { ApiError } from '../api/client'
import { getPublicPost } from '../api/discovery'
import { MarkdownView } from '../components/MarkdownView'

export function PostPage() {
  const { t } = useTranslation()
  const { locale = 'vi', slug = '' } = useParams()
  const post = useQuery({
    queryKey: ['public-post', locale, slug],
    queryFn: () => getPublicPost(locale, slug),
    retry: (count, err) => !(err instanceof ApiError && err.status === 404) && count < 2,
  })

  if (post.isPending) return <p className="muted">{t('common.loading')}</p>
  if (post.isError) {
    const notFound = post.error instanceof ApiError && post.error.status === 404
    return <p className="error">{notFound ? t('post.notFound') : t('common.loadError')}</p>
  }

  const p = post.data
  return (
    <article>
      <p>
        <Link to={`/${locale}`}>← {t('post.back')}</Link>
      </p>
      <h1>{p.title}</h1>
      <div className="meta">
        <time dateTime={p.publishedAt}>{new Date(p.publishedAt).toLocaleDateString(locale)}</time>
        {p.tags.map((tg) => (
          <Link key={tg} to={`/${locale}?tag=${encodeURIComponent(tg)}`} className="tag">
            #{tg}
          </Link>
        ))}
      </div>
      {p.summary && <p className="lead">{p.summary}</p>}
      <MarkdownView source={p.bodyMarkdown} />
    </article>
  )
}
