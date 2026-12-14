import { useEffect, useMemo, useRef, useState } from 'react'
import { BOOKS, GENRES, bookById, type Book } from '../data'
import { Carousel } from '../parts'
import { useStore } from '../store'
import { Btn, Chip, Cover, Empty, Icon, IconBtn, Label, SectionHead, Sheet, Stars, TopBar, fmt } from '../ui'

type Sort = 'Popular' | 'Highest rated' | 'Newest' | 'Title A–Z'
type Length = 'Any' | 'Short' | 'Medium' | 'Long'
type Era = 'Any' | 'Before 1900' | '1900–1979' | '1980 onward'

function applyFilters(list: Book[], sort: Sort, length: Length, era: Era) {
  let out = list.filter((b) => {
    if (length === 'Short' && b.pages >= 250) return false
    if (length === 'Medium' && (b.pages < 250 || b.pages > 450)) return false
    if (length === 'Long' && b.pages <= 450) return false
    if (era === 'Before 1900' && b.year >= 1900) return false
    if (era === '1900–1979' && (b.year < 1900 || b.year > 1979)) return false
    if (era === '1980 onward' && b.year < 1980) return false
    return true
  })
  out = [...out].sort((a, b) =>
    sort === 'Highest rated' ? b.rating - a.rating : sort === 'Newest' ? b.year - a.year : sort === 'Title A–Z' ? a.title.localeCompare(b.title) : b.ratings - a.ratings,
  )
  return out
}

const GENRE_MATCH = (b: Book, g: string) => b.genre === g || (g === 'Classics' && b.year < 1950)

