import { useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { NextButton, Screen } from '../components'
import { saveProfile } from '../store'
import splashBg from '../assets/splash-bg.svg'
import pat1 from '../assets/pat-1.svg'
import pat2 from '../assets/pat-2.svg'
import pat3 from '../assets/pat-3.svg'
import pat4 from '../assets/pat-4.svg'
import pat5 from '../assets/pat-5.svg'
import pat6 from '../assets/pat-6.svg'
import logo from '../assets/logo.svg'
import mascotSplash from '../assets/mascot-splash.svg'
import mascotProfil from '../assets/mascot-profil.svg'
import profilCurve from '../assets/profil-curve.svg'
import profilSparkle from '../assets/profil-sparkle.svg'
import icSiaga from '../assets/ic-siaga.svg'
import icBerdaya from '../assets/ic-berdaya.svg'
import icKawal from '../assets/ic-kawal.svg'
import qApps from '../assets/q-apps.svg'
import qMessage from '../assets/q-message.svg'
import qPhone from '../assets/q-phone.svg'
import qLock from '../assets/q-lock.svg'
import './onboarding.css'

/* ---------------- Splash (Page 1) ---------------- */
const PATTERN = [
  { src: pat1, left: -247, top: 29.37 },
  { src: pat2, left: -120.56, top: 27.42 },
  { src: pat3, left: 5.71, top: 27.65 },
  { src: pat4, left: 128.64, top: 29.37 },
  { src: pat5, left: 257, top: 26 },
  { src: pat6, left: 383.27, top: 26.23 },
]

export function Splash() {
  const nav = useNavigate()
  return (
    <Screen bg="var(--primary-500)" className="splash">
      <img className="splash__bg" src={splashBg} alt="" />
      <div className="splash__pattern" aria-hidden>
        {[0, -156.24].map((dy) =>
          PATTERN.map((p, i) => (
            <div key={`${dy}-${i}`} className="splash__pat" style={{ left: p.left, top: p.top + dy }}>
              <img src={p.src} alt="" />
            </div>
          )),
        )}
        <div className="splash__fade" />
      </div>
      <div className="splash__brand">
        <img className="splash__logo" src={logo} alt="" />
        <h1>Siberka</h1>
      </div>
      <p className="splash__tagline">Solusi Belajar Aman Menggunakan HP Anda</p>
      <div className="splash__mascot">
        <img src={mascotSplash} alt="Maskot Siberka" />
      </div>
      <button className="btn btn--white btn--w274 splash__cta" onClick={() => nav('/onboarding/1')}>
        <span style={{ padding: '0 8px' }}>Mulai Sekarang</span>
      </button>
    </Screen>
  )
}

/* ---------------- Pertanyaan profil (Page 2-5) ---------------- */
type Question = { icon: string; iconH: number; title: string; hint: string; options: string[]; multi: boolean }

export const QUESTIONS: Question[] = [
  {
    icon: qApps, iconH: 46.915,
    title: 'Aplikasi apa yang biasa digunakan?',
    hint: 'Boleh pilih lebih dari satu',
    options: ['Whatsapp', 'Mobile Banking', 'Email', 'Instagram / Facebook', 'Shopee / Tokopedia'],
    multi: true,
  },
  {
    icon: qMessage, iconH: 46.68,
    title: 'Pernah menerima pesan mencurigakan di HP Anda?',
    hint: 'Tidak ada jawaban yang salah',
    options: ['Belum pernah', 'Pernah, langsung saya abaikan', 'Pernah, lalu saya tekan link-nya', 'Pernah, lalu saya isi datanya'],
    multi: false,
  },
  {
    icon: qPhone, iconH: 46.68,
    title: 'Bagaimana jika ada telepon yang mengaku petugas bank?',
    hint: 'Dan meminta informasi rekening Anda',
    options: ['Langsung saya tutup teleponnya', 'Saya tanya dulu, baru ditutup', 'Kadang saya ikuti arahannya', 'Saya berikan informasinya'],
    multi: false,
  },
  {
    icon: qLock, iconH: 46.68,
    title: 'Pernahkah Anda membagikan kode OTP ke orang lain?',
    hint: 'Kode 6 angka rahasia yang masuk lewat SMS',
    options: ['Tidak pernah', 'Pernah, ke keluarga dekat saja', 'Pernah, ke petugas yang menelepon', 'Pernah, ke orang yang belum dikenal'],
    multi: false,
  },
]

const answers: number[][] = QUESTIONS.map(() => [])

export function QuestionPage() {
  const nav = useNavigate()
  const step = Math.min(Math.max(Number(useParams().step ?? 1), 1), QUESTIONS.length)
  const q = QUESTIONS[step - 1]
  const [picked, setPicked] = useState<number[]>(answers[step - 1])

  const toggle = (i: number) => {
    const next = q.multi ? (picked.includes(i) ? picked.filter((x) => x !== i) : [...picked, i]) : [i]
    setPicked(next)
    answers[step - 1] = next
  }

  const next = () => {
    if (step < QUESTIONS.length) nav(`/onboarding/${step + 1}`)
    else {
      saveProfile(answers)
      nav('/profil-siap')
    }
  }

  return (
    <Screen bg="#fff" className="question" key={step}>
      <div className="question__progress" role="progressbar" aria-valuemin={1} aria-valuemax={4} aria-valuenow={step}>
        {QUESTIONS.map((_, i) => (
          <span key={i} className={i === step - 1 ? 'is-active' : ''} />
        ))}
      </div>
      <img className="question__icon" src={q.icon} alt="" style={{ height: q.iconH }} />
      <div className="question__body">
      <h2 className="question__title">{q.title}</h2>
      <p className="question__hint">{q.hint}</p>
      <div className="question__options" role={q.multi ? 'group' : 'radiogroup'}>
        {q.options.map((opt, i) => {
          const on = picked.includes(i)
          return (
            <button
              key={opt}
              className={`option ${on ? 'is-on' : ''} ${opt.length > 20 ? 'option--tall' : ''}`}
              role={q.multi ? 'checkbox' : 'radio'}
              aria-checked={on}
              onClick={() => toggle(i)}
            >
              <span className="option__box">
                {on && (
                  <svg width="14" height="14" viewBox="0 0 14 14" fill="none"><path d="M2.5 7.5l3 3 6-7" stroke="#fff" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" /></svg>
                )}
              </span>
              <span className="option__label">{opt}</span>
            </button>
          )
        })}
      </div>
      </div>
      <NextButton className="btn--w274 question__next" onClick={next} disabled={picked.length === 0} />
    </Screen>
  )
}

/* ---------------- Profil Anda Sudah Siap ---------------- */
export function ProfilSiap() {
  const nav = useNavigate()
  const items = [
    { icon: icSiaga, w: 29.06, h: 32.01, title: 'Siaga', desc: 'Skenario modus penipuan yang sering terjadi', to: '/siaga' },
    { icon: icBerdaya, w: 28.84, h: 28.68, title: 'Berdaya', desc: 'Pantau kemajuan perlindungan Anda', to: '/berdaya' },
    { icon: icKawal, w: 29.06, h: 32.01, title: 'Kawal', desc: 'Berbagai fitur untuk melindungi keamanan digital anda', to: '/kawal' },
  ]
  return (
    <Screen bg="var(--primary-500)" className="profil">
      <div className="profil__mascot">
        <img src={mascotProfil} alt="" />
      </div>
      <img className="profil__curve" src={profilCurve} alt="" />
      <img className="profil__sparkle" src={profilSparkle} alt="" />
      <h1 className="profil__title">Profil Anda Sudah Siap</h1>
      <h2 className="profil__subtitle">Hal yang kami siapkan</h2>
      <div className="profil__list">
        {items.map((it, idx) => (
          <button key={it.title} className="profil__item" style={{ height: idx === 2 ? 73 : 68 }} onClick={() => nav(it.to)}>
            <img src={it.icon} alt="" style={{ width: it.w, height: it.h }} />
            <span>
              <strong>{it.title}</strong>
              <small>{it.desc}</small>
            </span>
          </button>
        ))}
      </div>
      <button className="btn btn--w274 profil__cta" onClick={() => nav('/siaga')}>
        <span style={{ padding: '0 8px' }}>Masuk</span>
      </button>
    </Screen>
  )
}
