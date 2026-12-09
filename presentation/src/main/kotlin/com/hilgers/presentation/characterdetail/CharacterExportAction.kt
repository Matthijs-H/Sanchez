package com.hilgers.presentation.characterdetail

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.core.content.FileProvider
import com.hilgers.designsystem.atoms.IconButton
import com.hilgers.designsystem.atoms.IconButtonUiModel
import com.hilgers.presentation.R
import java.io.File
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val EXPORT_MIME_TYPE = "text/plain"
private const val EXPORT_DIRECTORY = "character-exports"

class CharacterExportFileProvider : FileProvider()

@Composable
internal fun CharacterExportAction(character: CharacterDetailContentUiModel?) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var menuOpen by remember { mutableStateOf(false) }
    var pendingText by rememberSaveable { mutableStateOf<String?>(null) }

    fun export(action: suspend () -> Unit) {
        scope.launch {
            try {
                action()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                Toast.makeText(context, R.string.character_export_error, Toast.LENGTH_SHORT).show()
            }
        }
    }

    val saveFile = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument(EXPORT_MIME_TYPE)) { uri ->
        val text = pendingText
        pendingText = null
        if (uri != null && text != null) {
            export {
                withContext(Dispatchers.IO) {
                    val output = checkNotNull(context.contentResolver.openOutputStream(uri))
                    output.writer(Charsets.UTF_8).use { it.write(text) }
                }
                Toast.makeText(context, R.string.character_export_saved, Toast.LENGTH_SHORT).show()
            }
        }
    }

    Box {
        IconButton(
            uiModel = IconButtonUiModel(
                icon = painterResource(R.drawable.ic_share),
                contentDescription = stringResource(R.string.character_export_action),
                onClick = { menuOpen = true },
                enabled = character != null && pendingText == null,
            ),
        )
        if (character != null) {
            val filename = "character-${character.id.replace(Regex("[^A-Za-z0-9_-]"), "_")}.txt"
            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.character_export_share)) },
                    onClick = {
                        menuOpen = false
                        export { context.shareCharacterFile(filename, character.exportText(context)) }
                    },
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.character_export_save)) },
                    onClick = {
                        menuOpen = false
                        export {
                            pendingText = character.exportText(context)
                            try {
                                saveFile.launch(filename)
                            } catch (failure: Exception) {
                                pendingText = null
                                throw failure
                            }
                        }
                    },
                )
            }
        }
    }
}

private suspend fun Context.shareCharacterFile(filename: String, text: String) {
    val uri = withContext(Dispatchers.IO) {
        val directory = File(cacheDir, EXPORT_DIRECTORY)
        check(directory.isDirectory || directory.mkdirs())
        val file = File.createTempFile("character-", ".txt", directory)
        file.writeText(text, Charsets.UTF_8)
        FileProvider.getUriForFile(this@shareCharacterFile, "$packageName.character-exports", file, filename)
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = EXPORT_MIME_TYPE
        putExtra(Intent.EXTRA_STREAM, uri)
        clipData = ClipData.newRawUri(filename, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    startActivity(Intent.createChooser(intent, null))
}

private fun CharacterDetailContentUiModel.exportText(context: Context): String = buildString {
    fun field(label: Int, value: String?) {
        appendLine(
            context.getString(
                R.string.character_export_field,
                context.getString(label),
                value?.takeIf(String::isNotBlank) ?: context.getString(R.string.character_export_unavailable),
            ),
        )
    }

    field(R.string.character_export_name, name)
    field(R.string.character_detail_status, status)
    field(R.string.character_detail_species, species)
    field(R.string.character_detail_origin, originName)
    field(R.string.character_detail_episode_appearances, context.getString(R.string.character_detail_episode_count, episodeCount))
}
