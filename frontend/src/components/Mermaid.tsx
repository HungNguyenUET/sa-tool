import { useEffect, useId, useState } from 'react'

/** Renders a ```mermaid block. The library is loaded lazily: it is large and only needed when a diagram exists. */
export function Mermaid({ chart }: { chart: string }) {
  const id = 'mmd-' + useId().replace(/[^a-zA-Z0-9]/g, '')
  const [svg, setSvg] = useState<string>()
  const [error, setError] = useState<string>()

  useEffect(() => {
    let cancelled = false
    void (async () => {
      try {
        const { default: mermaid } = await import('mermaid')
        const dark = window.matchMedia?.('(prefers-color-scheme: dark)').matches
        mermaid.initialize({ startOnLoad: false, securityLevel: 'strict', theme: dark ? 'dark' : 'default' })
        const { svg } = await mermaid.render(id, chart)
        if (!cancelled) {
          setSvg(svg)
          setError(undefined)
        }
      } catch (e) {
        if (!cancelled) setError(e instanceof Error ? e.message : String(e))
      }
    })()
    return () => {
      cancelled = true
    }
  }, [chart, id])

  if (error) return <pre className="mermaid-error">{error}</pre>
  if (!svg) return <div className="mermaid-loading">…</div>
  // securityLevel 'strict' makes mermaid sanitize labels before producing this SVG.
  return <div className="mermaid" dangerouslySetInnerHTML={{ __html: svg }} />
}
