import { useEffect, useRef, useState, type ReactNode } from 'react'
import img1 from '../assets/onboard-1.jpg'
import img2 from '../assets/onboard-2.jpg'
import img3 from '../assets/onboard-3.jpg'
import { useStore } from '../store'
import { Btn, Emblem, Fleuron, GoogleMark, Icon, Label, Wordmark } from '../ui'

export function Splash() {
  const { setStage } = useStore()
  useEffect(() => {
    const t = window.setTimeout(() => setStage('onboarding'), 3200)
    return () => window.clearTimeout(t)
  }, [setStage])
  return (
    <button onClick={() => setStage('onboarding')} aria-label="Enter Shelfy" className="paper relative flex h-full w-full flex-col items-center justify-center text-center">
      <div className="pointer-events-none absolute inset-4 top-14 bottom-10 border border-rule" />
      <div className="pointer-events-none absolute inset-[22px] top-[62px] bottom-[46px] border border-rule/60" />
      <Label className="anim-fade absolute top-[78px] text-[9.5px]" >Vol. I · Est. MMXXV</Label>

      <div className="anim-stamp" style={{ animationDelay: '0.2s' }}>
        <Emblem size={118} stamp />
      </div>
      <div className="anim-rise mt-7" style={{ animationDelay: '0.7s' }}>
        <Wordmark size={64} />
      </div>
      <div className="anim-rise mt-4 w-[220px]" style={{ animationDelay: '1s' }}>
        <Fleuron />
      </div>
      <p className="anim-rise mt-4 max-w-[240px] font-display text-[21px] italic leading-snug text-sepia" style={{ animationDelay: '1.2s' }}>
        A little corner of the literary world.
      </p>

      <div className="anim-fade absolute bottom-[70px] flex flex-col items-center gap-2" style={{ animationDelay: '1.8s' }}>
        <span className="flex gap-1.5">
          {[0, 1, 2].map((i) => (
            <span key={i} className="h-1 w-1 animate-pulse rounded-full bg-gold" style={{ animationDelay: `${i * 0.2}s` }} />
          ))}
        </span>
        <Label className="text-[9.5px]">Opening the stacks</Label>
      </div>
    </button>
  )
}

const SLIDES = [
  {
    img: img1,
    title: 'Every story deserves a place.',
    body: 'Gather every book you have loved, abandoned, or are longing to begin into your own little library, shelved just the way you like.',
    kicker: 'The Collection',
  },
  {
    img: img2,
    title: 'Find stories. Share thoughts.',
    body: 'Browse a curated bookstore of classics and hidden gems, rate what you read, and trade reviews with readers who share your taste.',
    kicker: 'The Reading Room',
  },
  {
    img: img3,
    title: 'Your reading life, beautifully kept.',
    body: 'Mark your page, track your progress, and keep a journal of quotes, notes, and reflections that grows with every book.',
    kicker: 'The Diary',
  },
]
const ROMAN = ['I', 'II', 'III']

