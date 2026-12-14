import { useMemo, useState } from 'react'
import { BOOKS, STATUS_LABEL, type Book, type Status } from '../data'
import { useStore } from '../store'
import { Btn, Cover, Empty, Icon, IconBtn, InkProgress, Label, Stars } from '../ui'

const SHELVES: { id: Status; short: string }[] = [
  { id: 'want', short: 'Want to Read' },
  { id: 'reading', short: 'Reading' },
  { id: 'read', short: 'Read' },
  { id: 'dnf', short: 'DNF' },
]
const SORTS = ['Recently added', 'Title', 'Author', 'Rating'] as const

function chunk<T>(a: T[], n: number) {
  const out: T[][] = []
  for (let i = 0; i < a.length; i += n) out.push(a.slice(i, i + n))
  return out
}

export default function Shelf() {
  const { statuses, ratings, progress, push } = useStore()
  const [shelf, setShelf] = useState<Status>('read')
  const [view, setView] = useState<'grid' | 'list'>('grid')
  const [sort, setSort] = useState<(typeof SORTS)[number]>('Recently added')
  const [q, setQ] = useState('')
  const [searching, setSearching] = useState(false)

  const counts = useMemo(() => {
    const c: Record<Status, number> = { want: 0, reading: 0, read: 0, dnf: 0 }
    Object.values(statuses).forEach((s) => c[s]++)
    return c
  }, [statuses])

  const books = useMemo(() => {
    let list = BOOKS.filter((b) => statuses[b.id] === shelf)
    const t = q.trim().toLowerCase()
    if (t) list = list.filter((b) => (b.title + b.author).toLowerCase().includes(t))
    if (sort === 'Title') list = [...list].sort((a, b) => a.title.localeCompare(b.title))
    if (sort === 'Author') list = [...list].sort((a, b) => a.author.split(' ').slice(-1)[0].localeCompare(b.author.split(' ').slice(-1)[0]))
    if (sort === 'Rating') list = [...list].sort((a, b) => (ratings[b.id] ?? b.rating) - (ratings[a.id] ?? a.rating))
    return list
  }, [statuses, shelf, q, sort, ratings])

  const rated = Object.values(ratings)
  const avg = rated.length ? rated.reduce((a, b) => a + b, 0) / rated.length : 0

  const meta = (b: Book) =>
    shelf === 'reading' ? (
      <div className="mt-2">
        <InkProgress value={(progress[b.id] ?? 0) / b.pages} thick={2} />
        <span className="font-mono text-[10px] text-sepia">{Math.round(((progress[b.id] ?? 0) / b.pages) * 100)}%</span>
      </div>
    ) : ratings[b.id] ? (
      <Stars value={ratings[b.id]} size={9} className="mt-1.5" />
    ) : null

  return (
    <div className="pb-6">
      <header className="px-6 pt-4">
        <div className="flex items-start justify-between">
          <div>
            <Label className="text-gold">Ex Libris · Eleanor Marsh</Label>
            <h1 className="mt-1.5 font-display text-[40px] font-semibold leading-[0.98]">
              My Little <em className="text-burgundy">Library.</em>
            </h1>
          </div>
          <button
            onClick={() => push({ name: 'search' })}
            aria-label="Add a book"
            className="mt-1 flex h-11 w-11 shrink-0 items-center justify-center rounded-full bg-burgundy text-parchment shadow-[0_6px_12px_-6px_rgba(113,59,66,.8)] transition active:scale-90"
          >
            <Icon name="plus" size={20} stroke={1.8} />
          </button>
        </div>

        {/* ledger stats */}
        <dl className="paper-cream mt-5 grid grid-cols-4 divide-x divide-rule border border-rule">
          {[
            [counts.read, 'Read'],
            [counts.reading, 'Reading'],
            [34, 'This year'],
            [avg.toFixed(1), 'Avg ★'],
          ].map(([v, l]) => (
            <div key={l as string} className="py-3 text-center">
              <dd className="font-brand text-[24px] leading-none text-ink">{v}</dd>
              <dt className="mt-1 font-mono text-[9px] uppercase tracking-[0.14em] text-sepia">{l}</dt>
            </div>
          ))}
        </dl>
        <div className="mt-2 flex items-center gap-3">
          <span className="font-mono text-[10px] uppercase tracking-[0.14em] text-sepia">2025 goal</span>
          <div className="flex-1">
            <InkProgress value={34 / 52} thick={2} />
          </div>
          <span className="font-mono text-[10.5px] text-ink">34 / 52</span>
        </div>
      </header>

      {/* shelf tabs, like index-card tabs */}
      <div className="mt-6 flex gap-1 border-b border-ink/70 px-4" role="tablist" aria-label="Shelves">
        {SHELVES.map((s) => {
          const on = shelf === s.id
          return (
            <button
              key={s.id}
              role="tab"
              aria-selected={on}
              onClick={() => setShelf(s.id)}
              className={`relative -mb-px flex-1 rounded-t-[6px] border px-1 pb-2 pt-2.5 text-center transition-all duration-200 active:scale-95 ${
                on ? 'z-10 -translate-y-0.5 border-ink/70 border-b-parchment bg-parchment' : 'border-transparent bg-cream/70 hover:bg-cream'
              }`}
            >
              <span className={`block font-ui text-[12px] font-semibold leading-tight ${on ? 'text-burgundy' : 'text-sepia'}`}>{s.short}</span>
              <span className="font-mono text-[10px] text-sepia">{counts[s.id]}</span>
            </button>
          )
        })}
      </div>

      {/* toolbar */}
      <div className="flex items-center gap-1 px-4 pt-3">
        {searching ? (
          <div className="anim-fade flex h-10 flex-1 items-center gap-2 border-b border-ink/40 px-2">
            <Icon name="search" size={16} className="text-sepia" />
            <input
              autoFocus
              value={q}
              onChange={(e) => setQ(e.target.value)}
              placeholder={`Search ${STATUS_LABEL[shelf]}`}
              aria-label="Search within shelf"
              className="min-w-0 flex-1 bg-transparent font-body text-[15px] placeholder:italic placeholder:text-sepia/70 focus:outline-none"
            />
            <button
              onClick={() => {
                setQ('')
                setSearching(false)
              }}
              aria-label="Close search"
              className="text-sepia"
            >
              <Icon name="x" size={16} />
            </button>
          </div>
        ) : (
          <>
            <button
              onClick={() => setSort(SORTS[(SORTS.indexOf(sort) + 1) % SORTS.length])}
              className="flex h-10 items-center gap-1.5 rounded-[3px] px-2 font-ui text-[12.5px] font-medium text-ink hover:bg-cream"
              aria-label={`Sort: ${sort}. Tap to change`}
            >
              <Icon name="sort" size={16} className="text-sepia" />
              {sort}
            </button>
            <span className="flex-1" />
            <IconBtn name="search" size={19} label="Search within shelf" onClick={() => setSearching(true)} />
          </>
        )}
        <div className="flex rounded-[3px] border border-rule p-0.5" role="group" aria-label="View">
          {(['grid', 'list'] as const).map((v) => (
            <button key={v} onClick={() => setView(v)} aria-pressed={view === v} aria-label={`${v} view`} className={`flex h-8 w-8 items-center justify-center rounded-[2px] transition ${view === v ? 'bg-ink text-parchment' : 'text-sepia'}`}>
              <Icon name={v} size={16} />
            </button>
          ))}
        </div>
      </div>

      <div key={shelf + view} className="anim-rise mt-4">
        {books.length === 0 ? (
          q ? (
            <Empty icon="search" title="Not on this shelf." body={`Nothing in ${STATUS_LABEL[shelf]} matches “${q}”.`} action="Clear search" onAction={() => setQ('')} />
          ) : (
            <Empty title="An empty shelf, full of promise." body="Books you add here will appear like spines on a well-loved shelf." action="Find a book" onAction={() => push({ name: 'discover' })} />
          )
        ) : view === 'grid' ? (
          <div className="space-y-7 px-6">
            {chunk(books, 3).map((row, i) => (
              <div key={i}>
                <div className="grid grid-cols-3 items-end gap-4 px-1">
                  {row.map((b) => (
                    <Cover key={b.id} book={b} w={98} onClick={() => push({ name: 'book', id: b.id })} />
                  ))}
                </div>
                {/* wooden plank */}
                <div className="relative -mx-3 h-[10px] rounded-[1px] bg-gradient-to-b from-[#b48a62] to-[#8a6443] shadow-[0_6px_10px_-4px_rgba(41,39,33,.45)]">
                  <div className="absolute inset-x-0 top-0 h-px bg-[#d3ac82]" />
                </div>
                <div className="mt-2 grid grid-cols-3 gap-4 px-1">
                  {row.map((b) => (
                    <div key={b.id} className="min-w-0">
                      <div className="truncate font-display text-[14.5px] font-semibold leading-tight">{b.title}</div>
                      {meta(b)}
                    </div>
                  ))}
                </div>
              </div>
            ))}
          </div>
        ) : (
          <ul className="divide-y divide-rule border-y border-rule">
            {books.map((b) => (
              <li key={b.id}>
                <button onClick={() => push({ name: 'book', id: b.id })} className="flex w-full items-center gap-4 px-6 py-3.5 text-left transition hover:bg-cream/50">
                  <Cover book={b} w={48} />
                  <span className="min-w-0 flex-1">
                    <span className="block font-display text-[18px] font-semibold leading-tight">{b.title}</span>
                    <span className="block font-body text-[13px] italic text-sepia">
                      {b.author} · {b.year}
                    </span>
                    {meta(b)}
                  </span>
                  <Icon name="chevR" size={16} className="text-sepia" />
                </button>
              </li>
            ))}
          </ul>
        )}
      </div>

      {shelf === 'reading' && books.length > 0 && (
        <div className="px-6 pt-8">
          <Btn variant="outline" full icon="bookmark" onClick={() => push({ name: 'progress', id: books[0].id })}>
            Update progress
          </Btn>
        </div>
      )}
    </div>
  )
}
