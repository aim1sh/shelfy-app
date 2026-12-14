import { useId, useState, type ReactNode, type ButtonHTMLAttributes, type CSSProperties } from 'react'
import { READERS, bookById, type Book } from './data'
import { useStore, type Tab } from './store'

/* ---------------- Icons ---------------- */
const PATHS: Record<string, ReactNode> = {
  home: <path d="M3.5 10.5 12 3.5l8.5 7M5.5 9v11h4.5v-6h4v6h4.5V9" />,
  compass: (
    <>
      <circle cx="12" cy="12" r="8.5" />
      <path d="m15.5 8.5-2.2 4.8-4.8 2.2 2.2-4.8z" />
    </>
  ),
  shelf: <path d="M4.5 5h3v14h-3zM9.5 3.5h3.2V19H9.5zM14.6 5.6l2.9-.8 3.5 13.4-2.9.8zM3 21h18" />,
  journal: (
    <>
      <path d="M6 3.5h11.5a1.5 1.5 0 0 1 1.5 1.5v14a1.5 1.5 0 0 1-1.5 1.5H6zM6 3.5v17" />
      <path d="M13 3.5v6l1.75-1.3L16.5 9.5v-6" />
    </>
  ),
  user: (
    <>
      <circle cx="12" cy="8" r="3.8" />
      <path d="M4.5 20.5c1.4-3.8 4.3-5.6 7.5-5.6s6.1 1.8 7.5 5.6" />
    </>
  ),
  bell: <path d="M6.5 16v-5a5.5 5.5 0 1 1 11 0v5l1.5 2H5zM10 20.5a2 2 0 0 0 4 0" />,
  search: (
    <>
      <circle cx="11" cy="11" r="6.5" />
      <path d="m16 16 4.5 4.5" />
    </>
  ),
  back: <path d="M15 5l-7 7 7 7" />,
  chevR: <path d="M9 5l7 7-7 7" />,
  chevD: <path d="M6 9l6 6 6-6" />,
  plus: <path d="M12 5v14M5 12h14" />,
  x: <path d="M6 6l12 12M18 6 6 18" />,
  check: <path d="M5 12.5l4.5 4.5L19 7" />,
  heart: <path d="M12 19.5s-7.5-4.6-7.5-10.1A4.2 4.2 0 0 1 12 7a4.2 4.2 0 0 1 7.5 2.4c0 5.5-7.5 10.1-7.5 10.1z" />,
  comment: <path d="M4.5 5h15v10.5H9.5l-5 4z" />,
  bookmark: <path d="M6.5 3.5h11v17l-5.5-4-5.5 4z" />,
  sliders: (
    <>
      <path d="M4 7h9M17 7h3M4 17h3M11 17h9" />
      <circle cx="15" cy="7" r="2" />
      <circle cx="9" cy="17" r="2" />
    </>
  ),
  grid: <path d="M4 4h7v7H4zM13 4h7v7h-7zM4 13h7v7H4zM13 13h7v7h-7z" />,
  list: <path d="M9 6h11M9 12h11M9 18h11M4.5 6h.5M4.5 12h.5M4.5 18h.5" />,
  gear: (
    <>
      <circle cx="12" cy="12" r="3" />
      <path d="M12 2.5v3M12 18.5v3M2.5 12h3M18.5 12h3M5.3 5.3l2.1 2.1M16.6 16.6l2.1 2.1M5.3 18.7l2.1-2.1M16.6 7.4l2.1-2.1" />
    </>
  ),
  share: <path d="M12 3.5v11M7.5 8 12 3.5 16.5 8M5 13v7h14v-7" />,
  lock: (
    <>
      <rect x="5" y="10.5" width="14" height="10" rx="1" />
      <path d="M8 10.5V8a4 4 0 0 1 8 0v2.5" />
    </>
  ),
  globe: (
    <>
      <circle cx="12" cy="12" r="8.5" />
      <path d="M3.5 12h17M12 3.5c3 3 3 14 0 17M12 3.5c-3 3-3 14 0 17" />
    </>
  ),
  eyeOff: <path d="M3 3l18 18M10.6 6.1c.5-.1.9-.1 1.4-.1 5 0 8.5 4 9.5 6a12 12 0 0 1-2.8 3.6M6.6 7.6C4.6 8.9 3.2 10.8 2.5 12c1 2 4.5 6 9.5 6a9.5 9.5 0 0 0 4.3-1M9.9 10a3 3 0 0 0 4.1 4.1" />,
  more: <path d="M5.5 12h.5M11.75 12h.5M18 12h.5" />,
  mail: (
    <>
      <rect x="3.5" y="5.5" width="17" height="13" rx="1" />
      <path d="m3.5 7 8.5 6 8.5-6" />
    </>
  ),
  calendar: (
    <>
      <rect x="3.5" y="5" width="17" height="15.5" rx="1" />
      <path d="M3.5 10h17M8 3v4M16 3v4" />
    </>
  ),
  tag: (
    <>
      <path d="M3.5 12V3.5H12l8.5 8.5-8.5 8.5z" />
      <circle cx="8" cy="8" r="1.3" />
    </>
  ),
  pen: <path d="M4 20h4L19 9l-4-4L4 16zM13.5 6.5l4 4" />,
  logout: <path d="M14 4h5v16h-5M10 8l-4 4 4 4M6 12h10" />,
  help: (
    <>
      <circle cx="12" cy="12" r="8.5" />
      <path d="M9.5 9.5a2.5 2.5 0 1 1 3.5 2.3c-.6.3-1 .9-1 1.6v.6M12 17h.01" />
    </>
  ),
  palette: (
    <>
      <path d="M12 3.5a8.5 8.5 0 1 0 0 17c1 0 1.5-.7 1.5-1.4 0-1.2-1-1.4-1-2.4s.9-1.7 2.3-1.7h1.9a3.8 3.8 0 0 0 3.8-3.8c0-4.3-3.8-7.7-8.5-7.7z" />
      <circle cx="7.8" cy="11" r=".6" />
      <circle cx="10.5" cy="7.5" r=".6" />
      <circle cx="15" cy="8" r=".6" />
    </>
  ),
  book: <path d="M3 5.5c3-1 6-1 9 1 3-2 6-2 9-1v13.5c-3-1-6-1-9 1-3-2-6-2-9-1zM12 6.5v13.5" />,
  arrowR: <path d="M5 12h14M13 6l6 6-6 6" />,
  sort: <path d="M7.5 4v16M4 16.5 7.5 20l3.5-3.5M16.5 20V4M13 7.5 16.5 4 20 7.5" />,
  shield: <path d="M12 3.5l7.5 2.8v5.5c0 4.6-3.2 7.6-7.5 8.7-4.3-1.1-7.5-4.1-7.5-8.7V6.3z" />,
  flag: <path d="M5.5 21V4h11l-2 4 2 4h-11" />,
  users: (
    <>
      <circle cx="9" cy="8.5" r="3.3" />
      <path d="M3 19.5c1-3.2 3.3-4.7 6-4.7s5 1.5 6 4.7M15.5 5.5a3.2 3.2 0 0 1 0 6.2M17.5 14.9c1.7.6 3 1.9 3.5 4.6" />
    </>
  ),
  trash: <path d="M4.5 6.5h15M9.5 6.5V4h5v2.5M6.5 6.5l1 14h9l1-14" />,
  quill: <path d="M20 3.5c-7 .5-12 5-13.5 12.5L5 20.5M7 15.5h5.5c3.5-2 6.5-6.5 7.5-12" />,
  feather: <path d="M20 3.5c-7 .5-12 5-13.5 12.5L5 20.5M7 15.5h5.5c3.5-2 6.5-6.5 7.5-12" />,
  font: <path d="M4 19 9.5 5h1L16 19M6 14h8M17 19l2.5-6.5L22 19M18 17h3" />,
  type: <path d="M5 6V4.5h14V6M12 4.5v15M9 19.5h6" />,
  info: (
    <>
      <circle cx="12" cy="12" r="8.5" />
      <path d="M12 11v5.5M12 7.5h.01" />
    </>
  ),
  moon: <path d="M19.5 14.5A8 8 0 0 1 9.5 4.5a8 8 0 1 0 10 10z" />,
}

