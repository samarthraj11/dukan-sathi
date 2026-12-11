package com.dukaansaathi.app

import android.content.Context
import com.dukaansaathi.BuildConfig
import com.dukaansaathi.data.local.SessionStore
import com.dukaansaathi.data.remote.ApiClient
import com.dukaansaathi.data.repository.ApiDukaanRepository
import com.dukaansaathi.domain.repository.DukaanRepository

/** Single place that builds the app's dependencies. */
object AppContainer {
    private var repo: DukaanRepository? = null

    val repository: DukaanRepository
        get() = checkNotNull(repo) { "AppContainer must be initialized before use." }

    fun initialize(context: Context) {
        if (repo != null) return
        com.dukaansaathi.core.i18n.AppLanguage.init(context)
        val session = SessionStore(context.applicationContext)
        repo = ApiDukaanRepository(ApiClient(BuildConfig.API_URL) { session.token }, session)
    }

    /** True when this phone holds a login, so the app opens on Home instead of Login. */
    fun isSignedIn(): Boolean = repository.isSignedIn()
}
