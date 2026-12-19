package cn.yueting.mr.platform

import android.app.Application
import com.pico.spatial.ui.foundation.dsl.launch
import cn.yueting.mr.mainApp

class SpatialApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        launch(::mainApp)
    }
}

