// Integrasi khusus Android (Capacitor): tombol back & warna status bar.
import { Capacitor } from '@capacitor/core'
import { App } from '@capacitor/app'
import { StatusBar, Style } from '@capacitor/status-bar'

export function initNative() {
  if (!Capacitor.isNativePlatform()) return
  StatusBar.setBackgroundColor({ color: '#570af6' }).catch(() => {})
  StatusBar.setStyle({ style: Style.Dark }).catch(() => {})
  App.addListener('backButton', () => {
    const route = window.location.hash.replace(/^#/, '') || '/'
    const roots = ['/', '/siaga', '/kawal', '/berdaya', '/mulai']
    if (roots.includes(route)) App.exitApp()
    else window.history.back()
  })
}
