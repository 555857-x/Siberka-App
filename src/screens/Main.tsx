import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { BottomNav, Screen, SectionBar } from '../components'
import hdrKawal from '../assets/hdr-kawal.svg'
import hdrBerdaya from '../assets/hdr-berdaya.svg'
import shieldYellow from '../assets/shield-yellow.svg'
import shieldPlus from '../assets/shield-plus.svg'
import icLink from '../assets/ic-link.svg'
import chevPurple from '../assets/chevron-purple.svg'
import chevRed from '../assets/chevron-red.svg'
import chevYellow from '../assets/chevron-yellow.svg'
import tileApk from '../assets/tile-apk.svg'
import tileSos from '../assets/tile-sos.svg'
import tileBantuan from '../assets/tile-bantuan.svg'
import skorMascot from '../assets/skor-mascot.svg'
import tileKey from '../assets/tile-key.svg'
import tileApk2 from '../assets/tile-apk2.svg'
import tileLink from '../assets/tile-link.svg'
import tilePhone from '../assets/tile-phone.svg'
import calendar from '../assets/calendar.svg'
import dotActive from '../assets/dot-active.svg'
import dotInactive from '../assets/dot-inactive.svg'
import icTrend from '../assets/ic-trend.svg'
import tileGrad from '../assets/tile-grad.svg'
import icFire from '../assets/ic-fire.svg'
import avatar from '../assets/avatar.png'
import dot from '../assets/dot.svg'
import winUnion from '../assets/win-union.svg'
import siagaMascot from '../assets/siaga-mascot.svg'
import lampArm from '../assets/lamp-arm.svg'
import lampStem from '../assets/lamp-stem.svg'
import lampHead from '../assets/lamp-head.svg'
import cardCod from '../assets/card-cod.png'
import cardAi from '../assets/card-ai.png'
import cardBank from '../assets/card-bank.png'
import cardApk from '../assets/card-apk.png'
import './main.css'

/* ---------------- Kawal ---------------- */
export function Kawal() {
  const nav = useNavigate()
  const features = [
    {
      to: '/kawal/cek-link', title: 'Cek Link Mencurigakan', desc: 'Tempel Link yang Anda terima untuk diperiksa keamanannya',
      icon: (
        <span className="icon-tile">
          <img src={icLink} alt="" style={{ width: 22.6, height: 11.6 }} />
        </span>
      ),
      chev: chevPurple, border: 'var(--primary-500)',
    },
    { to: '/kawal/periksa-apk', title: 'Pemindaian APK', desc: 'Periksa file aplikasi atau undangan (.apk) sebelum dibuka', icon: <img className="feature-card__icon" src={tileApk} alt="" />, chev: chevPurple, border: 'var(--primary-500)' },
    { to: '/kawal/sos', title: 'Tombol SOS Darurat', desc: 'Hubungi bantuan segera jika Anda merasa menjadi korban penipuan', icon: <img className="feature-card__icon" src={tileSos} alt="" />, chev: chevRed, border: 'var(--red-200)' },
    { to: '/kawal/bantuan', title: 'Bantuan', desc: 'Chat dengan AI, sukarelawan terlatih, atau mitra resmi', icon: <img className="feature-card__icon" src={tileBantuan} alt="" />, chev: chevYellow, border: 'var(--yellow-100)' },
  ]
  return (
    <Screen bg="#fff">
      <SectionBar icon={hdrKawal} iconW={32} iconH={31} title="Kawal" subtitle="Alat Perlindungan" />
      <main className="kawal">
        <div className="kawal__banner">
          <span className="kawal__shield">
            <img src={shieldYellow} alt="" />
            <img className="kawal__shield-plus" src={shieldPlus} alt="" />
          </span>
          <span>
            <strong>Alat Perlindungan Anda</strong>
            <small>Gunakan alat ini kapan saja anda butuh bantuan.</small>
          </span>
        </div>
        <h2 className="h-section">Fitur</h2>
        <div className="kawal__list">
          {features.map((f) => (
            <button key={f.to} className="feature-card" style={{ borderColor: f.border }} onClick={() => nav(f.to)}>
              {f.icon}
              <span className="feature-card__text">
                <span className="feature-card__title">{f.title}</span>
                <span className="feature-card__desc">{f.desc}</span>
              </span>
              <img className="feature-card__chev" src={f.chev} alt="" />
            </button>
          ))}
        </div>
      </main>
      <BottomNav active="kawal" />
    </Screen>
  )
}

/* ---------------- Berdaya ---------------- */
const SKOR = [
  { icon: tileKey, title: 'Perlindungan Kata Sandi & OTP', value: 80 },
  { icon: tileApk2, title: 'Ketahanan APK Berbahaya', value: 80 },
  { icon: tileLink, title: 'Ketahanan Tautan Berbahaya', value: 70 },
  { icon: tilePhone, title: 'Ketahanan Telepon Penipu', value: 50 },
]

const DAYS = ['Sab', 'Min', 'Sen', 'Sel', 'Rab', 'Kam', 'Jum']
const DAY_X = [6.98, 48.48, 88.88, 132.87, 171.27, 210.66, 252.95]

