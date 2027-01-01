package com.example.footballoddsscanner

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFF0F172A)
                ) {
                    FootballOddsApp()
                }
            }
        }
    }
}

@Composable
fun FootballOddsApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val repository = remember {
        val db = FootballDatabase.getInstance(context)
        FootballRepository(db.matchRecordDao())
    }

    val savedRecords by repository.observeRecords().collectAsState(initial = emptyList())

    var selectedComp by remember { mutableStateOf(Competition.ALL) }
    var useBurmeseRule by remember { mutableStateOf(true) }
    var showAddDialog by remember { mutableStateOf(false) }

    val activeRuleMode = if (useBurmeseRule) {
        OddsRuleMode.BURMESE_CUSTOM
    } else {
        OddsRuleMode.STANDARD_ASIAN
    }

    val sampleMatches = remember {
        listOf(
            MatchOddsUiModel(
                id = "sample-1",
                competition = Competition.EPL,
                homeTeam = "Leeds",
                awayTeam = "Everton",
                statusText = "FT (1-0 Demo)",
                homeGoals = 1,
                awayGoals = 0,
                bodyHandicap = 1.0,
                bodyJuice = 0.90,
                backHomeBody = true,
                ouLine = 2.5,
                betOver = false
            ),
            MatchOddsUiModel(
            id = "sample-2",
                competition = Competition.EPL,
                homeTeam = "Leeds",
                awayTeam = "Everton",
                statusText = "FT (2-0 Demo)",
                homeGoals = 2,
                awayGoals = 0,
                bodyHandicap = 1.0,
                bodyJuice = 0.90,
                backHomeBody = true,
                ouLine = 2.5,
                betOver = true
            ),
            MatchOddsUiModel(
                id = "sample-3",
                competition = Competition.UCL,
                homeTeam = "Real Madrid",
                awayTeam = "Arsenal",
                statusText = "22:00",
                homeGoals = null,
                awayGoals = null,
                bodyHandicap = 0.5,
                bodyJuice = 0.85,
                backHomeBody = true,
                ouLine = 2.5,
                betOver = true
            )
        )
    }

    val savedMatches = remember(savedRecords) {
        savedRecords.map { entity ->
            val comp = runCatching { Competition.valueOf(entity.competitionName) }
                .getOrDefault(Competition.EPL)
            val rule = runCatching { OddsRuleMode.valueOf(entity.ruleModeName) }
                .getOrDefault(OddsRuleMode.BURMESE_CUSTOM)
            val status = if (entity.homeGoals != null && entity.awayGoals != null) {
                "FT (${entity.homeGoals}-${entity.awayGoals}) • Saved"
            } else {
                "Saved"
            }
            MatchOddsUiModel(
                id = entity.id,
                competition = comp,
                homeTeam = entity.homeTeam,
                awayTeam = entity.awayTeam,
                statusText = status,
                homeGoals = entity.homeGoals,
                awayGoals = entity.awayGoals,
                bodyHandicap = entity.bodyHandicap,
                bodyJuice = entity.bodyJuice,
                backHomeBody = true,
                ouLine = entity.ouLine,
                betOver = false,
                ruleMode = rule
            )
        }
    }

    val allMatches = remember(savedMatches, sampleMatches) {
        savedMatches + sampleMatches
    }

    val filtered = allMatches
        .filter { selectedComp == Competition.ALL || it.competition == selectedComp }
        .map { it.copy(ruleMode = activeRuleMode) }

    Scaffold(
        containerColor = Color(0xFF0F172A),
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = Color(0xFF16A34A),
                contentColor = Color.White
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Match")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            Text(
                text = "FootballOddsScanner",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (useBurmeseRule) "Mode: Custom / Burmese" else "Mode: Standard Asian",
                    color = Color(0xFF94A3B8),
                    fontSize = 13.sp
                )
                Switch(
                    checked = useBurmeseRule,
                    onCheckedChange = { useBurmeseRule = it }
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "Saved: ${savedRecords.size}",
                    color = Color(0xFF38BDF8),
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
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
                itemsIndexed(
                    items = filtered, 
                    key = {index,match -> "${match.id}_$index" }
                      ) { _, match ->
                    MatchOddsCard(match)
                }
            }

    if (showAddDialog) {
        AddMatchOddsDialog(
            defaultRuleMode = activeRuleMode,
            onDismiss = { showAddDialog = false },
            onSave = { newMatch ->
                scope.launch {
                    repository.saveMatch(newMatch)
                    showAddDialog = false
                }
            }
        )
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