export function Discover() {
  const { push, route, stack } = useStore()
  const [genre, setGenre] = useState<string | null>(route.name === 'discover' ? route.genre ?? null : null)
  const [filterOpen, setFilterOpen] = useState(false)
  const [sort, setSort] = useState<Sort>('Popular')
  const [length, setLength] = useState<Length>('Any')
  const [era, setEra] = useState<Era>('Any')
  const active = sort !== 'Popular' || length !== 'Any' || era !== 'Any'

  const results = useMemo(() => applyFilters(genre ? BOOKS.filter((b) => GENRE_MATCH(b, genre)) : BOOKS, sort, length, era), [genre, sort, length, era])
  const ids = (a: string[]) => a.map(bookById)

  return (
    <div className="pb-6">
      {stack.length > 1 && <TopBar title="Discover" />}
      <header className="px-6 pt-4">
        <Label className="text-gold">The Bookshop · Aisle by aisle</Label>
        <h1 className="mt-1.5 font-display text-[40px] font-semibold leading-[0.98]">
          Find your next <em className="text-burgundy">story.</em>
        </h1>
        <div className="mt-5 flex items-center gap-2">
          <button
            onClick={() => push({ name: 'search' })}
            className="flex h-12 flex-1 items-center gap-3 rounded-[3px] border border-rule bg-cream/60 px-4 text-left transition hover:border-sepia"
          >
            <Icon name="search" size={19} className="text-sepia" />
            <span className="font-body text-[15px] italic text-sepia">Titles, authors, or a half-remembered line…</span>
          </button>
          <button
            onClick={() => setFilterOpen(true)}
            aria-label="Filter and sort"
            className={`relative flex h-12 w-12 items-center justify-center rounded-[3px] border transition ${active ? 'border-ink bg-ink text-parchment' : 'border-rule text-ink hover:border-sepia'}`}
          >
            <Icon name="sliders" size={20} />
            {active && <span className="absolute -right-1 -top-1 h-2.5 w-2.5 rounded-full bg-burgundy ring-2 ring-parchment" />}
          </button>
        </div>
      </header>

      <div className="no-scrollbar mt-5 flex gap-2 overflow-x-auto px-6 pb-1" role="group" aria-label="Genres">
        <Chip active={!genre} onClick={() => setGenre(null)}>
          All
        </Chip>
        {GENRES.map((g) => (
          <Chip key={g} active={genre === g} onClick={() => setGenre(genre === g ? null : g)}>
            {g}
          </Chip>
        ))}
      </div>

      {genre || active ? (
        <section className="anim-fade mt-8">
          <div className="mb-4 flex items-end justify-between px-6">
            <div>
              <Label>{results.length} volumes · {sort}</Label>
              <h2 className="font-display text-[28px] font-semibold leading-tight">{genre ?? 'All shelves'}</h2>
            </div>
            <button
              onClick={() => {
                setGenre(null)
                setSort('Popular')
                setLength('Any')
                setEra('Any')
              }}
              className="py-1 font-ui text-[12.5px] font-medium text-burgundy underline decoration-rule underline-offset-4"
            >
              Clear
            </button>
          </div>
          {results.length ? (
            <div className="grid grid-cols-3 gap-x-4 gap-y-6 px-6">
              {results.map((b) => (
                <div key={b.id}>
                  <Cover book={b} w={102} onClick={() => push({ name: 'book', id: b.id })} />
                  <div className="mt-2 line-clamp-2 font-display text-[15px] font-semibold leading-[1.1]">{b.title}</div>
                  <div className="mt-1 flex items-center gap-1">
                    <Stars value={b.rating} size={9} />
                    <span className="font-mono text-[10px] text-sepia">{b.rating}</span>
                  </div>
                </div>
              ))}
            </div>
          ) : (
            <Empty title="An empty aisle." body="No volumes match these filters. Try widening the era or page length." action="Reset filters" onAction={() => { setLength('Any'); setEra('Any') }} />
          )}
        </section>
      ) : (
        <>
          {/* Featured collection */}
          <section className="mt-8 px-6">
            <button onClick={() => setGenre('Mystery')} className="cover-lift relative block w-full overflow-hidden bg-forest p-6 text-left text-parchment">
              <div className="pointer-events-none absolute inset-2 border border-gold/50" />
              <Label className="text-gold">Featured Collection · No. 12</Label>
              <h2 className="mt-2 max-w-[190px] font-display text-[32px] font-semibold italic leading-[1]">The Gothic Season</h2>
              <p className="mt-2 max-w-[175px] font-body text-[13px] leading-snug text-parchment/80">Houses with long memories, and the women who walk their halls.</p>
              <span className="mt-4 inline-flex items-center gap-1.5 font-ui text-[11.5px] font-semibold uppercase tracking-[0.14em] text-gold">
                Browse 18 books <Icon name="arrowR" size={14} stroke={1.8} />
              </span>
              <div className="absolute -right-3 bottom-4 h-[150px] w-[150px]" aria-hidden="true">
                <Cover book="hillhouse" w={70} className="absolute right-[78px] top-4 -rotate-[10deg]" />
                <Cover book="janeeyre" w={70} className="absolute right-[42px] top-0 rotate-[2deg]" />
                <Cover book="rebecca" w={74} className="absolute right-2 top-5 rotate-[12deg]" />
              </div>
            </button>
          </section>

          <section className="mt-10">
            <SectionHead no="01" title="Trending Now" kicker="Most shelved" />
            <Carousel books={ids(['james', 'piranesi', 'secret', 'orbital', 'intermezzo', 'rebecca'])} rank />
          </section>
          <section className="mt-9">
            <SectionHead no="02" title="Most-Loved Classics" action="See all" onAction={() => setGenre('Classics')} />
            <Carousel books={ids(['middlemarch', 'janeeyre', 'frankenstein', 'roomview', 'master', 'leaves'])} w={104} />
          </section>

          {/* Hidden gems — bookseller's note style */}
          <section className="mt-10">
            <SectionHead no="03" title="Hidden Literary Gems" kicker="Staff picks" />
            <div className="space-y-3 px-6">
              {ids(['trumpet', 'sargasso', 'bluets']).map((b, i) => (
                <button key={b.id} onClick={() => push({ name: 'book', id: b.id })} className="cover-lift flex w-full items-center gap-4 border border-rule bg-cream/50 p-3 text-left">
                  <span className="w-6 text-center font-display text-[26px] italic text-gold">{['i', 'ii', 'iii'][i]}</span>
                  <Cover book={b} w={52} />
                  <div className="min-w-0 flex-1">
                    <div className="font-display text-[18px] font-semibold leading-tight">{b.title}</div>
                    <div className="font-body text-[12.5px] italic text-sepia">{b.author}, {b.year}</div>
                    <p className="mt-1 line-clamp-1 font-body text-[12.5px] text-ink/80">{b.blurb}</p>
                  </div>
                </button>
              ))}
            </div>
          </section>

          <section className="mt-10">
            <SectionHead no="04" title="New Releases" kicker="Fresh off the press" />
            <Carousel books={ids(['james', 'intermezzo', 'orbital', 'piranesi'])} w={104} />
          </section>
          <section className="mt-9">
            <SectionHead no="05" title="Community Favorites" kicker="Rated 4.3+" />
            <Carousel books={BOOKS.filter((b) => b.rating >= 4.3).sort((a, b) => b.ratings - a.ratings)} w={104} />
          </section>
        </>
      )}

      {filterOpen && (
        <Sheet title="Sort & filter" kicker="Refine the aisles" onClose={() => setFilterOpen(false)}>
          <FilterGroup label="Sort by" options={['Popular', 'Highest rated', 'Newest', 'Title A–Z']} value={sort} onChange={(v) => setSort(v as Sort)} />
          <FilterGroup label="Length" options={['Any', 'Short', 'Medium', 'Long']} hints={['', '< 250 pp', '250–450 pp', '450+ pp']} value={length} onChange={(v) => setLength(v as Length)} />
          <FilterGroup label="First published" options={['Any', 'Before 1900', '1900–1979', '1980 onward']} value={era} onChange={(v) => setEra(v as Era)} />
          <div className="mt-6 flex gap-3">
            <Btn
              variant="outline"
              className="flex-1"
              onClick={() => {
                setSort('Popular')
                setLength('Any')
                setEra('Any')
              }}
            >
              Reset
            </Btn>
            <Btn className="flex-[2]" onClick={() => setFilterOpen(false)}>
              Show {results.length} books
            </Btn>
          </div>
        </Sheet>
      )}
    </div>
  )
}

