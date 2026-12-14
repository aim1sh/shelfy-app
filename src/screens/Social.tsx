import { useEffect, useState, type ReactNode } from 'react'
import { ACTIVITY, BOOKS, LISTS, ME, NOTICES, bookById, readerById, type Activity } from '../data'
import { ActivityCard } from '../parts'
import { useStore } from '../store'
import { Avatar, Btn, Chip, Cover, Icon, IconBtn, Label, SectionHead, Sheet, Stars, Toggle, TopBar, fmt } from '../ui'

function ReaderCard({ id }: { id: string }) {
  const { following, toggleFollow, push, notify } = useStore()
  const r = readerById(id)
  const on = following.has(id)
  return (
    <div className="paper-cream relative w-[168px] shrink-0 border border-rule p-4 text-center">
      <button onClick={() => push({ name: 'profile', reader: id })} className="block w-full">
        <Avatar id={id} size={56} className="mx-auto" />
        <div className="mt-3 font-display text-[17px] font-semibold leading-tight">{r.name}</div>
        <div className="font-mono text-[10.5px] text-sepia">@{r.handle}</div>
        <p className="mt-2 line-clamp-2 h-[34px] font-body text-[12px] italic leading-snug text-ink/80">{r.bio}</p>
      </button>
      <button
        onClick={() => {
          toggleFollow(id)
          notify(on ? `Unfollowed ${r.name}` : `You now follow ${r.name}`)
        }}
        aria-pressed={on}
        className={`mt-3 h-9 w-full rounded-[3px] font-ui text-[11px] font-semibold uppercase tracking-[0.14em] transition active:scale-95 ${on ? 'border border-ink/50 text-ink' : 'bg-forest text-parchment'}`}
      >
        {on ? 'Following' : 'Follow'}
      </button>
    </div>
  )
}

export function Community() {
  const [f, setF] = useState<'all' | Activity['kind']>('all')
  const list = ACTIVITY.filter((a) => f === 'all' || a.kind === f || (f === 'finished' && a.kind === 'started'))
  return (
    <div className="pb-10">
      <TopBar kicker="Community" title="The Reading Room" />
      <header className="px-6 pt-6">
        <h1 className="font-display text-[34px] font-semibold leading-[1]">
          Notes from the <em className="text-burgundy">Reading Room</em>
        </h1>
        <p className="mt-2 font-body text-[14px] italic text-sepia">What the readers you follow have been up to.</p>
      </header>
      <div className="no-scrollbar mt-5 flex gap-2 overflow-x-auto px-6">
        {(
          [
            ['all', 'Everything'],
            ['review', 'Reviews'],
            ['finished', 'Finished'],
            ['milestone', 'Milestones'],
            ['shelved', 'Shelved'],
          ] as const
        ).map(([k, l]) => (
          <Chip key={k} active={f === k} onClick={() => setF(k)}>
            {l}
          </Chip>
        ))}
      </div>
      <div key={f} className="anim-rise mt-5 divide-y divide-rule border-y border-rule">
        {list.slice(0, 3).map((a) => (
          <ActivityCard key={a.id} a={a} />
        ))}
        {f === 'all' && (
          <section className="paper-cream py-6">
            <SectionHead title="Readers You Might Like" kicker="Kindred shelves" />
            <div className="no-scrollbar flex gap-3 overflow-x-auto px-6">
              {['harriet', 'sol', 'mei', 'iris'].map((id) => (
                <ReaderCard key={id} id={id} />
              ))}
            </div>
          </section>
        )}
        {list.slice(3).map((a) => (
          <ActivityCard key={a.id} a={a} />
        ))}
      </div>
      <p className="py-8 text-center font-display text-[16px] italic text-sepia">You are all caught up.</p>
    </div>
  )
}