export function Icon({ name, size = 22, className = '', stroke = 1.5, fill = 'none' }: { name: string; size?: number; className?: string; stroke?: number; fill?: string }) {
  return (
    <svg
      width={size}
      height={size}
      viewBox="0 0 24 24"
      fill={fill}
      stroke="currentColor"
      strokeWidth={stroke}
      strokeLinecap="round"
      strokeLinejoin="round"
      className={className}
      aria-hidden="true"
    >
      {PATHS[name]}
    </svg>
  )
}

export function GoogleMark({ size = 18 }: { size?: number }) {
  return (
    <svg width={size} height={size} viewBox="0 0 48 48" aria-hidden="true">
      <path fill="#C9584F" d="M24 9.5c3.5 0 6.6 1.2 9.1 3.6l6.8-6.8C35.8 2.4 30.3 0 24 0 14.6 0 6.6 5.4 2.6 13.3l7.9 6.1C12.4 13.7 17.7 9.5 24 9.5z" />
      <path fill="#4F6E9B" d="M46.1 24.5c0-1.6-.1-3.1-.4-4.5H24v9h12.4c-.5 2.9-2.2 5.4-4.6 7l7.4 5.8c4.3-4 6.9-9.9 6.9-17.3z" />
      <path fill="#C9A24F" d="M10.5 28.6A14.5 14.5 0 0 1 9.5 24c0-1.6.3-3.2.8-4.6l-7.9-6.1A24 24 0 0 0 0 24c0 3.9.9 7.5 2.6 10.7l7.9-6.1z" />
      <path fill="#4E7A5A" d="M24 48c6.5 0 11.9-2.1 15.9-5.8l-7.4-5.8c-2.1 1.4-4.8 2.3-8.5 2.3-6.3 0-11.6-4.2-13.5-10l-7.9 6.1C6.6 42.6 14.6 48 24 48z" />
    </svg>
  )
}

