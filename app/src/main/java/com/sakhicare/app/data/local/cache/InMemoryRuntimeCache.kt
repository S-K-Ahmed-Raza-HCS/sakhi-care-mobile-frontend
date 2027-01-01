package com.sakhicare.app.data.local.cache

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import timber.log.Timber

/**
 * Process-local cache. It is intentionally not persistent: the cache is empty after process death.
 *
 * The loader runs under a Mutex, so concurrent callers share the first successful load rather
 * than issuing duplicate requests. A failed refresh keeps the last successful value.
 */
data class RuntimeCacheSnapshot<T>(
    val value: T? = null,
    val isLoaded: Boolean = false,
    val updatedAtMillis: Long = 0L,
    val isRefreshing: Boolean = false,
) {
    fun isFresh(nowMillis: Long, ttlMillis: Long): Boolean {
        if (!isLoaded || ttlMillis <= 0L) return false
        val age = nowMillis - updatedAtMillis
        return age in 0L..<ttlMillis
    }
}

class InMemoryRuntimeCache<T>(
    private val logTag: String,
    private val nowMillis: () -> Long = System::currentTimeMillis,
) {
    private val mutex = Mutex()
    private val _state = MutableStateFlow(RuntimeCacheSnapshot<T>())
    val state: StateFlow<RuntimeCacheSnapshot<T>> = _state.asStateFlow()

    suspend fun getOrLoad(
        ttlMillis: Long,
        forceRefresh: Boolean = false,
        loader: suspend () -> T,
    ): T = mutex.withLock {
        val current = _state.value
        if (!forceRefresh && current.isFresh(nowMillis(), ttlMillis)) {
            Timber.tag(logTag).d("CACHE_HIT ageMs=${nowMillis() - current.updatedAtMillis}")
            return@withLock checkNotNull(current.value)
        }

        Timber.tag(logTag).d(
            "CACHE_MISS reason=${if (!current.isLoaded) "not_loaded" else if (forceRefresh) "forced" else "expired"}"
        )
        _state.update { it.copy(isRefreshing = true) }

        try {
            val loaded = loader()
            _state.value = RuntimeCacheSnapshot(
                value = loaded,
                isLoaded = true,
                updatedAtMillis = nowMillis(),
                isRefreshing = false,
            )
            Timber.tag(logTag).d("CACHE_REFRESH_SUCCESS")
            loaded
        } catch (throwable: Throwable) {
            _state.update { it.copy(isRefreshing = false) }
            if (throwable is kotlinx.coroutines.CancellationException) {
                Timber.tag(logTag).d("CACHE_REFRESH_CANCELLED")
                throw throwable
            }
            Timber.tag(logTag).e(throwable, "CACHE_REFRESH_FAILED; retaining previous cached value")
            current.value ?: throw throwable
        }
    }

    suspend fun set(value: T) {
        mutex.withLock {
            _state.value = RuntimeCacheSnapshot(
                value = value,
                isLoaded = true,
                updatedAtMillis = nowMillis(),
                isRefreshing = false,
            )
            Timber.tag(logTag).d("CACHE_UPDATED_FROM_MUTATION")
        }
    }

    suspend fun invalidate() {
        mutex.withLock {
            _state.update { it.copy(updatedAtMillis = 0L) }
            Timber.tag(logTag).d("CACHE_INVALIDATED")
        }
    }

    suspend fun clear() {
        mutex.withLock {
            _state.value = RuntimeCacheSnapshot()
            Timber.tag(logTag).d("CACHE_CLEARED")
        }
    }
}
