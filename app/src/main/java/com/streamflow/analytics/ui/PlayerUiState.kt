package com.streamflow.analytics.ui

sealed interface PlayerUiState {
    data object Idle : PlayerUiState
    data object Loading : PlayerUiState
    data class Playing(val streamUrl: String) : PlayerUiState
    data object RequiresSubscription : PlayerUiState
    data object NotAvailable : PlayerUiState
}
