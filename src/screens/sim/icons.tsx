// Ikon-ikon simulasi (SVG inline). Sementara dipakai sampai aset asli
// dari Figma bisa diunduh (akses Figma MCP terkena limit paket Starter).
type P = { size?: number; color?: string }

export const IcPhone = ({ size = 32, color = '#fff' }: P) => (
  <svg width={size} height={size} viewBox="0 0 24 24" fill="none" aria-hidden>
    <path d="M6.6 3.2c.6-.3 1.4-.1 1.8.5l1.9 3.2c.4.6.2 1.4-.3 1.9L8.6 10c1 2.2 2.8 4 5 5l1.2-1.4c.5-.5 1.3-.7 1.9-.3l3.2 1.9c.6.4.8 1.2.5 1.8l-.8 1.8c-.5 1-1.6 1.6-2.7 1.4C10.9 19 5 13.1 3.8 7.1c-.2-1.1.4-2.2 1.4-2.7l1.4-1.2z" fill={color} />
  </svg>
)

export const IcPhoneRing = ({ size = 36, color = '#fff' }: P) => (
  <svg width={size} height={size} viewBox="0 0 24 24" fill="none" aria-hidden>
    <path d="M6.6 4.2c.6-.3 1.4-.1 1.8.5l1.9 3.2c.4.6.2 1.4-.3 1.9L8.6 11c1 2.2 2.8 4 5 5l1.2-1.4c.5-.5 1.3-.7 1.9-.3l3.2 1.9c.6.4.8 1.2.5 1.8l-.8 1.8c-.5 1-1.6 1.6-2.7 1.4C10.9 20 5 14.1 3.8 8.1c-.2-1.1.4-2.2 1.4-2.7l1.4-1.2z" fill={color} />
    <path d="M14 3.5a6.5 6.5 0 0 1 6.5 6.5M14 6.5a3.5 3.5 0 0 1 3.5 3.5" stroke={color} strokeWidth="1.8" strokeLinecap="round" />
  </svg>
)

export const IcHangup = ({ size = 34, color = '#fff' }: P) => (
  <svg width={size} height={size} viewBox="0 0 24 24" fill="none" aria-hidden>
    <path d="M2.4 13.6c-.6-.6-.6-1.6.1-2.2C5.4 9 8.6 8 12 8s6.6 1 9.5 3.4c.7.6.7 1.6.1 2.2l-1.6 1.6c-.5.5-1.3.6-1.9.2l-2-1.3c-.5-.3-.7-.8-.7-1.4v-1.4c-1.1-.3-2.2-.4-3.4-.4s-2.3.1-3.4.4v1.4c0 .6-.3 1.1-.7 1.4l-2 1.3c-.6.4-1.4.3-1.9-.2l-1.6-1.6z" fill={color} />
  </svg>
)

export const IcSpeakerOff = ({ size = 22, color = '#a98af7' }: P) => (
  <svg width={size} height={size} viewBox="0 0 24 24" fill="none" aria-hidden>
    <path d="M4 9h3l5-4v14l-5-4H4V9z" fill={color} />
    <path d="M16 9.5l5 5M21 9.5l-5 5" stroke={color} strokeWidth="2" strokeLinecap="round" />
  </svg>
)

export const IcMicOff = ({ size = 22, color = '#a98af7' }: P) => (
  <svg width={size} height={size} viewBox="0 0 24 24" fill="none" aria-hidden>
    <rect x="9" y="3" width="6" height="11" rx="3" stroke={color} strokeWidth="2" />
    <path d="M6 11a6 6 0 0 0 12 0M12 17v4M4 4l16 16" stroke={color} strokeWidth="2" strokeLinecap="round" />
  </svg>
)

export const IcUser = ({ size = 40, color = '#e6dcff' }: P) => (
  <svg width={size} height={size} viewBox="0 0 24 24" fill="none" aria-hidden>
    <circle cx="12" cy="8" r="4.5" fill={color} />
    <path d="M3 21.5c0-4.4 4-7.5 9-7.5s9 3.1 9 7.5" fill={color} />
  </svg>
)

export const IcBell = ({ size = 16, color = '#1f0358' }: P) => (
  <svg width={size} height={size} viewBox="0 0 24 24" fill="none" aria-hidden>
    <path d="M12 3a6 6 0 0 0-6 6v4l-2 3h16l-2-3V9a6 6 0 0 0-6-6zM10 19a2 2 0 0 0 4 0" fill={color} />
  </svg>
)

export const IcCash = ({ size = 16, color = '#d00416' }: P) => (
  <svg width={size} height={size} viewBox="0 0 24 24" fill="none" aria-hidden>
    <rect x="2.5" y="6" width="19" height="12" rx="2" stroke={color} strokeWidth="1.8" />
    <circle cx="12" cy="12" r="2.6" stroke={color} strokeWidth="1.8" />
    <path d="M6 9.5v5M18 9.5v5" stroke={color} strokeWidth="1.8" strokeLinecap="round" />
  </svg>
)

export const IcXCircle = ({ size = 46 }: P) => (
  <svg width={size} height={size} viewBox="0 0 46 46" fill="none" aria-hidden>
    <circle cx="23" cy="23" r="23" fill="#d00416" />
    <path d="M16 16l14 14M30 16L16 30" stroke="#fff" strokeWidth="4" strokeLinecap="round" />
  </svg>
)

