package com.example.moodmap.feature.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun DebugSettingsSection(
    viewModel: Phase4DemoDataViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var pendingAction by rememberSaveable { mutableStateOf<DemoAction?>(null) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Debug build限定",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = "Phase 4の手動受入確認・学校発表用に、固定seed ${Phase4DemoDataFactory.SEED} のデモデータを明示操作で作成します。",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { pendingAction = DemoAction.Create },
                    enabled = !uiState.isWorking,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("デモデータ30件を作成")
                }
                OutlinedButton(
                    onClick = { pendingAction = DemoAction.Delete },
                    enabled = !uiState.isWorking,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("デモデータを削除")
                }
            }
            uiState.message?.let { message ->
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            uiState.errorMessage?.let { error ->
                Text(
                    text = error,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
    }

    pendingAction?.let { action ->
        AlertDialog(
            onDismissRequest = { pendingAction = null },
            title = { Text(action.title) },
            text = { Text(action.message) },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingAction = null
                        when (action) {
                            DemoAction.Create -> viewModel.createDemoData()
                            DemoAction.Delete -> viewModel.deleteDemoData()
                        }
                    },
                ) {
                    Text(action.confirmText)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingAction = null }) {
                    Text("キャンセル")
                }
            },
        )
    }
}

private enum class DemoAction(
    val title: String,
    val message: String,
    val confirmText: String,
) {
    Create(
        title = "デモデータを作成しますか",
        message = "既存のPhase 4デモデータだけを削除してから、直近7日間に分散した30件を作成します。通常の記録は削除しません。",
        confirmText = "作成",
    ),
    Delete(
        title = "デモデータを削除しますか",
        message = "このDebug機能で作成した記録IDかつデモ識別タグを持つ記録だけを削除します。通常の記録は削除しません。",
        confirmText = "削除",
    ),
}
