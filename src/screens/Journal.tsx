import { useState } from 'react'
import { BOOKS, SAVED_QUOTES, bookById, type Entry } from '../data'
import { useStore } from '../store'
import { Btn, Chip, Cover, Empty, Icon, Label, SectionHead, Sheet, Stars } from '../ui'

const fmtDate = (d: string) => {
  const dt = new Date(d + 'T12:00:00')
  return {
    day: dt.toLocaleDateString('en-GB', { day: '2-digit' }),
    mon: dt.toLocaleDateString('en-GB', { month: 'short' }).toUpperCase(),
    full: dt.toLocaleDateString('en-GB', { weekday: 'long', day: 'numeric', month: 'long', year: 'numeric' }),
  }
}

function Note({ e, i }: { e: Entry; i: number }) {
  const { push } = useStore()
  const d = fmtDate(e.date)
  const b = e.book ? bookById(e.book) : null
  const tilt = ['-rotate-[0.6deg]', 'rotate-[0.5deg]', '-rotate-[0.3deg]'][i % 3]
  return (
    <button onClick={() => push({ name: 'entry', id: e.id })} className={`cover-lift paper relative block w-full border border-rule text-left shadow-[0_8px_16px_-12px_rgba(41,39,33,.55)] ${tilt}`}>
      {/* washi tape */}
      <span className="absolute -top-2 left-1/2 h-4 w-16 -translate-x-1/2 rotate-[-3deg] bg-gold/30" aria-hidden="true" />
      <div className="flex gap-4 p-5">
        <div className="w-11 shrink-0 border-r border-burgundy/30 pr-3 text-center">
          <div className="font-brand text-[24px] leading-none text-burgundy">{d.day}</div>
          <div className="mt-0.5 font-mono text-[9.5px] tracking-[0.12em] text-sepia">{d.mon}</div>
        </div>
        <div className="min-w-0 flex-1">
          <div className="flex items-center gap-2">
            <Label className="text-[9.5px]">{e.kind === 'note' ? 'Book note' : 'Reflection'}</Label>
            {e.draft && <span className="border border-gold px-1.5 font-mono text-[9px] uppercase tracking-[0.12em] text-gold">Draft</span>}
          </div>
          <h3 className="mt-0.5 font-display text-[21px] font-semibold leading-[1.1]">{e.title || 'Untitled entry'}</h3>
          <p className="mt-1.5 line-clamp-3 font-body text-[13.5px] leading-[1.6] text-ink/85">{e.body}</p>
          <div className="mt-3 flex flex-wrap items-center gap-2">
            {b && (
              <span className="flex items-center gap-1.5 rounded-[2px] bg-cream px-1.5 py-1">
                <Cover book={b} w={16} />
                <span className="max-w-[130px] truncate font-ui text-[11.5px] font-medium italic">{b.title}</span>
              </span>
            )}
            {e.tags.map((t) => (
              <span key={t} className="font-mono text-[10.5px] text-burgundy">
                #{t}
              </span>
            ))}
          </div>
        </div>
      </div>
    </button>
  )
}