export function Onboarding() {
  const { setStage } = useStore()
  const [i, setI] = useState(0)
  const startX = useRef<number | null>(null)
  const s = SLIDES[i]
  const last = i === SLIDES.length - 1
  const next = () => (last ? setStage('auth') : setI(i + 1))

  return (
    <div
      className="paper relative flex h-full flex-col pt-[50px]"
      onPointerDown={(e) => (startX.current = e.clientX)}
      onPointerUp={(e) => {
        if (startX.current === null) return
        const dx = e.clientX - startX.current
        if (dx < -50 && !last) setI(i + 1)
        if (dx > 50 && i > 0) setI(i - 1)
        startX.current = null
      }}
    >
      <div className="flex h-14 items-center justify-between px-6">
        <Wordmark size={22} />
        {!last ? (
          <button onClick={() => setStage('auth')} className="px-2 py-2 font-ui text-[13px] font-medium text-sepia hover:text-ink">
            Skip
          </button>
        ) : (
          <span className="h-9" />
        )}
      </div>

      <div key={i} className="anim-page-in flex flex-1 flex-col">
        <div className="relative mx-6 mt-2 flex aspect-square items-center justify-center overflow-hidden border border-rule bg-parchment">
          <img src={s.img} alt="" className="h-full w-full object-cover mix-blend-multiply" draggable={false} />
          <div className="pointer-events-none absolute inset-2 border border-rule/70" />
          <span className="absolute left-4 top-3 font-mono text-[10px] tracking-[0.16em] text-sepia">PLATE {ROMAN[i]}.</span>
        </div>

        <div className="px-7 pt-7">
          <Label className="text-gold">
            {ROMAN[i]} / III · {s.kicker}
          </Label>
          <h1 className="mt-2 font-display text-[38px] font-semibold leading-[1.02] text-ink">{s.title}</h1>
          <p className="mt-3 font-body text-[15px] leading-[1.6] text-sepia">{s.body}</p>
        </div>
      </div>

      <div className="px-6 pb-11 pt-4">
        <div className="mb-5 flex items-center gap-2" role="tablist" aria-label="Onboarding progress">
          {SLIDES.map((_, k) => (
            <button
              key={k}
              role="tab"
              aria-selected={k === i}
              aria-label={`Slide ${k + 1}`}
              onClick={() => setI(k)}
              className={`h-[5px] rounded-full transition-all duration-500 ${k === i ? 'w-10 bg-burgundy' : k < i ? 'w-4 bg-gold' : 'w-4 bg-rule'}`}
            />
          ))}
        </div>
        <Btn full size="lg" onClick={next}>
          {last ? 'Get Started' : 'Continue'}
          <Icon name="arrowR" size={16} stroke={1.8} />
        </Btn>
      </div>
    </div>
  )
}

function Field({
  label,
  type = 'text',
  value,
  onChange,
  placeholder,
  error,
  icon,
  right,
  autoComplete,
}: {
  label: string
  type?: string
  value: string
  onChange: (v: string) => void
  placeholder?: string
  error?: string
  icon: string
  right?: ReactNode
  autoComplete?: string
}) {
  const id = label.toLowerCase().replace(/\s/g, '-')
  return (
    <div>
      <label htmlFor={id}>
        <Label>{label}</Label>
      </label>
      <div className={`group mt-1.5 flex h-[52px] items-center gap-3 border-b bg-transparent transition-colors focus-within:border-burgundy ${error ? 'border-burgundy' : 'border-ink/40'}`}>
        <Icon name={icon} size={19} className="text-sepia group-focus-within:text-burgundy" />
        <input
          id={id}
          type={type}
          value={value}
          autoComplete={autoComplete}
          placeholder={placeholder}
          onChange={(e) => onChange(e.target.value)}
          className="h-full min-w-0 flex-1 bg-transparent font-body text-[16px] text-ink placeholder:text-sepia/60 focus:outline-none"
          aria-invalid={!!error}
        />
        {right}
      </div>
      {error && <p className="mt-1.5 font-ui text-[12px] text-burgundy">{error}</p>}
    </div>
  )
}

