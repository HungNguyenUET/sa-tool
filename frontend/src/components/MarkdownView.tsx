import { isValidElement, type ComponentProps } from 'react'
import Markdown from 'react-markdown'
import remarkGfm from 'remark-gfm'
import { Mermaid } from './Mermaid'

type CodeProps = ComponentProps<'code'>

function Code({ className, children, ...rest }: CodeProps) {
  if (className === 'language-mermaid') {
    return <Mermaid chart={String(children).trim()} />
  }
  return (
    <code className={className} {...rest}>
      {children}
    </code>
  )
}

/** A mermaid diagram must not sit inside <pre>, so unwrap it there. */
function Pre({ children, ...rest }: ComponentProps<'pre'>) {
  if (isValidElement<{ className?: string }>(children) && children.props.className === 'language-mermaid') {
    return <>{children}</>
  }
  return <pre {...rest}>{children}</pre>
}

/** Markdown with GFM (tables, task lists) and ```mermaid diagrams. Raw HTML is not rendered. */
export function MarkdownView({ source }: { source: string }) {
  return (
    <div className="markdown">
      <Markdown remarkPlugins={[remarkGfm]} components={{ code: Code, pre: Pre }}>
        {source}
      </Markdown>
    </div>
  )
}
