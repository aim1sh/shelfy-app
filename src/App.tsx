import { useEffect, useRef, useState } from 'react'
import { BOOKS, STATUS_LABEL, bookById, readerById, type Status } from './data'
import { StoreProvider, useStore, type Route, type Stage } from './store'
import { Avatar, Cover, Emblem, Icon, Label, Sheet, StatusBar, TabBar, Wordmark } from './ui'
import { BookDetails, Progress, Review } from './screens/Book'
import { Discover, Search } from './screens/Discover'
import Home from './screens/Home'
import { Auth, Onboarding, Splash } from './screens/Intro'
import Journal, { EntryEditor } from './screens/Journal'
import Shelf from './screens/Shelf'
import { Community, EditProfile, Notifications, Profile, Settings } from './screens/Social'

function RouteView({ route }: { route: Route }) {
  switch (route.name) {
    case 'home':
      return <Home />
    case 'discover':
      return <Discover />
    case 'search':
      return <Search />
    case 'book':
      return <BookDetails id={route.id} />
    case 'review':
      return <Review id={route.id} />
    case 'progress':
      return <Progress id={route.id} />
    case 'shelf':
      return <Shelf />
    case 'journal':
      return <Journal />
    case 'entry':
      return <EntryEditor id={route.id} book={route.book} />
    case 'community':
      return <Community />
    case 'profile':
      return <Profile reader={route.reader} />
    case 'notifications':
      return <Notifications />
    case 'settings':
      return <Settings />
    case 'editProfile':
      return <EditProfile />
  }
}

const STATUS_ICON: Record<Status, string> = { want: 'bookmark', reading: 'book', read: 'check', dnf: 'x' }

function ShelfSheet({ bookId }: { bookId: string }) {
  const s = useStore()
  const b = bookById(bookId)
  const cur = s.statuses[bookId]
  const choose = (st: Status) => {
    s.setStatus(bookId, st)
    if (st === 'reading' && s.progress[bookId] === undefined) s.setProgress(bookId, 0)
    window.setTimeout(() => {
      s.openSheet(null)
      s.notify(`${b.title} shelved under ${STATUS_LABEL[st]}`)
    }, 260)
  }
  return (
    <Sheet title="Add to shelf" kicker={b.title} onClose={() => s.openSheet(null)}>
      <div className="mb-4 flex items-center gap-4">
        <Cover book={b} w={52} />
        <div>
          <div className="font-display text-[19px] font-semibold italic leading-tight">{b.title}</div>
          <div className="font-body text-[13px] text-sepia">{b.author}</div>
        </div>
      </div>
      <ul className="space-y-2">
        {(Object.keys(STATUS_LABEL) as Status[]).map((st) => {
          const on = cur === st
          return (
            <li key={st}>
              <button
                onClick={() => choose(st)}
                aria-pressed={on}
                className={`flex h-14 w-full items-center gap-3.5 rounded-[3px] border px-4 text-left transition active:scale-[0.98] ${on ? 'border-burgundy bg-burgundy text-parchment' : 'border-rule hover:border-sepia'}`}
              >
                <Icon name={STATUS_ICON[st]} size={19} />
                <span className="flex-1 font-ui text-[14.5px] font-medium">{STATUS_LABEL[st]}</span>
                {on && (
                  <span className="anim-star">
                    <Icon name="check" size={18} stroke={2} />
                  </span>
                )}
              </button>
            </li>
          )
        })}
      </ul>
      {cur && (
        <button
          onClick={() => {
            s.setStatus(bookId, null)
            s.openSheet(null)
            s.notify('Removed from your shelves')
          }}
          className="mt-4 flex h-11 w-full items-center justify-center gap-2 font-ui text-[13px] text-burgundy"
        >
          <Icon name="trash" size={16} /> Remove from shelves
        </button>
      )}
    </Sheet>
  )
}

const SEED_COMMENTS = [
  { r: 'mei', t: 'This is exactly how I felt. Chapter fifteen especially.' },
  { r: 'dan', t: 'Adding it to my winter pile on your word.' },
]