export default function Journal() {
  const { entries, push, statuses, ratings } = useStore()
  const [filter, setFilter] = useState<'all' | 'reflection' | 'note'>('all')
  const list = entries.filter((e) => filter === 'all' || e.kind === filter)
  const withNotes = Array.from(new Set(entries.filter((e) => e.book).map((e) => e.book!)))
  const history = BOOKS.filter((b) => statuses[b.id] === 'read').slice(0, 5)
  const months = ['Mar 04', 'Feb 22', 'Feb 09', 'Jan 30', 'Jan 14']

  return (
    <div className="pb-6">
      <header className="px-6 pt-4">
        <Label className="text-gold">Volume III · 2025</Label>
        <h1 className="mt-1.5 font-display text-[40px] font-semibold italic leading-[0.98]">
          Dear Reading <span className="text-burgundy">Diary…</span>
        </h1>
        <p className="mt-2 font-body text-[14px] italic text-sepia">
          {entries.length} entries · {SAVED_QUOTES.length} quotes kept · 12-day writing streak
        </p>
      </header>

      <div className="mt-6 px-6">
        <button onClick={() => push({ name: 'entry' })} className="ruled group flex w-full items-center gap-4 border border-dashed border-burgundy/50 bg-cream/40 px-5 py-5 text-left transition hover:border-burgundy active:scale-[0.99]">
          <span className="flex h-12 w-12 items-center justify-center rounded-full bg-burgundy text-parchment transition group-active:scale-90">
            <Icon name="quill" size={22} />
          </span>
          <span>
            <span className="block font-display text-[22px] font-semibold italic leading-tight">Begin a new page</span>
            <span className="font-ui text-[12.5px] text-sepia">Write a reflection, attach a book, add tags.</span>
          </span>
        </button>
      </div>

      <section className="mt-9">
        <SectionHead no="01" title="Recent Entries" />
        <div className="mb-5 flex gap-2 px-6">
          {(
            [
              ['all', 'All'],
              ['reflection', 'Reflections'],
              ['note', 'Book notes'],
            ] as const
          ).map(([k, l]) => (
            <Chip key={k} active={filter === k} onClick={() => setFilter(k)}>
              {l}
            </Chip>
          ))}
        </div>
        {list.length ? (
          <div className="space-y-5 px-6">
            {list.map((e, i) => (
              <Note key={e.id} e={e} i={i} />
            ))}
          </div>
        ) : (
          <Empty icon="journal" title="A blank page." body="Nothing here yet. Your next thought could be the first." action="Write an entry" onAction={() => push({ name: 'entry' })} />
        )}
      </section>

      <section className="mt-10">
        <SectionHead no="02" title="Favorite Quotes" kicker="Commonplace book" />
        <div className="no-scrollbar snap-x-row flex gap-3 overflow-x-auto px-6 pb-2">
          {SAVED_QUOTES.map((q) => {
            const b = bookById(q.book)
            return (
              <figure key={q.text} className="relative w-[270px] shrink-0 bg-forest p-5 text-parchment">
                <div className="pointer-events-none absolute inset-1.5 border border-gold/40" />
                <span className="font-brand text-[40px] leading-[0.4] text-gold" aria-hidden="true">
                  &ldquo;
                </span>
                <blockquote className="relative mt-1 font-display text-[19px] italic leading-snug">{q.text}</blockquote>
                <figcaption className="relative mt-3 font-mono text-[10px] uppercase tracking-[0.14em] text-parchment/70">
                  {b.title} · p. {q.page}
                </figcaption>
              </figure>
            )
          })}
        </div>
      </section>

      <section className="mt-10">
        <SectionHead no="03" title="Notes Attached to Books" />
        <div className="no-scrollbar flex gap-4 overflow-x-auto px-6 pb-2">
          {withNotes.map((id) => {
            const n = entries.filter((e) => e.book === id).length
            return (
              <div key={id} className="w-[92px] shrink-0">
                <div className="relative">
                  <Cover book={id} w={92} onClick={() => push({ name: 'book', id })} />
                  <span className="absolute -right-1.5 -top-1.5 flex h-6 min-w-6 items-center justify-center rounded-full bg-burgundy px-1.5 font-mono text-[10.5px] text-parchment ring-2 ring-parchment">{n}</span>
                </div>
                <div className="mt-2 font-ui text-[11.5px] text-sepia">
                  {n} note{n > 1 ? 's' : ''}
                </div>
              </div>
            )
          })}
        </div>
      </section>

      <section className="mt-10">
        <SectionHead no="04" title="Reading History" kicker="Ledger" />
        <ol className="relative mx-6 border-l border-rule pl-6">
          {history.map((b, i) => (
            <li key={b.id} className="relative pb-5 last:pb-0">
              <span className="absolute -left-[29px] top-1.5 h-[9px] w-[9px] rounded-full border-2 border-parchment bg-gold ring-1 ring-gold" />
              <button onClick={() => push({ name: 'book', id: b.id })} className="flex w-full items-center gap-3 text-left">
                <span className="w-14 shrink-0 font-mono text-[10.5px] uppercase text-sepia">{months[i]}</span>
                <span className="min-w-0 flex-1">
                  <span className="block truncate font-display text-[17px] font-semibold leading-tight">Finished {b.title}</span>
                  {ratings[b.id] && <Stars value={ratings[b.id]} size={10} />}
                </span>
              </button>
            </li>
          ))}
        </ol>
      </section>
    </div>
  )
}