/* ---------------- Branding ---------------- */
export function Wordmark({ size = 26, className = '' }: { size?: number; className?: string }) {
  return (
    <span className={`font-brand italic font-medium tracking-[-0.02em] text-ink leading-none ${className}`} style={{ fontSize: size }}>
      shelfy<span className="not-italic text-burgundy">.</span>
    </span>
  )
}

export function Emblem({ size = 40, stamp = false, color = '#713b42', className = '' }: { size?: number; stamp?: boolean; color?: string; className?: string }) {
  return (
    <svg width={size} height={size} viewBox="0 0 120 120" className={className} aria-hidden="true">
      <defs>
        <path id="ring-text" d="M60 60 m-44 0 a44 44 0 1 1 88 0 a44 44 0 1 1 -88 0" />
      </defs>
      <circle cx="60" cy="60" r="57" fill="none" stroke={color} strokeWidth="2" />
      <circle cx="60" cy="60" r="52" fill="none" stroke={color} strokeWidth="0.8" />
      {stamp ? (
        <>
          <text fontFamily="IBM Plex Mono" fontSize="8.6" letterSpacing="2.4" fill={color}>
            <textPath href="#ring-text">SHELFY · EX LIBRIS · A LITTLE CORNER ·</textPath>
          </text>
          <circle cx="60" cy="60" r="36" fill="none" stroke={color} strokeWidth="0.8" strokeDasharray="1.5 2.5" />
        </>
      ) : (
        <circle cx="60" cy="60" r="44" fill="none" stroke={color} strokeWidth="0.8" strokeDasharray="1.5 2.5" />
      )}
      {/* open book */}
      <g fill="none" stroke={color} strokeWidth="2.4" strokeLinejoin="round" strokeLinecap="round">
        <path d="M34 50c9-4 18-4 26 2 8-6 17-6 26-2v28c-9-4-18-4-26 2-8-6-17-6-26-2z" />
        <path d="M60 52v28" />
        <path d="M40 58c5-1.5 10-1 14 1M40 65c5-1.5 10-1 14 1M66 59c4-2 9-2.5 14-1M66 66c4-2 9-2.5 14-1" strokeWidth="1.3" />
      </g>
      <path d="M60 32l2 5 5 .4-3.9 3.1 1.3 5-4.4-2.8-4.4 2.8 1.3-5L53 37.4l5-.4z" fill={color} />
    </svg>
  )
}

/* ---------------- Ornaments ---------------- */
export function Fleuron({ className = '' }: { className?: string }) {
  return (
    <div className={`flex items-center gap-3 text-gold ${className}`} aria-hidden="true">
      <span className="h-px flex-1 bg-rule" />
      <svg width="28" height="10" viewBox="0 0 28 10">
        <path d="M0 5h9M19 5h9" stroke="currentColor" strokeWidth="1" />
        <path d="M14 0.5 18 5l-4 4.5L10 5z" fill="none" stroke="currentColor" strokeWidth="1" />
        <circle cx="14" cy="5" r="1.2" fill="currentColor" />
      </svg>
      <span className="h-px flex-1 bg-rule" />
    </div>
  )
}

