package com.example.insta

import android.app.Application
import com.example.insta.data.AppContainer

class InstaApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
