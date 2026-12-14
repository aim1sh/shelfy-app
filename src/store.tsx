import { createContext, useCallback, useContext, useMemo, useRef, useState, type ReactNode } from 'react'
import { ENTRIES, READERS, type Entry, type Status } from './data'

export type Route =
  | { name: 'home' }
  | { name: 'discover'; genre?: string }
  | { name: 'shelf' }
  | { name: 'journal' }
  | { name: 'profile'; reader?: string }
  | { name: 'search'; q?: string }
  | { name: 'book'; id: string }
  | { name: 'review'; id: string }
  | { name: 'progress'; id: string }
  | { name: 'entry'; id?: string; book?: string }
  | { name: 'community' }
  | { name: 'notifications' }
  | { name: 'settings' }
  | { name: 'editProfile' }

export type Tab = 'home' | 'discover' | 'shelf' | 'journal' | 'profile'
export type Stage = 'splash' | 'onboarding' | 'auth' | 'app'

export type MyReview = { rating: number; text: string; spoiler: boolean; isPublic: boolean; date: string }

type Sheet = { kind: 'shelf'; bookId: string } | { kind: 'comments'; id: string; title: string } | null

type Profile = { name: string; handle: string; bio: string; location: string }

type Store = {
  stage: Stage
  setStage: (s: Stage) => void
  stack: Route[]
  route: Route
  dir: 'fwd' | 'back' | 'tab'
  navKey: number
  push: (r: Route) => void
  back: () => void
  goTab: (t: Tab) => void
  reset: (r: Route[]) => void
  tab: Tab
  statuses: Record<string, Status>
  setStatus: (id: string, s: Status | null) => void
  progress: Record<string, number>
  setProgress: (id: string, page: number) => void
  ratings: Record<string, number>
  setRating: (id: string, r: number) => void
  reviews: Record<string, MyReview>
  saveReview: (id: string, r: MyReview) => void
  entries: Entry[]
  saveEntry: (e: Entry) => void
  liked: Set<string>
  toggleLike: (id: string) => void
  following: Set<string>
  toggleFollow: (id: string) => void
  saved: Set<string>
  toggleSaved: (id: string) => void
  profile: Profile
  setProfile: (p: Profile) => void
  toast: { id: number; text: string } | null
  notify: (text: string) => void
  sheet: Sheet
  openSheet: (s: Sheet) => void
  unread: number
  clearUnread: () => void
}

const Ctx = createContext<Store | null>(null)

const TAB_OF: Record<string, Tab> = { home: 'home', discover: 'discover', shelf: 'shelf', journal: 'journal', profile: 'profile' }