export function Label({ children, className = '' }: { children: ReactNode; className?: string }) {
  return <span className={`font-mono text-[10.5px] uppercase tracking-[0.16em] text-sepia ${className}`}>{children}</span>
}

export function SectionHead({ no, title, action, onAction, kicker }: { no?: string; title: string; action?: string; onAction?: () => void; kicker?: string }) {
  return (
    <div className="px-6 mb-4">
      <div className="flex items-center gap-3 mb-1.5">
        {no && <Label className="text-gold">No. {no}</Label>}
        {kicker && <Label>{kicker}</Label>}
        <span className="h-px flex-1 bg-rule" />
      </div>
      <div className="flex items-end justify-between gap-4">
        <h2 className="font-display text-[27px] leading-[1.05] font-semibold text-ink">{title}</h2>
        {action && (
          <button onClick={onAction} className="shrink-0 font-ui text-[12.5px] font-medium text-burgundy underline decoration-rule underline-offset-4 hover:decoration-burgundy py-1">
            {action}
          </button>
        )}
      </div>
    </div>
  )
}

/* ---------------- Book cover ---------------- */
function CoverArt({ book }: { book: Book }) {
  const { accent, pattern } = book.cover
  const st = { stroke: accent, fill: 'none', strokeWidth: 1 }
  switch (pattern) {
    case 'frame':
      return (
        <>
          <rect x="6" y="6" width="88" height="138" {...st} />
          <rect x="9" y="9" width="82" height="132" {...st} strokeWidth={0.5} />
          <path d="M50 92l4 6-4 6-4-6z" fill={accent} />
        </>
      )
    case 'stripes':
      return (
        <>
          {[100, 108, 116, 124].map((y) => (
            <rect key={y} x="0" y={y} width="100" height="3" fill={accent} opacity={0.85} />
          ))}
        </>
      )
    case 'circle':
      return (
        <>
          <circle cx="50" cy="96" r="26" {...st} strokeWidth={1.2} />
          <circle cx="50" cy="96" r="18" fill={accent} opacity={0.9} />
        </>
      )
    case 'diamond':
      return (
        <>
          <path d="M50 70 76 100 50 130 24 100z" {...st} strokeWidth={1.2} />
          <path d="M50 82 66 100 50 118 34 100z" fill={accent} />
        </>
      )
    case 'arch':
      return (
        <>
          <path d="M26 140V96a24 24 0 0 1 48 0v44" {...st} strokeWidth={1.2} />
          <path d="M32 140V97a18 18 0 0 1 36 0v43" fill={accent} opacity={0.85} />
        </>
      )
    case 'band':
      return <rect x="0" y="86" width="100" height="22" fill={accent} />
    case 'sun':
      return (
        <g>
          <path d="M18 128a32 32 0 0 1 64 0z" fill={accent} />
          {Array.from({ length: 9 }).map((_, i) => {
            const a = Math.PI + (i * Math.PI) / 8
            return <line key={i} x1={50 + Math.cos(a) * 38} y1={128 + Math.sin(a) * 38} x2={50 + Math.cos(a) * 46} y2={128 + Math.sin(a) * 46} stroke={accent} strokeWidth="1.2" />
          })}
        </g>
      )
    case 'waves':
      return (
        <>
          {[96, 104, 112, 120, 128].map((y) => (
            <path key={y} d={`M0 ${y} q12.5 -6 25 0 t25 0 t25 0 t25 0`} {...st} strokeWidth={1.1} />
          ))}
        </>
      )
    case 'grid':
      return (
        <>
          {[0, 1, 2, 3, 4].map((i) => (
            <line key={`v${i}`} x1={20 + i * 15} y1="82" x2={20 + i * 15} y2="134" stroke={accent} strokeWidth="0.7" />
          ))}
          {[0, 1, 2, 3].map((i) => (
            <line key={`h${i}`} x1="20" y1={86 + i * 15} x2="80" y2={86 + i * 15} stroke={accent} strokeWidth="0.7" />
          ))}
          <rect x="35" y="101" width="15" height="15" fill={accent} />
        </>
      )
    default:
      return <line x1="30" y1="96" x2="70" y2="96" stroke={accent} strokeWidth="1.2" />
  }
}

