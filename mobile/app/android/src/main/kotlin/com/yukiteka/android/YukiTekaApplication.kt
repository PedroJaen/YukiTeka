package com.yukiteka.android

import android.app.Application

open class YukiTekaApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        onCreateWithContainer()
    }

    /**
     * Hook for build variants. The debug variant uses it to seed demonstration
     * data without affecting release builds.
     */
    protected open fun onCreateWithContainer() = Unit
}
