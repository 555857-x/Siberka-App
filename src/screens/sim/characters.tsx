// Ilustrasi karakter Skenario D (kurir & ibu).
// Versi SVG sederhana ini sementara, menunggu aset ilustrasi asli dari Figma.
function Scene({ children, sky = '#e7dcff' }: { children: React.ReactNode; sky?: string }) {
  return (
    <svg viewBox="0 0 236 132" width="100%" height="100%" preserveAspectRatio="xMidYMid slice" role="img">
      <rect width="236" height="132" fill={sky} />
      <ellipse cx="205" cy="52" rx="34" ry="22" fill="#fff" />
      <ellipse cx="226" cy="40" rx="22" ry="16" fill="#fff" />
      <rect y="100" width="236" height="32" fill="#004d55" />
      {children}
    </svg>
  )
}

export function Courier() {
  return (
    <Scene>
      <g transform="translate(78 14)">
        <rect x="18" y="80" width="44" height="40" rx="8" fill="#6b4ce6" />
        <rect x="30" y="92" width="20" height="16" rx="2" fill="#8d6a3f" />
        <path d="M30 100h20M40 92v16" stroke="#5c4428" strokeWidth="2" />
        <ellipse cx="40" cy="52" rx="28" ry="30" fill="#f4c9a4" />
        <path d="M10 40c0-18 13-30 30-30s30 12 30 30v4H10v-4z" fill="#1fae5b" />
        <path d="M6 44h52c4 0 8 2 10 4H6v-4z" fill="#168a47" />
        <circle cx="29" cy="56" r="7" fill="#fff" stroke="#222" strokeWidth="2" />
        <circle cx="51" cy="56" r="7" fill="#fff" stroke="#222" strokeWidth="2" />
        <circle cx="30" cy="57" r="3" fill="#222" />
        <circle cx="50" cy="57" r="3" fill="#222" />
        <path d="M33 70c4 3 10 3 14 0" stroke="#c0392b" strokeWidth="2.5" strokeLinecap="round" />
        <circle cx="21" cy="66" r="4" fill="#ffb0a8" opacity=".7" />
        <circle cx="59" cy="66" r="4" fill="#ffb0a8" opacity=".7" />
      </g>
    </Scene>
  )
}

export function Grandma() {
  return (
    <Scene sky="#cdbcf7">
      <rect x="20" y="10" width="26" height="40" fill="#9ff3ff" opacity=".8" />
      <rect x="190" y="10" width="26" height="40" fill="#9ff3ff" opacity=".8" />
      <g transform="translate(78 10)">
        <rect x="14" y="88" width="52" height="40" rx="10" fill="#a78bfa" />
        <circle cx="24" cy="28" r="14" fill="#e5e7eb" />
        <circle cx="56" cy="28" r="14" fill="#e5e7eb" />
        <circle cx="40" cy="20" r="16" fill="#f3f4f6" />
        <ellipse cx="40" cy="58" rx="28" ry="30" fill="#f6d2b4" />
        <path d="M12 52c0-20 12-30 28-30s28 10 28 30c-6-8-14-12-28-12s-22 4-28 12z" fill="#e5e7eb" />
        <circle cx="29" cy="60" r="7.5" fill="#fff" stroke="#7c4a2d" strokeWidth="2" />
        <circle cx="51" cy="60" r="7.5" fill="#fff" stroke="#7c4a2d" strokeWidth="2" />
        <path d="M36.5 60h7" stroke="#7c4a2d" strokeWidth="2" />
        <circle cx="30" cy="61" r="2.6" fill="#222" />
        <circle cx="50" cy="61" r="2.6" fill="#222" />
        <path d="M34 75c4 2 8 2 12 0" stroke="#b45309" strokeWidth="2.2" strokeLinecap="round" />
        <circle cx="21" cy="70" r="4" fill="#ffb0a8" opacity=".7" />
        <circle cx="59" cy="70" r="4" fill="#ffb0a8" opacity=".7" />
      </g>
    </Scene>
  )
}
