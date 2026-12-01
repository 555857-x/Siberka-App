import { useEffect, useState } from 'react'
import { saveResult } from '../../store'
import { BackBar } from '../../components'
import { CallScreen, Popup, ResultPage, Sheet, Toast, type ResultData } from './SimUI'
import { IcAndroid, IcBell, IcCash, IcPhone, IcUser } from './icons'
import { Courier, Grandma } from './characters'
import icSend from '../../assets/ic-send.svg'

/* =====================================================================
   Skenario A - Telepon Bank Palsu
   ===================================================================== */
const BANK_GAGAL: ResultData = {
  title: 'Jangan Khawatir - Ini Latihan',
  subtitle: 'Dalam situasi nyata, memberikan kode OTP bisa membuat rekening Anda dikuras. Mari belajar bersama!',
  listTitle: 'Yang sebenarnya terjadi:',
  list: ['Penelepon berpura-pura menjadi petugas bank', 'Kode OTP bank Anda diberikan ke penipu', 'Rekening Bank Anda bisa dikuras', 'Data pribadi Anda dicuri'],
  tipsTitle: 'Cara mengenali penipuan ini:',
  tips: ['Bank tidak pernah meminta OTP, PIN, atau password lewat telepon', 'Nomor tidak dikenal = waspada tinggi', 'Tutup telepon, lalu hubungi nomor resmi di kartu ATM', 'Tanya anggota keluarga Anda jika ragu'],
}
const BANK_BERHASIL: ResultData = {
  title: 'Hebat! Anda Berhasil!',
  subtitle: 'Anda membuat keputusan yang tepat dan melindungi diri dari penipuan',
  listTitle: 'Apa yang Anda lakukan dengan benar:',
  list: ['Tidak memberikan kode OTP kepada penelepon', 'Mengenali bahwa bank tidak pernah meminta OTP lewat telepon', 'Melindungi rekening dari pembobolan'],
  tipsTitle: 'Tips untuk diingat:',
  tips: ['Kode OTP hanya untuk Anda sendiri, jangan dibagikan', 'Hubungi bank hanya lewat nomor resmi di kartu ATM', 'Tanya anggota keluarga Anda jika ragu'],
}

type BankStep = 'incoming' | 'calling' | 'otp' | 'transfer' | 'tolak' | 'gagal' | 'berhasil'

export function SimBank() {
  const [step, setStep] = useState<BankStep>('incoming')
  const [sec, setSec] = useState(0)

  useEffect(() => {
    if (step !== 'calling' && step !== 'otp') return
    const t = setInterval(() => setSec((s) => s + 1), 1000)
    return () => clearInterval(t)
  }, [step])

  useEffect(() => {
    if (step === 'calling' && sec >= 6) setStep('otp')
  }, [step, sec])

  const timer = `00:${String(sec + 7).padStart(2, '0')}`
  const header = 'Skenario A - Telepon Bank Palsu'
  const restart = () => { setSec(0); setStep('incoming') }

  if (step === 'gagal') return <ResultPage ok={false} header={header} data={BANK_GAGAL} onRetry={restart} />
  if (step === 'berhasil') return <ResultPage ok header={header} data={BANK_BERHASIL} />

  if (step === 'calling' || step === 'otp') {
    return (
      <CallScreen
        name="021-500-BANK"
        mode="active"
        status={timer}
        caption={step === 'calling'
          ? '“Selamat siang, Bapak/Ibu. Ada transaksi mencurigakan di rekening Anda. Kami akan mengirim kode pembatalan via SMS.”'
          : '“Kodenya sudah masuk ya? Tolong sebutkan 6 angkanya supaya transaksi bisa kami batalkan.”'}
        onEnd={() => { saveResult('bank', 'berhasil'); setStep('tolak') }}
      >
        {step === 'otp' && (
          <>
            <Toast icon={<IcBell />} text="Kode OTP Anda yaitu 112356" />
            <div className="otp-choice fade-in">
              <button className="btn btn--block" onClick={() => { saveResult('bank', 'gagal'); setStep('transfer') }}>Sebutkan kode OTP</button>
              <button className="btn btn--block otp-choice__ghost" onClick={() => { saveResult('bank', 'berhasil'); setStep('tolak') }}>Tutup telepon</button>
            </div>
          </>
        )}
      </CallScreen>
    )
  }

  return (
    <CallScreen
      name="021-500-BANK"
      mode="incoming"
      claim="Mengaku: Petugas Bank Mandiri"
      dim={step !== 'incoming'}
      onAccept={() => setStep('calling')}
      onReject={() => { saveResult('bank', 'berhasil'); setStep('tolak') }}
    >
      {step === 'transfer' && (
        <>
          <Toast icon={<IcCash />} tone="red" text="Rp4.750.000 berhasil ditransfer" />
          <Sheet
            ok={false}
            title="Hati-Hati! Ini Penipuan"
            body="Kode OTP adalah kunci rekening Anda. Penipu akan langsung menguras rekening setelah mendapat kode tersebut"
            tip="Ingat: Bank tidak pernah meminta OTP, PIN, atau password melalui telepon."
            action="Pelajari Lebih Lanjut"
            onAction={() => setStep('gagal')}
          />
        </>
      )}
      {step === 'tolak' && (
        <Sheet
          ok
          title="Keputusan Tepat!"
          body="Bank TIDAK PERNAH meminta kode OTP melalui telepon. Anda berhasil mengenali penipuan ini!"
          tip="Ingat: Bank tidak pernah meminta OTP, PIN, atau password melalui telepon."
          action="Lanjut"
          onAction={() => setStep('berhasil')}
        />
      )}
    </CallScreen>
  )
}

