package com.hilgers.presentation.characterdetail

import androidx.lifecycle.viewModelScope
import com.hilgers.domain.character.Character
import com.hilgers.domain.character.ClearCharacterUseCase
import com.hilgers.domain.character.GetCharacterUseCase
import com.hilgers.domain.character.LoadCharacterUseCase
import com.hilgers.presentation.base.LoadOperation
import com.hilgers.presentation.base.LoadingOperations
import com.hilgers.presentation.base.ScreenContentUiModel
import com.hilgers.presentation.base.ScreenErrorUiModel
import com.hilgers.presentation.base.StatefulViewModel
import com.hilgers.presentation.base.UiState
import kotlinx.coroutines.CancellationException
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
    private val loadOperation = LoadOperation(viewModelScope)
    private val loadFailed = MutableStateFlow(false)
    private val character: Flow<Character?> = getCharacterUseCase(characterId)

    override val screenState = combine(
        character.onStart { emit(null) },
        loadOperation.state,
        loadFailed,
        ::buildScreenState,
    ).stateIn(viewModelScope, SharingStarted.Lazily, UiState.Loading)

    init {
        load()
    }

    fun retry() {
        if (loadFailed.value) load()
    }

    fun refresh() {
        loadOperation.launch(LoadingOperations.Refreshing) {
            loadCharacter(clearFirst = true)
        }
    }

    override suspend fun clearData() = clearCharacterUseCase(characterId)

    private fun load() {
        loadOperation.launch(LoadingOperations.Loading) {
            loadCharacter(clearFirst = false)
        }
    }

    private suspend fun loadCharacter(clearFirst: Boolean) {
        try {
            if (clearFirst) clearData()
            loadCharacterUseCase(characterId)
            loadFailed.value = false
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            loadFailed.value = true
        }
    }

    private fun buildScreenState(
        character: Character?,
        operation: LoadingOperations?,
        failed: Boolean,
    ): UiState<CharacterDetailContentUiModel, CharacterDetailErrorUiModel> = when {
        operation == LoadingOperations.Loading -> UiState.Loading
        failed -> UiState.Error(CharacterDetailErrorUiModel)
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
                isRefreshing = operation == LoadingOperations.Refreshing,
            ),
        )
    }
}
