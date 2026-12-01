import { useEffect, useRef, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { BackBar, Screen } from '../components'
import arrowUpPurple from '../assets/arrow-up-purple.svg'
import info from '../assets/info.svg'
import linkGray from '../assets/link-gray.svg'
import warnTri from '../assets/warn-tri.svg'
import appNotif from '../assets/app-notif.svg'
import appNotifLight from '../assets/app-notif-light.svg'
import icAi from '../assets/ic-ai.svg'
import icDonate from '../assets/ic-donate.svg'
import icVerified from '../assets/ic-verified.svg'
import icSend from '../assets/ic-send.svg'
import sosPhone from '../assets/sos-phone.svg'
import icChatWarn from '../assets/ic-chat-warn.svg'
import icPhoneWhite from '../assets/ic-phone-white.svg'
import icPolice from '../assets/ic-police.svg'
import icChat from '../assets/ic-chat.svg'
import './fitur.css'

/* ---------- Analisis sederhana (simulasi, berjalan di perangkat) ---------- */
type Verdict = { level: 'aman' | 'waspada' | 'bahaya'; reasons: string[] }

export function analyzeLink(raw: string): Verdict {
  const url = raw.trim().toLowerCase()
  const reasons: string[] = []
  if (/\.(xyz|tk|ml|ga|cf|gq|top|click|icu)(\/|$|\?|:)/.test(url)) reasons.push('Nama domain aneh (.xyz, .tk, .ml, dll)')
  if (/(login|verify|verifikasi|update|konfirmasi|hadiah|undian|klaim)/.test(url)) reasons.push('Mengandung kata pancingan seperti "login", "verify", atau "update"')
  if (/(bit\.ly|tinyurl|s\.id|cutt\.ly|shorturl|t\.ly|rb\.gy)/.test(url)) reasons.push('Link diperpendek, tujuan aslinya tersembunyi')
  if (/^http:\/\//.test(url)) reasons.push('Tidak memakai HTTPS (koneksi tidak terenkripsi)')
  if (/(bank|bca|bni|bri|mandiri|bsi)[-.]/.test(url) && !/(bca\.co\.id|bni\.co\.id|bri\.co\.id|bankmandiri\.co\.id|bankbsi\.co\.id)/.test(url))
    reasons.push('Meniru nama bank, tapi bukan domain resmi bank')
  if (/\d{1,3}(\.\d{1,3}){3}/.test(url)) reasons.push('Memakai alamat IP, bukan nama domain')
  if (/\.\//.test(url) || /\.\./.test(url)) reasons.push('Format alamat tidak wajar')
  const level = reasons.length >= 2 ? 'bahaya' : reasons.length === 1 ? 'waspada' : 'aman'
  return { level, reasons }
}

export function analyzeApk(raw: string): Verdict {
  const name = raw.trim().toLowerCase()
  const reasons: string[] = []
  if (/\.apk$/.test(name) || /apk/.test(name)) reasons.push('Berupa file .apk yang dipasang di luar Play Store')
  if (/(undangan|nikah|pernikahan|wedding)/.test(name)) reasons.push('Undangan asli tidak pernah dikirim dalam bentuk file .apk')
  if (/(hadiah|undian|bonus|promo|gratis)/.test(name)) reasons.push('Menjanjikan hadiah, modus umum penipuan')
  if (/(bni|bri|bca|mandiri|bank|kurir|paket|resi|tagihan|pajak)/.test(name)) reasons.push('Mengatasnamakan bank, kurir, atau instansi')
  if (name === 'whatsapp') reasons.push('Pastikan WhatsApp hanya dipasang dari Play Store resmi')
  const level = reasons.length >= 2 ? 'bahaya' : reasons.length === 1 ? 'waspada' : 'aman'
  return { level, reasons }
}

function VerdictCard({ v, kind }: { v: Verdict; kind: 'link' | 'apk' }) {
  const text = {
    aman: { title: 'Tidak ditemukan tanda bahaya', sub: kind === 'link' ? 'Tetap hati-hati dan jangan isi data pribadi jika ragu.' : 'Tetap pasang aplikasi hanya dari Play Store resmi.' },
    waspada: { title: 'Waspada!', sub: kind === 'link' ? 'Ada tanda mencurigakan. Jangan buka link ini dulu.' : 'Ada tanda mencurigakan. Jangan pasang dulu.' },
    bahaya: { title: kind === 'link' ? 'Link Berbahaya!' : 'Aplikasi Berbahaya!', sub: kind === 'link' ? 'Jangan buka dan jangan isi data apa pun.' : 'Jangan unduh atau pasang file ini.' },
  }[v.level]
  return (
    <div className={`verdict verdict--${v.level} fade-in`} role="status">
      <strong>{text.title}</strong>
      <p>{text.sub}</p>
      {v.reasons.length > 0 && (
        <ul>
          {v.reasons.map((r) => (
            <li key={r}>{r}</li>
          ))}
        </ul>
      )}
    </div>
  )
}

/* ---------------- Cek Link ---------------- */
export function CekLink() {
  const [value, setValue] = useState('')
  const [result, setResult] = useState<Verdict | null>(null)
  return (
    <Screen bg="var(--cyan-bg)">
      <BackBar title="Cek Link Mencurigakan" to="/kawal" />
      <main className="fitur">
        <div className="info-box">
          <img src={info} alt="" />
          <p>Tempel link yang Anda terima dari SMS, WhatsApp, atau email untuk diperiksa keamanannya.</p>
        </div>
        <label className="fitur__label" htmlFor="link">Tempel link disini :</label>
        <div className="fitur__inner">
          <div className="input">
            <img src={linkGray} alt="" />
            <input
              id="link"
              value={value}
              inputMode="url"
              placeholder="Contoh: http://bank-verifikasi./login"
              onChange={(e) => {
                setValue(e.target.value)
                setResult(null)
              }}
              onKeyDown={(e) => e.key === 'Enter' && value.trim() && setResult(analyzeLink(value))}
            />
          </div>
          <button className="btn btn--violet btn--block" style={{ marginTop: 16 }} disabled={!value.trim()} onClick={() => setResult(analyzeLink(value))}>
            Periksa Link Ini
          </button>
          {result && <VerdictCard v={result} kind="link" />}
          <div className="tanda">
            <p className="tanda__title">Tanda-tanda Link Berbahaya:</p>
            {['Nama domain aneh (.xyz, .tk, .ml)', 'Mengandung kata “login”. “verify”. “update”', 'Link diperpendek (bit.ly.tinyurl)', 'Dikirim tanpa diminta melalui SMS/WA'].map((t) => (
              <p key={t} className="tanda__item">
                <img src={warnTri} alt="" />
                {t}
              </p>
            ))}
          </div>
        </div>
      </main>
    </Screen>
  )
}

/* ---------------- Periksa APK ---------------- */
export function PeriksaApk() {
  const [value, setValue] = useState('')
  const [result, setResult] = useState<Verdict | null>(null)
  const pick = (v: string) => {
    setValue(v)
    setResult(null)
  }
  return (
    <Screen bg="var(--cyan-bg)">
      <BackBar title="Periksa Aplikasi (APK)" to="/kawal" />
      <main className="fitur fitur--apk">
        <div className="apk-head">
          <span className="icon-tile">
            <img src={appNotif} alt="" style={{ width: 24, height: 24 }} />
          </span>
          <span>
            <strong>Periksa Sebelum Install</strong>
            <small>Cek keamanan aplikasi dari WhatsApp atau sumber tidak resmi</small>
          </span>
        </div>
        <div className="apk-card">
          <label htmlFor="apk">Ketik nama file atau aplikasi:</label>
          <p>Contoh: “UndanganNikah.apk” atau nama yang Anda terima via WhatsApp</p>
          <div className="input" style={{ marginTop: 18 }}>
            <img src={appNotifLight} alt="" />
            <input
              id="apk"
              value={value}
              placeholder="Nama file atau aplikasi..."
              onChange={(e) => pick(e.target.value)}
              onKeyDown={(e) => e.key === 'Enter' && value.trim() && setResult(analyzeApk(value))}
            />
          </div>
          <p className="apk-card__try">Coba&nbsp; contoh:</p>
          <div className="apk-card__chips">
            <button className="chip" onClick={() => pick('UndanganNikah.apk')}>UndanganNikah.apk</button>
            <span />
            <button className="chip" onClick={() => pick('HadiahBNI.apk')}>HadiahBNI.apk</button>
            <button className="chip" onClick={() => pick('WhatsApp')}>WhatsApp</button>
          </div>
        </div>
        {result && <VerdictCard v={result} kind="apk" />}
        <button className="btn btn--violet btn--block" disabled={!value.trim()} onClick={() => setResult(analyzeApk(value))}>
          Periksa Keamanan Aplikasi
        </button>
      </main>
    </Screen>
  )
}

/* ---------------- Bantuan (Asisten AI) ---------------- */
type Msg = { from: 'ai' | 'me'; text: string; time: string }

const now = () => new Date().toLocaleTimeString('id-ID', { hour: '2-digit', minute: '2-digit' }).replace('.', ':')

function aiReply(text: string): string {
  const t = text.toLowerCase()
  if (/(otp|kode)/.test(t)) return 'Jangan pernah membagikan kode OTP kepada siapa pun, termasuk yang mengaku petugas bank. Jika sudah terlanjur, segera hubungi call center resmi bank dan minta blokir rekening.'
  if (/(apk|undangan|file)/.test(t)) return 'Jangan buka file .apk dari nomor tidak dikenal. Jika sudah terpasang, matikan data internet, hapus aplikasinya, lalu ganti PIN dan password mobile banking Anda.'
  if (/(transfer|saldo|rekening|atm|uang)/.test(t)) return 'Segera hubungi bank Anda di nomor resmi yang tertera di kartu ATM untuk memblokir transaksi. Simpan bukti transfer dan laporkan ke patrolisiber.id. Butuh bantuan sukarelawan kami?'
  if (/(telepon|suara|anak|cucu)/.test(t)) return 'Tutup telepon itu, lalu hubungi kembali keluarga Anda melalui nomor yang sudah Anda simpan. Suara bisa ditiru dengan AI.'
  if (/(link|tautan|sms|wa|whatsapp)/.test(t)) return 'Jangan klik link yang mencurigakan. Anda bisa memeriksanya di fitur Cek Link Mencurigakan pada menu Kawal.'
  if (/(ya|iya|butuh|mau|tolong)/.test(t)) return 'Baik, saya hubungkan Anda dengan sukarelawan kami. Mohon tunggu sebentar, respons biasanya dalam 5 menit.'
  return 'Terima kasih sudah cerita. Bisa jelaskan lebih detail apa yang terjadi? Misalnya, apakah ada telepon, pesan, link, atau transfer yang mencurigakan?'
}

export function Bantuan() {
  const nav = useNavigate()
  const [msgs, setMsgs] = useState<Msg[]>([
    { from: 'ai', text: 'Halo! Saya Asisten Siberka. Saya siap membantu Anda. Ceritakan apa yang terjadi?', time: '06:05' },
    { from: 'me', text: 'Halo, Jadi pada Rekening ATM Saya terjadi penarikan saldo tanpa saya ketahui hari ini, Kira-kira bagaimana solusi untuk permasalahannya ya?', time: '06:05' },
    { from: 'ai', text: 'Terima kasih sudah cerita. Saya mengerti situasi Anda. Langkah pertama yang perlu dilakukan adalah segera hubungi bank Anda di nomor resmi yang tertera di kartu ATM. Apakah Anda butuh bantuan lebih lanjut dari sukarelawan kami?', time: '06:05' },
  ])
  const [draft, setDraft] = useState('')
  const [typing, setTyping] = useState(false)
  const endRef = useRef<HTMLDivElement>(null)

  useEffect(() => {
    endRef.current?.scrollIntoView({ behavior: 'smooth', block: 'end' })
  }, [msgs, typing])

  const send = () => {
    const text = draft.trim()
    if (!text) return
    setMsgs((m) => [...m, { from: 'me', text, time: now() }])
    setDraft('')
    setTyping(true)
    setTimeout(() => {
      setTyping(false)
      setMsgs((m) => [...m, { from: 'ai', text: aiReply(text), time: now() }])
    }, 900)
  }

  return (
    <Screen bg="var(--cyan-bg)" className="chat">
      <header className="chat__head">
        <div className="chat__bar">
          <button className="appbar__back" aria-label="Kembali" onClick={() => nav('/kawal')}>
            <img src={arrowUpPurple} alt="" />
          </button>
          <span>Asisten AI</span>
        </div>
        <ol className="stepper">
          <li className="is-on"><span className="stepper__dot"><img src={icAi} alt="" /></span>Asisten AI</li>
          <li className="stepper__line" aria-hidden />
          <li><span className="stepper__dot"><img src={icDonate} alt="" /></span>Sukarelawan</li>
          <li className="stepper__line" aria-hidden />
          <li><span className="stepper__dot"><img src={icVerified} alt="" /></span>Mitra Resmi</li>
        </ol>
      </header>
      <div className="chat__body">
        {msgs.map((m, i) => (
          <div key={i} className={`bubble bubble--${m.from} fade-in`}>
            <p>{m.text}</p>
            <time>{m.time}</time>
          </div>
        ))}
        {typing && (
          <div className="bubble bubble--ai bubble--typing" aria-label="Asisten sedang mengetik">
            <span /><span /><span />
          </div>
        )}
        <div ref={endRef} />
      </div>
      <form
        className="chat__input"
        onSubmit={(e) => {
          e.preventDefault()
          send()
        }}
      >
        <div className="input">
          <input value={draft} onChange={(e) => setDraft(e.target.value)} placeholder="Ketik pesan Anda..." aria-label="Pesan" />
        </div>
        <button className="chat__send" type="submit" aria-label="Kirim">
          <img src={icSend} alt="" />
        </button>
      </form>
    </Screen>
  )
}

/* ---------------- SOS ---------------- */
export function Sos() {
  const nav = useNavigate()
  return (
    <Screen bg="#fff0f1">
      <BackBar title="SOS Darurat" to="/kawal" red />
      <main className="sos">
        <div className="sos__hero">
          <a href="tel:110" className="sos__pulse" aria-label="Telepon darurat">
            <img src={sosPhone} alt="" />
          </a>
          <h1>Bantuan Darurat</h1>
          <p>Kami siap membantu Bapak/Ibu sekarang. Anda tidak sendirian.</p>
        </div>
        <div className="sos__warn">
          <span className="sos__warn-ic"><img src={icChatWarn} alt="" /></span>
          <span>
            <strong>Sudah terlanjur transfer?</strong>
            <small>Segera hubungi bank Anda dan minta blokir transaksi sekarang.</small>
          </span>
        </div>
        <div className="sos__actions">
          <a className="sos-btn" href="tel:08001234567">
            <img src={icPhoneWhite} alt="" style={{ width: 29, height: 33.14 }} />
            <span><strong>Hubungi Relawan Sekarang</strong><small>Respons dalam 5 menit</small></span>
          </a>
          <a className="sos-btn" href="tel:110">
            <img src={icPolice} alt="" style={{ width: 29, height: 33.14 }} />
            <span><strong>Hubungi Polisi (110)</strong><small>Laporan Penipuan Siber</small></span>
          </a>
          <button className="sos-btn sos-btn--dark" onClick={() => nav('/kawal/bantuan')}>
            <img src={icChat} alt="" style={{ width: 25.6, height: 23.6 }} />
            <span><strong>Chat&nbsp; dengan sukarelawan terlatih dan mitra resmi</strong></span>
          </button>
        </div>
      </main>
    </Screen>
  )
}
