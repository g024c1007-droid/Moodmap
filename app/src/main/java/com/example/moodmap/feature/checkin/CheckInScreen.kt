package com.example.moodmap.feature.checkin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.moodmap.core.designsystem.MoodmapInputBackground
import com.example.moodmap.core.designsystem.MoodmapInputBorder
import com.example.moodmap.core.designsystem.MoodmapInputError
import com.example.moodmap.core.designsystem.MoodmapInputFocusedBorder
import com.example.moodmap.core.designsystem.MoodmapInputPlaceholder
import com.example.moodmap.core.designsystem.MoodmapInputText
import com.example.moodmap.core.designsystem.MoodScorePresentation
import com.example.moodmap.core.designsystem.moodScorePresentation
import com.example.moodmap.domain.model.MoodLogInputField

@Composable
fun CheckInRoute(
    onNavigateHome: () -> Unit,
    viewModel: CheckInViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(uiState.saveCompleted) {
        if (uiState.saveCompleted) {
            onNavigateHome()
        }
    }
    CheckInScreen(
        uiState = uiState,
        onScoreChange = viewModel::onScoreChange,
        onCommentChange = viewModel::onCommentChange,
        onSleepHoursChange = viewModel::onSleepHoursChange,
        onStepsChange = viewModel::onStepsChange,
        onTagToggle = viewModel::onTagToggle,
        onNewTagTextChange = viewModel::onNewTagTextChange,
        onAddTag = viewModel::onAddTag,
        onSave = viewModel::save,
        onDelete = viewModel::delete,
        onNavigateHome = onNavigateHome,
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CheckInScreen(
    uiState: CheckInUiState,
    onScoreChange: (Int) -> Unit,
    onCommentChange: (String) -> Unit,
    onSleepHoursChange: (String) -> Unit,
    onStepsChange: (String) -> Unit,
    onTagToggle: (String) -> Unit,
    onNewTagTextChange: (String) -> Unit,
    onAddTag: () -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit,
    onNavigateHome: () -> Unit,
) {
    var showDeleteDialog by remember { mutableStateOf(false) }
    val scorePresentation = moodScorePresentation(uiState.score)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Text(
            text = if (uiState.isEditMode) "チェックインを編集" else "チェックイン",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )

        Text(
            text = "気分スコアと補足情報を保存します。",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        if (uiState.isLoading) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CircularProgressIndicator()
                Text(
                    text = "記録を読み込んでいます",
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }

        ScoreSection(
            selectedScore = uiState.score,
            presentation = scorePresentation,
            error = uiState.validationErrors[MoodLogInputField.Score],
            onScoreChange = onScoreChange,
        )

        OutlinedTextField(
            value = uiState.comment,
            onValueChange = onCommentChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("コメント") },
            supportingText = {
                FieldMessage(
                    error = uiState.validationErrors[MoodLogInputField.Comment],
                    defaultText = "${uiState.comment.length}/300",
                )
            },
            isError = uiState.validationErrors.containsKey(MoodLogInputField.Comment),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
            colors = readableTextInputColors(),
            minLines = 3,
            enabled = !uiState.isSaving,
        )

        OutlinedTextField(
            value = uiState.sleepHoursText,
            onValueChange = onSleepHoursChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("睡眠時間") },
            placeholder = { Text("例: 7.5") },
            suffix = { Text("時間") },
            supportingText = {
                FieldMessage(error = uiState.validationErrors[MoodLogInputField.SleepHours])
            },
            isError = uiState.validationErrors.containsKey(MoodLogInputField.SleepHours),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            enabled = !uiState.isSaving,
        )

        OutlinedTextField(
            value = uiState.stepsText,
            onValueChange = onStepsChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("歩数") },
            placeholder = { Text("例: 8000") },
            suffix = { Text("歩") },
            supportingText = {
                FieldMessage(error = uiState.validationErrors[MoodLogInputField.Steps])
            },
            isError = uiState.validationErrors.containsKey(MoodLogInputField.Steps),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            enabled = !uiState.isSaving,
        )

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "タグ",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            if (uiState.availableTags.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    uiState.availableTags.forEach { tag ->
                        FilterChip(
                            selected = tag in uiState.selectedTags,
                            onClick = { onTagToggle(tag) },
                            label = { Text(tag) },
                            enabled = !uiState.isSaving,
                        )
                    }
                }
            }
            if (uiState.selectedTags.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    uiState.selectedTags.forEach { tag ->
                        AssistChip(
                            onClick = { onTagToggle(tag) },
                            label = { Text(tag) },
                            enabled = !uiState.isSaving,
                        )
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = uiState.newTagText,
                    onValueChange = onNewTagTextChange,
                    modifier = Modifier.weight(1f),
                    label = { Text("新規タグ") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                    colors = readableTextInputColors(),
                    singleLine = true,
                    enabled = !uiState.isSaving,
                )
                Button(
                    onClick = onAddTag,
                    enabled = !uiState.isSaving,
                ) {
                    Text("追加")
                }
            }
            ErrorText(uiState.validationErrors[MoodLogInputField.Tags])
        }

        uiState.generalError?.let { ErrorText(it) }

        Button(
            onClick = onSave,
            modifier = Modifier.fillMaxWidth(),
            enabled = !uiState.isSaving && !uiState.isLoading,
        ) {
            Text(if (uiState.isSaving) "保存中" else "保存")
        }

        if (uiState.isEditMode) {
            OutlinedButton(
                onClick = { showDeleteDialog = true },
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isSaving,
            ) {
                Text("削除")
            }
        }

        TextButton(
            onClick = onNavigateHome,
            modifier = Modifier.fillMaxWidth(),
            enabled = !uiState.isSaving,
        ) {
            Text("キャンセル")
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDelete()
                    },
                ) {
                    Text("削除する")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("キャンセル")
                }
            },
            title = { Text("記録を削除しますか") },
            text = { Text("この操作は元に戻せません。タグ自体は削除されません。") },
        )
    }
}

