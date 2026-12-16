package com.eligo.android

import android.app.Application
import com.eligo.android.data.SessionHolder

class EligoApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // dev 模式下默认 userId=1
        SessionHolder.anonymousLogin()
    }
}