function FilterGroup({ label, options, value, onChange, hints }: { label: string; options: string[]; value: string; onChange: (v: string) => void; hints?: string[] }) {
  return (
    <fieldset className="mt-5">
      <legend>
        <Label>{label}</Label>
      </legend>
      <div className="mt-2 flex flex-wrap gap-2">
        {options.map((o, i) => (
          <Chip key={o} active={value === o} onClick={() => onChange(o)}>
            {o}
            {hints?.[i] && <span className="ml-1.5 font-mono text-[10px] opacity-70">{hints[i]}</span>}
          </Chip>
        ))}
      </div>
    </fieldset>
  )
}

const AUTHORS = [
  { name: 'Ursula K. Le Guin', note: '4 books shelved this week', tone: '#34483b' },
  { name: 'Kazuo Ishiguro', note: 'New edition announced', tone: '#713b42' },
  { name: 'Shirley Jackson', note: 'Gothic Season pick', tone: '#292721' },
  { name: 'Susanna Clarke', note: 'Most-reviewed in March', tone: '#3f5a63' },
]

export function Search() {
  const { route, back, push, statuses, openSheet } = useStore()
  const [q, setQ] = useState(route.name === 'search' ? route.q ?? '' : '')
  const [recent, setRecent] = useState(['Le Guin', 'gothic novels', 'Middlemarch', 'books about libraries'])
  const ref = useRef<HTMLInputElement>(null)
  useEffect(() => {
    const t = window.setTimeout(() => ref.current?.focus(), 350)
    return () => window.clearTimeout(t)
  }, [])

  const term = q.trim().toLowerCase()
  const results = term
    ? BOOKS.filter((b) => [b.title, b.author, b.genre, b.blurb].some((f) => f.toLowerCase().includes(term)))
    : []
  const run = (s: string) => {
    setQ(s)
    setRecent((r) => [s, ...r.filter((x) => x !== s)].slice(0, 5))
  }

  return (
    <div className="pb-10">
      <div className="sticky top-0 z-30 border-b border-rule/70 bg-parchment/95 px-4 pb-3 pt-2 backdrop-blur-md">
        <div className="flex items-center gap-2">
          <form
            className="flex h-12 flex-1 items-center gap-3 rounded-[3px] border border-ink/70 bg-cream/40 px-3.5 focus-within:border-burgundy"
            onSubmit={(e) => {
              e.preventDefault()
              if (q.trim()) run(q.trim())
            }}
            role="search"
          >
            <Icon name="search" size={19} className="text-sepia" />
            <input
              ref={ref}
              value={q}
              onChange={(e) => setQ(e.target.value)}
              placeholder="Search the stacks"
              aria-label="Search books and authors"
              className="h-full min-w-0 flex-1 bg-transparent font-body text-[16px] text-ink placeholder:italic placeholder:text-sepia/70 focus:outline-none"
            />
            {q && (
              <button type="button" onClick={() => setQ('')} aria-label="Clear search" className="text-sepia">
                <Icon name="x" size={17} />
              </button>
            )}
          </form>
          <button onClick={back} className="px-2 py-2 font-ui text-[14px] font-medium text-burgundy">
            Cancel
          </button>
        </div>
      </div>

      {!term ? (
        <div className="anim-fade">
          <section className="mt-6 px-6">
            <div className="flex items-center justify-between">
              <Label>Recent searches</Label>
              {recent.length > 0 && (
                <button onClick={() => setRecent([])} className="font-ui text-[12px] text-sepia underline underline-offset-2">
                  Clear
                </button>
              )}
            </div>
            {recent.length ? (
              <ul className="mt-2 divide-y divide-rule/70">
                {recent.map((r) => (
                  <li key={r} className="flex items-center">
                    <button onClick={() => run(r)} className="flex h-12 flex-1 items-center gap-3 text-left font-body text-[15px] text-ink">
                      <Icon name="sort" size={16} className="rotate-90 text-sepia/70" /> {r}
                    </button>
                    <IconBtn name="x" size={16} label={`Remove ${r}`} className="text-sepia" onClick={() => setRecent((x) => x.filter((y) => y !== r))} />
                  </li>
                ))}
              </ul>
            ) : (
              <p className="mt-2 font-body text-[14px] italic text-sepia">Your search history is a blank page.</p>
            )}
          </section>

          <section className="mt-7 px-6">
            <Label>Popular in the reading room</Label>
            <div className="mt-3 flex flex-wrap gap-2">
              {['Piranesi', 'dark academia', 'Rebecca', 'Stoic philosophy', 'short novels', 'Baldwin'].map((p) => (
                <Chip key={p} onClick={() => run(p)}>
                  {p}
                </Chip>
              ))}
            </div>
          </section>

          <section className="mt-8">
            <div className="px-6">
              <Label>Trending authors</Label>
            </div>
            <div className="no-scrollbar mt-3 flex gap-4 overflow-x-auto px-6">
              {AUTHORS.map((a) => (
                <button key={a.name} onClick={() => run(a.name.split(' ').slice(-1)[0])} className="w-[96px] shrink-0 text-center">
                  <span className="mx-auto flex h-[72px] w-[72px] items-center justify-center rounded-full font-brand text-[24px] italic text-parchment" style={{ background: a.tone, boxShadow: `0 0 0 2px #f2e8d5, 0 0 0 3px ${a.tone}` }}>
                    {a.name[0]}
                    {a.name.split(' ').slice(-1)[0][0]}
                  </span>
                  <div className="mt-2.5 font-display text-[15px] font-semibold leading-tight">{a.name}</div>
                  <div className="mt-0.5 font-ui text-[11px] leading-tight text-sepia">{a.note}</div>
                </button>
              ))}
            </div>
          </section>

          <section className="mt-8 px-6">
            <Label>Browse by genre</Label>
            <div className="mt-3 grid grid-cols-2 gap-2.5">
              {['Fiction', 'Mystery', 'Fantasy', 'Poetry', 'Philosophy', 'Horror'].map((g, i) => (
                <button
                  key={g}
                  onClick={() => push({ name: 'discover', genre: g })}
                  className="cover-lift relative h-[68px] overflow-hidden border border-rule px-4 text-left"
                  style={{ background: ['#34483b', '#292721', '#3f5a63', '#a4774f', '#713b42', '#1f2a24'][i] }}
                >
                  <span className="relative font-display text-[21px] font-semibold italic text-parchment">{g}</span>
                  <span className="absolute -bottom-6 -right-4 h-16 w-16 rounded-full border border-parchment/30" />
                  <span className="absolute -bottom-3 right-3 h-8 w-8 rounded-full border border-parchment/20" />
                </button>
              ))}
            </div>
          </section>
        </div>
      ) : results.length ? (
        <section className="anim-fade mt-5">
          <div className="px-6">
            <Label>
              {results.length} result{results.length > 1 ? 's' : ''} for “{q.trim()}”
            </Label>
          </div>
          <ul className="mt-2 divide-y divide-rule/70">
            {results.map((b) => {
              const st = statuses[b.id]
              return (
                <li key={b.id} className="flex items-center gap-4 px-6 py-3.5">
                  <Cover book={b} w={52} onClick={() => push({ name: 'book', id: b.id })} />
                  <button onClick={() => push({ name: 'book', id: b.id })} className="min-w-0 flex-1 text-left">
                    <div className="font-display text-[18px] font-semibold leading-tight">{b.title}</div>
                    <div className="font-body text-[13px] italic text-sepia">
                      {b.author} · {b.year}
                    </div>
                    <div className="mt-1 flex items-center gap-1.5">
                      <Stars value={b.rating} size={10} />
                      <span className="font-mono text-[10.5px] text-sepia">
                        {b.rating} · {fmt(b.ratings)}
                      </span>
                    </div>
                  </button>
                  <button
                    onClick={() => openSheet({ kind: 'shelf', bookId: b.id })}
                    aria-label={st ? `On shelf, change status for ${b.title}` : `Add ${b.title} to shelf`}
                    className={`flex h-10 w-10 shrink-0 items-center justify-center rounded-full border transition active:scale-90 ${st ? 'border-forest bg-forest text-parchment' : 'border-rule text-burgundy hover:border-burgundy'}`}
                  >
                    <Icon name={st ? 'check' : 'plus'} size={18} stroke={1.8} />
                  </button>
                </li>
              )
            })}
          </ul>
        </section>
      ) : (
        <div className="anim-fade mt-10">
          <Empty
            icon="search"
            title="No such volume in the stacks."
            body={`We couldn't find anything for “${q.trim()}”. Check the spelling, or try an author's surname.`}
            action="Browse Discover"
            onAction={() => push({ name: 'discover' })}
          />
          <div className="mt-6 px-6 text-center">
            <Label>Perhaps you meant</Label>
            <div className="mt-3 flex flex-wrap justify-center gap-2">
              {['Rebecca', 'Rooney', 'Poetry'].map((s) => (
                <Chip key={s} onClick={() => run(s)}>
                  {s}
                </Chip>
              ))}
            </div>
          </div>
        </div>
      )}
    </div>
  )
}