@Composable
private fun readableTextInputColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = MoodmapInputText,
    unfocusedTextColor = MoodmapInputText,
    disabledTextColor = MoodmapInputText.copy(alpha = 0.55f),
    errorTextColor = MoodmapInputText,
    cursorColor = MoodmapInputText,
    errorCursorColor = MoodmapInputError,
    focusedContainerColor = MoodmapInputBackground,
    unfocusedContainerColor = MoodmapInputBackground,
    disabledContainerColor = MoodmapInputBackground.copy(alpha = 0.78f),
    errorContainerColor = MoodmapInputBackground,
    focusedPlaceholderColor = MoodmapInputPlaceholder,
    unfocusedPlaceholderColor = MoodmapInputPlaceholder,
    disabledPlaceholderColor = MoodmapInputPlaceholder.copy(alpha = 0.55f),
    errorPlaceholderColor = MoodmapInputPlaceholder,
    focusedLabelColor = MoodmapInputPlaceholder,
    unfocusedLabelColor = MoodmapInputPlaceholder,
    disabledLabelColor = MoodmapInputPlaceholder.copy(alpha = 0.55f),
    errorLabelColor = MoodmapInputError,
    focusedBorderColor = MoodmapInputFocusedBorder,
    unfocusedBorderColor = MoodmapInputBorder,
    disabledBorderColor = MoodmapInputBorder.copy(alpha = 0.55f),
    errorBorderColor = MoodmapInputError,
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ScoreSection(
    selectedScore: Int?,
    presentation: MoodScorePresentation,
    error: String?,
    onScoreChange: (Int) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = presentation.color.copy(alpha = 0.14f),
                shape = RoundedCornerShape(8.dp),
            )
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "気分スコア",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            text = "表情 ${presentation.face} / ${presentation.label}",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            (1..10).forEach { score ->
                val selected = score == selectedScore
                if (selected) {
                    Button(
                        onClick = { onScoreChange(score) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = presentation.color,
                            contentColor = Color.Black,
                        ),
                    ) {
                        Text(score.toString())
                    }
                } else {
                    OutlinedButton(onClick = { onScoreChange(score) }) {
                        Text(score.toString())
                    }
                }
            }
        }
        ErrorText(error)
    }
}

@Composable
private fun FieldMessage(
    error: String?,
    defaultText: String? = null,
) {
    Text(
        text = error ?: defaultText.orEmpty(),
        color = if (error == null) {
            MaterialTheme.colorScheme.onSurfaceVariant
        } else {
            MaterialTheme.colorScheme.error
        },
    )
}

@Composable
private fun ErrorText(error: String?) {
    if (error != null) {
        Text(
            text = error,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
        )
    }
}
