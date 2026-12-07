package com.hilgers.presentation.home

import com.hilgers.domain.user.GetUserUseCase
import com.hilgers.presentation.base.StatefulViewModel
import org.koin.android.annotation.KoinViewModel

@KoinViewModel
class HomeViewModel(
    private val getUserUseCase: GetUserUseCase,
) : StatefulViewModel<HomeContentUiModel, HomeErrorUiModel>() {
    override suspend fun getRefreshData(forceRefresh: Boolean) =
        HomeContentUiModel(username = getUserUseCase().username)

    override fun getRefreshError(exception: Exception) = HomeErrorUiModel.UserLoadFailed
}
