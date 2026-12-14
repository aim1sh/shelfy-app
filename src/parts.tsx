import { bookById, readerById, type Activity, type Book } from './data'
import { useStore } from './store'
import { Avatar, Cover, Icon, Label, Stars, fmt } from './ui'

export function Carousel({ books, w = 112, meta = true, rank = false }: { books: Book[]; w?: number; meta?: boolean; rank?: boolean }) {
  const { push } = useStore()
  return (
    <div className="no-scrollbar snap-x-row flex gap-4 overflow-x-auto px-6 pb-2 pt-1">
      {books.map((b, i) => (
        <div key={b.id} className="shrink-0" style={{ width: w }}>
          <Cover book={b} w={w} onClick={() => push({ name: 'book', id: b.id })} />
          {meta && (
            <div className="mt-3">
              {rank && <Label className="text-gold">{String(i + 1).padStart(2, '0')}</Label>}
              <div className="mt-0.5 line-clamp-2 font-display text-[16px] font-semibold leading-[1.1] text-ink">{b.title}</div>
              <div className="mt-0.5 truncate font-body text-[12.5px] italic text-sepia">{b.author}</div>
              <div className="mt-1.5 flex items-center gap-1.5">
                <Stars value={b.rating} size={10} />
                <span className="font-mono text-[10.5px] text-sepia">{b.rating.toFixed(1)}</span>
              </div>
            </div>
          )}
        </div>
      ))}
      <div className="w-2 shrink-0" />
    </div>
  )
}

const VERB: Record<Activity['kind'], string> = {
  review: 'reviewed',
  finished: 'finished',
  milestone: 'reached a milestone',
  shelved: 'shelved',
  started: 'began reading',
}

export function ActivityCard({ a, compact = false }: { a: Activity; compact?: boolean }) {
  const { push, liked, toggleLike, openSheet } = useStore()
  const r = readerById(a.reader)
  const b = bookById(a.book)
  const isLiked = liked.has(a.id)
  const likes = a.likes + (isLiked ? 1 : 0)
  return (
    <article className="px-6 py-5">
      <header className="flex items-center gap-3">
        <button onClick={() => push({ name: 'profile', reader: r.id })} aria-label={`View ${r.name}'s profile`} className="rounded-full">
          <Avatar id={r.id} size={34} />
        </button>
        <div className="min-w-0 flex-1 font-ui text-[13.5px] leading-snug">
          <button onClick={() => push({ name: 'profile', reader: r.id })} className="font-semibold text-ink hover:underline">
            {r.name}
          </button>{' '}
          <span className="text-sepia">{VERB[a.kind]}</span>
          <div className="font-mono text-[10.5px] tracking-wide text-sepia">@{r.handle} · {a.time}</div>
        </div>
        {a.kind === 'milestone' && <Icon name="flag" size={18} className="text-gold" />}
      </header>

      <div className="mt-3.5 flex gap-4">
        <Cover book={b} w={compact ? 58 : 70} onClick={() => push({ name: 'book', id: b.id })} />
        <div className="min-w-0 flex-1">
          <button onClick={() => push({ name: 'book', id: b.id })} className="text-left">
            <div className="font-display text-[19px] font-semibold italic leading-tight text-ink">{b.title}</div>
          </button>
          <div className="font-mono text-[10.5px] uppercase tracking-[0.12em] text-sepia">
            {b.author} · {b.year}
          </div>
          {a.rating !== undefined && <Stars value={a.rating} size={12} className="mt-1.5" />}
          {a.meta && (
            <div className={`mt-2 inline-block font-ui text-[12.5px] ${a.kind === 'milestone' ? 'border border-gold/60 px-2 py-1 font-mono uppercase tracking-[0.1em] text-[10.5px] text-gold' : 'text-sepia italic font-body'}`}>
              {a.meta}
            </div>
          )}
          {a.text && <p className={`mt-2 font-body text-[14px] leading-[1.6] text-ink/90 ${compact ? 'line-clamp-3' : ''}`}>{a.text}</p>}
        </div>
      </div>

      <footer className="mt-3 flex items-center gap-5 pl-[86px]">
        <button
          onClick={() => toggleLike(a.id)}
          aria-pressed={isLiked}
          aria-label={isLiked ? 'Unlike' : 'Like'}
          className={`flex items-center gap-1.5 py-1 font-mono text-[11.5px] transition ${isLiked ? 'text-burgundy' : 'text-sepia hover:text-ink'}`}
        >
          <span key={String(isLiked)} className={isLiked ? 'anim-star' : ''}>
            <Icon name="heart" size={17} fill={isLiked ? 'currentColor' : 'none'} />
          </span>
          {fmt(likes)}
        </button>
        <button
          onClick={() => openSheet({ kind: 'comments', id: a.id, title: b.title })}
          className="flex items-center gap-1.5 py-1 font-mono text-[11.5px] text-sepia transition hover:text-ink"
          aria-label="Comments"
        >
          <Icon name="comment" size={17} />
          {a.comments}
        </button>
      </footer>
    </article>
  )
}

export function Rule({ className = '' }: { className?: string }) {
  return <div className={`mx-6 h-px bg-rule ${className}`} />
}
