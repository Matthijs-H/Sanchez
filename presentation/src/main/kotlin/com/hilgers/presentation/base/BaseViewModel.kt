package com.hilgers.presentation.base

import androidx.lifecycle.ViewModel

abstract class BaseViewModel<UiModel> : ViewModel() {
    val uiModelHolder: UiModelHolder<UiModel> by lazy { createUiModelHolder() }

    protected open fun createUiModelHolder(): UiModelHolder<UiModel> =
        ImmutableUiModelHolder(getInitialUiModel())

    protected abstract fun getInitialUiModel(): UiModel
}