export function StoreProvider({ children }: { children: ReactNode }) {
  const [stage, setStage] = useState<Stage>('splash')
  const [stack, setStack] = useState<Route[]>([{ name: 'home' }])
  const [dir, setDir] = useState<'fwd' | 'back' | 'tab'>('tab')
  const [navKey, setNavKey] = useState(0)
  const [statuses, setStatuses] = useState<Record<string, Status>>({
    remains: 'reading',
    middlemarch: 'reading',
    lefthand: 'reading',
    stoner: 'read',
    piranesi: 'read',
    rebecca: 'read',
    janeeyre: 'read',
    giovanni: 'read',
    bluets: 'read',
    meditations: 'read',
    hillhouse: 'read',
    roomview: 'read',
    leaves: 'read',
    secret: 'want',
    rose: 'want',
    master: 'want',
    james: 'want',
    orbital: 'want',
    sargasso: 'want',
    trumpet: 'want',
    guns: 'dnf',
    intermezzo: 'dnf',
  })
  const [progress, setProg] = useState<Record<string, number>>({ remains: 168, middlemarch: 412, lefthand: 72 })
  const [ratings, setRatings] = useState<Record<string, number>>({
    stoner: 5,
    piranesi: 4.5,
    rebecca: 4,
    janeeyre: 4,
    giovanni: 5,
    bluets: 4.5,
    meditations: 3.5,
    hillhouse: 4,
    roomview: 3.5,
    leaves: 4,
    guns: 2,
  })
  const [reviews, setReviews] = useState<Record<string, MyReview>>({
    stoner: {
      rating: 5,
      text: 'The saddest happy book I know. Stoner asks so little of the world and gives it so much attention. Chapter fifteen undid me.',
      spoiler: false,
      isPublic: true,
      date: 'Mar 04',
    },
  })
  const [entries, setEntries] = useState<Entry[]>(ENTRIES)
  const [liked, setLiked] = useState<Set<string>>(new Set(['a3']))
  const [following, setFollowing] = useState<Set<string>>(new Set(['iris', 'dan', 'mei', 'tomas']))
  const [saved, setSaved] = useState<Set<string>>(new Set(['secret', 'rose']))
  const [profile, setProfile] = useState<Profile>({
    name: 'Eleanor Marsh',
    handle: 'eleanor.reads',
    bio: 'Reader of long Victorian novels and short Sunday poems. Collecting marginalia since 2009.',
    location: 'Edinburgh',
  })
  const [toast, setToast] = useState<{ id: number; text: string } | null>(null)
  const [sheet, openSheet] = useState<Sheet>(null)
  const [unread, setUnread] = useState(3)
  const timer = useRef<number | undefined>(undefined)

  const notify = useCallback((text: string) => {
    window.clearTimeout(timer.current)
    setToast({ id: Date.now(), text })
    timer.current = window.setTimeout(() => setToast(null), 2400)
  }, [])

  const bump = () => setNavKey((k) => k + 1)
  const push = useCallback((r: Route) => {
    setDir('fwd')
    setStack((s) => [...s, r])
    bump()
  }, [])
  const back = useCallback(() => {
    setDir('back')
    setStack((s) => (s.length > 1 ? s.slice(0, -1) : s))
    bump()
  }, [])
  const goTab = useCallback((t: Tab) => {
    setDir('tab')
    setStack([{ name: t } as Route])
    bump()
  }, [])
  const reset = useCallback((r: Route[]) => {
    setDir('tab')
    setStack(r)
    bump()
  }, [])

  const route = stack[stack.length - 1]
  const tab = (TAB_OF[stack[0].name] ?? 'home') as Tab

  const value = useMemo<Store>(
    () => ({
      stage,
      setStage,
      stack,
      route,
      dir,
      navKey,
      push,
      back,
      goTab,
      reset,
      tab,
      statuses,
      setStatus: (id, s) =>
        setStatuses((m) => {
          const n = { ...m }
          if (s) n[id] = s
          else delete n[id]
          return n
        }),
      progress,
      setProgress: (id, page) => setProg((m) => ({ ...m, [id]: page })),
      ratings,
      setRating: (id, r) => setRatings((m) => ({ ...m, [id]: r })),
      reviews,
      saveReview: (id, r) => {
        setReviews((m) => ({ ...m, [id]: r }))
        setRatings((m) => ({ ...m, [id]: r.rating }))
      },
      entries,
      saveEntry: (e) => setEntries((list) => [e, ...list.filter((x) => x.id !== e.id)]),
      liked,
      toggleLike: (id) =>
        setLiked((s) => {
          const n = new Set(s)
          if (n.has(id)) n.delete(id)
          else n.add(id)
          return n
        }),
      following,
      toggleFollow: (id) =>
        setFollowing((s) => {
          const n = new Set(s)
          if (n.has(id)) n.delete(id)
          else n.add(id)
          return n
        }),
      saved,
      toggleSaved: (id) =>
        setSaved((s) => {
          const n = new Set(s)
          if (n.has(id)) n.delete(id)
          else n.add(id)
          return n
        }),
      profile,
      setProfile,
      toast,
      notify,
      sheet,
      openSheet,
      unread,
      clearUnread: () => setUnread(0),
    }),
    [stage, stack, route, dir, navKey, push, back, goTab, reset, tab, statuses, progress, ratings, reviews, entries, liked, following, saved, profile, toast, notify, sheet, unread],
  )

  return <Ctx.Provider value={value}>{children}</Ctx.Provider>
}

export function useStore() {
  const s = useContext(Ctx)
  if (!s) throw new Error('StoreProvider missing')
  return s
}

export const isFollowable = (id: string) => READERS.some((r) => r.id === id)
