package ru.myitschool.work

import android.app.Application
import android.content.Context
import ru.myitschool.work.di.AppContainer

class App: Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = AppContainer()
        context = this
    }

    companion object {
        lateinit var context: Context
    }
}