export function Cover({
  book,
  w = 96,
  className = '',
  onClick,
  label,
  style,
}: {
  book: Book | string
  w?: number
  className?: string
  onClick?: () => void
  label?: string
  style?: CSSProperties
}) {
  const b = typeof book === 'string' ? bookById(book) : book
  const h = w * 1.5
  const long = b.title.length > 18
  const titleSize = Math.max(7, w * (long ? 0.105 : 0.135))
  const showAuthor = w >= 64
  const font = b.cover.serif === 'brand' ? 'font-brand' : 'font-display'
  const body = (
    <div
      className="relative overflow-hidden rounded-l-[1px] rounded-r-[3px]"
      style={{
        width: w,
        height: h,
        background: b.cover.bg,
        color: b.cover.fg,
        boxShadow: '0 1px 1px rgba(41,39,33,.25), 0 10px 18px -10px rgba(41,39,33,.65), 0 4px 6px -4px rgba(41,39,33,.25)',
      }}
    >
      <svg viewBox="0 0 100 150" preserveAspectRatio="none" className="absolute inset-0 h-full w-full" aria-hidden="true">
        <CoverArt book={b} />
      </svg>
      <div className="absolute inset-x-0 top-0 flex flex-col items-center text-center" style={{ padding: `${w * 0.14}px ${w * 0.11}px 0` }}>
        <div className={`${font} font-semibold leading-[1.02] tracking-[0.01em]`} style={{ fontSize: titleSize }}>
          {b.title}
        </div>
        {showAuthor && (
          <div className="font-mono uppercase opacity-80" style={{ fontSize: Math.max(5, w * 0.052), letterSpacing: '0.14em', marginTop: w * 0.06 }}>
            {b.author}
          </div>
        )}
      </div>
      {/* spine + paper sheen */}
      <div className="pointer-events-none absolute inset-y-0 left-0 w-[7%] bg-gradient-to-r from-black/30 via-black/10 to-white/10" />
      <div className="pointer-events-none absolute inset-y-0 left-[7%] w-px bg-white/15" />
      <div
        className="pointer-events-none absolute inset-0 mix-blend-multiply opacity-60"
        style={{
          backgroundImage:
            "url(\"data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='120' height='120'%3E%3Cfilter id='n'%3E%3CfeTurbulence type='fractalNoise' baseFrequency='.9' numOctaves='2'/%3E%3CfeColorMatrix values='0 0 0 0 .5 0 0 0 0 .4 0 0 0 0 .3 0 0 0 .22 0'/%3E%3C/filter%3E%3Crect width='100%25' height='100%25' filter='url(%23n)'/%3E%3C/svg%3E\")",
        }}
      />
      <div className="pointer-events-none absolute inset-0 bg-gradient-to-br from-white/10 via-transparent to-black/15" />
    </div>
  )
  if (!onClick) return <div className={className} style={style}>{body}</div>
  return (
    <button onClick={onClick} aria-label={label ?? `Open ${b.title} by ${b.author}`} className={`cover-lift block shrink-0 text-left ${className}`} style={style}>
      {body}
    </button>
  )
}

/* ---------------- Ratings ---------------- */
function StarShape({ size, fillPct, color, empty }: { size: number; fillPct: number; color: string; empty: string }) {
  const id = `s${useId().replace(/:/g, '')}`
  return (
    <svg width={size} height={size} viewBox="0 0 24 24" aria-hidden="true">
      <defs>
        <linearGradient id={id}>
          <stop offset={`${fillPct}%`} stopColor={color} />
          <stop offset={`${fillPct}%`} stopColor="transparent" />
        </linearGradient>
      </defs>
      <path
        d="M12 2.8l2.75 5.86 6.4.74-4.74 4.38 1.27 6.32L12 16.92 6.32 20.1l1.27-6.32L2.85 9.4l6.4-.74z"
        fill={`url(#${id})`}
        stroke={fillPct > 0 ? color : empty}
        strokeWidth="1.2"
        strokeLinejoin="round"
      />
    </svg>
  )
}

export function Stars({ value, size = 12, className = '' }: { value: number; size?: number; className?: string }) {
  return (
    <span className={`inline-flex items-center gap-[1px] ${className}`} role="img" aria-label={`${value} out of 5 stars`}>
      {[0, 1, 2, 3, 4].map((i) => (
        <StarShape key={i} size={size} fillPct={Math.max(0, Math.min(1, value - i)) * 100} color="#a4774f" empty="#c9b48f" />
      ))}
    </span>
  )
}

