package com.hilgers.presentation.characterdetail

import androidx.lifecycle.viewModelScope
import com.hilgers.domain.character.Character
import com.hilgers.domain.character.ClearCharacterUseCase
import com.hilgers.domain.character.GetCharacterUseCase
import com.hilgers.domain.character.LoadCharacterUseCase
import com.hilgers.presentation.base.LoadingOperation
import com.hilgers.presentation.base.ScreenContentUiModel
import com.hilgers.presentation.base.ScreenErrorUiModel
import com.hilgers.presentation.base.StatefulViewModel
import com.hilgers.presentation.base.UiState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import org.koin.android.annotation.KoinViewModel
import org.koin.core.annotation.InjectedParam

internal data class CharacterDetailContentUiModel(
    val id: String,
    val name: String,
    val episodeCount: Int,
    val imageUrl: String?,
    val species: String?,
    val status: String?,
    val originName: String?,
    val isRefreshing: Boolean,
) : ScreenContentUiModel

internal data object CharacterDetailErrorUiModel : ScreenErrorUiModel

@KoinViewModel(binds = [CharacterDetailViewModel::class])
internal class CharacterDetailViewModel(
    @InjectedParam private val characterId: String,
    private val getCharacterUseCase: GetCharacterUseCase,
    private val loadCharacterUseCase: LoadCharacterUseCase,
    private val clearCharacterUseCase: ClearCharacterUseCase,
) : StatefulViewModel<CharacterDetailContentUiModel, CharacterDetailErrorUiModel>() {
    private val error = MutableStateFlow<CharacterDetailErrorUiModel?>(null)
    private val character: Flow<Character?> = getCharacterUseCase(characterId)

    override val screenState = combine(
        character.onStart { emit(null) },
        loadingOperation,
        error,
        ::buildScreenState,
    ).stateIn(viewModelScope, SharingStarted.Lazily, UiState.Loading)

    init {
        load(LoadingOperation.Loading)
    }

    fun retry() {
        if (error.value != null) load(LoadingOperation.Retrying)
    }

    fun refresh() {
        load(LoadingOperation.Refreshing)
    }

    override suspend fun clearData() = clearCharacterUseCase(characterId)

    private fun load(operation: LoadingOperation) {
        launchLoad(operation, onFailure = { error.value = CharacterDetailErrorUiModel }) {
            if (operation == LoadingOperation.Refreshing) clearData()
            loadCharacterUseCase(characterId)
            error.value = null
        }
    }

    private fun buildScreenState(
        character: Character?,
        operation: LoadingOperation?,
        error: CharacterDetailErrorUiModel?,
    ): UiState<CharacterDetailContentUiModel, CharacterDetailErrorUiModel> = when {
        operation == LoadingOperation.Loading || operation == LoadingOperation.Retrying -> UiState.Loading
        error != null -> UiState.Error(error)
        character == null -> UiState.Loading
        else -> UiState.Content(
            CharacterDetailContentUiModel(
                id = character.id,
                name = character.name,
                episodeCount = character.episodeCount,
                imageUrl = character.imageUrl,
                species = character.species,
                status = character.status,
                originName = character.originName,
                isRefreshing = operation == LoadingOperation.Refreshing,
            ),
        )
    }
}
