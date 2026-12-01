import { HashRouter, Navigate, Route, Routes } from 'react-router-dom'
import { ProfilSiap, QuestionPage, Splash } from './screens/Onboarding'
import { Berdaya, Kawal, Siaga } from './screens/Main'
import { Bantuan, CekLink, PeriksaApk, Sos } from './screens/Fitur'
import { SimAi, SimApk, SimBank, SimCod } from './screens/sim/Scenarios'
import { getState } from './store'

function Home() {
  return getState().onboarded ? <Navigate to="/siaga" replace /> : <Splash />
}

export default function App() {
  return (
    <HashRouter>
      <div className="device">
        <Routes>
          <Route path="/" element={<Home />} />
          <Route path="/mulai" element={<Splash />} />
          <Route path="/onboarding/:step" element={<QuestionPage />} />
          <Route path="/profil-siap" element={<ProfilSiap />} />
          <Route path="/kawal" element={<Kawal />} />
          <Route path="/kawal/cek-link" element={<CekLink />} />
          <Route path="/kawal/periksa-apk" element={<PeriksaApk />} />
          <Route path="/kawal/bantuan" element={<Bantuan />} />
          <Route path="/kawal/sos" element={<Sos />} />
          <Route path="/berdaya" element={<Berdaya />} />
          <Route path="/siaga" element={<Siaga />} />
          <Route path="/simulasi/bank" element={<SimBank />} />
          <Route path="/simulasi/ai" element={<SimAi />} />
          <Route path="/simulasi/apk" element={<SimApk />} />
          <Route path="/simulasi/cod" element={<SimCod />} />
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </div>
    </HashRouter>
  )
}