export function Auth() {
  const { setStage, notify, reset } = useStore()
  const [mode, setMode] = useState<'signup' | 'login'>('signup')
  const [email, setEmail] = useState('')
  const [pw, setPw] = useState('')
  const [show, setShow] = useState(false)
  const [tried, setTried] = useState(false)
  const [busy, setBusy] = useState(false)
  const emailErr = tried && !/^\S+@\S+\.\S+$/.test(email) ? 'Please enter a valid email address.' : undefined
  const pwErr = tried && pw.length < 6 ? 'Use at least 6 characters.' : undefined

  const enter = () => {
    setBusy(true)
    window.setTimeout(() => {
      reset([{ name: 'home' }])
      setStage('app')
      notify(mode === 'signup' ? 'Welcome to Shelfy. Your library awaits.' : 'Welcome back, reader.')
    }, 650)
  }
  const submit = () => {
    setTried(true)
    if (!/^\S+@\S+\.\S+$/.test(email) || pw.length < 6) return
    enter()
  }

  return (
    <div className="paper no-scrollbar relative h-full overflow-y-auto pt-[50px]">
      <div className="flex flex-col items-center px-6 pt-8 text-center">
        <Emblem size={56} />
        <div className="mt-3">
          <Wordmark size={30} />
        </div>
        <h1 key={mode} className="anim-rise mt-6 font-display text-[34px] font-semibold leading-[1.05]">
          {mode === 'signup' ? (
            <>
              Take a card for the <em className="text-burgundy">reading room.</em>
            </>
          ) : (
            <>
              Welcome back, <em className="text-burgundy">reader.</em>
            </>
          )}
        </h1>
        <p className="mt-2 max-w-[290px] font-body text-[14px] leading-relaxed text-sepia">
          {mode === 'signup' ? 'Create your free library card to start shelving, reviewing, and journaling.' : 'Your shelves are exactly where you left them.'}
        </p>
      </div>

      <div className="mx-6 mt-7 grid grid-cols-2 border-b border-rule" role="tablist">
        {(['signup', 'login'] as const).map((m) => (
          <button
            key={m}
            role="tab"
            aria-selected={mode === m}
            onClick={() => {
              setMode(m)
              setTried(false)
            }}
            className={`relative h-11 font-ui text-[13px] font-semibold uppercase tracking-[0.14em] transition ${mode === m ? 'text-ink' : 'text-sepia'}`}
          >
            {m === 'signup' ? 'Sign Up' : 'Log In'}
            {mode === m && <span className="anim-fade absolute inset-x-6 -bottom-px h-[2px] bg-burgundy" />}
          </button>
        ))}
      </div>

      <form
        className="space-y-5 px-6 pt-6"
        onSubmit={(e) => {
          e.preventDefault()
          submit()
        }}
      >
        <Field label="Email address" icon="mail" type="email" value={email} onChange={setEmail} placeholder="you@example.com" error={emailErr} autoComplete="email" />
        <Field
          label="Password"
          icon="lock"
          type={show ? 'text' : 'password'}
          value={pw}
          onChange={setPw}
          placeholder="At least 6 characters"
          error={pwErr}
          autoComplete={mode === 'signup' ? 'new-password' : 'current-password'}
          right={
            <button type="button" onClick={() => setShow(!show)} className="font-ui text-[12px] font-medium text-sepia hover:text-ink" aria-label={show ? 'Hide password' : 'Show password'}>
              {show ? 'Hide' : 'Show'}
            </button>
          }
        />
        {mode === 'login' && (
          <div className="-mt-2 text-right">
            <button type="button" onClick={() => notify(email ? `Reset link sent to ${email}` : 'Enter your email first, then tap again.')} className="py-1 font-ui text-[12.5px] font-medium text-burgundy underline decoration-rule underline-offset-4">
              Forgot password?
            </button>
          </div>
        )}
        <Btn full size="lg" type="submit" disabled={busy}>
          {busy ? 'Opening your library…' : mode === 'signup' ? 'Create Account' : 'Continue'}
        </Btn>
      </form>

      <div className="flex items-center gap-3 px-6 py-5">
        <span className="h-px flex-1 bg-rule" />
        <Label className="text-[9.5px]">or</Label>
        <span className="h-px flex-1 bg-rule" />
      </div>
      <div className="px-6">
        <button onClick={enter} className="flex h-[52px] w-full items-center justify-center gap-3 rounded-[3px] border border-rule bg-parchment font-ui text-[14px] font-medium text-ink transition hover:border-sepia active:scale-[0.98]">
          <GoogleMark />
          Continue with Google
        </button>
      </div>

      <p className="px-10 pb-12 pt-7 text-center font-ui text-[12px] leading-relaxed text-sepia">
        By continuing you agree to Shelfy's{' '}
        <button onClick={() => notify('Terms of Service opened')} className="text-ink underline decoration-rule underline-offset-2">
          Terms
        </button>{' '}
        and{' '}
        <button onClick={() => notify('Privacy Policy opened')} className="text-ink underline decoration-rule underline-offset-2">
          Privacy Policy
        </button>
        .
      </p>
    </div>
  )
}
