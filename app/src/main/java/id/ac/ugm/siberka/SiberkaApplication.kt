package id.ac.ugm.siberka

import android.app.Application
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.svg.SvgDecoder
import id.ac.ugm.siberka.data.ProfileStore
import id.ac.ugm.siberka.data.SiberkaDatabase
import id.ac.ugm.siberka.data.SiberkaRepository
import id.ac.ugm.siberka.data.UtRepository
import id.ac.ugm.siberka.ut.UtController
import id.ac.ugm.siberka.ut.UtNotificationManager

/** DI manual: satu container untuk seluruh aplikasi termasuk modul Usability Testing. */
class AppContainer(app: Application) {
    private val profileStore by lazy { ProfileStore(app) }
    private val database by lazy { SiberkaDatabase.create(app) }
    val repository by lazy { SiberkaRepository(profileStore, database.simResultDao()) }
    val utRepository by lazy { UtRepository(app, profileStore, database.utDao()) }
    val utNotificationManager by lazy { UtNotificationManager(app) }
    val utController by lazy { UtController(utRepository, utNotificationManager) }
}

class SiberkaApplication : Application(), SingletonImageLoader.Factory {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        // Pastikan BroadcastReceiver notifikasi UT aktif sejak awal proses
        container.utController
    }

    override fun newImageLoader(context: PlatformContext): ImageLoader =
        ImageLoader.Builder(context)
            .components { add(SvgDecoder.Factory()) }
            .build()
}