export const IcCheckCircle = ({ size = 46 }: P) => (
  <svg width={size} height={size} viewBox="0 0 46 46" fill="none" aria-hidden>
    <circle cx="23" cy="23" r="23" fill="#22c55e" />
    <path d="M14 23.5l6 6 12-12.5" stroke="#fff" strokeWidth="4" strokeLinecap="round" strokeLinejoin="round" />
  </svg>
)

export const IcBulb = ({ size = 20, color = '#570af6' }: P) => (
  <svg width={size} height={size} viewBox="0 0 24 24" fill="none" aria-hidden>
    <path d="M12 2a7 7 0 0 0-4 12.7V17a1 1 0 0 0 1 1h6a1 1 0 0 0 1-1v-2.3A7 7 0 0 0 12 2zM9 20h6v1a1 1 0 0 1-1 1h-4a1 1 0 0 1-1-1v-1z" fill={color} />
  </svg>
)

export const IcCap = ({ size = 18, color = '#fff' }: P) => (
  <svg width={size} height={size} viewBox="0 0 24 24" fill="none" aria-hidden>
    <path d="M2 9l10-5 10 5-10 5L2 9z" stroke={color} strokeWidth="1.8" strokeLinejoin="round" />
    <path d="M6 11v5c0 1 2.7 3 6 3s6-2 6-3v-5" stroke={color} strokeWidth="1.8" />
  </svg>
)

export const IcRefresh = ({ size = 18, color = '#fff' }: P) => (
  <svg width={size} height={size} viewBox="0 0 24 24" fill="none" aria-hidden>
    <path d="M20 12a8 8 0 1 1-2.3-5.7M20 4v4.5h-4.5" stroke={color} strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" />
  </svg>
)

export const IcArrowRight = ({ size = 18, color = '#fff' }: P) => (
  <svg width={size} height={size} viewBox="0 0 24 24" fill="none" aria-hidden>
    <path d="M4 12h15m0 0l-6-6m6 6l-6 6" stroke={color} strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" />
  </svg>
)

export const IcTrophy = ({ size = 22 }: P) => (
  <svg width={size} height={size} viewBox="0 0 24 24" fill="none" aria-hidden>
    <path d="M7 3h10v5a5 5 0 0 1-10 0V3z" fill="#fff" />
    <path d="M7 5H4a3 3 0 0 0 3 4M17 5h3a3 3 0 0 1-3 4" stroke="#fff" strokeWidth="1.8" />
    <path d="M10 13h4l.5 4h-5l.5-4zM8 18h8v2.5H8z" fill="#fff" />
  </svg>
)

export const IcSad = ({ size = 22 }: P) => (
  <svg width={size} height={size} viewBox="0 0 24 24" fill="none" aria-hidden>
    <circle cx="12" cy="12" r="9" stroke="#fff" strokeWidth="1.8" />
    <circle cx="9" cy="10" r="1.2" fill="#fff" />
    <circle cx="15" cy="10" r="1.2" fill="#fff" />
    <path d="M8.5 16.5c1-1.2 2.2-1.8 3.5-1.8s2.5.6 3.5 1.8" stroke="#fff" strokeWidth="1.8" strokeLinecap="round" />
  </svg>
)

export const IcWarn = ({ size = 13, color = '#d00416' }: P) => (
  <svg width={size} height={size} viewBox="0 0 24 24" fill="none" aria-hidden>
    <path d="M12 3L2 21h20L12 3z" fill={color} />
    <path d="M12 10v5M12 17.5v.5" stroke="#fff" strokeWidth="2" strokeLinecap="round" />
  </svg>
)

export const IcCross = ({ size = 10, color = '#d00416' }: P) => (
  <svg width={size} height={size} viewBox="0 0 10 10" fill="none" aria-hidden>
    <path d="M1.5 1.5l7 7M8.5 1.5l-7 7" stroke={color} strokeWidth="1.4" strokeLinecap="round" />
  </svg>
)

export const IcCheck = ({ size = 10, color = '#d00416' }: P) => (
  <svg width={size} height={size} viewBox="0 0 10 10" fill="none" aria-hidden>
    <path d="M1.5 5.5l2.3 2.3L8.5 2.5" stroke={color} strokeWidth="1.3" strokeLinecap="round" strokeLinejoin="round" />
  </svg>
)

export const IcStar = ({ size = 10, color = '#f5b400' }: P) => (
  <svg width={size} height={size} viewBox="0 0 24 24" fill="none" aria-hidden>
    <path d="M12 3l2.7 5.6 6.1.9-4.4 4.3 1 6.1L12 17l-5.4 2.9 1-6.1-4.4-4.3 6.1-.9L12 3z" stroke={color} strokeWidth="2" strokeLinejoin="round" />
  </svg>
)

export const IcAndroid = ({ size = 18, color = '#350698' }: P) => (
  <svg width={size} height={size} viewBox="0 0 24 24" fill="none" aria-hidden>
    <path d="M4 17a8 8 0 0 1 16 0H4z" fill={color} />
    <path d="M7 8l1.5 2.5M17 8l-1.5 2.5" stroke={color} strokeWidth="1.6" strokeLinecap="round" />
    <circle cx="9" cy="14" r="1" fill="#81edfd" />
    <circle cx="15" cy="14" r="1" fill="#81edfd" />
  </svg>
)