/* =====================================================================
   Skenario B - Telepon Suara AI
   ===================================================================== */
const AI_GAGAL: ResultData = {
  title: 'Jangan Khawatir - Ini Latihan',
  subtitle: 'Dalam situasi nyata, mempercayai suara tanpa memastikan identitas penelepon dapat membuat Anda tertipu.',
  listTitle: 'Yang sebenarnya terjadi:',
  list: ['Suara penelepon ditiru menggunakan AI', 'Penipu berpura-pura menjadi keluarga', 'Penipu membuat situasi terasa mendesak', 'Anda diminta segera mengirim uang'],
  tipsTitle: 'Cara mengenali penipuan ini:',
  tips: ['Jangan langsung percaya karena suara mirip', 'Waspadai permintaan yang mendesak', 'Tanyakan hal pribadi yang hanya keluarga Anda ketahui', 'Tutup telepon lalu hubungi nomor asli orang tersebut'],
}
const AI_BERHASIL: ResultData = {
  title: 'Hebat! Anda Berhasil!',
  subtitle: 'Anda membuat keputusan yang tepat dan melindungi diri dari penipuan',
  listTitle: 'Apa yang Anda lakukan dengan benar:',
  list: ['Tidak langsung percaya meskipun suaranya terdengar familiar', 'Tidak terburu-buru mengikuti permintaan penelepon', 'Memilih memastikan identitas penelepon terlebih dahulu'],
  tipsTitle: 'Cara mengenali penipuan ini:',
  tips: ['Suara orang terdekat bisa ditiru AI', 'Waspadai telepon yang mendesak', 'Tutup telepon dan hubungi kembali melalui nomor yang Anda kenal', 'Gunakan pertanyaan pribadi untuk memastikan identitas'],
}

type AiStep = 'incoming' | 'dialog' | 'calling' | 'home' | 'mbanking' | 'kontak' | 'anak' | 'menantu' | 'call-anak' | 'call-menantu' | 'ok' | 'gagal' | 'berhasil'

const CONTACTS = {
  anak: { name: 'Anak', initial: 'A', phone: '+62-875-540-674' },
  menantu: { name: 'Menantu', initial: 'M', phone: '+62-814-640-002' },
}

