// Penyimpanan sederhana di localStorage: profil onboarding + riwayat simulasi.
const KEY = 'siberka:v1'

export type ScenarioId = 'bank' | 'ai' | 'apk' | 'cod'

type State = {
  onboarded: boolean
  answers: number[][]
  results: Partial<Record<ScenarioId, 'berhasil' | 'gagal'>>
}

function load(): State {
  try {
    const raw = localStorage.getItem(KEY)
    if (raw) return { onboarded: false, answers: [], results: {}, ...JSON.parse(raw) }
  } catch {
    /* storage diblok: pakai default */
  }
  return { onboarded: false, answers: [], results: {} }
}

function save(s: State) {
  try {
    localStorage.setItem(KEY, JSON.stringify(s))
  } catch {
    /* abaikan */
  }
}

export function getState() {
  return load()
}

export function saveProfile(answers: number[][]) {
  save({ ...load(), onboarded: true, answers })
}

export function saveResult(id: ScenarioId, result: 'berhasil' | 'gagal') {
  const s = load()
  save({ ...s, results: { ...s.results, [id]: result } })
}
