package com.example.youtubesearch

import androidx.core.text.HtmlCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException

sealed interface UiState {
    object Idle : UiState
    object Loading : UiState
    data class Success(val videos: List<Video>) : UiState
    data class Error(val messageRes: Int) : UiState
}

// Keeps the results when the screen rotates
class SearchViewModel : ViewModel() {
    private val _state = MutableStateFlow<UiState>(UiState.Idle)
    val state: StateFlow<UiState> = _state

    private var searchJob: Job? = null

    fun search(query: String, order: String, duration: String, daysBack: Int) {
        searchJob?.cancel() // only the latest search matters

        if (query.isBlank()) {
            _state.value = UiState.Error(R.string.error_empty)
            return
        }
        if (BuildConfig.YOUTUBE_API_KEY.isEmpty()) {
            _state.value = UiState.Error(R.string.error_key)
            return
        }

        _state.value = UiState.Loading
        searchJob = viewModelScope.launch {
            _state.value = try {
                val response = YouTubeApi.instance.search(
                    query = query.trim(),
                    apiKey = BuildConfig.YOUTUBE_API_KEY,
                    order = order,
                    duration = duration,
                    publishedAfter = dateBefore(daysBack)
                )
                val videos = response.items.orEmpty().mapNotNull { it.toVideo() }
                if (videos.isEmpty()) UiState.Error(R.string.error_no_results)
                else UiState.Success(videos)
            } catch (e: CancellationException) {
                throw e
            } catch (e: IOException) {
                UiState.Error(R.string.error_network)
            } catch (e: HttpException) {
                UiState.Error(httpError(e))
            } catch (e: Exception) {
                UiState.Error(R.string.error_unknown)
            }
        }
    }

    private fun httpError(e: HttpException): Int {
        val body = e.response()?.errorBody()?.string().orEmpty()
        return when {
            e.code() == 429 || "quotaExceeded" in body || "rateLimitExceeded" in body ->
                R.string.error_quota
            e.code() == 403 || "API_KEY_INVALID" in body || "keyInvalid" in body ||
                "API key not valid" in body -> R.string.error_key
            else -> R.string.error_unknown
        }
    }

    // RFC 3339 date for publishedAfter, or null for "any time"
    private fun dateBefore(days: Int): String? {
        if (days <= 0) return null
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, -days)
        val format = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
        format.timeZone = TimeZone.getTimeZone("UTC")
        return format.format(calendar.time)
    }

    private fun SearchItem.toVideo(): Video? {
        val videoId = id?.videoId ?: return null
        val info = snippet ?: return null
        return Video(
            id = videoId,
            title = decode(info.title),
            description = decode(info.description),
            publishedAt = info.publishedAt?.take(10).orEmpty(), // yyyy-MM-dd
            channel = decode(info.channelTitle),
            thumbnailUrl = info.thumbnails?.high?.url ?: info.thumbnails?.medium?.url
        )
    }

    // The API returns text such as &amp; and &#39;
    private fun decode(text: String?): String =
        HtmlCompat.fromHtml(text.orEmpty(), HtmlCompat.FROM_HTML_MODE_LEGACY).toString()
}