export function SimAi() {
  const [step, setStep] = useState<AiStep>('incoming')
  const [sec, setSec] = useState(0)
  const header = 'Skenario B - Telepon Suara AI'

  useEffect(() => {
    if (step !== 'calling') return
    setSec(0)
    const t = setInterval(() => setSec((s) => s + 1), 1000)
    return () => clearInterval(t)
  }, [step])

  useEffect(() => {
    if (step !== 'call-menantu') return
    const t = setTimeout(() => { saveResult('ai', 'berhasil'); setStep('ok') }, 2200)
    return () => clearTimeout(t)
  }, [step])

  if (step === 'gagal') return <ResultPage ok={false} header={header} data={AI_GAGAL} onRetry={() => setStep('incoming')} />
  if (step === 'berhasil') return <ResultPage ok header={header} data={AI_BERHASIL} />

  if (step === 'incoming' || step === 'dialog') {
    return (
      <CallScreen name="081-500-872" mode="incoming" claim="Mengaku: Anak atau Cucu Anda" dim={step === 'dialog'} onAccept={() => setStep('calling')} onReject={() => setStep('dialog')}>
        {step === 'dialog' && <Popup text="Bagaimana jika itu ternyata telepon penting dari seseorang yang kamu kenal?" action="Kembali" onAction={() => setStep('incoming')} />}
      </CallScreen>
    )
  }

  if (step === 'calling') {
    return (
      <CallScreen
        name="081-500-872"
        mode="active"
        status={`00:${String(sec + 13).padStart(2, '0')}`}
        caption="“Bu, ini aku... HP-ku rusak, ini nomor teman. Aku kecelakaan, tolong transfer Rp5.000.000 sekarang ya, darurat!”"
        onEnd={() => setStep('home')}
      />
    )
  }

  if (step === 'home' || step === 'mbanking') {
    return (
      <div className="lock fade-in">
        <div className={`lock__inner ${step === 'mbanking' ? 'is-dim' : ''}`}>
          <p className="lock__time">18:21</p>
          <p className="lock__date">Selasa, 11 Agustus 2026</p>
          {step === 'home' && <p className="lock__hint fade-in">Telepon terputus. Apa yang akan Anda lakukan?</p>}
          <div className="lock__clouds" />
          <div className="lock__apps">
            <button className="lock__app" onClick={() => { saveResult('ai', 'gagal'); setStep('mbanking') }} disabled={step !== 'home'}>
              <span className="lock__icon lock__icon--bank">
                <svg width="20" height="20" viewBox="0 0 24 24" fill="none" aria-hidden><path d="M12 3l9 5H3l9-5zM5 10h2v7H5zM11 10h2v7h-2zM17 10h2v7h-2zM3 19h18v2H3z" fill="#fff" /></svg>
                <small>M-Banking</small>
              </span>
              Bank
            </button>
            <button className="lock__app" onClick={() => setStep('kontak')} disabled={step !== 'home'}>
              <span className="lock__icon lock__icon--contact"><IcUser size={26} color="#fff" /></span>
              Kontak
            </button>
          </div>
        </div>
        {step === 'mbanking' && (
          <Sheet
            ok={false}
            title="Hati-Hati! Suara bisa ditiru AI"
            body="Suara yang terdengar seperti keluarga belum tentu asli. Penipu dapat meniru suara menggunakan AI untuk mengelabui anda."
            tip="Ingat: Jangan langsung percaya dan selalu pastikan ke nomor yang anda kenal."
            action="Pelajari Lebih Lanjut"
            onAction={() => setStep('gagal')}
          />
        )}
      </div>
    )
  }

  if (step === 'kontak') {
    return (
      <div className="contacts fade-in">
        <BackBarDark title="Kontak" onBack={() => setStep('home')} />
        {(['anak', 'menantu'] as const).map((k) => (
          <button key={k} className="contacts__row" onClick={() => setStep(k)}>
            <span className="contacts__avatar">{CONTACTS[k].initial}</span>
            {CONTACTS[k].name}
          </button>
        ))}
      </div>
    )
  }

  if (step === 'anak' || step === 'menantu') {
    const c = CONTACTS[step]
    return (
      <div className="contact-detail fade-in">
        <BackBarDark title="" onBack={() => setStep('kontak')} />
        <span className="contact-detail__avatar">{c.initial}</span>
        <p className="contact-detail__name">{c.name}</p>
        <div className="contact-detail__phone">
          <IcPhone size={12} color="#c8c0c1" /> {c.phone}
        </div>
        <button className="contact-detail__call" onClick={() => setStep(step === 'anak' ? 'call-anak' : 'call-menantu')}>
          <span><IcPhone size={26} /></span>
          Panggilan
        </button>
      </div>
    )
  }

  if (step === 'call-anak') {
    return <CallScreen name="Anak" initial="A" mode="active" status="Tidak dijawab" onEnd={() => setStep('kontak')} />
  }

  return (
    <CallScreen name="Menantu" initial="M" mode="active" status="00:01" dim={step === 'ok'} caption={step === 'call-menantu' ? 'Memastikan kabar anak Anda ke Menantu...' : undefined}>
      {step === 'ok' && (
        <Sheet
          ok
          title="Keputusan Tepat!"
          body="Anda tidak langsung mempercayai suara penelepon dan memilih memastikan identitasnya terlebih dahulu."
          tip="Ingat: Suara dapat ditiru menggunakan AI. Selalu pastikan identitas penelepon"
          action="Lanjut"
          onAction={() => setStep('berhasil')}
        />
      )}
    </CallScreen>
  )
}

