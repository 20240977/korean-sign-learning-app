@file:Suppress("FunctionNaming", "ktlint:standard:function-naming")

package com.feeling.koreansigns

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.feeling.koreansigns.core.domain.SessionSize
import com.feeling.koreansigns.LocalizedText as Text

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategorySheet(
    state: AppState,
    model: FeelingViewModel,
) {
    val available = state.library.cards.count { it.content.category == state.navigation.category }
    ModalBottomSheet(
        onDismissRequest = { model.dialog(null) },
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Choose a set", style = MaterialTheme.typography.headlineSmall)
            Text("${state.navigation.category} · Beginner")
            Text("$available signs available")
            listOf(SessionSize.SHORT, SessionSize.STANDARD, SessionSize.EXTENDED).forEach { size ->
                FilterChip(
                    selected = state.library.settings.sessionSize == size,
                    enabled = !state.busy,
                    onClick = { model.settings { it.copy(sessionSize = size) } },
                    label = { Text("${size.value} cards") },
                )
            }
            val actual = minOf(available, state.library.settings.sessionSize.value)
            Text("This set: $actual signs")
            Button(
                enabled = available > 0 && !state.busy,
                modifier = Modifier.fillMaxWidth(),
                onClick = { model.start(state.navigation.category) },
            ) { Text("Start learning") }
        }
    }
}