export function Profile({ reader }: { reader?: string }) {
  const s = useStore()
  const own = !reader
  const r = reader ? readerById(reader) : null
  const name = r ? r.name : s.profile.name
  const handle = r ? r.handle : s.profile.handle
  const bio = r ? r.bio : s.profile.bio
  const on = r ? s.following.has(r.id) : false
  const favorites = own ? ME.favorites : BOOKS.slice(r!.books % 5, (r!.books % 5) + 4).map((b) => b.id)
  const reviewed = own ? ['stoner', 'piranesi', 'giovanni'] : ['rebecca', 'stoner', 'lefthand']
  const acts = own ? [] : ACTIVITY.filter((a) => a.reader === r!.id)
  const months = [2, 3, 4, 2, 5, 3, 4, 6, 2, 3, 4, 3]

  return (
    <div className="pb-10">
      {own ? (
        <div className="flex h-14 items-center justify-between px-4 pt-1">
          <Label className="pl-2 text-gold">Profile</Label>
          <IconBtn name="gear" label="Settings" onClick={() => s.push({ name: 'settings' })} />
        </div>
      ) : (
        <TopBar kicker="Reader" title={name} right={<IconBtn name="more" label="More" onClick={() => s.notify('Profile link copied')} />} />
      )}

      <header className="px-6 pt-3 text-center">
        <h1 className="font-display text-[30px] font-semibold italic leading-none text-ink">A Reader's Portrait.</h1>
        <div className="mx-auto mt-6 flex h-[132px] w-[112px] items-center justify-center rounded-[50%] border border-gold p-1.5">
          <div className="flex h-full w-full items-center justify-center overflow-hidden rounded-[50%] border border-gold/50 bg-cream">
            <Avatar id={r ? r.id : 'me'} size={88} />
          </div>
        </div>
        <div className="mt-4 font-brand text-[26px] font-medium leading-tight">{name}</div>
        <div className="font-mono text-[11.5px] text-sepia">@{handle}</div>
        <p className="mx-auto mt-3 max-w-[300px] font-body text-[14.5px] italic leading-relaxed text-ink/85">{bio}</p>
        {own && (
          <div className="mt-2 font-mono text-[10.5px] uppercase tracking-[0.14em] text-sepia">
            {s.profile.location} · {ME.since}
          </div>
        )}

        <dl className="mt-5 grid grid-cols-3 divide-x divide-rule border-y border-rule py-3">
          {[
            [own ? Object.values(s.statuses).filter((x) => x === 'read').length + 120 : r!.books, 'Books'],
            [own ? ME.followers : r!.followers, 'Followers'],
            [own ? s.following.size + 208 : 184, 'Following'],
          ].map(([v, l]) => (
            <div key={l as string}>
              <dd className="font-brand text-[22px] leading-none">{fmt(v as number)}</dd>
              <dt className="mt-1 font-mono text-[9.5px] uppercase tracking-[0.14em] text-sepia">{l}</dt>
            </div>
          ))}
        </dl>
        <div className="mt-4 flex gap-2">
          {own ? (
            <>
              <Btn variant="outline" className="flex-1" icon="pen" onClick={() => s.push({ name: 'editProfile' })}>
                Edit profile
              </Btn>
              <Btn variant="quiet" className="w-12 px-0" aria-label="Share profile" onClick={() => s.notify('Profile link copied')}>
                <Icon name="share" size={17} />
              </Btn>
            </>
          ) : (
            <Btn
              variant={on ? 'outline' : 'forest'}
              full
              onClick={() => {
                s.toggleFollow(r!.id)
                s.notify(on ? `Unfollowed ${r!.name}` : `You now follow ${r!.name}`)
              }}
            >
              {on ? 'Following' : 'Follow'}
            </Btn>
          )}
        </div>
      </header>

      <section className="mt-8 px-6">
        <Label>Favorite genres</Label>
        <div className="mt-2 flex flex-wrap gap-2">
          {(own ? ME.genres : ['Mystery', 'Horror', 'Classics']).map((g) => (
            <button key={g} onClick={() => s.push({ name: 'discover', genre: g })} className="h-8 rounded-full border border-burgundy/40 px-3.5 font-ui text-[12.5px] font-medium text-burgundy">
              {g}
            </button>
          ))}
        </div>
        <div className="mt-5">
          <Label>Favorite authors</Label>
          <p className="mt-1.5 font-display text-[19px] italic leading-snug">{(own ? ME.authors : ['Daphne du Maurier', 'Shirley Jackson']).join(' · ')}</p>
        </div>
      </section>

      <section className="mt-9">
        <SectionHead no="01" title="Four Favorites" />
        <div className="grid grid-cols-4 gap-3 px-6">
          {favorites.map((id) => (
            <Cover key={id} book={id} w={74} onClick={() => s.push({ name: 'book', id })} />
          ))}
        </div>
      </section>

      <section className="mt-10">
        <SectionHead no="02" title="Reading Statistics" kicker="2025" />
        <div className="mx-6 border border-rule">
          <div className="grid grid-cols-3 divide-x divide-rule border-b border-rule text-center">
            {[
              ['34', 'Books'],
              ['11,208', 'Pages'],
              ['4.1', 'Avg ★'],
            ].map(([v, l]) => (
              <div key={l} className="py-3">
                <div className="font-mono text-[18px]">{v}</div>
                <Label className="text-[9px]">{l}</Label>
              </div>
            ))}
          </div>
          <div className="flex h-[92px] items-end gap-1.5 px-4 pb-2 pt-4" aria-label="Books read per month">
            {months.map((m, i) => (
              <div key={i} className="flex flex-1 flex-col items-center gap-1">
                <div className={`w-full rounded-t-[1px] ${i === 2 ? 'bg-burgundy' : 'bg-forest/75'}`} style={{ height: m * 10 }} />
                <span className="font-mono text-[8.5px] text-sepia">{'JFMAMJJASOND'[i]}</span>
              </div>
            ))}
          </div>
        </div>
      </section>

      <section className="mt-10">
        <SectionHead no="03" title="Recently Reviewed" />
        <ul className="divide-y divide-rule border-y border-rule">
          {reviewed.map((id, i) => {
            const b = bookById(id)
            const rv = own && s.reviews[id]
            return (
              <li key={id}>
                <button onClick={() => s.push({ name: 'book', id })} className="flex w-full gap-4 px-6 py-4 text-left">
                  <Cover book={b} w={48} />
                  <span className="min-w-0 flex-1">
                    <span className="block font-display text-[18px] font-semibold leading-tight">{b.title}</span>
                    <Stars value={rv ? rv.rating : [5, 4.5, 4][i]} size={11} className="mt-0.5" />
                    <span className="mt-1 line-clamp-2 block font-body text-[13px] leading-snug text-ink/80">{rv ? rv.text : b.blurb}</span>
                  </span>
                </button>
              </li>
            )
          })}
        </ul>
      </section>

      <section className="mt-10">
        <SectionHead no="04" title="Public Reading Lists" />
        <div className="no-scrollbar flex gap-4 overflow-x-auto px-6 pb-2">
          {LISTS.map((l) => (
            <button key={l.title} onClick={() => s.notify(`Opening “${l.title}”`)} className="cover-lift w-[200px] shrink-0 text-left">
              <div className="relative h-[110px] border border-rule bg-cream/60">
                {l.books.map((id, i) => (
                  <Cover key={id} book={id} w={58} className="absolute top-3" style={{ left: 14 + i * 32, zIndex: 10 - i }} />
                ))}
              </div>
              <div className="mt-2.5 font-display text-[18px] font-semibold leading-tight">{l.title}</div>
              <div className="font-mono text-[10.5px] text-sepia">{l.count} books</div>
            </button>
          ))}
        </div>
      </section>

      <section className="mt-10">
        <SectionHead no="05" title="Recent Activity" action={own ? 'Reading room' : undefined} onAction={() => s.push({ name: 'community' })} />
        {own ? (
          <ul className="mx-6 space-y-3">
            {[
              ['check', 'Finished', 'stoner', 'Mar 04'],
              ['pen', 'Reviewed', 'stoner', 'Mar 04'],
              ['bookmark', 'Moved bookmark in', 'remains', 'Today'],
              ['book', 'Started', 'lefthand', 'Mar 09'],
            ].map(([icon, verb, id, t], i) => (
              <li key={i} className="flex items-center gap-3 font-ui text-[13.5px]">
                <span className="flex h-8 w-8 items-center justify-center rounded-full border border-rule text-gold">
                  <Icon name={icon} size={15} />
                </span>
                <span className="flex-1">
                  {verb} <button onClick={() => s.push({ name: 'book', id })} className="font-display text-[16px] font-semibold italic">{bookById(id).title}</button>
                </span>
                <span className="font-mono text-[10.5px] text-sepia">{t}</span>
              </li>
            ))}
          </ul>
        ) : (
          <div className="divide-y divide-rule border-y border-rule">
            {acts.map((a) => (
              <ActivityCard key={a.id} a={a} compact />
            ))}
          </div>
        )}
      </section>
    </div>
  )
}