function BackBarDark({ title, onBack }: { title: string; onBack: () => void }) {
  return (
    <div className="darkbar">
      <button onClick={onBack} aria-label="Kembali">
        <svg width="22" height="22" viewBox="0 0 24 24" fill="none" aria-hidden><path d="M20 12H5m0 0l6-6m-6 6l6 6" stroke="#fff" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" /></svg>
      </button>
      {title && <h1>{title}</h1>}
    </div>
  )
}

/* =====================================================================
   Skenario C - APK Undangan Pernikahan
   ===================================================================== */
const APK_GAGAL: ResultData = {
  title: 'Jangan Khawatir - Ini Latihan',
  subtitle: 'Dalam situasi nyata, mengunduh file ini bisa berbahaya. Mari belajar bersama!',
  listTitle: 'Yang sebenarnya terjadi:',
  list: ['Aplikasi meminta izin membaca SMS Anda', 'Kode OTP bank Anda dikirim ke penipu', 'Rekening Bank Anda bisa dikuras', 'Data pribadi Anda dicuri'],
  tipsTitle: 'Cara mengenali penipuan ini:',
  tips: ['Undangan asli tidak pernah berupa file.apk', 'Nomor tidak dikenal = waspada tinggi', 'Jangan pernah mengunduh file dari orang asing', 'Tanya anggota keluarga Anda jika ragu'],
}
const APK_BERHASIL: ResultData = {
  title: 'Hebat! Anda Berhasil!',
  subtitle: 'Anda membuat keputusan yang tepat dan melindungi diri dari penipuan',
  listTitle: 'Apa yang Anda lakukan dengan benar:',
  list: ['Tidak mengunduh file APK dari nomor tidak dikenal', 'Mengenali bahwa undangan asli tidak dikirim sebagai file APK', 'Melindungi perangkat dari aplikasi berbahaya'],
  tipsTitle: 'Tips untuk diingat:',
  tips: ['Undangan pernikahan asli tidak pernah berupa file.apk', 'File APK dari orang asing bisa mencuri data dan uang Anda', 'Tanya anggota keluarga Anda jika ragu'],
}

export function SimApk() {
  const [step, setStep] = useState<'chat' | 'unduh' | 'abaikan' | 'gagal' | 'berhasil'>('chat')
  const header = 'Skenario C - APK Undangan Pernikahan'

  if (step === 'gagal') return <ResultPage ok={false} header={header} data={APK_GAGAL} onRetry={() => setStep('chat')} />
  if (step === 'berhasil') return <ResultPage ok header={header} data={APK_BERHASIL} />

  const dim = step !== 'chat'
  return (
    <div className="wa fade-in">
      <div className={`wa__inner ${dim ? 'is-dim' : ''}`}>
        <header className="wa__bar">
          <button aria-label="Keluar dari chat" onClick={() => { saveResult('apk', 'berhasil'); setStep('abaikan') }} disabled={dim}>
            <svg width="22" height="22" viewBox="0 0 24 24" fill="none" aria-hidden><path d="M20 12H5m0 0l6-6m-6 6l6 6" stroke="#fff" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" /></svg>
          </button>
          <span className="wa__avatar"><IcUser size={16} color="#fff" /></span>
          <span>
            <strong>0812-XXXX-XXXX</strong>
            <small>Nomor tidak dikenal</small>
          </span>
        </header>
        <div className="wa__body">
          <span className="wa__day">Hari Ini, 19:56</span>
          <div className="wa__msg">
            <p>Assalamualaikum Ibu/Bapak Kami mengundang Bapak/Ibu ke acara pernikahan putri kami. Silahkan unduh undangan di bawah ini</p>
            <time>19:56</time>
          </div>
          <button className="wa__msg wa__file" onClick={() => { saveResult('apk', 'gagal'); setStep('unduh') }} disabled={dim} aria-label="Unduh Undangan_Pernikahan.APK">
            <span className="wa__file-ic"><IcAndroid /></span>
            <span>
              <strong>Undangan_Pernikahan.APK</strong>
              <small>2.4 MB - File Aplikasi</small>
            </span>
            <time>19:57</time>
          </button>
          <div className="wa__msg">
            <p>Mohon segera diunduh dan dibuka ya Pak/Bu Terima Kasih</p>
            <time>19:57</time>
          </div>
          {!dim && <p className="wa__hint">Ketuk file untuk mengunduh, atau tekan kembali untuk mengabaikan pesan ini.</p>}
        </div>
        <div className="wa__input">
          <div className="input"><input placeholder="Ketik pesan Anda..." aria-label="Pesan" disabled={dim} /></div>
          <span className="wa__send"><img src={icSend} alt="" /></span>
        </div>
      </div>
      {step === 'unduh' && (
        <Sheet
          ok={false}
          title="Hati-Hati! Ini Penipuan"
          body="File APK dari orang asing bisa mencuri data dan uang Anda."
          tip="Ingat: Undangan pernikahan asli tidak pernah berupa file.apk"
          action="Pelajari Lebih Lanjut"
          onAction={() => setStep('gagal')}
        />
      )}
      {step === 'abaikan' && (
        <Sheet
          ok
          title="Keputusan Tepat!"
          body="Anda tidak langsung mengunduh sembarang file dari nomor yang tidak dikenal."
          tip="Ingat: Undangan pernikahan asli tidak pernah berupa file.apk"
          action="Lanjut"
          onAction={() => setStep('berhasil')}
        />
      )}
    </div>
  )
}

