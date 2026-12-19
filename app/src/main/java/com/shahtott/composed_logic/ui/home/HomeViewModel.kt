package com.shahtott.composed_logic.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shahtott.composed_logic.controllers.HomeControllers
import com.shahtott.composed_logic.state_store.HomeStateStore
import com.shahtott.composed_logic.state_store.HomeUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class HomeViewModel @Inject constructor(
    stateStore: HomeStateStore,
    val controllers: HomeControllers,
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> =
        stateStore.state
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = HomeUiState.initial(),
            )
}
