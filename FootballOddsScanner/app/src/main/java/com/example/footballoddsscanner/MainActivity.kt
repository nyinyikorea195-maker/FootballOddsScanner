Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Competition.entries.forEach { comp ->
                FilterChip(
                    selected = selectedComp == comp,
                    onClick = { selectedComp = comp },
                    label = { Text(comp.label) }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(filtered, key = { it.id }) { match ->
                MatchOddsCard(match)
            }
        }
    }
}

@Composable
fun MatchOddsCard(match: MatchOddsUiModel) {
    val settlement = OddsCalculator.evaluate(match)
    val bodyColor = when {
        settlement.bodyPercent > 0 -> Color(0xFF16A34A)
        settlement.bodyPercent < 0 -> Color(0xFFDC2626)
        else -> Color(0xFF64748B)
    }
    val ouColor = when {
        settlement.ouPercent > 0 -> Color(0xFF16A34A)
        settlement.ouPercent < 0 -> Color(0xFFDC2626)
        else -> Color(0xFF64748B)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(match.competition.label, color = Color(0xFF38BDF8), fontSize = 12.sp)
                Text(match.statusText, color = Color(0xFF94A3B8), fontSize = 12.sp)
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(match.homeTeam, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                val score = if (match.homeGoals != null && match.awayGoals != null) {
                    "${match.homeGoals} - ${match.awayGoals}"
                } else {
                    "VS"
                }
                Text(score, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(match.awayTeam, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PillBadge(
                    text = "Body ${OddsCalculator.formatBody(match.bodyHandicap, match.bodyJuice)}: ${settlement.bodyResultText}",
                    bgColor = bodyColor,
                    modifier = Modifier.weight(1f)
                )
                PillBadge(
                    text = "O/U ${match.ouLine}: ${settlement.ouResultText}",
                    bgColor = ouColor,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun PillBadge(text: String, bgColor: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(bgColor.copy(alpha = 0.25f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text = text, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium)
    }
}
