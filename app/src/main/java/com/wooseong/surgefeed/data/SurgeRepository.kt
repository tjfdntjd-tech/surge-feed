package com.wooseong.surgefeed.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.util.concurrent.TimeUnit

private val Context.surgeFeedDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "surge_feed_prefs",
)

private val REMOTE_JSON_URL_KEY = stringPreferencesKey("remote_json_url")

/** 데이터 출처. 화면 상단의 출처 표시에 쓴다. */
enum class DataSource {
    BUNDLED,
    REMOTE,
}

/** 저장소에서 불러온 결과. 원격 실패 시 번들로 폴백했는지를 함께 알린다. */
data class LoadedSnapshot(
    val snapshot: SurgeSnapshot,
    val source: DataSource,
    /** true면 원격 URL 가져오기에 실패해 번들 데이터를 대신 보여주는 중이다. */
    val remoteFailed: Boolean = false,
)

/**
 * 스냅샷 저장소.
 *
 * - 번들: assets/surge_snapshot.json (V5 스캔 결과를 변환한 것).
 * - 원격: 설정 화면에서 입력한 JSON URL (OkHttp로 GET). 실패하면 번들로 폴백한다.
 * - URL이 비어 있으면 번들만 쓴다.
 */
class SurgeRepository(context: Context) {

    private val appContext: Context = context.applicationContext

    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    /** 설정에 저장된 원격 JSON URL. 없으면 빈 문자열. */
    suspend fun getRemoteUrl(): String {
        return appContext.surgeFeedDataStore.data
            .map { prefs -> prefs[REMOTE_JSON_URL_KEY].orEmpty().trim() }
            .first()
    }

    /** 원격 JSON URL을 저장한다. 빈 문자열이면 URL을 지운다. */
    suspend fun saveRemoteUrl(url: String) {
        val trimmed = url.trim()
        appContext.surgeFeedDataStore.edit { prefs ->
            if (trimmed.isEmpty()) {
                prefs.remove(REMOTE_JSON_URL_KEY)
            } else {
                prefs[REMOTE_JSON_URL_KEY] = trimmed
            }
        }
    }

    /** 번들 스냅샷을 읽는다. assets 파일이 없거나 깨졌으면 IOException을 던진다. */
    suspend fun loadBundled(): SurgeSnapshot = withContext(Dispatchers.IO) {
        try {
            val text = appContext.assets.open("surge_snapshot.json")
                .bufferedReader(Charsets.UTF_8).use { it.readText() }
            json.decodeFromString<SurgeSnapshot>(text).sortedByScore()
        } catch (e: Exception) {
            throw IOException("번들 스냅샷을 읽지 못했어요: ${e.message}", e)
        }
    }

    /** 원격 URL에서 스냅샷을 가져온다. HTTP 실패·파싱 실패 시 IOException을 던진다. */
    suspend fun loadRemote(url: String): SurgeSnapshot = withContext(Dispatchers.IO) {
        val request = Request.Builder().url(url).build()
        try {
            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IOException("HTTP ${response.code}")
                }
                val body = response.body?.string()
                    ?: throw IOException("빈 응답")
                json.decodeFromString<SurgeSnapshot>(body).sortedByScore()
            }
        } catch (e: IOException) {
            throw e
        } catch (e: Exception) {
            throw IOException("원격 JSON을 읽지 못했어요: ${e.message}", e)
        }
    }

    /**
     * 현재 설정에 맞는 스냅샷을 불러온다.
     * - URL이 있으면 원격을 먼저 시도하고, 실패하면 번들로 폴백한다 (remoteFailed=true).
     * - URL이 없으면 번들을 바로 읽는다.
     */
    suspend fun load(): LoadedSnapshot {
        val url = getRemoteUrl()
        if (url.isEmpty()) {
            return LoadedSnapshot(loadBundled(), DataSource.BUNDLED)
        }
        return try {
            LoadedSnapshot(loadRemote(url), DataSource.REMOTE)
        } catch (e: IOException) {
            LoadedSnapshot(loadBundled(), DataSource.BUNDLED, remoteFailed = true)
        }
    }
}
