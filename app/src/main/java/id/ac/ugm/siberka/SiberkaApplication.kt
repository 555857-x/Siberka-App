package id.ac.ugm.siberka

import android.app.Application
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.svg.SvgDecoder
import id.ac.ugm.siberka.data.ProfileStore
import id.ac.ugm.siberka.data.SiberkaDatabase
import id.ac.ugm.siberka.data.SiberkaRepository

/** DI manual: satu container untuk seluruh aplikasi. */
class AppContainer(app: Application) {
    private val database by lazy { SiberkaDatabase.create(app) }
    val repository by lazy { SiberkaRepository(ProfileStore(app), database.simResultDao()) }
}

class SiberkaApplication : Application(), SingletonImageLoader.Factory {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }

    override fun newImageLoader(context: PlatformContext): ImageLoader =
        ImageLoader.Builder(context)
            .components { add(SvgDecoder.Factory()) }
            .build()
}