function CommentsSheet({ id, title }: { id: string; title: string }) {
  const s = useStore()
  const [list, setList] = useState(SEED_COMMENTS)
  const [text, setText] = useState('')
  const send = () => {
    if (!text.trim()) return
    setList([...list, { r: 'me', t: text.trim() }])
    setText('')
  }
  return (
    <Sheet title="Marginalia" kicker={`Comments · ${title}`} onClose={() => s.openSheet(null)}>
      <ul className="space-y-4 pb-4" key={id}>
        {list.map((c, i) => (
          <li key={i} className="anim-fade flex gap-3">
            <Avatar id={c.r} size={30} />
            <div className="flex-1 border-b border-rule pb-3">
              <div className="font-ui text-[12.5px] font-semibold">{c.r === 'me' ? s.profile.name : readerById(c.r).name}</div>
              <p className="font-body text-[14px] leading-snug">{c.t}</p>
            </div>
          </li>
        ))}
      </ul>
      <form
        onSubmit={(e) => {
          e.preventDefault()
          send()
        }}
        className="sticky bottom-0 flex items-center gap-2 border-t border-rule bg-parchment py-3"
      >
        <input value={text} onChange={(e) => setText(e.target.value)} placeholder="Write in the margin…" aria-label="Write a comment" className="h-11 flex-1 rounded-[3px] border border-rule bg-cream/40 px-3 font-body text-[15px] placeholder:italic focus:border-burgundy focus:outline-none" />
        <button type="submit" disabled={!text.trim()} className="h-11 rounded-[3px] bg-burgundy px-4 font-ui text-[12px] font-semibold uppercase tracking-[0.12em] text-parchment disabled:opacity-40">
          Post
        </button>
      </form>
    </Sheet>
  )
}

function Toast() {
  const { toast } = useStore()
  if (!toast) return null
  return (
    <div key={toast.id} className="anim-rise pointer-events-none absolute inset-x-5 bottom-[104px] z-[60] flex items-center gap-3 rounded-[3px] bg-ink px-4 py-3 text-parchment shadow-[0_12px_24px_-10px_rgba(0,0,0,.5)]" role="status">
      <span className="flex h-6 w-6 shrink-0 items-center justify-center rounded-full border border-gold text-gold">
        <Icon name="check" size={13} stroke={2.2} />
      </span>
      <span className="font-ui text-[13.5px] leading-snug">{toast.text}</span>
    </div>
  )
}

function AppScreens() {
  const s = useStore()
  const scroller = useRef<HTMLDivElement>(null)
  useEffect(() => {
    scroller.current?.scrollTo({ top: 0 })
  }, [s.navKey])
  const showTabs = s.stack.length === 1
  const anim = s.dir === 'fwd' ? 'anim-page-in' : s.dir === 'back' ? 'anim-page-back' : 'anim-fade'
  return (
    <>
      <div key={s.navKey} className={`paper absolute inset-0 ${anim}`}>
        <div ref={scroller} className={`no-scrollbar h-full overflow-y-auto pt-[50px] ${showTabs ? 'pb-[96px]' : ''}`}>
          <RouteView route={s.route} />
        </div>
      </div>
      {showTabs && <TabBar />}
      {s.sheet?.kind === 'shelf' && <ShelfSheet bookId={s.sheet.bookId} />}
      {s.sheet?.kind === 'comments' && <CommentsSheet id={s.sheet.id} title={s.sheet.title} />}
    </>
  )
}

function Phone() {
  const { stage } = useStore()
  return (
    <div className="relative h-full w-full overflow-hidden bg-parchment">
      {stage === 'splash' && <Splash />}
      {stage === 'onboarding' && <Onboarding />}
      {stage === 'auth' && <Auth />}
      {stage === 'app' && <AppScreens />}
      <StatusBar />
      <Toast />
      <div className="pointer-events-none absolute bottom-2 left-1/2 z-[70] h-[5px] w-[134px] -translate-x-1/2 rounded-full bg-ink/85" />
    </div>
  )
}

/* Presentation-only screen index, shown beside the device on wide viewports */
const INDEX: { n: string; label: string; stage: Stage; stack?: Route[] }[] = [
  { n: '01', label: 'Splash', stage: 'splash' },
  { n: '02', label: 'Onboarding', stage: 'onboarding' },
  { n: '03', label: 'Sign up / Log in', stage: 'auth' },
  { n: '04', label: 'Home', stage: 'app', stack: [{ name: 'home' }] },
  { n: '05', label: 'Discover', stage: 'app', stack: [{ name: 'discover' }] },
  { n: '06', label: 'Search', stage: 'app', stack: [{ name: 'discover' }, { name: 'search' }] },
  { n: '07', label: 'Book Details', stage: 'app', stack: [{ name: 'home' }, { name: 'book', id: 'remains' }] },
  { n: '08', label: 'Rate & Review', stage: 'app', stack: [{ name: 'home' }, { name: 'book', id: 'piranesi' }, { name: 'review', id: 'piranesi' }] },
  { n: '09', label: 'My Shelf', stage: 'app', stack: [{ name: 'shelf' }] },
  { n: '10', label: 'Reading Progress', stage: 'app', stack: [{ name: 'home' }, { name: 'progress', id: 'remains' }] },
  { n: '11', label: 'Journal', stage: 'app', stack: [{ name: 'journal' }] },
  { n: '12', label: 'New Journal Entry', stage: 'app', stack: [{ name: 'journal' }, { name: 'entry' }] },
  { n: '13', label: 'Community', stage: 'app', stack: [{ name: 'home' }, { name: 'community' }] },
  { n: '14', label: 'Profile', stage: 'app', stack: [{ name: 'profile' }] },
  { n: '15', label: 'Notifications', stage: 'app', stack: [{ name: 'home' }, { name: 'notifications' }] },
  { n: '16', label: 'Settings', stage: 'app', stack: [{ name: 'profile' }, { name: 'settings' }] },
]

