package com.example.carrentapp.domain.repository

sealed interface FinishResult {
    data object Saved : FinishResult
    data object SaveFailed : FinishResult
    data object NothingToFinish : FinishResult
}