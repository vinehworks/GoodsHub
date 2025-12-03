package com.example.goodshub.ui.features.homeScreen

import android.net.Uri
import com.example.goodshub.ui.baseViewModel.ViewIntent
import com.example.goodshub.ui.baseViewModel.ViewSideEffect
import com.example.goodshub.ui.baseViewModel.ViewState


data class HomeScreenState (val searchedText: String? ="", val columnCount: Int = 5, val isLoading: Boolean = true,
                            val progress: Int = -1): ViewState

sealed class HomeScreenIntent: ViewIntent{
    data class OnFabClicked(val uri: Uri): HomeScreenIntent()
    data class OnSearchTextFiledChanged(val searchedText: String): HomeScreenIntent()
}
sealed class HomeScreenEffect: ViewSideEffect{}