export function StarInput({ value, onChange, size = 40 }: { value: number; onChange: (v: number) => void; size?: number }) {
  const [hover, setHover] = useState<number | null>(null)
  const shown = hover ?? value
  return (
    <div className="flex items-center gap-1.5" role="radiogroup" aria-label="Your rating" onMouseLeave={() => setHover(null)}>
      {[0, 1, 2, 3, 4].map((i) => {
        const pct = Math.max(0, Math.min(1, shown - i)) * 100
        return (
          <span key={`${i}-${value > i ? value : 0}`} className={`relative ${value > i ? 'anim-star' : ''}`} style={{ animationDelay: `${i * 40}ms`, width: size, height: size }}>
            <StarShape size={size} fillPct={pct} color="#713b42" empty="#b9a383" />
            {[0.5, 1].map((part) => (
              <button
                key={part}
                role="radio"
                aria-checked={value === i + part}
                aria-label={`${i + part} star${i + part === 1 ? '' : 's'}`}
                onMouseEnter={() => setHover(i + part)}
                onClick={() => onChange(value === i + part ? 0 : i + part)}
                className="absolute top-0 h-full w-1/2"
                style={{ left: part === 0.5 ? 0 : '50%' }}
              />
            ))}
          </span>
        )
      })}
    </div>
  )
}

/* ---------------- People ---------------- */
export function Avatar({ id, size = 40, className = '' }: { id: string; size?: number; className?: string }) {
  const { profile } = useStore()
  const r = READERS.find((x) => x.id === id)
  const name = r?.name ?? profile.name
  const tone = r?.tone ?? '#713b42'
  const initials = name
    .split(' ')
    .map((p) => p[0])
    .slice(0, 2)
    .join('')
  return (
    <span
      className={`relative inline-flex shrink-0 items-center justify-center rounded-full font-brand italic ${className}`}
      style={{ width: size, height: size, background: tone, color: '#f2e8d5', fontSize: size * 0.38, boxShadow: `0 0 0 1.5px #f2e8d5, 0 0 0 2.5px ${tone}` }}
      aria-hidden="true"
    >
      {initials}
    </span>
  )
}

/* ---------------- Controls ---------------- */
type BtnProps = ButtonHTMLAttributes<HTMLButtonElement> & { variant?: 'primary' | 'forest' | 'outline' | 'ghost' | 'quiet'; size?: 'sm' | 'md' | 'lg'; full?: boolean; icon?: string }

export function Btn({ variant = 'primary', size = 'md', full, icon, className = '', children, ...rest }: BtnProps) {
  const v = {
    primary: 'bg-burgundy text-parchment hover:bg-[#5f3037] active:bg-[#552a31] shadow-[inset_0_-2px_0_rgba(0,0,0,.18)]',
    forest: 'bg-forest text-parchment hover:bg-[#2a3b30] shadow-[inset_0_-2px_0_rgba(0,0,0,.18)]',
    outline: 'border border-ink/80 text-ink hover:bg-cream/70',
    ghost: 'text-burgundy hover:bg-cream/70',
    quiet: 'bg-cream text-ink hover:bg-rule/70',
  }[variant]
  const s = { sm: 'h-9 px-3.5 text-[11px]', md: 'h-11 px-5 text-[12px]', lg: 'h-[52px] px-6 text-[12.5px]' }[size]
  return (
    <button
      {...rest}
      className={`inline-flex items-center justify-center gap-2 rounded-[3px] font-ui font-semibold uppercase tracking-[0.14em] transition-[background,transform,opacity] active:scale-[0.98] disabled:opacity-40 disabled:pointer-events-none ${v} ${s} ${full ? 'w-full' : ''} ${className}`}
    >
      {icon && <Icon name={icon} size={16} stroke={1.8} />}
      {children}
    </button>
  )
}

export function IconBtn({ name, label, onClick, className = '', badge, size = 22 }: { name: string; label: string; onClick?: () => void; className?: string; badge?: boolean; size?: number }) {
  return (
    <button onClick={onClick} aria-label={label} className={`relative inline-flex h-11 w-11 items-center justify-center rounded-full text-ink transition hover:bg-cream active:scale-95 ${className}`}>
      <Icon name={name} size={size} />
      {badge && <span className="absolute right-[11px] top-[10px] h-2 w-2 rounded-full bg-burgundy ring-2 ring-parchment" />}
    </button>
  )
}

