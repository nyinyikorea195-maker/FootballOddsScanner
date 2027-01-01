package com.example.footballoddsscanner

enum class Competition(val label: String, val apiCode: String?) {
    EPL("EPL", "PL"),
    LA_LIGA("LaLiga", "PD"),
    BUNDESLIGA("Bundesliga", "BL1"),
    SERIE_A("Serie A", "SA"),
    LIGUE_1("Ligue 1", "FL1"),
    UCL("UCL", "CL"),
    EUROPA_LEAGUE("Europa League", null),
    CONFERENCE_LEAGUE("Conference League", null),
    FA_CUP("FA Cup", null),
    ALL("All", null)
}

enum class OddsRuleMode(val label: String) {
    STANDARD_ASIAN("Standard Asian"),
    BURMESE_CUSTOM("Custom / Burmese")
}

data class OddsSettlement(
    val bodyResultText: String,
    val bodyPercent: Double,
    val ouResultText: String,
    val ouPercent: Double,
    val note: String
)

data class MatchOddsUiModel(
    val id: String,
    val competition: Competition,
    val homeTeam: String,
    val awayTeam: String,
    val statusText: String,
    val homeGoals: Int?,
    val awayGoals: Int?,
    val bodyHandicap: Double,
    val bodyJuice: Double,
    val backHomeBody: Boolean = true,
    val ouLine: Double,
    val ouJuice: Double = 0.90,
    val betOver: Boolean = false,
    val ruleMode: OddsRuleMode = OddsRuleMode.BURMESE_CUSTOM
)

object OddsCalculator {
    fun evaluate(match: MatchOddsUiModel): OddsSettlement {
        val hg = match.homeGoals
        val ag = match.awayGoals
        if (hg == null || ag == null) {
            return OddsSettlement(
                bodyResultText = "PENDING",
                bodyPercent = 0.0,
                ouResultText = "PENDING",
                ouPercent = 0.0,
                note = "ပွဲမပြီးသေးပါ (Body ${formatBody(match.bodyHandicap, match.bodyJuice)} / O-U ${match.ouLine})"
            )
        }

        val totalGoals = hg + ag
        val diff = if (match.backHomeBody) (hg - ag).toDouble() else (ag - hg).toDouble()
        val adjustedDiff = diff - match.bodyHandicap

        val (bodyText, bodyPct) = when (match.ruleMode) {
            OddsRuleMode.BURMESE_CUSTOM -> {
                when {
                    match.bodyHandicap == 1.0 && hg == 1 && ag == 0 && match.backHomeBody ->
                        "CUSTOM +${(match.bodyJuice * 100).toInt()}%" to match.bodyJuice * 100
                    adjustedDiff > 0.25 -> "FULL WIN" to 100.0
                    adjustedDiff == 0.25 -> "HALF WIN" to 50.0
                    adjustedDiff == 0.0 -> "PUSH" to 0.0
                    adjustedDiff == -0.25 -> "HALF LOSE" to -50.0
                    else -> "FULL LOSE" to -100.0
                }
            }
            OddsRuleMode.STANDARD_ASIAN -> {
                when {
                    adjustedDiff >= 0.5 -> "WIN" to 100.0
                    adjustedDiff == 0.25 -> "HALF WIN" to 50.0
                    adjustedDiff == 0.0 -> "PUSH" to 0.0
                    adjustedDiff == -0.25 -> "HALF LOSE" to -50.0
                    else -> "LOSE" to -100.0
                }
            }
        }

        val ouDiff = totalGoals - match.ouLine
        val (ouText, ouPct) = when {
            match.ruleMode == OddsRuleMode.BURMESE_CUSTOM && match.ouLine == 2.5 && totalGoals == 2 -> {
                if (match.betOver) "CUSTOM -50%" to -50.0 else "CUSTOM +50%" to 50.0
            }
            ouDiff >= 0.5 -> if (match.betOver) "OVER WIN" to 100.0 else "UNDER LOSE" to -100.0
            ouDiff == 0.25 -> if (match.betOver) "OVER HALF" to 50.0 else "UNDER HALF" to -50.0
            ouDiff == 0.0 -> "PUSH" to 0.0
            ouDiff == -0.25 -> if (match.betOver) "UNDER HALF" to 50.0 else "OVER HALF" to -50.0
            else -> if (match.betOver) "UNDER WIN" to 100.0 else "OVER LOSE" to -100.0
        }

        val note = "${match.homeTeam} $hg-$ag ${match.awayTeam} • Total $totalGoals"
        return OddsSettlement(bodyText, bodyPct, ouText, ouPct, note)
    }

    fun formatBody(line: Double, juice: Double): String {
        val juiceInt = (juice * 100).toInt()
        return "$line + $juiceInt"
    }
}