/* =====================================================================
   Skenario D - Paket COD Misterius
   ===================================================================== */
type Who = 'kurir' | 'ibu'
type Opt = { text: string; go: number | 'marah' | 'bayar' | 'tepat' }
type Slide = { who: Who; text: string; options?: Opt[] }

const COD: Slide[] = [
  { who: 'kurir', text: '“Permisi, Bu. Ada paket COD atas nama Ibu. Totalnya Rp20.000.”' },
  { who: 'ibu', text: '“Paket apa ya? saya merasa tidak pesan apa-apa”' },
  { who: 'kurir', text: '“Disini alamat dan namanya benar, Bu. Paketnya dibayar dulu ya sebelum diterima”' },
  {
    who: 'ibu', text: 'Dalam situasi ini apa yang akan ibu lakukan?',
    options: [
      { text: 'Marah karena tidak memesan paket', go: 'marah' },
      { text: 'Sungkan, Bayar Paket', go: 'bayar' },
      { text: 'Memastikan dahulu di aplikasi Tokopedia dan Shopee', go: 'tepat' },
    ],
  },
  {
    who: 'ibu', text: '(Setelah dicek, ibu tidak pernah memesan paket ini)',
    options: [
      { text: 'Marah karena tidak memesan paket', go: 'marah' },
      { text: 'Menolak paket dengan sopan', go: 5 },
    ],
  },
  { who: 'ibu', text: '“Saya sudah memastikan mas. Maaf, saya tidak pernah memesan paket itu mas. Saya tidak bisa menerima atau membayarnya.”' },
  { who: 'kurir', text: '“Jangan bohong bu.”' },
  {
    who: 'ibu', text: 'Dalam situasi ini apa yang akan ibu lakukan?',
    options: [
      { text: 'Marah karena kurirnya tidak percaya', go: 'marah' },
      { text: 'Tunjukkan bukti di aplikasi tidak pernah memesan paket COD', go: 8 },
    ],
  },
  { who: 'kurir', text: '“Oh baik, Bu. Paketnya akan saya kembalikan.”' },
]