export function Chip({ children, active, onClick, className = '' }: { children: ReactNode; active?: boolean; onClick?: () => void; className?: string }) {
  return (
    <button
      onClick={onClick}
      aria-pressed={active}
      className={`shrink-0 h-9 rounded-full border px-4 font-ui text-[13px] font-medium transition active:scale-95 ${
        active ? 'border-ink bg-ink text-parchment' : 'border-rule bg-parchment/60 text-ink hover:border-sepia'
      } ${className}`}
    >
      {children}
    </button>
  )
}

export function Toggle({ on, onChange, label }: { on: boolean; onChange: (v: boolean) => void; label: string }) {
  return (
    <button
      role="switch"
      aria-checked={on}
      aria-label={label}
      onClick={() => onChange(!on)}
      className={`relative h-[28px] w-[48px] shrink-0 rounded-full border transition-colors ${on ? 'border-forest bg-forest' : 'border-rule bg-cream'}`}
    >
      <span className={`absolute top-[3px] h-5 w-5 rounded-full bg-parchment shadow-sm transition-all ${on ? 'left-[23px]' : 'left-[3px]'}`} />
    </button>
  )
}

export function InkProgress({ value, className = '', thick = 3 }: { value: number; className?: string; thick?: number }) {
  return (
    <div className={`relative w-full ${className}`} style={{ height: thick + 6 }} role="progressbar" aria-valuenow={Math.round(value * 100)} aria-valuemin={0} aria-valuemax={100}>
      <div className="absolute inset-x-0 top-1/2 -translate-y-1/2 rounded-full bg-rule" style={{ height: 1 }} />
      <div className="ink-line absolute left-0 top-1/2 -translate-y-1/2 rounded-full bg-burgundy" style={{ height: thick, width: `${value * 100}%` }} />
      <div className="ink-line absolute top-1/2 -translate-y-1/2 -translate-x-1/2 rounded-full bg-burgundy" style={{ width: thick + 4, height: thick + 4, left: `${value * 100}%` }} />
    </div>
  )
}

/* ---------------- Layout ---------------- */
export function StatusBar({ dark = false }: { dark?: boolean }) {
  const c = dark ? 'text-parchment' : 'text-ink'
  return (
    <div className={`pointer-events-none absolute inset-x-0 top-0 z-40 flex h-[50px] items-end justify-between px-8 pb-2 ${c}`}>
      <span className="font-ui text-[15px] font-semibold tracking-tight">9:41</span>
      <span className="flex items-center gap-1.5">
        <svg width="18" height="11" viewBox="0 0 18 11" fill="currentColor" aria-hidden="true">
          <rect x="0" y="7" width="3" height="4" rx=".7" />
          <rect x="5" y="5" width="3" height="6" rx=".7" />
          <rect x="10" y="2.5" width="3" height="8.5" rx=".7" />
          <rect x="15" y="0" width="3" height="11" rx=".7" />
        </svg>
        <svg width="16" height="11" viewBox="0 0 16 11" fill="currentColor" aria-hidden="true">
          <path d="M8 2.2c2.3 0 4.4.9 6 2.4l1.1-1.1A10 10 0 0 0 8 .6 10 10 0 0 0 .9 3.5L2 4.6a8.4 8.4 0 0 1 6-2.4zm0 3.2c1.4 0 2.7.5 3.7 1.4l1.1-1.1A7 7 0 0 0 8 3.8a7 7 0 0 0-4.8 1.9l1.1 1.1c1-.9 2.3-1.4 3.7-1.4zM8 8.6c.6 0 1.1.2 1.5.6L8 10.8 6.5 9.2c.4-.4.9-.6 1.5-.6z" />
        </svg>
        <svg width="26" height="12" viewBox="0 0 26 12" fill="none" aria-hidden="true">
          <rect x=".5" y=".5" width="22" height="11" rx="3" stroke="currentColor" opacity=".45" />
          <rect x="2" y="2" width="17" height="8" rx="1.8" fill="currentColor" />
          <path d="M24 4v4c.8-.3 1.3-1.1 1.3-2s-.5-1.7-1.3-2z" fill="currentColor" opacity=".45" />
        </svg>
      </span>
    </div>
  )
}

