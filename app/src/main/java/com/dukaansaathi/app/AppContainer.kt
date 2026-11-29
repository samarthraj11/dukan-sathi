package com.dukaansaathi.app

import android.content.Context
import com.dukaansaathi.data.local.SessionStore
import com.dukaansaathi.data.repository.InMemoryDukaanRepository
import com.dukaansaathi.domain.repository.DukaanRepository

/** Single place that builds the app's dependencies. Swap the repository here when a backend arrives. */
object AppContainer {
    private var sessionStore: SessionStore? = null
    private var repo: DukaanRepository? = null

    val repository: DukaanRepository
        get() = checkNotNull(repo) { "AppContainer must be initialized before use." }

    fun initialize(context: Context) {
        if (sessionStore == null) sessionStore = SessionStore(context.applicationContext)
        if (repo == null) repo = InMemoryDukaanRepository(checkNotNull(sessionStore))
    }

    /** True when a number is remembered on this phone, so the app opens on Home instead of Login. */
    fun isSignedIn(): Boolean = repository.phone().isNotEmpty()
}