const COD_GAGAL: ResultData = {
  title: 'Jangan Khawatir - Ini Latihan',
  subtitle: 'Dalam situasi nyata, membayar paket yang tidak dipesan bisa merugikan Anda. Mari belajar bersama!',
  listTitle: 'Yang sebenarnya terjadi:',
  list: ['Anda membayar barang yang tidak dipesan', 'Isi paket bisa tidak sesuai atau tidak bernilai', 'Pengirim mungkin sulit dihubungi', 'Uang yang dibayarkan sulit dikembalikan'],
  tipsTitle: 'Cara mengenali penipuan ini:',
  tips: ['Paket tidak tercatat dalam riwayat pesanan', 'Nama toko atau pengirim tidak dikenal', 'Jenis barang dan harganya tidak jelas', 'Anda didesak untuk segera membayar'],
}
const COD_BERHASIL: ResultData = {
  title: 'Hebat! Anda Berhasil!',
  subtitle: 'Anda membuat keputusan yang tepat dan melindungi diri dari penipuan',
  listTitle: 'Apa yang Anda lakukan dengan benar:',
  list: ['Tidak langsung membayar paket yang anda merasa tidak pernah pesan', 'Memeriksa riwayat pesanan terlebih dahulu di aplikasi belanja online', 'Menolak paket yang tidak pernah dipesan secara online'],
  tipsTitle: 'Tips untuk diingat:',
  tips: ['Tolak paket dengan sopan dan minta dikembalikan kepada pengirim', 'Jangan membayar atau membuka paket yang tidak dipesan', 'Cocokkan paket dengan riwayat pesanan anda'],
}

export function SimCod() {
  const [i, setI] = useState(0)
  const [sheet, setSheet] = useState<null | 'marah' | 'bayar' | 'tepat'>(null)
  const [end, setEnd] = useState<null | 'gagal' | 'berhasil'>(null)
  const header = 'Skenario D - Paket COD Misterius'
  const restart = () => { setI(0); setSheet(null); setEnd(null) }

  if (end === 'gagal') return <ResultPage ok={false} header={header} data={COD_GAGAL} onRetry={restart} />
  if (end === 'berhasil') return <ResultPage ok header={header} data={COD_BERHASIL} />

  const s = COD[i]
  const last = i === COD.length - 1
  const progress = ((i + 1) / COD.length) * 100

  const choose = (o: Opt) => {
    if (typeof o.go === 'number') setI(o.go)
    else setSheet(o.go)
  }

  return (
    <div className="quiz fade-in" key={i}>
      <div className={`quiz__inner ${sheet ? 'is-dim' : ''}`}>
        <BackBar title="Skenario D" to="/siaga" className="quiz__bar" />
        <p className="quiz__title">Paket COD Misterius</p>
        <div className="quiz__progress"><span style={{ width: `${progress}%` }} /></div>
        <div className="quiz__scene">{s.who === 'kurir' ? <Courier /> : <Grandma />}</div>
        <p className="quiz__text">{s.text}</p>
        <div className="quiz__options">
          {s.options
            ? s.options.map((o) => (
                <button key={o.text} className="quiz__opt quiz__opt--on" onClick={() => choose(o)} disabled={!!sheet}>{o.text}</button>
              ))
            : ['Opsi 1', 'Opsi 2', 'Opsi 3'].map((o) => <span key={o} className="quiz__opt">{o}</span>)}
        </div>
        <button
          className="btn btn--block quiz__next"
          disabled={!!s.options || !!sheet}
          onClick={() => {
            if (last) { saveResult('cod', 'berhasil'); setEnd('berhasil') } else setI(i + 1)
          }}
        >
          <span>Lanjut</span>
          <svg width="18" height="18" viewBox="0 0 24 24" fill="none" aria-hidden><path d="M4 12h15m0 0l-6-6m6 6l-6 6" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" /></svg>
        </button>
      </div>
      {sheet === 'tepat' && (
        <Sheet ok title="Keputusan Tepat!" body="Anda tidak langsung menerima paket COD yang tidak dipesan." tip="Ingat: Jangan terima paket COD yang tidak jelas asal pengirim dan isinya." action="Lanjut" onAction={() => { setSheet(null); setI(i + 1) }} />
      )}
      {sheet === 'bayar' && (
        <Sheet ok={false} icon="retry" title="Hati-Hati! Ini Penipuan" body="Paket COD yang tidak jelas sumbernya bisa berisi paket bodong, barang berbahaya, atau bahkan penipuan." tip="Ingat: Jangan terima paket COD yang tidak jelas asal pengirim dan isinya." action="Coba Lagi" onAction={() => { saveResult('cod', 'gagal'); setEnd('gagal') }} />
      )}
      {sheet === 'marah' && (
        <Sheet ok={false} icon="retry" title="Kemarahan bukanlah solusi!" body="Kurir hanya melaksanakan tugasnya, sebaiknya pak/ibu menjelaskannya dengan baik-baik" tip="Ingat: Jangan terima paket COD yang tidak jelas asal pengirim dan isinya." action="Coba Lagi" onAction={() => setSheet(null)} />
      )}
    </div>
  )
}