export function Berdaya() {
  const [tab, setTab] = useState<'skor' | 'perkembangan'>('skor')
  return (
    <Screen bg="#fff">
      <SectionBar icon={hdrBerdaya} iconW={32} iconH={28.68} title="Berdaya" subtitle="Skor Ketangguhan" />
      <main className="berdaya">
        <div className="tabs" role="tablist">
          <button role="tab" aria-selected={tab === 'skor'} className={`tab ${tab === 'skor' ? 'tab--on-blue' : ''}`} onClick={() => setTab('skor')}>
            Skor Saya
          </button>
          <button role="tab" aria-selected={tab === 'perkembangan'} className={`tab ${tab === 'perkembangan' ? 'tab--on' : ''}`} onClick={() => setTab('perkembangan')}>
            Perkembangan
          </button>
        </div>

        {tab === 'skor' ? (
          <div className="fade-in" key="skor">
            <div className="skor">
              <div className="skor__mascot">
                <div className="skor__mascot-inner">
                  <img src={skorMascot} alt="" />
                </div>
              </div>
              <p className="skor__num">62</p>
              <p className="skor__pct">%</p>
              <p className="skor__label">Skor Ketangguhan</p>
            </div>
            <h2 className="h-section h-section--dark" style={{ marginTop: 16 }}>Rangkuman Saya</h2>
            <div className="skor-list">
              {SKOR.map((s) => (
                <div key={s.title} className="skor-item">
                  <img src={s.icon} alt="" />
                  <p className="skor-item__title">{s.title}</p>
                  <p className="skor-item__value">{s.value}</p>
                  <div className="skor-item__bar">
                    <span style={{ width: `${s.value}%` }} />
                  </div>
                </div>
              ))}
            </div>
          </div>
        ) : (
          <div className="fade-in" key="perkembangan">
            <div className="kalender">
              <p className="kalender__month">Agustus 2026</p>
              <img className="kalender__grid" src={calendar} alt="Kalender aktivitas Agustus 2026" />
              <div className="kalender__days">
                {DAYS.map((d, i) => (
                  <span key={d} style={{ left: DAY_X[i] }}>{d}</span>
                ))}
              </div>
              <div className="kalender__legend">
                <img src={dotActive} alt="" /> <span>Aktif Harian</span>
                <img src={dotInactive} alt="" style={{ marginLeft: 69 }} /> <span>Tidak Aktif</span>
              </div>
            </div>
            <h2 className="h-section h-section--dark" style={{ marginTop: 16 }}>Pencapaian Bulan Ini</h2>
            <div className="capai-list">
              <div className="capai">
                <span className="icon-tile"><img src={icTrend} alt="" style={{ width: 20.6, height: 11.9 }} /></span>
                <span><strong>Skor naik 7 poin</strong><small>Dari 55 ke 62 bulan ini</small></span>
              </div>
              <div className="capai">
                <img src={tileGrad} alt="" style={{ width: 47.115, height: 47.115 }} />
                <span><strong>2 simulasi diselesaikan</strong><small>2 skenario penipuan</small></span>
              </div>
              <div className="capai">
                <span className="icon-tile"><img src={icFire} alt="" style={{ width: 18.4, height: 18.6 }} /></span>
                <span><strong>Streak 3 Hari berturut-turut</strong><small>Terus semangat belajar!</small></span>
              </div>
            </div>
          </div>
        )}
      </main>
      <BottomNav active="berdaya" />
    </Screen>
  )
}

/* ---------------- Siaga (beranda) ---------------- */
const SKENARIO = [
  { img: cardCod, title: 'Paket COD Misterius', desc: 'Kurir datang membawa paket yang tidak Anda ingat pernah pesan.', to: '/simulasi/cod' },
  { img: cardAi, title: 'Telepon Suara AI', desc: 'Suara yang terdengar seperti keluarga meminta bantuan mendesak.', to: '/simulasi/ai' },
  { img: cardBank, title: 'Telepon Petugas Bank Palsu', desc: 'Minta Kode OTP sebagai “kode pembatalan”', to: '/simulasi/bank' },
  { img: cardApk, title: 'APK Undangan Pernikahan', desc: 'Suara yang terdengar seperti keluarga meminta bantuan mendesak.', to: '/simulasi/apk' },
]

export function Siaga() {
  const nav = useNavigate()
  return (
    <Screen bg="#fff">
      <header className="appbar siaga__bar">
        <span className="siaga__name">Budiono Subakti</span>
        <span className="siaga__avatar">
          <img src={avatar} alt="Foto profil" />
          <img className="siaga__dot" src={dot} alt="" />
        </span>
      </header>
      <main className="siaga">
        <div className="hero">
          <div className="hero__bg" />
          <div className="hero__win" style={{ left: 188.5, top: -9 }} />
          <div className="hero__win" style={{ left: 278.5, top: -10 }} />
          <img className="hero__union" src={winUnion} alt="" style={{ left: 185.5, top: -11 }} />
          <img className="hero__union" src={winUnion} alt="" style={{ left: 275.5, top: -12 }} />
          <img className="hero__mascot" src={siagaMascot} alt="" />
          <img className="hero__lamp-arm" src={lampArm} alt="" />
          <div className="hero__desk" />
          <div className="hero__leg hero__leg--r" />
          <div className="hero__leg hero__leg--l" />
          <div className="hero__top" />
          <img className="hero__lamp-stem" src={lampStem} alt="" />
          <div className="hero__lamp-base" />
          <div className="hero__lamp-head"><img src={lampHead} alt="" /></div>
          <p className="hero__title">Belajar Apa Hari Ini?</p>
        </div>
        <h2 className="siaga__h">Pilih Skenario Latihan</h2>
        <div className="skenario-grid">
          {SKENARIO.map((s) => (
            <article key={s.to} className="skenario-card">
              <img className="skenario-card__img" src={s.img} alt="" />
              <div className="skenario-card__body">
                <h3>{s.title}</h3>
                <p>{s.desc}</p>
                <button className="skenario-card__btn" onClick={() => nav(s.to)}>Mulai</button>
              </div>
            </article>
          ))}
        </div>
      </main>
      <BottomNav active="siaga" />
    </Screen>
  )
}
