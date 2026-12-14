import { useState } from 'react'
import { BOOKS, LISTS, REVIEWS, STATUS_LABEL, bookById, readerById, type Status } from '../data'
import { Carousel } from '../parts'
import { useStore } from '../store'
import { Avatar, Btn, Cover, Icon, IconBtn, Label, SectionHead, StarInput, Stars, Toggle, TopBar, fmt } from '../ui'

const STATUS_ICON: Record<Status, string> = { want: 'bookmark', reading: 'book', read: 'check', dnf: 'x' }

export function BookDetails({ id }: { id: string }) {
  const s = useStore()
  const b = bookById(id)
  const [more, setMore] = useState(false)
  const [spoilers, setSpoilers] = useState<Set<number>>(new Set())
  const [lists, setLists] = useState<Set<string>>(new Set())
  const status = s.statuses[id]
  const mine = s.ratings[id] ?? 0
  const saved = status === 'want'
  const reviews = REVIEWS[id] ?? REVIEWS.default
  const similar = BOOKS.filter((x) => x.id !== id && (x.genre === b.genre || Math.abs(x.year - b.year) < 25)).slice(0, 6)
  const hist = [0.62, 0.24, 0.09, 0.03, 0.02].map((v, i) => (i === 0 ? v - (5 - b.rating) * 0.3 : v + (5 - b.rating) * 0.07))
  const call = `${b.author.split(' ').slice(-1)[0].slice(0, 2).toUpperCase()} ${String(b.year).slice(-3)}.${b.pages}`

  const pick = (st: Status) => {
    if (status === st) {
      s.setStatus(id, null)
      s.notify(`Removed from ${STATUS_LABEL[st]}`)
      return
    }
    s.setStatus(id, st)
    s.notify(`Shelved under ${STATUS_LABEL[st]}`)
    if (st === 'reading' && !s.progress[id]) s.setProgress(id, 0)
  }

  return (
    <div className="pb-[120px]">
      <TopBar
        kicker="Book Dossier"
        title={b.title}
        right={
          <>
            <IconBtn name="share" label="Share" onClick={() => s.notify('Link copied to clipboard')} />
            <IconBtn name="plus" label="Add to shelf" onClick={() => s.openSheet({ kind: 'shelf', bookId: id })} />
          </>
        }
      />

      {/* Hero */}
      <section className="paper-cream relative border-b border-rule px-6 pb-8 pt-8">
        <div className="pointer-events-none absolute inset-x-0 top-0 h-full bg-[radial-gradient(ellipse_at_50%_35%,rgba(242,232,213,.9),transparent_65%)]" />
        <div className="relative flex justify-center">
          <div className="relative">
            <Cover book={b} w={170} />
            {saved && <span className="anim-bookmark absolute -top-1 right-5 h-12 w-5 bg-burgundy shadow-md [clip-path:polygon(0_0,100%_0,100%_100%,50%_80%,0_100%)]" aria-hidden="true" />}
          </div>
        </div>
        <div className="relative mt-7 text-center">
          <h1 className="font-display text-[34px] font-semibold leading-[1.02]">{b.title}</h1>
          <p className="mt-1.5 font-body text-[16px] italic text-sepia">
            by <span className="text-ink">{b.author}</span>
          </p>
          <div className="mt-3 flex items-center justify-center gap-2.5 font-mono text-[11px] uppercase tracking-[0.14em] text-sepia">
            <span>{b.year}</span>
            <span className="h-1 w-1 rounded-full bg-gold" />
            <button onClick={() => s.push({ name: 'discover', genre: b.genre })} className="underline decoration-rule underline-offset-4 hover:text-ink">
              {b.genre}
            </button>
            <span className="h-1 w-1 rounded-full bg-gold" />
            <span>{b.pages} pp</span>
          </div>
        </div>
        <div className="relative mt-6 grid grid-cols-3 divide-x divide-rule border-y border-rule py-3 text-center">
          <div>
            <div className="font-brand text-[26px] leading-none">{b.rating.toFixed(1)}</div>
            <Stars value={b.rating} size={10} className="mt-1" />
          </div>
          <div>
            <div className="font-brand text-[26px] leading-none">{fmt(b.ratings)}</div>
            <Label className="text-[9.5px]">Ratings</Label>
          </div>
          <div>
            <div className="font-brand text-[26px] leading-none">{fmt(Math.round(b.ratings * 0.21))}</div>
            <Label className="text-[9.5px]">Reviews</Label>
          </div>
        </div>
      </section>

      {/* Your rating */}
      <section className="px-6 pt-7 text-center">
        <Label>{mine ? 'Your rating' : 'Tap to rate & review'}</Label>
        <div className="mt-3 flex justify-center">
          <StarInput
            value={mine}
            size={38}
            onChange={(v) => {
              s.setRating(id, v)
              if (v > 0) window.setTimeout(() => s.push({ name: 'review', id }), 380)
            }}
          />
        </div>
      </section>

      {/* Status */}
      <section className="mt-7 px-6">
        <Label>Reading status</Label>
        <div className="mt-2.5 grid grid-cols-2 gap-2">
          {(Object.keys(STATUS_LABEL) as Status[]).map((st) => {
            const on = status === st
            return (
              <button
                key={st}
                onClick={() => pick(st)}
                aria-pressed={on}
                className={`flex h-12 items-center gap-2.5 rounded-[3px] border px-3.5 text-left font-ui text-[13px] font-medium transition active:scale-[0.97] ${
                  on ? 'border-burgundy bg-burgundy text-parchment shadow-[inset_0_-2px_0_rgba(0,0,0,.2)]' : 'border-rule bg-parchment text-ink hover:border-sepia'
                }`}
              >
                <span key={String(on)} className={on ? 'anim-star' : ''}>
                  <Icon name={STATUS_ICON[st]} size={17} stroke={1.8} fill={on && st === 'want' ? 'currentColor' : 'none'} />
                </span>
                {STATUS_LABEL[st]}
              </button>
            )
          })}
        </div>
        {status === 'reading' && (
          <button onClick={() => s.push({ name: 'progress', id })} className="mt-3 flex w-full items-center justify-between border border-dashed border-burgundy/50 px-4 py-3 text-left">
            <span className="font-ui text-[13px] text-ink">
              On page <span className="font-mono">{s.progress[id] ?? 0}</span> of <span className="font-mono">{b.pages}</span>
            </span>
            <span className="font-ui text-[11.5px] font-semibold uppercase tracking-[0.12em] text-burgundy">Update →</span>
          </button>
        )}
      </section>

      {/* Description */}
      <section className="mt-9 px-6">
        <Label className="text-gold">Synopsis</Label>
        <p className="mt-2 font-display text-[21px] italic leading-snug text-ink">{b.blurb}</p>
        <p className={`mt-3 font-body text-[15px] leading-[1.7] text-ink/90 ${more ? '' : 'line-clamp-4'}`}>{b.description}</p>
        <button onClick={() => setMore(!more)} className="mt-1 py-1 font-ui text-[12.5px] font-medium text-burgundy underline decoration-rule underline-offset-4">
          {more ? 'Show less' : 'Read more'}
        </button>

        {/* catalogue card */}
        <dl className="paper-cream relative mt-6 border border-rule font-mono text-[11.5px]">
          <div className="flex items-center justify-between border-b border-burgundy/40 px-4 py-2">
            <span className="tracking-[0.16em] text-burgundy">CATALOGUE CARD</span>
            <span className="text-sepia">{call}</span>
          </div>
          {[
            ['Publisher', b.publisher],
            ['First published', String(b.year)],
            ['Length', `${b.pages} pages`],
            ['Shelved under', b.genre],
          ].map(([k, v]) => (
            <div key={k} className="flex justify-between border-b border-rule/60 px-4 py-2 last:border-0">
              <dt className="uppercase tracking-[0.1em] text-sepia">{k}</dt>
              <dd className="text-ink">{v}</dd>
            </div>
          ))}
        </dl>
      </section>

      {/* Stats */}
      <section className="mt-10">
        <SectionHead title="Reader Statistics" kicker="Across Shelfy" />
        <div className="px-6">
          <div className="grid grid-cols-3 gap-2 text-center">
            {[
              ['Have read', b.ratings * 1.6],
              ['Reading now', b.ratings * 0.08],
              ['Want to read', b.ratings * 2.3],
            ].map(([k, v]) => (
              <div key={k as string} className="border border-rule py-3">
                <div className="font-mono text-[17px] text-ink">{fmt(Math.round(v as number))}</div>
                <Label className="text-[9px]">{k}</Label>
              </div>
            ))}
          </div>
          <div className="mt-4 space-y-1.5">
            {hist.map((v, i) => (
              <div key={i} className="flex items-center gap-3">
                <span className="w-6 font-mono text-[11px] text-sepia">{5 - i}★</span>
                <div className="h-2 flex-1 bg-cream">
                  <div className="ink-line h-full bg-forest" style={{ width: `${Math.max(2, v * 100)}%` }} />
                </div>
                <span className="w-9 text-right font-mono text-[11px] text-sepia">{Math.round(Math.max(0.01, v) * 100)}%</span>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* Quotes */}
      <section className="mt-10">
        <SectionHead title="Memorable Quotes" kicker={`${b.quotes.length} highlighted`} />
        <div className="no-scrollbar snap-x-row flex gap-3 overflow-x-auto px-6">
          {b.quotes.map((q, i) => {
            const key = `${id}-q${i}`
            const kept = s.saved.has(key)
            return (
              <figure key={i} className="paper-cream relative w-[280px] shrink-0 border border-rule p-5">
                <span className="font-brand text-[44px] leading-[0.4] text-burgundy/70" aria-hidden="true">
                  &ldquo;
                </span>
                <blockquote className="mt-1 font-display text-[19px] italic leading-snug">{q}</blockquote>
                <figcaption className="mt-3 flex items-center justify-between">
                  <Label className="text-[9.5px]">Highlighted by {fmt(1200 - i * 430)}</Label>
                  <button
                    onClick={() => {
                      s.toggleSaved(key)
                      s.notify(kept ? 'Quote removed' : 'Quote saved to your journal')
                    }}
                    aria-label={kept ? 'Remove quote' : 'Save quote'}
                    className={kept ? 'text-burgundy' : 'text-sepia'}
                  >
                    <span key={String(kept)} className={`inline-block ${kept ? 'anim-bookmark' : ''}`}>
                      <Icon name="bookmark" size={18} fill={kept ? 'currentColor' : 'none'} />
                    </span>
                  </button>
                </figcaption>
              </figure>
            )
          })}
        </div>
      </section>

      {/* Reviews */}
      <section className="mt-10">
        <SectionHead title="Community Reviews" action="Write one" onAction={() => s.push({ name: 'review', id })} />
        <div className="divide-y divide-rule border-y border-rule">
          {s.reviews[id] && (
            <div className="bg-cream/50 px-6 py-5">
              <div className="flex items-center gap-3">
                <Avatar id="me" size={30} />
                <span className="font-ui text-[13px] font-semibold">Your review</span>
                <Stars value={s.reviews[id].rating} size={11} />
                <button onClick={() => s.push({ name: 'review', id })} className="ml-auto font-ui text-[12px] text-burgundy underline underline-offset-2">
                  Edit
                </button>
              </div>
              <p className="mt-2.5 font-body text-[14.5px] leading-[1.65]">{s.reviews[id].text}</p>
            </div>
          )}
          {reviews.map((rv, i) => {
            const r = readerById(rv.reader)
            const lid = `${id}-r${i}`
            const liked = s.liked.has(lid)
            const hidden = rv.spoiler && !spoilers.has(i)
            return (
              <article key={i} className="px-6 py-5">
                <div className="flex items-center gap-3">
                  <button onClick={() => s.push({ name: 'profile', reader: r.id })} className="flex items-center gap-3 text-left">
                    <Avatar id={r.id} size={30} />
                    <span>
                      <span className="block font-ui text-[13px] font-semibold leading-tight">{r.name}</span>
                      <span className="font-mono text-[10.5px] text-sepia">{rv.time}</span>
                    </span>
                  </button>
                  <Stars value={rv.rating} size={11} className="ml-auto" />
                </div>
                {hidden ? (
                  <button onClick={() => setSpoilers(new Set(spoilers).add(i))} className="mt-3 flex w-full items-center gap-2 border border-dashed border-rule px-4 py-3 font-ui text-[13px] text-sepia">
                    <Icon name="eyeOff" size={16} /> This review contains spoilers. <span className="ml-auto text-burgundy underline">Reveal</span>
                  </button>
                ) : (
                  <p className="mt-3 font-body text-[14.5px] leading-[1.65] text-ink/90">{rv.text}</p>
                )}
                <div className="mt-2.5 flex items-center gap-5">
                  <button onClick={() => s.toggleLike(lid)} aria-pressed={liked} className={`flex items-center gap-1.5 py-1 font-mono text-[11.5px] ${liked ? 'text-burgundy' : 'text-sepia'}`}>
                    <span key={String(liked)} className={liked ? 'anim-star' : ''}>
                      <Icon name="heart" size={16} fill={liked ? 'currentColor' : 'none'} />
                    </span>
                    {rv.likes + (liked ? 1 : 0)}
                  </button>
                  <button onClick={() => s.openSheet({ kind: 'comments', id: lid, title: b.title })} className="flex items-center gap-1.5 py-1 font-mono text-[11.5px] text-sepia">
                    <Icon name="comment" size={16} /> Reply
                  </button>
                </div>
              </article>
            )
          })}
        </div>
      </section>

      {/* Lists */}
      <section className="mt-10">
        <SectionHead title="Add to a Personal Shelf" kicker="Your lists" />
        <ul className="mx-6 divide-y divide-rule border-y border-rule">
          {LISTS.map((l) => {
            const on = lists.has(l.title) || l.books.includes(id)
            return (
              <li key={l.title}>
                <button
                  onClick={() => {
                    const n = new Set(lists)
                    if (n.has(l.title)) n.delete(l.title)
                    else n.add(l.title)
                    setLists(n)
                    s.notify(n.has(l.title) ? `Added to “${l.title}”` : `Removed from “${l.title}”`)
                  }}
                  disabled={l.books.includes(id)}
                  className="flex h-14 w-full items-center justify-between text-left"
                >
                  <span>
                    <span className="block font-display text-[18px] font-semibold leading-tight">{l.title}</span>
                    <span className="font-mono text-[10.5px] text-sepia">{l.count + (lists.has(l.title) ? 1 : 0)} books</span>
                  </span>
                  <span className={`flex h-8 w-8 items-center justify-center rounded-full border transition ${on ? 'border-forest bg-forest text-parchment' : 'border-rule text-burgundy'}`}>
                    <Icon name={on ? 'check' : 'plus'} size={16} stroke={1.8} />
                  </span>
                </button>
              </li>
            )
          })}
        </ul>
      </section>

      <section className="mt-10">
        <SectionHead title="Similar Books" kicker="Shelved nearby" />
        <Carousel books={similar} w={100} />
      </section>

      {/* Floating action */}
      <div className="pointer-events-none absolute inset-x-0 bottom-0 z-30 bg-gradient-to-t from-parchment via-parchment/95 to-transparent px-5 pb-8 pt-8">
        <div className="pointer-events-auto flex gap-2.5">
          <button
            onClick={() => pick('want')}
            aria-pressed={saved}
            aria-label={saved ? 'Remove from Want to Read' : 'Save to Want to Read'}
            className={`flex h-[52px] w-[52px] shrink-0 items-center justify-center rounded-[3px] border transition active:scale-95 ${saved ? 'border-burgundy text-burgundy' : 'border-ink/70 text-ink'}`}
          >
            <span key={String(saved)} className={saved ? 'anim-bookmark' : ''}>
              <Icon name="bookmark" size={21} fill={saved ? 'currentColor' : 'none'} />
            </span>
          </button>
          <Btn size="lg" className="flex-1" icon="pen" onClick={() => s.push({ name: 'review', id })}>
            {s.reviews[id] ? 'Edit your review' : 'Rate & Review'}
          </Btn>
        </div>
      </div>
    </div>
  )
}

const MOOD = ['', 'Not for me', 'Had its moments', 'A good read', 'A great read', 'A lifelong favorite']

export function Review({ id }: { id: string }) {
  const s = useStore()
  const b = bookById(id)
  const prev = s.reviews[id]
  const [rating, setRating] = useState(prev?.rating ?? s.ratings[id] ?? 0)
  const [text, setText] = useState(prev?.text ?? '')
  const [spoiler, setSpoiler] = useState(prev?.spoiler ?? false)
  const [pub, setPub] = useState(prev?.isPublic ?? true)
  const [done, setDone] = useState(false)

  const publish = () => {
    s.saveReview(id, { rating, text, spoiler, isPublic: pub, date: 'Today' })
    if (s.statuses[id] !== 'read') s.setStatus(id, 'read')
    setDone(true)
    window.setTimeout(() => {
      s.back()
      s.notify(pub ? 'Review published to the reading room' : 'Private review saved to your journal')
    }, 1300)
  }

  return (
    <div className="flex min-h-full flex-col">
      <div className="sticky top-0 z-30 flex h-14 items-center justify-between border-b border-rule/70 bg-parchment/95 px-4 backdrop-blur">
        <button onClick={s.back} className="px-2 py-2 font-ui text-[14px] text-sepia">
          Cancel
        </button>
        <Label className="text-ink">{prev ? 'Edit review' : 'New review'}</Label>
        <button onClick={publish} disabled={!rating} className="px-2 py-2 font-ui text-[14px] font-semibold text-burgundy disabled:opacity-35">
          Publish
        </button>
      </div>

      <div className="flex items-center gap-4 px-6 pt-6">
        <Cover book={b} w={56} />
        <div className="min-w-0">
          <Label className="text-gold">Reviewing</Label>
          <div className="font-display text-[22px] font-semibold italic leading-tight">{b.title}</div>
          <div className="font-body text-[13px] text-sepia">
            {b.author}, {b.year}
          </div>
        </div>
      </div>

      <div className="mx-6 mt-6 border-y border-rule py-5 text-center">
        <StarInput value={rating} onChange={setRating} size={42} />
        <div key={rating} className="anim-fade mt-2 h-6 font-display text-[18px] italic text-burgundy">
          {rating ? `${MOOD[Math.ceil(rating)]} · ${rating} / 5` : <span className="text-sepia">Half-stars welcome. Tap the left of a star.</span>}
        </div>
      </div>

      <div className="relative mx-6 mt-5 flex-1">
        <Label>Dear reader, I thought…</Label>
        <textarea
          value={text}
          onChange={(e) => setText(e.target.value)}
          placeholder="What stayed with you after the last page?"
          aria-label="Your review"
          className="ruled mt-1 h-[260px] w-full resize-none bg-transparent font-body text-[16.5px] leading-[32px] text-ink placeholder:italic placeholder:text-sepia/60 focus:outline-none"
        />
        <div className="text-right font-mono text-[10.5px] text-sepia">{text.trim() ? text.trim().split(/\s+/).length : 0} words</div>
      </div>

      <div className="mx-6 mt-4 divide-y divide-rule border-y border-rule">
        <div className="flex items-center justify-between py-3.5">
          <span>
            <span className="flex items-center gap-2 font-ui text-[14px] font-medium">
              <Icon name="eyeOff" size={17} className="text-sepia" /> Contains spoilers
            </span>
            <span className="ml-[25px] block font-ui text-[12px] text-sepia">Readers will see a warning first.</span>
          </span>
          <Toggle on={spoiler} onChange={setSpoiler} label="Contains spoilers" />
        </div>
        <div className="py-3.5">
          <span className="font-ui text-[14px] font-medium">Who can read this?</span>
          <div className="mt-2.5 grid grid-cols-2 gap-2" role="radiogroup">
            {[
              [true, 'globe', 'Public', 'Shared to the reading room'],
              [false, 'lock', 'Private', 'Only in your journal'],
            ].map(([v, icon, l, d]) => (
              <button
                key={l as string}
                role="radio"
                aria-checked={pub === v}
                onClick={() => setPub(v as boolean)}
                className={`rounded-[3px] border p-3 text-left transition active:scale-[0.98] ${pub === v ? 'border-ink bg-ink text-parchment' : 'border-rule'}`}
              >
                <Icon name={icon as string} size={17} />
                <div className="mt-1 font-ui text-[13.5px] font-semibold">{l as string}</div>
                <div className={`font-ui text-[11.5px] ${pub === v ? 'text-parchment/70' : 'text-sepia'}`}>{d as string}</div>
              </button>
            ))}
          </div>
        </div>
      </div>

      <div className="px-6 pb-10 pt-5">
        <Btn full size="lg" onClick={publish} disabled={!rating}>
          {rating ? 'Publish review' : 'Choose a rating to publish'}
        </Btn>
      </div>

      {done && (
        <div className="anim-fade absolute inset-0 z-50 flex flex-col items-center justify-center bg-parchment/92 backdrop-blur-sm">
          <div className="anim-stamp flex h-[150px] w-[150px] flex-col items-center justify-center rounded-full border-[3px] border-double border-burgundy text-burgundy">
            <span className="font-mono text-[10px] tracking-[0.2em]">SHELFY · {new Date().getFullYear()}</span>
            <span className="font-display text-[30px] font-bold italic leading-none">Filed</span>
            <Stars value={rating} size={12} className="mt-1" />
          </div>
          <p className="mt-6 font-display text-[20px] italic text-ink">Your thoughts are on record.</p>
        </div>
      )}
    </div>
  )
}

export function Progress({ id }: { id: string }) {
  const s = useStore()
  const b = bookById(id)
  const start = s.progress[id] ?? 0
  const [page, setPage] = useState(start)
  const [note, setNote] = useState('')
  const pct = page / b.pages
  const clamp = (n: number) => Math.max(0, Math.min(b.pages, Math.round(n)))
  const left = b.pages - page
  const mins = Math.round(left * 1.6)

  const save = () => {
    s.setProgress(id, page)
    if (note.trim()) {
      s.saveEntry({
        id: `p${Date.now()}`,
        title: `Notes at page ${page}`,
        body: note.trim(),
        date: new Date().toISOString().slice(0, 10),
        book: id,
        tags: ['progress'],
        kind: 'note',
      })
    }
    if (page >= b.pages) {
      s.setStatus(id, 'read')
      s.back()
      s.notify(`Finished! ${b.title} is now shelved under Read.`)
      return
    }
    if (s.statuses[id] !== 'reading') s.setStatus(id, 'reading')
    s.back()
    s.notify(`Bookmark moved to page ${page}${note.trim() ? ' · note saved' : ''}`)
  }

  return (
    <div className="pb-10">
      <TopBar kicker="Reading Progress" title="Move your bookmark" />

      <div className="flex flex-col items-center px-6 pt-7">
        <div className="relative">
          <Cover book={b} w={132} />
          <span className="absolute -bottom-6 right-5 h-14 w-4 bg-burgundy shadow-md [clip-path:polygon(0_0,100%_0,100%_100%,50%_82%,0_100%)]" aria-hidden="true" />
        </div>
        <h1 className="mt-8 text-center font-display text-[28px] font-semibold leading-tight">{b.title}</h1>
        <p className="font-body text-[14px] italic text-sepia">{b.author}</p>
      </div>

      <div className="mt-7 flex items-end justify-center gap-1">
        <span className="font-brand text-[64px] leading-none text-ink" aria-live="polite">
          {Math.round(pct * 100)}
        </span>
        <span className="mb-2 font-brand text-[26px] text-burgundy">%</span>
      </div>
      <p className="text-center font-mono text-[11px] uppercase tracking-[0.14em] text-sepia">
        {left > 0 ? `${left} pages left · about ${Math.floor(mins / 60)}h ${mins % 60}m` : 'The end. Bravo.'}
      </p>

      {/* page-block bookmark track */}
      <div className="mt-7 px-6">
        <div className="relative h-[64px]">
          <div
            className="absolute inset-x-0 top-3 h-7 rounded-[2px] border border-rule"
            style={{ background: 'repeating-linear-gradient(90deg, #efe3cc 0 2px, #e2d3b6 2px 3px)' }}
          />
          <div className="ink-line absolute left-0 top-3 h-7 rounded-l-[2px] bg-burgundy/15" style={{ width: `${pct * 100}%` }} />
          <div className="ink-line absolute left-0 top-[52px] h-[2px] rounded-full bg-burgundy" style={{ width: `${pct * 100}%` }} />
          <div className="absolute top-0 transition-[left] duration-300" style={{ left: `calc(${pct * 100}% - 9px)` }} aria-hidden="true">
            <div className="h-[50px] w-[18px] bg-burgundy shadow-[0_4px_8px_-2px_rgba(41,39,33,.5)] [clip-path:polygon(0_0,100%_0,100%_100%,50%_78%,0_100%)]" />
          </div>
          <input
            type="range"
            min={0}
            max={b.pages}
            value={page}
            onChange={(e) => setPage(Number(e.target.value))}
            aria-label="Current page"
            className="absolute inset-0 h-full w-full cursor-pointer opacity-0"
          />
        </div>
        <div className="mt-1 flex justify-between font-mono text-[10.5px] text-sepia">
          <span>p. 1</span>
          <span>p. {b.pages}</span>
        </div>
      </div>

      <div className="mx-6 mt-6 flex items-center justify-between border-y border-rule py-4">
        <button onClick={() => setPage(clamp(page - 1))} aria-label="Previous page" className="flex h-11 w-11 items-center justify-center rounded-full border border-rule text-ink active:scale-90">
          <span className="text-[22px] leading-none">−</span>
        </button>
        <label className="text-center">
          <Label className="block">Current page</Label>
          <span className="mt-1 flex items-baseline justify-center gap-2">
            <input
              type="number"
              inputMode="numeric"
              value={page}
              onChange={(e) => setPage(clamp(Number(e.target.value)))}
              className="w-[84px] border-b border-ink/40 bg-transparent text-center font-mono text-[26px] text-ink focus:border-burgundy focus:outline-none"
            />
            <span className="font-mono text-[15px] text-sepia">/ {b.pages}</span>
          </span>
        </label>
        <button onClick={() => setPage(clamp(page + 1))} aria-label="Next page" className="flex h-11 w-11 items-center justify-center rounded-full border border-rule text-ink active:scale-90">
          <Icon name="plus" size={18} />
        </button>
      </div>

      <div className="no-scrollbar mt-4 flex gap-2 overflow-x-auto px-6">
        {[
          ['+10 pages', page + 10],
          ['+ a chapter', page + 24],
          ['+50 pages', page + 50],
          ['I finished it', b.pages],
        ].map(([l, v]) => (
          <button
            key={l as string}
            onClick={() => setPage(clamp(v as number))}
            className={`h-9 shrink-0 rounded-full border px-4 font-ui text-[13px] font-medium transition active:scale-95 ${l === 'I finished it' ? 'border-forest text-forest' : 'border-rule'}`}
          >
            {l as string}
          </button>
        ))}
      </div>

      <div className="mx-6 mt-7">
        <Label>Margin note · optional</Label>
        <textarea
          value={note}
          onChange={(e) => setNote(e.target.value)}
          placeholder="A line you underlined, a thought you had…"
          className="ruled mt-1 h-[96px] w-full resize-none bg-transparent font-body text-[15.5px] leading-[32px] placeholder:italic placeholder:text-sepia/60 focus:outline-none"
          aria-label="Reading note"
        />
        <p className="font-ui text-[11.5px] text-sepia">Notes are saved to your Journal, attached to this book.</p>
      </div>

      <div className="px-6 pt-6">
        <Btn full size="lg" onClick={save} disabled={page === start && !note.trim()} variant={page >= b.pages ? 'forest' : 'primary'}>
          {page >= b.pages ? 'Mark as finished' : 'Update progress'}
        </Btn>
      </div>
    </div>
  )
}
