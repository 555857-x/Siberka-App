import type { ReactNode } from 'react'
import { useNavigate } from 'react-router-dom'
import { BackBar } from '../../components'
import {
  IcArrowRight, IcBulb, IcCap, IcCheck, IcCheckCircle, IcCross, IcHangup, IcMicOff, IcPhone, IcPhoneRing,
  IcRefresh, IcSad, IcSpeakerOff, IcStar, IcTrophy, IcUser, IcWarn, IcXCircle,
} from './icons'
import './sim.css'

/* ---------- Layar telepon ---------- */
type CallProps = {
  name: string
  mode: 'incoming' | 'active' | 'dial'
  status?: string
  claim?: string
  initial?: string
  onAccept?: () => void
  onReject?: () => void
  onEnd?: () => void
  dim?: boolean
  children?: ReactNode
  caption?: string
}

export function CallScreen({ name, mode, status, claim, initial, onAccept, onReject, onEnd, dim, children, caption }: CallProps) {
  return (
    <div className="call fade-in">
      <div className={`call__inner ${dim ? 'is-dim' : ''}`}>
        <div className={`call__avatar ${initial ? 'call__avatar--letter' : ''} ${mode === 'incoming' ? 'is-ringing' : ''}`}>
          {initial ? <span>{initial}</span> : mode === 'incoming' ? <IcPhoneRing /> : <IcUser size={44} />}
        </div>
        {mode === 'incoming' && !initial && <p className="call__label">Panggilan Masuk</p>}
        <p className={`call__name ${initial ? 'call__name--contact' : ''}`}>{name}</p>
        {status && <p className="call__status">{status}</p>}
        {claim && <p className="call__claim">{claim}</p>}
        {caption && <p className="call__caption fade-in">{caption}</p>}

        {mode === 'incoming' ? (
          <div className="call__actions call__actions--two">
            <button className="call__btn" onClick={onReject} disabled={dim}>
              <span className="call__circle call__circle--red"><IcHangup /></span>Tolak
            </button>
            <button className="call__btn" onClick={onAccept} disabled={dim}>
              <span className="call__circle call__circle--green"><IcPhone size={30} /></span>Jawab
            </button>
          </div>
        ) : (
          <div className="call__actions call__actions--three">
            <button className="call__btn" disabled={dim}>
              <span className="call__circle call__circle--muted"><IcSpeakerOff /></span>Speaker
            </button>
            <button className="call__btn" onClick={onEnd} disabled={dim}>
              <span className="call__circle call__circle--red"><IcHangup /></span>Akhiri
            </button>
            <button className="call__btn" disabled={dim}>
              <span className="call__circle call__circle--muted"><IcMicOff /></span>Mute
            </button>
          </div>
        )}
      </div>
      {children}
    </div>
  )
}

/* ---------- Notifikasi atas ---------- */
export function Toast({ icon, text, tone = 'neutral' }: { icon: ReactNode; text: string; tone?: 'neutral' | 'red' }) {
  return (
    <div className="toast" role="status">
      <span className={`toast__icon toast__icon--${tone}`}>{icon}</span>
      <span>{text}</span>
    </div>
  )
}

/* ---------- Bottom sheet hasil keputusan ---------- */
type SheetProps = {
  ok: boolean
  title: string
  body: string
  tip: string
  action: string
  onAction: () => void
  icon?: 'learn' | 'retry' | 'next'
}

export function Sheet({ ok, title, body, tip, action, onAction, icon }: SheetProps) {
  const kind = icon ?? (ok ? 'next' : 'learn')
  return (
    <div className="scrim">
      <div className="sheet" role="dialog" aria-modal="true" aria-label={title}>
        <span className="sheet__handle" />
        {ok ? <IcCheckCircle /> : <IcXCircle />}
        <h2>{title}</h2>
        <p className="sheet__body">{body}</p>
        <div className="tip">
          <IcBulb />
          <p>{tip}</p>
        </div>
        <button className="btn btn--block sheet__btn" onClick={onAction}>
          {kind === 'learn' && <IcCap />}
          {kind === 'retry' && <IcRefresh />}
          <span>{action}</span>
          {kind === 'next' && <IcArrowRight />}
        </button>
      </div>
    </div>
  )
}

/* ---------- Pop-up dialog ---------- */
export function Popup({ text, action, onAction }: { text: string; action: string; onAction: () => void }) {
  return (
    <div className="scrim scrim--center">
      <div className="popup" role="dialog" aria-modal="true">
        <p>{text}</p>
        <button className="popup__btn" onClick={onAction}>{action}</button>
      </div>
    </div>
  )
}

/* ---------- Halaman hasil akhir ---------- */
export type ResultData = {
  title: string
  subtitle: string
  listTitle: string
  list: string[]
  tipsTitle: string
  tips: string[]
}

export function ResultPage({ ok, header, data, onRetry, backTo = '/siaga' }: { ok: boolean; header: string; data: ResultData; onRetry?: () => void; backTo?: string }) {
  const nav = useNavigate()
  return (
    <div className="result fade-in">
      <BackBar title={header} to={backTo} className="result__bar" />
      <main className="result__body">
        <div className={`result__hero ${ok ? 'is-ok' : 'is-fail'}`}>
          <span className="result__badge">{ok ? <IcTrophy /> : <IcSad />}</span>
          <h1>{data.title}</h1>
          <p>{data.subtitle}</p>
        </div>
        <div className={`result__box ${ok ? 'result__box--ok' : 'result__box--fail'}`}>
          <p className="result__box-title">
            {ok ? <IcCheckCircle size={14} /> : <IcWarn />}
            {data.listTitle}
          </p>
          <ul>
            {data.list.map((t) => (
              <li key={t}>{ok ? <IcCheck color="#d00416" /> : <IcCross />}<span>{t}</span></li>
            ))}
          </ul>
        </div>
        <div className="result__box result__box--tips">
          <p className="result__box-title"><IcBulb size={14} color="#f5b400" />{data.tipsTitle}</p>
          <ul>
            {data.tips.map((t) => (
              <li key={t}><IcStar /><span>{t}</span></li>
            ))}
          </ul>
        </div>
        <div className="result__spacer" />
        {ok ? (
          <button className="btn btn--block" onClick={() => nav('/siaga')}>Selesai</button>
        ) : (
          <button className="btn btn--block" onClick={onRetry}><IcRefresh /> <span>Coba Lagi</span></button>
        )}
      </main>
    </div>
  )
}