const NOTICE_ICON = { like: 'heart', comment: 'comment', follow: 'users', finished: 'check', list: 'list' } as const

export function Notifications() {
  const s = useStore()
  const [read, setRead] = useState(false)
  useEffect(() => {
    const t = window.setTimeout(s.clearUnread, 600)
    return () => window.clearTimeout(t)
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [])
  const groups = ['Today', 'Yesterday', 'This week'] as const
  return (
    <div className="pb-10">
      <TopBar
        title="Notifications"
        right={
          <button onClick={() => setRead(true)} className="px-2 font-ui text-[12.5px] font-medium text-burgundy">
            Mark read
          </button>
        }
      />
      {groups.map((g) => (
        <section key={g} className="mt-6">
          <div className="flex items-center gap-3 px-6">
            <Label className="text-gold">{g}</Label>
            <span className="h-px flex-1 bg-rule" />
          </div>
          <ul className="mt-1">
            {NOTICES.filter((n) => n.group === g).map((n) => {
              const r = readerById(n.reader)
              const unread = n.unread && !read
              return (
                <li key={n.id} className={`relative flex items-start gap-3.5 px-6 py-3.5 ${unread ? 'bg-cream/60' : ''}`}>
                  {unread && <span className="absolute left-2.5 top-1/2 h-1.5 w-1.5 -translate-y-1/2 rounded-full bg-burgundy" aria-label="Unread" />}
                  <button onClick={() => s.push({ name: 'profile', reader: r.id })} className="relative shrink-0">
                    <Avatar id={r.id} size={40} />
                    <span className="absolute -bottom-1 -right-1 flex h-5 w-5 items-center justify-center rounded-full bg-parchment text-burgundy ring-1 ring-rule">
                      <Icon name={NOTICE_ICON[n.kind]} size={11} stroke={2} fill={n.kind === 'like' ? 'currentColor' : 'none'} />
                    </span>
                  </button>
                  <div className="min-w-0 flex-1 pt-0.5">
                    <p className="font-ui text-[14px] leading-snug text-ink">
                      <span className="font-semibold">{r.name}</span> <span className="text-ink/80">{n.text}</span>{' '}
                      {n.book && <em className="font-display text-[16px] font-semibold">{bookById(n.book).title}</em>}
                    </p>
                    <span className="font-mono text-[10.5px] text-sepia">{n.time} ago</span>
                    {n.kind === 'follow' && (
                      <div className="mt-2">
                        <Btn
                          size="sm"
                          variant={s.following.has(r.id) ? 'outline' : 'forest'}
                          onClick={() => {
                            s.toggleFollow(r.id)
                            s.notify(s.following.has(r.id) ? `Unfollowed ${r.name}` : `Following ${r.name} back`)
                          }}
                        >
                          {s.following.has(r.id) ? 'Following' : 'Follow back'}
                        </Btn>
                      </div>
                    )}
                  </div>
                  {n.book && <Cover book={n.book} w={34} onClick={() => s.push({ name: 'book', id: n.book! })} />}
                </li>
              )
            })}
          </ul>
        </section>
      ))}
      <p className="pt-8 text-center font-display text-[16px] italic text-sepia">Nothing older in the post.</p>
    </div>
  )
}

function Row({ icon, label, detail, onClick, open, children, danger }: { icon: string; label: string; detail?: string; onClick: () => void; open?: boolean; children?: ReactNode; danger?: boolean }) {
  return (
    <li>
      <button onClick={onClick} aria-expanded={children ? open : undefined} className="flex h-14 w-full items-center gap-3.5 px-5 text-left transition hover:bg-cream/50">
        <Icon name={icon} size={19} className={danger ? 'text-burgundy' : 'text-sepia'} />
        <span className={`flex-1 font-ui text-[14.5px] font-medium ${danger ? 'text-burgundy' : 'text-ink'}`}>{label}</span>
        {detail && <span className="font-ui text-[12.5px] text-sepia">{detail}</span>}
        {!danger && <Icon name={children ? 'chevD' : 'chevR'} size={16} className={`text-sepia transition ${open ? 'rotate-180' : ''}`} />}
      </button>
      {open && children && <div className="anim-fade border-t border-rule/60 bg-cream/40 px-5 py-3">{children}</div>}
    </li>
  )
}

function ToggleLine({ label, on, onChange }: { label: string; on: boolean; onChange: (v: boolean) => void }) {
  return (
    <div className="flex items-center justify-between py-2">
      <span className="font-ui text-[13.5px]">{label}</span>
      <Toggle on={on} onChange={onChange} label={label} />
    </div>
  )
}

export function Settings() {
  const s = useStore()
  const [open, setOpen] = useState<string | null>(null)
  const [t, setT] = useState({ likes: true, comments: true, follows: true, friends: false, digest: true, privateProfile: false, hideActivity: false, spoilers: true })
  const [theme, setTheme] = useState('Parchment')
  const [goal, setGoal] = useState(52)
  const [confirm, setConfirm] = useState(false)
  const tog = (k: keyof typeof t) => (v: boolean) => setT({ ...t, [k]: v })
  const o = (k: string) => () => setOpen(open === k ? null : k)

  return (
    <div className="pb-10">
      <TopBar title="Settings" />
      <div className="flex items-center gap-4 px-6 pt-6">
        <Avatar id="me" size={52} />
        <div>
          <div className="font-brand text-[20px]">{s.profile.name}</div>
          <div className="font-mono text-[11px] text-sepia">@{s.profile.handle}</div>
        </div>
      </div>

      <div className="mt-7 px-6">
        <Label>Account</Label>
      </div>
      <ul className="mx-4 mt-2 divide-y divide-rule border border-rule bg-parchment">
        <Row icon="pen" label="Edit profile" onClick={() => s.push({ name: 'editProfile' })} />
        <Row icon="mail" label="Account settings" detail="eleanor@…" open={open === 'acct'} onClick={o('acct')}>
          <div className="space-y-2 py-1 font-ui text-[13.5px]">
            <div className="flex justify-between"><span className="text-sepia">Email</span><span>eleanor@marsh.co.uk</span></div>
            <div className="flex justify-between"><span className="text-sepia">Password</span><button onClick={() => s.notify('Password reset link sent')} className="text-burgundy underline">Change</button></div>
            <div className="flex justify-between"><span className="text-sepia">Export my library</span><button onClick={() => s.notify('Export prepared: 22 books, 3 entries')} className="text-burgundy underline">CSV</button></div>
          </div>
        </Row>
        <Row icon="shield" label="Privacy settings" open={open === 'priv'} onClick={o('priv')}>
          <ToggleLine label="Private profile" on={t.privateProfile} onChange={tog('privateProfile')} />
          <ToggleLine label="Hide reading activity" on={t.hideActivity} onChange={tog('hideActivity')} />
          <ToggleLine label="Blur spoilers by default" on={t.spoilers} onChange={tog('spoilers')} />
        </Row>
      </ul>

      <div className="mt-7 px-6">
        <Label>Preferences</Label>
      </div>
      <ul className="mx-4 mt-2 divide-y divide-rule border border-rule bg-parchment">
        <Row icon="bell" label="Notification preferences" open={open === 'notif'} onClick={o('notif')}>
          <ToggleLine label="Likes on my reviews" on={t.likes} onChange={tog('likes')} />
          <ToggleLine label="Comments" on={t.comments} onChange={tog('comments')} />
          <ToggleLine label="New followers" on={t.follows} onChange={tog('follows')} />
          <ToggleLine label="Friends finish a book" on={t.friends} onChange={tog('friends')} />
          <ToggleLine label="Sunday reading digest" on={t.digest} onChange={tog('digest')} />
        </Row>
        <Row icon="palette" label="Appearance" detail={theme} open={open === 'look'} onClick={o('look')}>
          <div className="grid grid-cols-3 gap-2 py-1">
            {[
              ['Parchment', '#f2e8d5', '#292721'],
              ['Antique', '#e6d8bd', '#34483b'],
              ['Lamplight', '#292721', '#e6d8bd'],
            ].map(([n, bg, fg]) => (
              <button key={n} onClick={() => { setTheme(n); s.notify(`${n} theme selected`) }} aria-pressed={theme === n} className={`rounded-[3px] border p-2 text-center transition active:scale-95 ${theme === n ? 'border-burgundy ring-1 ring-burgundy' : 'border-rule'}`}>
                <span className="flex h-12 items-center justify-center rounded-[2px] font-display text-[20px] italic" style={{ background: bg, color: fg }}>Aa</span>
                <span className="mt-1 block font-ui text-[11.5px] font-medium">{n}</span>
              </button>
            ))}
          </div>
        </Row>
        <Row icon="book" label="Reading preferences" detail={`${goal} / year`} open={open === 'read'} onClick={o('read')}>
          <div className="flex items-center justify-between py-1.5">
            <span className="font-ui text-[13.5px]">Yearly reading goal</span>
            <span className="flex items-center gap-3">
              <button onClick={() => setGoal(Math.max(1, goal - 1))} aria-label="Decrease goal" className="flex h-8 w-8 items-center justify-center rounded-full border border-rule">−</button>
              <span className="w-8 text-center font-mono text-[15px]">{goal}</span>
              <button onClick={() => setGoal(goal + 1)} aria-label="Increase goal" className="flex h-8 w-8 items-center justify-center rounded-full border border-rule">+</button>
            </span>
          </div>
          <ToggleLine label="Track pages, not percent" on={true} onChange={() => s.notify('Pages it is')} />
        </Row>
        <Row icon="help" label="Help & support" onClick={() => s.notify('The librarian will be with you shortly')} />
      </ul>

      <ul className="mx-4 mt-7 border border-rule bg-parchment">
        <Row icon="logout" label="Log out" danger onClick={() => setConfirm(true)} />
      </ul>
      <p className="mt-6 text-center font-mono text-[10px] uppercase tracking-[0.16em] text-sepia">Shelfy · Version 1.0 · Printed in Edinburgh</p>

      {confirm && (
        <Sheet title="Leave the library?" kicker="Log out" onClose={() => setConfirm(false)}>
          <p className="font-body text-[14.5px] leading-relaxed text-sepia">Your shelves, journal, and bookmarks will be waiting exactly as you left them.</p>
          <div className="mt-6 flex gap-3">
            <Btn variant="outline" className="flex-1" onClick={() => setConfirm(false)}>
              Stay
            </Btn>
            <Btn
              className="flex-1"
              onClick={() => {
                setConfirm(false)
                s.setStage('auth')
              }}
            >
              Log out
            </Btn>
          </div>
        </Sheet>
      )}
    </div>
  )
}

export function EditProfile() {
  const s = useStore()
  const [p, setP] = useState(s.profile)
  const [genres, setGenres] = useState<string[]>(ME.genres)
  const field = (k: keyof typeof p, label: string, multi = false) => (
    <label className="block">
      <Label>{label}</Label>
      {multi ? (
        <textarea value={p[k]} onChange={(e) => setP({ ...p, [k]: e.target.value })} rows={3} maxLength={160} className="mt-1.5 w-full resize-none border-b border-ink/40 bg-transparent pb-2 font-body text-[16px] leading-relaxed focus:border-burgundy focus:outline-none" />
      ) : (
        <input value={p[k]} onChange={(e) => setP({ ...p, [k]: e.target.value })} className="mt-1.5 h-11 w-full border-b border-ink/40 bg-transparent font-body text-[16px] focus:border-burgundy focus:outline-none" />
      )}
    </label>
  )
  return (
    <div className="pb-10">
      <TopBar
        title="Edit profile"
        right={
          <button
            onClick={() => {
              s.setProfile(p)
              s.back()
              s.notify('Portrait updated')
            }}
            className="px-3 font-ui text-[14px] font-semibold text-burgundy"
          >
            Save
          </button>
        }
      />
      <div className="flex flex-col items-center pt-7">
        <Avatar id="me" size={92} />
        <button onClick={() => s.notify('Photo library opened')} className="mt-3 py-1 font-ui text-[12.5px] font-medium text-burgundy underline underline-offset-4">
          Change portrait
        </button>
      </div>
      <div className="space-y-6 px-6 pt-6">
        {field('name', 'Name')}
        {field('handle', 'Username')}
        {field('bio', 'Bio', true)}
        <div className="-mt-4 text-right font-mono text-[10px] text-sepia">{p.bio.length}/160</div>
        {field('location', 'Location')}
        <div>
          <Label>Favorite genres</Label>
          <div className="mt-2 flex flex-wrap gap-2">
            {['Classics', 'Fiction', 'Poetry', 'Mystery', 'Fantasy', 'Philosophy', 'Horror'].map((g) => (
              <Chip key={g} active={genres.includes(g)} onClick={() => setGenres(genres.includes(g) ? genres.filter((x) => x !== g) : [...genres, g])}>
                {g}
              </Chip>
            ))}
          </div>
        </div>
      </div>
      <div className="px-6 pt-8">
        <Btn
          full
          size="lg"
          onClick={() => {
            s.setProfile(p)
            s.back()
            s.notify('Portrait updated')
          }}
        >
          Save changes
        </Btn>
      </div>
    </div>
  )
}

