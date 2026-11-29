import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { useState, type FormEvent } from 'react'
import { useTranslation } from 'react-i18next'
import { Link, useNavigate, useParams } from 'react-router'
import {
  createPost,
  getAdminPost,
  publishTranslation,
  saveTranslation,
  unpublishTranslation,
  type AdminPost,
  type TranslationInput,
} from '../../api/content'
import { MarkdownView } from '../../components/MarkdownView'
import { DEFAULT_LOCALE, SUPPORTED_LOCALES } from '../../i18n'

const EMPTY: TranslationInput = { title: '', slug: '', summary: '', bodyMarkdown: '', tags: [] }

const SAMPLE_BODY = `## Bối cảnh

Viết nội dung bằng Markdown. Diagram dùng Mermaid:

\`\`\`mermaid
flowchart LR
  Client --> Gateway --> Service --> DB[(PostgreSQL)]
\`\`\`
`

function toInput(post: AdminPost, locale: string): TranslationInput {
  const tr = post.translations.find((x) => x.locale === locale)
  return tr
    ? { title: tr.title, slug: tr.slug, summary: tr.summary ?? '', bodyMarkdown: tr.bodyMarkdown, tags: post.tags }
    : { ...EMPTY, tags: post.tags }
}

/** Create a post, or edit one translation of an existing post: /admin/posts/new, /admin/posts/:id/:locale */
export function PostEditorPage() {
  const { t } = useTranslation()
  const { id, locale = DEFAULT_LOCALE } = useParams()
  const isNew = !id

  const post = useQuery({ queryKey: ['admin-post', id], queryFn: () => getAdminPost(id!), enabled: !isNew })

  if (!isNew && post.isPending) return <p className="muted">{t('common.loading')}</p>
  if (!isNew && post.isError) return <p className="error">{t('common.loadError')}</p>

  const initial = post.data ? toInput(post.data, locale) : { ...EMPTY, bodyMarkdown: SAMPLE_BODY }
  // Keyed so switching post or locale starts from fresh form state.
  return <EditorForm key={`${id ?? 'new'}-${locale}`} id={id} locale={locale} post={post.data} initial={initial} />
}

function EditorForm(props: { id?: string; locale: string; post?: AdminPost; initial: TranslationInput }) {
  const { id, locale, post } = props
  const { t } = useTranslation()
  const navigate = useNavigate()
  const queryClient = useQueryClient()
  const isNew = !id
  const [form, setForm] = useState<TranslationInput>(props.initial)
  const [tagsText, setTagsText] = useState(props.initial.tags.join(', '))

  const translation = post?.translations.find((x) => x.locale === locale)

  function onSaved(saved: AdminPost) {
    queryClient.setQueryData(['admin-post', saved.id], saved)
    void queryClient.invalidateQueries({ queryKey: ['admin-posts'] })
    if (isNew) navigate(`/admin/posts/${saved.id}/${locale}`, { replace: true })
  }

  const save = useMutation({
    mutationFn: (input: TranslationInput) => (isNew ? createPost(locale, input) : saveTranslation(id!, locale, input)),
    onSuccess: onSaved,
  })
  const publish = useMutation({ mutationFn: () => publishTranslation(id!, locale), onSuccess: onSaved })
  const unpublish = useMutation({ mutationFn: () => unpublishTranslation(id!, locale), onSuccess: onSaved })
  const error = save.error ?? publish.error ?? unpublish.error

  function onSubmit(e: FormEvent) {
    e.preventDefault()
    const tags = tagsText.split(',').map((s) => s.trim()).filter(Boolean)
    save.mutate({ ...form, slug: form.slug?.trim() || undefined, tags })
  }

  const set = (field: keyof TranslationInput) => (e: { target: { value: string } }) =>
    setForm((f) => ({ ...f, [field]: e.target.value }))

  return (
    <form onSubmit={onSubmit} className="editor">
      <div className="toolbar">
        <Link to="/admin">← {t('admin.posts')}</Link>
        <div className="locales">
          {SUPPORTED_LOCALES.map((l) =>
            isNew ? (
              <span key={l} className={`badge ${l === locale ? 'active' : ''}`}>{l}</span>
            ) : (
              <Link key={l} to={`/admin/posts/${id}/${l}`} className={`badge ${l === locale ? 'active' : ''}`}>
                {l}
                {post?.translations.some((x) => x.locale === l) ? '' : ' +'}
              </Link>
            ),
          )}
        </div>
      </div>

      <label>
        {t('editor.title')}
        <input value={form.title} onChange={set('title')} required maxLength={300} />
      </label>
      <div className="row">
        <label>
          {t('editor.slug')}
          <input value={form.slug ?? ''} onChange={set('slug')} placeholder={t('editor.slugHint')} maxLength={200} />
        </label>
        <label>
          {t('editor.tags')}
          <input value={tagsText} onChange={(e) => setTagsText(e.target.value)} placeholder="kafka, microservices" />
        </label>
      </div>
      <label>
        {t('editor.summary')}
        <textarea value={form.summary ?? ''} onChange={set('summary')} rows={2} maxLength={1000} />
      </label>

      <div className="split">
        <label>
          {t('editor.body')}
          <textarea value={form.bodyMarkdown} onChange={set('bodyMarkdown')} className="body" spellCheck={false} />
        </label>
        <div>
          <span className="label">{t('editor.preview')}</span>
          <div className="preview">
            <MarkdownView source={form.bodyMarkdown} />
          </div>
        </div>
      </div>

      {error && <p className="error">{error.message}</p>}

      <div className="actions">
        <button type="submit" disabled={save.isPending}>
          {save.isPending ? t('editor.saving') : t('editor.save')}
        </button>
        {translation && (
          <>
            <span className={`badge status-${translation.status.toLowerCase()}`}>{t(`status.${translation.status}`)}</span>
            {translation.status === 'DRAFT' ? (
              <button type="button" onClick={() => publish.mutate()} disabled={publish.isPending}>
                {t('editor.publish')}
              </button>
            ) : (
              <>
                <button type="button" onClick={() => unpublish.mutate()} disabled={unpublish.isPending}>
                  {t('editor.unpublish')}
                </button>
                <Link to={`/${locale}/posts/${translation.slug}`}>{t('editor.viewPublic')}</Link>
              </>
            )}
          </>
        )}
      </div>
      {translation?.status === 'PUBLISHED' && <p className="muted">{t('editor.publishedHint')}</p>}
    </form>
  )
}
