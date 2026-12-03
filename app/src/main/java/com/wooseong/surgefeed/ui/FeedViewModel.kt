package com.wooseong.surgefeed.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.wooseong.surgefeed.data.DataSource
import com.wooseong.surgefeed.data.LoadedSnapshot
import com.wooseong.surgefeed.data.SurgeRepository
import com.wooseong.surgefeed.data.SurgeTicker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** 피드 화면 상태. */
sealed interface FeedUiState {
    data object Loading : FeedUiState

    data class Ready(
        val snapshot: LoadedSnapshot,
        val remoteUrl: String = "",
    ) : FeedUiState {
        val items: List<SurgeTicker> get() = snapshot.snapshot.rows
        val scanDate: String get() = snapshot.snapshot.scan_date
        val regime: String get() = snapshot.snapshot.regime
        val source: DataSource get() = snapshot.source
        val remoteFailed: Boolean get() = snapshot.remoteFailed
    }

    data class Error(val message: String) : FeedUiState
}

/**
 * 피드·상세·설정 화면이 공유하는 ViewModel.
 * 스냅샷을 한 번 불러와 상태로 들고 있고, 새로고침하면 데이터 소스를 다시 읽는다.
 */
class FeedViewModel(private val repository: SurgeRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<FeedUiState>(FeedUiState.Loading)
    val uiState: StateFlow<FeedUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    /** 데이터 소스(번들 또는 원격 URL)를 다시 읽는다. */
    fun refresh() {
        viewModelScope.launch {
            _uiState.value = FeedUiState.Loading
            try {
                val loaded = repository.load()
                val url = repository.getRemoteUrl()
                _uiState.value = FeedUiState.Ready(loaded, remoteUrl = url)
            } catch (e: Exception) {
                _uiState.value = FeedUiState.Error(
                    e.message ?: "데이터를 불러오지 못했어요.",
                )
            }
        }
    }

    /** 원격 JSON URL을 저장하고 데이터를 다시 불러온다. */
    fun saveRemoteUrl(url: String) {
        viewModelScope.launch {
            repository.saveRemoteUrl(url)
            refresh()
        }
    }

    /** 원격 URL을 지우고 번들 데이터로 되돌린다. */
    fun clearRemoteUrl() {
        viewModelScope.launch {
            repository.saveRemoteUrl("")
            refresh()
        }
    }

    /** 티커로 종목 1개를 찾는다. 상세 화면에서 쓴다. 없으면 null. */
    fun findTicker(ticker: String): SurgeTicker? {
        val state = _uiState.value
        if (state !is FeedUiState.Ready) return null
        return state.items.find { it.ticker == ticker }
    }
}

class FeedViewModelFactory(
    private val repository: SurgeRepository,
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FeedViewModel::class.java)) {
            return FeedViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
