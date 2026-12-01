import type { ReactNode } from 'react'
import { useNavigate } from 'react-router-dom'
import arrowUpWhite from './assets/arrow-up-white.svg'
import arrowRight from './assets/arrow-right.svg'
import navKawalOn from './assets/nav-kawal.svg'
import navKawalOff from './assets/nav-kawal-off.svg'
import navBerdayaOn from './assets/nav-berdaya-on.svg'
import navBerdayaOff from './assets/nav-berdaya-off.svg'
import navSiagaOn from './assets/nav-siaga-on.svg'
import navSiagaOff from './assets/nav-siaga-off.svg'

/** Header ungu dengan tombol kembali (dipakai di layar fitur & simulasi). */
export function BackBar({ title, to, red, className = '' }: { title: string; to?: string; red?: boolean; className?: string }) {
  const nav = useNavigate()
  return (
    <header className={`appbar appbar--back ${red ? 'appbar--red' : ''} ${className}`}>
      <button className="appbar__back" aria-label="Kembali" onClick={() => (to ? nav(to) : nav(-1))}>
        <img src={arrowUpWhite} alt="" />
      </button>
      <span>{title}</span>
    </header>
  )
}

/** Header ungu bergaya "Ikon  Judul — Subjudul" (Kawal / Berdaya). */
export function SectionBar({ icon, iconW, iconH, title, subtitle }: { icon: string; iconW: number; iconH: number; title: string; subtitle: string }) {
  return (
    <header className="appbar">
      <img src={icon} alt="" style={{ width: iconW, height: iconH }} />
      <span>{title}</span>
      <span className="appbar__dash" />
      <span>{subtitle}</span>
    </header>
  )
}

type Tab = 'kawal' | 'berdaya' | 'siaga'

export function BottomNav({ active }: { active: Tab }) {
  const nav = useNavigate()
  const items: { key: Tab; on: string; off: string; w: number; h: number; label: string; to: string }[] = [
    { key: 'kawal', on: navKawalOn, off: navKawalOff, w: 22.2, h: 27.13, label: 'Kawal', to: '/kawal' },
    { key: 'berdaya', on: navBerdayaOn, off: navBerdayaOff, w: 28.84, h: 28.68, label: 'Berdaya', to: '/berdaya' },
    { key: 'siaga', on: navSiagaOn, off: navSiagaOff, w: 25, h: 28, label: 'Siaga', to: '/siaga' },
  ]
  return (
    <nav className="bottomnav" aria-label="Navigasi utama">
      {items.map((it) => (
        <button
          key={it.key}
          className={`bottomnav__item ${active === it.key ? 'is-active' : ''}`}
          aria-label={it.label}
          aria-current={active === it.key ? 'page' : undefined}
          onClick={() => nav(it.to)}
        >
          <img src={active === it.key ? it.on : it.off} alt="" style={{ width: it.w, height: it.h, marginTop: it.key === 'kawal' ? 1 : 0 }} />
        </button>
      ))}
      <span className="bottomnav__indicator" />
    </nav>
  )
}

export function NextButton({ label = 'Lanjut', onClick, disabled, arrow = true, className = '' }: { label?: string; onClick?: () => void; disabled?: boolean; arrow?: boolean; className?: string }) {
  return (
    <button className={`btn ${className}`} onClick={onClick} disabled={disabled}>
      <span style={{ padding: '0 8px' }}>{label}</span>
      {arrow && <img src={arrowRight} alt="" />}
    </button>
  )
}

export function Screen({ children, bg, className = '' }: { children: ReactNode; bg?: string; className?: string }) {
  return (
    <div className={`screen fade-in ${className}`} style={{ background: bg }}>
      {children}
    </div>
  )
}
