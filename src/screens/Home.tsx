import { ACTIVITY, BOOKS, QUOTE_OF_DAY, bookById } from '../data'
import { ActivityCard, Carousel, Rule } from '../parts'
import { useStore } from '../store'
import { Cover, Emblem, Icon, IconBtn, InkProgress, Label, SectionHead, Stars, Wordmark } from '../ui'

const RECS = [
  { id: 'secret', why: 'Because you loved', ref: 'Stoner' },
  { id: 'master', why: 'Readers of', ref: 'Piranesi also kept' },
  { id: 'sargasso', why: 'A companion to', ref: 'Jane Eyre' },
  { id: 'trumpet', why: 'A hidden gem for', ref: 'the curious' },
]

export default function Home() {
  const { push, statuses, progress, unread, saved, toggleSaved, notify } = useStore()
  const reading = BOOKS.filter((b) => statuses[b.id] === 'reading')
  const trending = ['james', 'piranesi', 'secret', 'orbital', 'rebecca', 'intermezzo'].map(bookById)
  const quoteSaved = saved.has('qotd')
  const hour = new Date().getHours()
  const part = hour < 12 ? 'morning' : hour < 18 ? 'afternoon' : 'evening'

  return (
    <div className="pb-6">
      {/* Masthead */}
      <header className="px-6 pt-2">
        <div className="flex h-14 items-center justify-between">
          <div className="flex items-center gap-2.5">
            <Emblem size={30} />
            <Wordmark size={26} />
          </div>
          <IconBtn name="bell" label={`Notifications${unread ? `, ${unread} unread` : ''}`} badge={unread > 0} onClick={() => push({ name: 'notifications' })} className="-mr-2" />
        </div>
        <div className="mt-3 border-y border-ink/80 py-[3px]">
          <div className="flex items-center justify-between border-y border-ink/30 py-1.5">
            <Label className="text-ink/80">Wed · 12 March</Label>
            <Label className="text-ink/80">Edition No. 47</Label>
          </div>
        </div>
        <h1 className="mt-5 font-display text-[40px] font-semibold leading-[0.98] text-ink">
          Good {part},
          <br />
          <em className="font-medium text-burgundy">reader.</em>
        </h1>
        <p className="mt-2 font-body text-[14px] italic text-sepia">You have {reading.length} books open on the nightstand.</p>
      </header>

      {/* A. Currently reading */}
      <section className="mt-9" aria-labelledby="h-reading">
        <SectionHead no="01" title="Between the Pages" action="My shelf" onAction={() => push({ name: 'shelf' })} />
        {reading.length === 0 ? (
          <p className="px-6 font-body italic text-sepia">Nothing on the nightstand yet. Pick something from Discover.</p>
        ) : (
          <div className="no-scrollbar snap-x-row flex gap-3 overflow-x-auto px-6 pb-2">
            {reading.map((b) => {
              const page = progress[b.id] ?? 0
              const pct = page / b.pages
              return (
                <div key={b.id} className="paper-cream relative flex w-[300px] shrink-0 gap-4 border border-rule p-4">
                  <Cover book={b} w={78} onClick={() => push({ name: 'book', id: b.id })} />
                  <div className="flex min-w-0 flex-1 flex-col">
                    <button onClick={() => push({ name: 'book', id: b.id })} className="text-left">
                      <div className="line-clamp-2 font-display text-[19px] font-semibold leading-[1.08]">{b.title}</div>
                    </button>
                    <div className="truncate font-body text-[13px] italic text-sepia">{b.author}</div>
                    <div className="mt-auto">
                      <div className="mb-1 flex items-baseline justify-between">
                        <span className="font-mono text-[11px] text-ink">
                          p. {page} <span className="text-sepia">/ {b.pages}</span>
                        </span>
                        <span className="font-mono text-[11px] text-burgundy">{Math.round(pct * 100)}%</span>
                      </div>
                      <InkProgress value={pct} />
                      <button
                        onClick={() => push({ name: 'progress', id: b.id })}
                        className="mt-2.5 inline-flex h-8 items-center gap-1.5 font-ui text-[11.5px] font-semibold uppercase tracking-[0.12em] text-burgundy"
                      >
                        <Icon name="bookmark" size={14} stroke={1.8} /> Update progress
                      </button>
                    </div>
                  </div>
                </div>
              )
            })}
          </div>
        )}
      </section>

      {/* B. Trending */}
      <section className="mt-10">
        <SectionHead no="02" title="Making the Rounds" action="Discover" onAction={() => push({ name: 'discover' })} kicker="This week" />
        <Carousel books={trending} rank />
      </section>

      {/* E. Quote of the day (placed mid-feed as a pause) */}
      <section className="mx-6 mt-10">
        <figure className="paper-cream relative border border-rule px-6 pb-6 pt-8 text-center shadow-[0_1px_0_#d2c2a6,0_3px_0_-1px_#e6d8bd,0_4px_0_-1px_#d2c2a6]">
          <div className="pointer-events-none absolute inset-1.5 border border-rule/70" />
          <Label className="absolute left-1/2 top-0 -translate-x-1/2 -translate-y-1/2 bg-parchment px-3 text-gold">Quote of the Day</Label>
          <span className="block font-brand text-[64px] leading-[0.5] text-burgundy/80" aria-hidden="true">
            &ldquo;
          </span>
          <blockquote className="mt-3 font-display text-[22px] font-medium italic leading-[1.25] text-ink">{QUOTE_OF_DAY.text}</blockquote>
          <figcaption className="mt-4 font-mono text-[10.5px] uppercase tracking-[0.16em] text-sepia">
            — {QUOTE_OF_DAY.author}, <span className="italic normal-case font-body tracking-normal text-[12px]">{QUOTE_OF_DAY.source}</span>
          </figcaption>
          <button
            onClick={() => {
              toggleSaved('qotd')
              notify(quoteSaved ? 'Removed from your quotes' : 'Saved to your commonplace book')
            }}
            className={`relative mt-4 inline-flex h-9 items-center gap-1.5 font-ui text-[11.5px] font-semibold uppercase tracking-[0.12em] ${quoteSaved ? 'text-forest' : 'text-burgundy'}`}
          >
            <span key={String(quoteSaved)} className={quoteSaved ? 'anim-bookmark' : ''}>
              <Icon name="bookmark" size={15} stroke={1.8} fill={quoteSaved ? 'currentColor' : 'none'} />
            </span>
            {quoteSaved ? 'Saved to journal' : 'Keep this quote'}
          </button>
        </figure>
      </section>

      {/* C. Community */}
      <section className="mt-10">
        <SectionHead no="03" title="Notes from the Reading Room" action="See all" onAction={() => push({ name: 'community' })} />
        <div className="divide-y divide-rule border-y border-rule">
          {ACTIVITY.slice(0, 3).map((a) => (
            <ActivityCard key={a.id} a={a} compact />
          ))}
        </div>
      </section>

      {/* D. Recommendations */}
      <section className="mt-10">
        <SectionHead no="04" title="Pulled From the Shelves" kicker="For you" />
        <div className="no-scrollbar snap-x-row flex gap-3 overflow-x-auto px-6 pb-2">
          {RECS.map((r) => {
            const b = bookById(r.id)
            return (
              <button
                key={r.id}
                onClick={() => push({ name: 'book', id: b.id })}
                className="cover-lift paper relative w-[260px] shrink-0 border border-rule text-left shadow-[0_6px_14px_-10px_rgba(41,39,33,.5)]"
              >
                {/* library catalog card */}
                <div className="flex items-center justify-between border-b border-burgundy/40 px-4 py-2">
                  <Label className="text-[9.5px] text-burgundy">
                    {r.why} <span className="italic">{r.ref}</span>
                  </Label>
                  <span className="font-mono text-[9.5px] text-sepia">{b.year}</span>
                </div>
                <div className="flex gap-3.5 p-4">
                  <Cover book={b} w={64} />
                  <div className="min-w-0">
                    <div className="font-display text-[18px] font-semibold leading-[1.08]">{b.title}</div>
                    <div className="mt-0.5 font-body text-[12.5px] italic text-sepia">{b.author}</div>
                    <Stars value={b.rating} size={10} className="mt-1.5" />
                    <p className="mt-1.5 line-clamp-2 font-body text-[12px] leading-snug text-ink/80">{b.blurb}</p>
                  </div>
                </div>
                <div className="absolute bottom-2 right-3 h-3 w-3 rounded-full border border-rule" aria-hidden="true" />
              </button>
            )
          })}
        </div>
      </section>

      <Rule className="mt-10" />
      <div className="flex flex-col items-center py-8 text-center">
        <Emblem size={34} color="#a4774f" />
        <p className="mt-2 font-display text-[16px] italic text-sepia">That is all for this edition.</p>
      </div>
    </div>
  )
}
