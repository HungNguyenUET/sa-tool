import { useQuery } from '@tanstack/react-query'
import { useTranslation } from 'react-i18next'
import { Link } from 'react-router'
import { listAdminPosts } from '../../api/content'

export function AdminPostsPage() {
  const { t } = useTranslation()
  const posts = useQuery({ queryKey: ['admin-posts'], queryFn: listAdminPosts })

  return (
    <section>
      <div className="toolbar">
        <h1>{t('admin.posts')}</h1>
        <Link to="/admin/posts/new" className="button">
          {t('admin.newPost')}
        </Link>
      </div>
      {posts.isPending && <p className="muted">{t('common.loading')}</p>}
      {posts.isError && <p className="error">{t('common.loadError')}</p>}
      {posts.data?.length === 0 && <p>{t('admin.noPosts')}</p>}
      <table className="table">
        <tbody>
          {posts.data?.map((p) => (
            <tr key={p.id}>
              <td>
                {p.translations.map((tr) => (
                  <div key={tr.locale}>
                    <Link to={`/admin/posts/${p.id}/${tr.locale}`}>{tr.title}</Link>{' '}
                    <span className="badge">{tr.locale}</span>{' '}
                    <span className={`badge status-${tr.status.toLowerCase()}`}>{t(`status.${tr.status}`)}</span>
                  </div>
                ))}
              </td>
              <td className="muted nowrap">{new Date(p.updatedAt).toLocaleString()}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </section>
  )
}
