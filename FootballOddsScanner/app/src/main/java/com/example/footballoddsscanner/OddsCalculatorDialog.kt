Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = !betOver, onClick = { betOver = false }, label = { Text("Under") })
                    FilterChip(selected = betOver, onClick = { betOver = true }, label = { Text("Over") })
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val hg = homeGoalsText.toIntOrNull()
                val ag = awayGoalsText.toIntOrNull()
                val model = MatchOddsUiModel(
                    id = UUID.randomUUID().toString(),
                    competition = selectedComp,
                    homeTeam = homeTeam.ifBlank { "Home" },
                    awayTeam = awayTeam.ifBlank { "Away" },
                    statusText = if (hg != null && ag != null) "FT ($hg-$ag)" else "Scheduled",
                    homeGoals = hg,
                    awayGoals = ag,
                    bodyHandicap = bodyLineText.toDoubleOrNull() ?: 0.0,
                    bodyJuice = bodyJuiceText.toDoubleOrNull() ?: 0.90,
                    backHomeBody = true,
                    ouLine = ouLineText.toDoubleOrNull() ?: 2.5,
                    betOver = betOver,
                    ruleMode = defaultRuleMode
                )
                onSave(model)
            }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