function ScreenIndex() {
  const s = useStore()
  const cur = (i: (typeof INDEX)[number]) =>
    i.stage === s.stage && (i.stage !== 'app' || JSON.stringify(i.stack?.[i.stack.length - 1]) === JSON.stringify(s.route) || (i.stack?.length === 1 && s.stack.length === 1 && i.stack[0].name === s.route.name))
  return (
    <aside className="hidden w-[230px] shrink-0 text-parchment/80 lg:block">
      <div className="flex items-center gap-2.5">
        <Emblem size={34} color="#a4774f" />
        <Wordmark size={26} className="!text-parchment" />
      </div>
      <p className="mt-2 font-display text-[16px] italic text-parchment/60">A little corner of the literary world.</p>
      <Label className="mt-8 block !text-gold">Screen index</Label>
      <ol className="mt-3 space-y-0.5">
        {INDEX.map((i) => {
          const on = cur(i)
          return (
            <li key={i.n}>
              <button
                onClick={() => {
                  s.openSheet(null)
                  if (i.stack) s.reset(i.stack)
                  s.setStage(i.stage)
                }}
                className={`flex w-full items-center gap-3 rounded-[2px] px-2 py-1.5 text-left transition ${on ? 'bg-parchment/10 text-parchment' : 'hover:text-parchment'}`}
              >
                <span className={`font-mono text-[10.5px] ${on ? 'text-gold' : 'text-parchment/40'}`}>{i.n}</span>
                <span className="font-ui text-[13px]">{i.label}</span>
              </button>
            </li>
          )
        })}
      </ol>
    </aside>
  )
}

export default function App() {
  return (
    <StoreProvider>
      <main className="flex min-h-[100dvh] items-center justify-center gap-16 bg-desk sm:p-8">
        <ScreenIndex />
        {/* device */}
        <div className="relative h-[100dvh] w-full sm:h-[844px] sm:w-[390px] sm:shrink-0 sm:rounded-[56px] sm:bg-[#14130f] sm:p-[11px] sm:shadow-[0_0_0_1px_#3a3730,0_40px_80px_-20px_rgba(0,0,0,.7),inset_0_0_0_2px_#2a2822]">
          <div className="relative h-full w-full overflow-hidden sm:rounded-[46px]">
            <Phone />
            <div className="pointer-events-none absolute left-1/2 top-[11px] z-[80] hidden h-[34px] w-[120px] -translate-x-1/2 rounded-full bg-[#0b0b09] sm:block" />
          </div>
        </div>
        <div className="hidden w-[230px] shrink-0 xl:block">
          <Label className="!text-gold">Design notes</Label>
          <ul className="mt-3 space-y-3 font-body text-[13px] leading-relaxed text-parchment/60">
            <li>Tap any cover to open its dossier. Tap a star to rate and review.</li>
            <li>Update progress from Home to move the ribbon bookmark.</li>
            <li>Switch shelves in My Shelf; toggle grid or list.</li>
            <li>Journal entries save locally for this session.</li>
          </ul>
          <div className="mt-8 grid grid-cols-4 gap-1.5" aria-label="Palette">
            {['#F2E8D5', '#E6D8BD', '#292721', '#786A57', '#713B42', '#34483B', '#A4774F', '#D2C2A6'].map((c) => (
              <span key={c} className="h-8 rounded-[2px] ring-1 ring-white/10" style={{ background: c }} title={c} />
            ))}
          </div>
          <div className="mt-6 flex gap-2">
            {BOOKS.slice(0, 4).map((b) => (
              <Cover key={b.id} book={b} w={46} />
            ))}
          </div>
        </div>
      </main>
    </StoreProvider>
  )
}
