package com.example.carrentapp.domain.model

sealed interface FinishResult {
    data object Saved : FinishResult
    data object SaveFailed : FinishResult
    data object NothingToFinish : FinishResult
}
