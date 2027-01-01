package com.example.footballoddsscanner

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.util.UUID

@Composable
fun AddMatchOddsDialog(
    defaultRuleMode: OddsRuleMode,
    onDismiss: () -> Unit,
    onSave: (MatchOddsUiModel) -> Unit
) {
    var selectedComp by remember { mutableStateOf(Competition.EPL) }
    var homeTeam by remember { mutableStateOf("") }
    var awayTeam by remember { mutableStateOf("") }
    var homeGoalsText by remember { mutableStateOf("") }
    var awayGoalsText by remember { mutableStateOf("") }
    var bodyLineText by remember { mutableStateOf("0.5") }
    var bodyJuiceText by remember { mutableStateOf("0.90") }
    var ouLineText by remember { mutableStateOf("2.5") }
    var backHomeBody by remember { mutableStateOf(true) }
    var betOver by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Match Odds") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Competition.entries
                        .filter { it != Competition.ALL }
                        .forEach { comp ->
                            FilterChip(
                                selected = selectedComp == comp,
                                onClick = { selectedComp = comp },
                                label = { Text(comp.label) }
                            )
                        }
                }

                OutlinedTextField(
                    value = homeTeam,
                    onValueChange = { homeTeam = it },
                    label = { Text("Home Team") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = awayTeam,
                    onValueChange = { awayTeam = it },
                    label = { Text("Away Team") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = homeGoalsText,
                        onValueChange = { homeGoalsText = it },
                        label = { Text("Home FT") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = awayGoalsText,
                      onValueChange = { awayGoalsText = it },
                        label = { Text("Away FT") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = bodyLineText,
                        onValueChange = { bodyLineText = it },
                        label = { Text("Body Line") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = bodyJuiceText,
                        onValueChange = { bodyJuiceText = it },
                        label = { Text("Juice") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = backHomeBody,
                        onClick = { backHomeBody = true },
                        label = { Text("Home Body") }
                    )
                    FilterChip(
                        selected = !backHomeBody,
                        onClick = { backHomeBody = false },
                        label = { Text("Away Body") }
                    )
                }

                OutlinedTextField(
                    value = ouLineText,
                    onValueChange = { ouLineText = it },
                    label = { Text("O/U Line") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !betOver,
                        onClick = { betOver = false },
                        label = { Text("Under") }
                    )
                    FilterChip(
                        selected = betOver,
                        onClick = { betOver = true },
                        label = { Text("Over") }
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val hg = homeGoalsText.trim().toIntOrNull()
                    val ag = awayGoalsText.trim().toIntOrNull()
                    val model = MatchOddsUiModel(
                        id = UUID.randomUUID().toString(),
                        competition = selectedComp,
                        homeTeam = homeTeam.trim().ifBlank { "Home" },
                        awayTeam = awayTeam.trim().ifBlank { "Away" },
                        statusText = if (hg != null && ag != null) "FT ($hg-$ag)" else "Scheduled",
                        homeGoals = hg,
                        awayGoals = ag,
                        bodyHandicap = bodyLineText.trim().toDoubleOrNull() ?: 0.0,
                        bodyJuice = bodyJuiceText.trim().toDoubleOrNull() ?: 0.90,
                        backHomeBody = backHomeBody,
                        ouLine = ouLineText.trim().toDoubleOrNull() ?: 2.5,
                        betOver = betOver,
                        ruleMode = defaultRuleMode
                    )
                    onSave(model)
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