export function EntryEditor({ id, book }: { id?: string; book?: string }) {
  const s = useStore()
  const existing = id ? s.entries.find((e) => e.id === id) : undefined
  const [title, setTitle] = useState(existing?.title ?? '')
  const [body, setBody] = useState(existing?.body ?? '')
  const [date, setDate] = useState(existing?.date ?? new Date().toISOString().slice(0, 10))
  const [bk, setBk] = useState<string | undefined>(existing?.book ?? book)
  const [tags, setTags] = useState<string[]>(existing?.tags ?? [])
  const [tag, setTag] = useState('')
  const [picker, setPicker] = useState(false)
  const words = body.trim() ? body.trim().split(/\s+/).length : 0

  const addTag = () => {
    const t = tag.trim().replace(/^#/, '')
    if (t && !tags.includes(t)) setTags([...tags, t])
    setTag('')
  }
  const save = (draft: boolean) => {
    s.saveEntry({ id: existing?.id ?? `e${Date.now()}`, title: title.trim(), body: body.trim(), date, book: bk, tags, draft, kind: existing?.kind ?? (bk ? 'note' : 'reflection') })
    s.back()
    s.notify(draft ? 'Draft tucked away in your journal' : 'Entry pressed into your journal')
  }
  const can = title.trim() || body.trim()

  return (
    <div className="flex min-h-full flex-col">
      <div className="sticky top-0 z-30 flex h-14 items-center justify-between border-b border-rule/70 bg-parchment/95 px-4 backdrop-blur">
        <button onClick={s.back} className="px-2 py-2 font-ui text-[14px] text-sepia">
          Cancel
        </button>
        <Label className="text-ink">{existing ? 'Edit entry' : 'New entry'}</Label>
        <button onClick={() => save(true)} disabled={!can} className="px-2 py-2 font-ui text-[14px] font-medium text-burgundy disabled:opacity-35">
          Save draft
        </button>
      </div>

      <div className="flex flex-wrap items-center gap-2 px-6 pt-5">
        <label className="flex h-9 items-center gap-2 rounded-full border border-rule px-3 font-mono text-[11.5px] text-ink">
          <Icon name="calendar" size={15} className="text-sepia" />
          <input type="date" value={date} onChange={(e) => setDate(e.target.value)} className="bg-transparent focus:outline-none" aria-label="Entry date" />
        </label>
        <button onClick={() => setPicker(true)} className={`flex h-9 items-center gap-2 rounded-full border px-3 font-ui text-[12.5px] font-medium ${bk ? 'border-forest bg-forest/10 text-forest' : 'border-dashed border-sepia/60 text-sepia'}`}>
          {bk ? <Cover book={bk} w={14} /> : <Icon name="book" size={15} />}
          <span className="max-w-[150px] truncate">{bk ? bookById(bk).title : 'Attach a book'}</span>
        </button>
      </div>

      <div className="flex-1 px-6 pt-5">
        <input
          value={title}
          onChange={(e) => setTitle(e.target.value)}
          placeholder="Untitled entry"
          aria-label="Entry title"
          className="w-full bg-transparent font-display text-[32px] font-semibold italic leading-tight text-ink placeholder:text-sepia/45 focus:outline-none"
        />
        <div className="mt-1 font-mono text-[10.5px] uppercase tracking-[0.14em] text-sepia">{fmtDate(date).full}</div>
        <textarea
          value={body}
          onChange={(e) => setBody(e.target.value)}
          placeholder="Dear diary, today I read…"
          aria-label="Entry text"
          className="ruled mt-4 min-h-[300px] w-full resize-none bg-transparent font-body text-[16.5px] leading-[32px] text-ink placeholder:italic placeholder:text-sepia/55 focus:outline-none"
        />
      </div>

      <div className="px-6 pt-2">
        <Label>Tags</Label>
        <div className="mt-2 flex flex-wrap items-center gap-2">
          {tags.map((t) => (
            <span key={t} className="anim-fade flex h-8 items-center gap-1 rounded-full bg-burgundy/10 pl-3 pr-1.5 font-mono text-[11.5px] text-burgundy">
              #{t}
              <button onClick={() => setTags(tags.filter((x) => x !== t))} aria-label={`Remove tag ${t}`} className="flex h-6 w-6 items-center justify-center">
                <Icon name="x" size={12} />
              </button>
            </span>
          ))}
          <form
            onSubmit={(e) => {
              e.preventDefault()
              addTag()
            }}
            className="flex h-8 items-center gap-1 rounded-full border border-dashed border-rule px-3"
          >
            <Icon name="tag" size={13} className="text-sepia" />
            <input value={tag} onChange={(e) => setTag(e.target.value)} onBlur={addTag} placeholder="add tag" aria-label="Add tag" className="w-[80px] bg-transparent font-mono text-[11.5px] focus:outline-none" />
          </form>
        </div>
      </div>

      <div className="sticky bottom-0 mt-6 flex items-center gap-3 border-t border-rule bg-parchment/95 px-6 pb-8 pt-3 backdrop-blur">
        <span className="font-mono text-[10.5px] text-sepia">{words} words</span>
        <span className="flex-1" />
        <Btn variant="outline" size="md" onClick={() => save(true)} disabled={!can}>
          Draft
        </Btn>
        <Btn size="md" onClick={() => save(false)} disabled={!can}>
          Publish entry
        </Btn>
      </div>

      {picker && (
        <Sheet title="Attach a book" kicker="From your shelves" onClose={() => setPicker(false)}>
          <ul className="divide-y divide-rule">
            {bk && (
              <li>
                <button onClick={() => { setBk(undefined); setPicker(false) }} className="flex h-12 w-full items-center gap-3 font-ui text-[14px] text-burgundy">
                  <Icon name="x" size={16} /> Detach book
                </button>
              </li>
            )}
            {BOOKS.filter((b) => s.statuses[b.id]).map((b) => (
              <li key={b.id}>
                <button
                  onClick={() => {
                    setBk(b.id)
                    setPicker(false)
                  }}
                  className="flex w-full items-center gap-3 py-2.5 text-left"
                >
                  <Cover book={b} w={34} />
                  <span className="flex-1">
                    <span className="block font-display text-[17px] font-semibold leading-tight">{b.title}</span>
                    <span className="font-body text-[12px] italic text-sepia">{b.author}</span>
                  </span>
                  {bk === b.id && <Icon name="check" size={18} className="text-forest" />}
                </button>
              </li>
            ))}
          </ul>
        </Sheet>
      )}
    </div>
  )
}