export function TopBar({ title, onBack, right, kicker }: { title?: string; onBack?: () => void; right?: ReactNode; kicker?: string }) {
  const { back } = useStore()
  return (
    <div className="sticky top-0 z-30 flex h-[56px] items-center justify-between border-b border-rule/70 bg-parchment/92 px-2.5 backdrop-blur-md">
      <div className="w-[88px]">
        <IconBtn name="back" label="Go back" onClick={onBack ?? back} />
      </div>
      <div className="min-w-0 flex-1 text-center">
        {kicker && <Label className="block text-[9.5px]">{kicker}</Label>}
        {title && <div className="truncate font-display text-[19px] font-semibold leading-tight text-ink">{title}</div>}
      </div>
      <div className="flex w-[88px] justify-end">{right}</div>
    </div>
  )
}

const TABS: { id: Tab; label: string; icon: string }[] = [
  { id: 'home', label: 'Home', icon: 'home' },
  { id: 'discover', label: 'Discover', icon: 'compass' },
  { id: 'shelf', label: 'My Shelf', icon: 'shelf' },
  { id: 'journal', label: 'Journal', icon: 'journal' },
  { id: 'profile', label: 'Profile', icon: 'user' },
]

export function TabBar() {
  const { tab, goTab, stack } = useStore()
  return (
    <nav aria-label="Primary" className="absolute inset-x-0 bottom-0 z-40 border-t border-rule bg-parchment/95 pb-[26px] backdrop-blur-md">
      <div className="absolute inset-x-0 top-[3px] h-px bg-rule/60" />
      <ul className="flex px-2 pt-1.5">
        {TABS.map((t) => {
          const active = tab === t.id
          return (
            <li key={t.id} className="flex-1">
              <button
                onClick={() => (active && stack.length === 1 ? null : goTab(t.id))}
                aria-current={active ? 'page' : undefined}
                className={`relative flex w-full flex-col items-center gap-1 pt-2 pb-1 transition active:scale-95 ${active ? 'text-burgundy' : 'text-sepia hover:text-ink'}`}
              >
                {active && <span className="anim-bookmark absolute -top-[7px] h-[9px] w-[14px] bg-burgundy [clip-path:polygon(0_0,100%_0,100%_100%,50%_65%,0_100%)]" />}
                <Icon name={t.icon} size={23} stroke={active ? 1.8 : 1.5} />
                <span className={`font-ui text-[10.5px] tracking-[0.02em] ${active ? 'font-semibold' : 'font-medium'}`}>{t.label}</span>
              </button>
            </li>
          )
        })}
      </ul>
    </nav>
  )
}

export function Sheet({ title, onClose, children, kicker }: { title: string; onClose: () => void; children: ReactNode; kicker?: string }) {
  return (
    <div className="absolute inset-0 z-50 flex flex-col justify-end" role="dialog" aria-modal="true" aria-label={title}>
      <button aria-label="Close" onClick={onClose} className="anim-fade absolute inset-0 bg-ink/45" />
      <div className="anim-sheet paper relative max-h-[86%] overflow-y-auto no-scrollbar rounded-t-[18px] border-t border-rule pb-9 shadow-[0_-20px_40px_-20px_rgba(0,0,0,.4)]">
        <div className="sticky top-0 z-10 bg-parchment/95 px-6 pb-3 pt-2.5 backdrop-blur">
          <div className="mx-auto mb-3 h-1 w-10 rounded-full bg-rule" />
          <div className="flex items-start justify-between">
            <div>
              {kicker && <Label>{kicker}</Label>}
              <h3 className="font-display text-[24px] font-semibold leading-tight">{title}</h3>
            </div>
            <IconBtn name="x" label="Close" onClick={onClose} className="-mr-3 -mt-1" />
          </div>
        </div>
        <div className="px-6">{children}</div>
      </div>
    </div>
  )
}

export function Empty({ title, body, action, onAction, icon = 'book' }: { title: string; body: string; action?: string; onAction?: () => void; icon?: string }) {
  return (
    <div className="mx-6 flex flex-col items-center border border-dashed border-rule px-6 py-10 text-center">
      <div className="mb-4 flex h-14 w-14 items-center justify-center rounded-full border border-rule text-gold">
        <Icon name={icon} size={26} stroke={1.3} />
      </div>
      <div className="font-display text-[22px] font-semibold italic leading-tight">{title}</div>
      <p className="mt-2 max-w-[250px] font-body text-[14px] leading-relaxed text-sepia">{body}</p>
      {action && (
        <Btn variant="outline" size="sm" className="mt-5" onClick={onAction}>
          {action}
        </Btn>
      )}
    </div>
  )
}

export const fmt = (n: number) => (n >= 1000 ? `${(n / 1000).toFixed(n >= 10000 ? 0 : 1)}k` : `${n}`)
